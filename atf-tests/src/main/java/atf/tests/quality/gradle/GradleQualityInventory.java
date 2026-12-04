package atf.tests.quality.gradle;

import atf.tests.jvm.JvmSourceInventory;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Admits actual compiler inputs against the independently governed authored source set. */
public final class GradleQualityInventory {
    private static final String HEADER = "module\tscope\ttask\tkind\tpath";
    private static final Map<String, String> ALIASES = Map.of(
            "whist-lab-app/atf-card-table-ui", ":card-table-android", "atf-ui-browser", ":card-table-web");
    private static final String ANDROID_DEBUG = "compileDebugJavaWithJavac";
    private static final String ANDROID_RELEASE = "compileReleaseJavaWithJavac";
    private static final Map<String, List<String>> ANDROID_SOURCE_TASKS = Map.of(
            "main", List.of(ANDROID_DEBUG, ANDROID_RELEASE), "debug", List.of(ANDROID_DEBUG), "release", List.of(ANDROID_RELEASE),
            "test", List.of("compileDebugUnitTestJavaWithJavac"), "androidTest", List.of("compileDebugAndroidTestJavaWithJavac"),
            "rasterTest", List.of("compileHistoryRasterTestJava"));

    private GradleQualityInventory() { }

    public static List<Compilation> read(Path checkout, Path output, Path inventory) throws IOException {
        Path root = checkout.toRealPath();
        Path build = output.toRealPath();
        require(!build.startsWith(root) && !root.startsWith(build), "QUALITY-GRADLE-OUTPUT: compiler output overlaps source");
        require(Files.isRegularFile(inventory) && Files.size(inventory) <= 16L * 1024 * 1024,
                "QUALITY-GRADLE-INVENTORY: missing inventory or input budget exceeded");
        var lines = Files.readAllLines(direct(inventory));
        require(!lines.isEmpty() && lines.getFirst().equals(HEADER), "QUALITY-GRADLE-INVENTORY: unexpected header");
        var expected = expectedSources(root);
        var absent = new HashSet<AuthoredInput>();
        expected.forEach((file, owner) -> owner.compilations.forEach(task -> absent.add(new AuthoredInput(task, file))));
        var classOutputs = new HashSet<Path>();
        var groups = new LinkedHashMap<Task, Inputs>();
        for (String line : lines.subList(1, lines.size())) {
            var columns = line.split("\t", -1);
            require(columns.length == 5, "QUALITY-GRADLE-INVENTORY: expected five columns");
            String module = columns[0];
            require(module.matches(":[a-z][a-z0-9-]*") && columns[2].startsWith(module + ":"),
                    "QUALITY-GRADLE-OWNER: malformed compiler task identity");
            var task = new Task(module, columns[2].substring(module.length() + 1));
            require(task.name.matches("compile[A-Za-z0-9]+"),
                    "QUALITY-GRADLE-OWNER: malformed compiler task identity");
            String scope = columns[1];
            require(Set.of("production", "test").contains(scope), "QUALITY-GRADLE-SCOPE: unknown compilation scope");
            Inputs target = groups.computeIfAbsent(task, key -> new Inputs(scope));
            require(target.scope.equals(scope), "QUALITY-GRADLE-SCOPE: conflicting roles for " + task);
            Path file = direct(Path.of(columns[4]));
            Path moduleOutput = build.resolve("projects").resolve(module.substring(1));
            switch (columns[3]) {
                case "source" -> {
                    Owner sourceOwner = expected.get(file);
                    require(sourceOwner != null && scope.equals(sourceOwner.scope) && sourceOwner.compilations.contains(task),
                            "QUALITY-GRADLE-SOURCE: foreign or misclassified input " + file + " in " + task);
                    add(target.sources, file);
                    absent.remove(new AuthoredInput(task, file));
                }
                case "classes" -> {
                    require(file.startsWith(moduleOutput) && containsClassFile(file),
                            "QUALITY-GRADLE-CLASSES: compilation output is empty or outside its build root " + file);
                    add(classOutputs, file);
                    add(target.classes, file);
                }
                case "generated" -> {
                    require(file.startsWith(moduleOutput) && javaFile(file), "QUALITY-GRADLE-GENERATED: foreign generated input " + file);
                    add(target.generated, file);
                }
                case "dependency" -> {
                    require(Files.isDirectory(file) || (Files.isRegularFile(file) && file.toString().endsWith(".jar")),
                            "QUALITY-GRADLE-DEPENDENCY: expected classes directory or JAR " + file);
                    add(target.dependencies, file);
                }
                default -> throw new IOException("QUALITY-GRADLE-INVENTORY: unknown row kind " + columns[3]);
            }
        }
        if (!absent.isEmpty()) {
            throw new IOException("QUALITY-GRADLE-COVERAGE: " + absent.size() + " authored inputs absent from compilation: "
                    + absent.stream().map(AuthoredInput::toString).sorted().limit(12).toList()
                    + "; owner: docs/governance/source/ATF_StaticAnalysis.md");
        }
        var compilations = new ArrayList<Compilation>();
        for (var entry : groups.entrySet()) {
            var task = entry.getKey();
            var inputs = entry.getValue();
            require(inputs.classes.size() == 1 && (!inputs.sources.isEmpty() || !inputs.generated.isEmpty()),
                    "QUALITY-GRADLE-COVERAGE: missing input or unique bytecode for " + task);
            compilations.add(new Compilation(task.module, inputs.scope, task.name, paths(inputs.sources),
                    paths(inputs.classes), paths(inputs.dependencies), paths(inputs.generated)));
        }
        return List.copyOf(compilations);
    }

