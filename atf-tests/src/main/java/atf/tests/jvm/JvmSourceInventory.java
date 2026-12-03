package atf.tests.jvm;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Assigns one physical Java source to one declared module and source set. */
public final class JvmSourceInventory {
    public static final String POLICY_PATH = "config/atf-governance-policy.json";

    private JvmSourceInventory() { }

    public static JsonNode readPolicy(Path root) throws IOException {
        final Path path;
        try { path = atf.governance.ProjectScope.required(root, List.of(POLICY_PATH)).files().getFirst(); }
        catch (IOException invalid) { throw new IOException("GOV-SOURCE-CONFIG: missing or unsafe " + POLICY_PATH, invalid); }
        var policy = new ObjectMapper().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION).readTree(path.toFile());
        if (policy == null || !policy.isObject())
            throw new IOException("GOV-SOURCE-CONFIG: expected a policy object");
        return policy;
    }

    public static Inventory scan(Path project, JsonNode policy) throws IOException {
        Path root = project.toRealPath();
        var maven = AtfJavaSourceInventory.maven(root);
        var poms = maven.poms();
        var modules = new TreeSet<String>();
        for (Path pom : poms) if (!pom.getParent().equals(root)) modules.add(relative(root, pom.getParent()));
        if (policy.has("mavenModules")) validateMavenModules(root, policy, poms, modules);

        var roots = new ArrayList<AtfJavaSourceInventory.SourceRoot>(maven.roots().stream()
                .map(source -> new AtfJavaSourceInventory.SourceRoot(source.module(), source.directory(), source.test())).toList());
        JsonNode additional = policy.path("additionalSourceRoots");
        if (!additional.isMissingNode() && !additional.isArray())
            throw new IOException("GOV-SOURCE-CONFIG: additionalSourceRoots must be an array");
        for (JsonNode entry : additional) {
            if (!entry.path("module").isTextual() || !entry.path("path").isTextual() || !entry.path("test").isBoolean())
                throw new IOException("GOV-SOURCE-CONFIG: explicit module, path and boolean test required: " + entry);
            Path module = safeDirectory(root, entry.path("module").textValue());
            Path source = safeDirectory(root, entry.path("path").textValue());
            if (!source.startsWith(module) || source.equals(module))
                throw new IOException("GOV-SOURCE-OWNER: " + relative(root, source) + " is outside " + relative(root, module));
            roots.add(new AtfJavaSourceInventory.SourceRoot(module, source, entry.path("test").booleanValue()));
        }

        roots.sort(java.util.Comparator.comparing(AtfJavaSourceInventory.SourceRoot::directory));
        var files = new ArrayList<SourceFile>();
        var sets = new ArrayList<SourceSet>();
        atf.governance.sources.SourceInventory.requireDistinctRoots(root, roots.stream().map(source ->
                new atf.governance.sources.SourceRoot(source.module(), source.directory(), source.test())).toList());
        for (var source : roots) {
            Path directory = source.directory();

            String module = moduleName(root, source.module());
            modules.add(module);
            var members = AtfJavaSourceInventory.files(directory);
            sets.add(new SourceSet(module, source.test() ? "test" : "main", relative(root, directory), members.size()));
            for (Path file : members) files.add(new SourceFile(file, directory, module, source.test()));
        }
        files.sort(java.util.Comparator.comparing(SourceFile::file));
        return new Inventory(List.copyOf(modules), List.copyOf(sets), List.copyOf(files));
    }

    private static void validateMavenModules(Path root, JsonNode policy, List<Path> poms, TreeSet<String> discovered)
            throws IOException {
        JsonNode declared = policy.path("mavenModules");
        if (!declared.isArray()) throw new IOException("GOV-SOURCE-CONFIG: mavenModules must be an array");
        var expected = new TreeSet<String>();
        for (JsonNode entry : declared) {
            if (!entry.isTextual() || entry.textValue().isBlank() || !expected.add(entry.textValue()))
                throw new IOException("GOV-SOURCE-CONFIG: invalid or repeated Maven module: " + entry);
        }
        final TreeSet<String> reactor;
        try { reactor = new TreeSet<>(atf.governance.sources.SourceInventory.reactorModules(root, poms)); }
        catch (Exception invalid) { throw new IOException("GOV-SOURCE-MODULES: " + invalid.getMessage(), invalid); }
        if (!expected.equals(discovered) || !expected.equals(reactor))
            throw new IOException("GOV-SOURCE-MODULES: policy=" + expected + ", reactor=" + reactor + ", POMs=" + discovered);
    }

    public static Path safeDirectory(Path root, String name) throws IOException {
        try { return atf.governance.sources.SourceRoot.resolveDirectory(root, name); }
        catch (IOException invalid) { throw new IOException("GOV-SOURCE-ROOT: " + invalid.getMessage(), invalid); }
    }

    public static String relative(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    private static String moduleName(Path root, Path module) {
        return root.equals(module) ? "." : relative(root, module);
    }

    public record Inventory(List<String> modules, List<SourceSet> sourceSets, List<SourceFile> files) { }
    public record SourceSet(String module, String set, String root, int files) { }
    public record SourceFile(Path file, Path sourceRoot, String module, boolean test) {
        public String scope() { return module + (test ? ":test" : ":main"); }
    }
}
