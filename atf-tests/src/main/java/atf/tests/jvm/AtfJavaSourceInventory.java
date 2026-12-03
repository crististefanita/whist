package atf.tests.jvm;

import atf.governance.sources.SourceInventory;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/** Local inventory vocabulary and discovery policy; the shared library owns physical admission and Maven parsing. */
public final class AtfJavaSourceInventory {
    private static final Set<String> EXCLUDED = Set.of(".git", ".tmp", "artifacts", "target", "build", ".gradle", "node_modules", "dist");

    private AtfJavaSourceInventory() { }

    public static List<Path> mainSources(Path project) throws Exception { return maven(project).mainSources(); }

    public static List<Path> testSources(Path project) throws Exception { return maven(project).testSources(); }

    public static List<Path> allSources(Path project) throws Exception { return maven(project).allSources(); }

    public record SourceRoot(Path module, Path directory, boolean test) { }

    static SourceInventory.MavenInventory maven(Path root) throws IOException {
        try { return SourceInventory.maven(root, EXCLUDED); }
        catch (IOException invalid) { throw new IOException("GOV-SOURCE-ROOT: " + invalid.getMessage(), invalid); }
        catch (Exception invalid) { throw new IOException("GOV-SOURCE-POM: " + invalid.getMessage(), invalid); }
    }

    public static List<SourceRoot> roots(Path project) throws IOException {
        return maven(project).roots().stream().map(source -> new SourceRoot(source.module(), source.directory(), source.test())).toList();
    }

    public static List<Path> files(Path source) throws IOException { return SourceInventory.files(source); }

    static List<String> declaredModules(Path pom) throws IOException {
        try { return SourceInventory.declaredModules(pom); }
        catch (Exception invalid) { throw new IOException("GOV-SOURCE-POM: " + invalid.getMessage(), invalid); }
    }

    static List<Path> poms(Path root) throws IOException { return SourceInventory.poms(root, EXCLUDED); }
}