    private static Map<Path, Owner> expectedSources(Path root) throws IOException {
        var expected = new HashMap<Path, Owner>();
        for (var source : JvmSourceInventory.readPolicy(root).required("additionalSourceRoots")) {
            String owner = source.required("module").asText();
            String sourceRoot = source.required("path").asText();
            // Playwright tests belong to the Maven build-helper bridge for atf-tests.
            if (sourceRoot.equals("atf-ui-browser/src/test/java")) {
                continue;
            }
            String module = ALIASES.get(owner);
            if (module == null && owner.matches("whist-lab-app/[a-z][a-z0-9-]*")) {
                module = ":" + owner.substring("whist-lab-app/".length());
            }
            if (module == null) {
                continue;
            }
            String scope = source.required("test").asBoolean() ? "test" : "production";
            Path directory = JvmSourceInventory.safeDirectory(root, sourceRoot);
            var compilations = compilationTasks(owner, module, sourceRoot);
            List<Path> authored;
            try {
                authored = SourceInventory.requireFiles(root, List.of(
                        new SourceRoot(root.resolve(owner), directory, scope.equals("test"))));
            } catch (IOException invalid) {
                throw new IOException("QUALITY-GRADLE-COVERAGE: required authored root is missing, empty or indirect: "
                        + sourceRoot + "; owner: docs/governance/source/ATF_StaticAnalysis.md", invalid);
            }
            for (Path file : authored) {
                require(expected.put(direct(file), new Owner(scope, compilations)) == null,
                        "QUALITY-GRADLE-OWNER: overlapping authored roots at " + file);
            }
        }
        require(!expected.isEmpty(), "QUALITY-GRADLE-COVERAGE: no governed Gradle Java sources");
        return expected;
    }

    private static List<Task> compilationTasks(String owner, String module, String sourceRoot) throws IOException {
        String prefix = owner + "/src/";
        String suffix = "/java";
        require(sourceRoot.startsWith(prefix) && sourceRoot.endsWith(suffix) && sourceRoot.length() > prefix.length() + suffix.length(),
                "QUALITY-GRADLE-OWNER: invalid authored root " + sourceRoot);
        String sourceSet = sourceRoot.substring(prefix.length(), sourceRoot.length() - suffix.length());
        require(sourceSet.matches("[a-z][A-Za-z0-9]*"), "QUALITY-GRADLE-OWNER: malformed source-set identity " + sourceRoot);
        if (Set.of(":app", ":card-table-android").contains(module)) {
            var tasks = ANDROID_SOURCE_TASKS.get(sourceSet);
            require(tasks != null, "QUALITY-GRADLE-SCOPE: unknown Android source set " + sourceRoot);
            return tasks.stream().map(task -> new Task(module, task)).toList();
        }
        String task = sourceSet.equals("main") ? "compileJava"
                : "compile" + Character.toUpperCase(sourceSet.charAt(0)) + sourceSet.substring(1) + "Java";
        return List.of(new Task(module, task));
    }

    private static Path direct(Path path) throws IOException {
        require(path.isAbsolute() && path.equals(path.normalize()) && path.equals(path.toRealPath()),
                "QUALITY-GRADLE-PATH: missing, relative or indirect input " + path);
        return path;
    }

    private static boolean javaFile(Path path) {
        return path.toString().endsWith(".java") && Files.isRegularFile(path);
    }

    private static boolean containsClassFile(Path directory) throws IOException {
        if (!Files.isDirectory(directory)) {
            return false;
        }
        try (var files = Files.walk(directory)) {
            return files.anyMatch(path -> path.toString().endsWith(".class") && Files.isRegularFile(path));
        }
    }

    private static void add(Set<Path> set, Path file) throws IOException {
        require(set.add(file), "QUALITY-GRADLE-DUPLICATE: repeated input " + file);
    }

    private static List<String> paths(Set<Path> files) {
        return files.stream().map(Path::toString).toList();
    }

    private static void require(boolean valid, String message) throws IOException {
        if (!valid) {
            throw new IOException(message + "; owner: docs/governance/source/ATF_StaticAnalysis.md");
        }
    }

    public record Compilation(String module, String scope, String task, List<String> sources, List<String> classes,
                              List<String> dependencies, List<String> generated) { }

    private record Task(String module, String name) { }

    private record Owner(String scope, List<Task> compilations) { }

    private record AuthoredInput(Task task, Path file) { }

    private static final class Inputs {
        private final String scope;
        private final Set<Path> sources = new LinkedHashSet<>();
        private final Set<Path> classes = new LinkedHashSet<>();
        private final Set<Path> dependencies = new LinkedHashSet<>();
        private final Set<Path> generated = new LinkedHashSet<>();

        private Inputs(String scope) {
            this.scope = scope;
        }
    }
}
