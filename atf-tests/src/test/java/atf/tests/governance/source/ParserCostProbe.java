package atf.tests.governance.source;

import atf.tests.jvm.AtfJavaSourceInventory;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.util.JavacTask;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Locale;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

/** Test-only paired experiment; timings are observations, never a pass/fail speed threshold. */
final class ParserCostProbe {
    record Input(String path, String text) { }
    record Trial(String mode, int round, long parseNanos, long totalNanos, int units, String astSha256, int compilerTasks) { }
    record Report(String javaRuntime, String vm, String os, int processors, String inventorySha256,
            List<Trial> trials) { }
    private ParserCostProbe() { }

    /** A disposable measurement JVM cannot retain compiler resources in the functional test owner. */
    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("PARSER-COST: expected one source root");
        var report = measure(freeze(Path.of(args[0]).toRealPath()), 3);
        System.out.println(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(report));
    }

    static String inventorySha256(List<Input> inputs) throws Exception {
        var digest = MessageDigest.getInstance("SHA-256");
        for (var input : inputs) update(digest, input.path(), input.text());
        return HexFormat.of().formatHex(digest.digest());
    }

    static List<Input> freeze(Path root) throws Exception {
        var inputs = new ArrayList<Input>();
        for (var file : AtfJavaSourceInventory.allSources(root))
            inputs.add(new Input(root.relativize(file).toString().replace('\\', '/'), Files.readString(file)));
        return List.copyOf(inputs);
    }

    static Report measure(List<Input> sources, int rounds) throws Exception {
        var inputs = List.copyOf(sources);
        if (inputs.isEmpty() || rounds < 1 || inputs.stream().map(Input::path).distinct().count() != inputs.size())
            throw new IllegalArgumentException("PARSER-COST: require a nonempty unique inventory and positive rounds");
        var inventory = MessageDigest.getInstance("SHA-256");
        for (var input : inputs) update(inventory, input.path(), input.text());
        // Both modes warm the same frozen source population; measured order alternates by pair.
        trial(inputs, "configured", -1);
        trial(inputs, "jdk-default-paths", -1);
        var trials = new ArrayList<Trial>();
        for (int round = 0; round < rounds; round++) {
            for (String mode : round % 2 == 0 ? List.of("configured", "jdk-default-paths")
                    : List.of("jdk-default-paths", "configured")) trials.add(trial(inputs, mode, round));
        }
        return new Report(System.getProperty("java.runtime.version"), System.getProperty("java.vm.name"),
                System.getProperty("os.name") + "/" + System.getProperty("os.arch"), Runtime.getRuntime().availableProcessors(),
                HexFormat.of().formatHex(inventory.digest()), List.copyOf(trials));
    }

    static Trial trial(List<Input> inputs, String mode, int round) throws Exception {
        if (!List.of("configured", "jdk-default-paths").contains(mode)) throw new IllegalArgumentException("PARSER-COST: unknown mode");
        if (inputs.isEmpty() || inputs.stream().map(Input::path).distinct().count() != inputs.size())
            throw new IllegalArgumentException("PARSER-COST: require a nonempty unique inventory");
        long start = System.nanoTime(), parsing;
        var digest = MessageDigest.getInstance("SHA-256");
        try (var parser = mode.equals("configured") ? configured() : new DefaultPaths()) {
            long parseStart = System.nanoTime();
            var trees = parser.parse(inputs);
            parsing = System.nanoTime() - parseStart;
            if (trees.size() != inputs.size()) throw new IllegalStateException("PARSER-COST: incomplete parsed inventory");
            for (int index = 0; index < inputs.size(); index++)
                update(digest, inputs.get(index).path(), trees.get(index).toString());
            return new Trial(mode, round, parsing, System.nanoTime() - start, inputs.size(), HexFormat.of().formatHex(digest.digest()), parser.taskCount());
        }
    }

    private interface Reader extends AutoCloseable {
        List<CompilationUnitTree> parse(List<Input> inputs) throws Exception;

        int taskCount();
    }

    private static Reader configured() {
        var parser = new atf.governance.jvm.JavaSourceParser();
        return new Reader() {
            @Override public List<CompilationUnitTree> parse(List<Input> inputs) {
                var snapshots = new LinkedHashMap<Path, String>();
                inputs.forEach(input -> snapshots.put(Path.of(input.path()), input.text()));
                return parser.parseSources(snapshots);
            }

            @Override public int taskCount() { return parser.taskCount(); }

            @Override public void close() { parser.close(); }
        };
    }

    private static void update(MessageDigest digest, String path, String value) {
        digest.update(path.getBytes(StandardCharsets.UTF_8)); digest.update((byte) 0);
        digest.update(value.getBytes(StandardCharsets.UTF_8)); digest.update((byte) 0);
    }

    /** Reference varies compiler paths only; annotation processing stays disabled in both modes. */
    private static final class DefaultPaths implements Reader {
        private final javax.tools.JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        private final javax.tools.StandardJavaFileManager manager = compiler.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8);
        private int tasks;

        @Override public List<CompilationUnitTree> parse(List<Input> sources) throws Exception {
            var inputs = new ArrayList<JavaFileObject>();
            for (var source : sources) inputs.add(new SimpleJavaFileObject(Path.of(source.path()).toAbsolutePath().normalize().toUri(), JavaFileObject.Kind.SOURCE) {
                @Override public CharSequence getCharContent(boolean ignored) { return source.text(); }
            });
            var diagnostics = new DiagnosticCollector<JavaFileObject>();
            var task = (JavacTask) compiler.getTask(null, manager, diagnostics, List.of("-proc:none"), null, inputs);
            tasks++;
            var trees = new ArrayList<CompilationUnitTree>();
            task.parse().forEach(trees::add);
            if (diagnostics.getDiagnostics().stream().anyMatch(d -> d.getKind() == Diagnostic.Kind.ERROR))
                throw new IllegalArgumentException("GOV-JAVA-SYNTAX: reference parse rejected malformed source");
            return List.copyOf(trees);
        }

        @Override public int taskCount() { return tasks; }

        @Override public void close() throws Exception { manager.close(); }
    }
}
