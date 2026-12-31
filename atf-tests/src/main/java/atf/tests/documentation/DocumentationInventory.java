package atf.tests.documentation;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Shared document perimeter for the editorial API and the project governance suite. */
public final class DocumentationInventory {
    private static final Set<String> EXCLUDED = Set.of(".git", ".locks", ".gradle", ".idea", "target", "build",
            "artifacts", "dist", "node_modules", ".presentation-build", "migration-copy-rejected", "migration-quarantine");
    private static final Set<String> LIBRARY_GUIDES = Set.of("README.md", "README.Core.md", "README.Reporting.md",
            "README.Console.md", "README.Mock.md", "README.TestKit.md", "README.Governance.md");

    public static List<Path> documents(Path root) throws IOException {
        var files = new ArrayList<Path>();
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) throws IOException {
                if (!directory.equals(root) && (excluded(root, directory)
                        || !directory.toRealPath().equals(directory))) return FileVisitResult.SKIP_SUBTREE;
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                if (attributes.isRegularFile() && governed(root, file) && file.toRealPath().equals(file)) files.add(file);
                return FileVisitResult.CONTINUE;
            }
        });
        return files.stream().sorted().toList();
    }

    static Path selectedDocument(Path root, String input) throws IOException {
        String relative = input.replace('\\', '/');
        if (!atf.governance.evidence.CanonicalFiles.validRelative(relative))
            throw new IllegalArgumentException("DOC-TARGET-PATH: expected a canonical project-relative file: " + input);
        Path file = root;
        for (String part : relative.split("/", -1)) {
            file = file.resolve(part);
            if (excluded(root, file) || Files.isSymbolicLink(file))
                throw new IllegalArgumentException("DOC-TARGET-SCOPE: outside the document inventory: " + input);
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
            throw new IllegalArgumentException("DOC-TARGET-PATH: document does not exist or is not a file: " + input);
        final Path admitted;
        try { admitted = atf.governance.ProjectScope.required(root, List.of(relative)).files().getFirst(); }
        catch (IOException invalid) {
            throw new IllegalArgumentException("DOC-TARGET-SCOPE: outside the document inventory: " + input, invalid);
        }
        if (!governed(root, admitted))
            throw new IllegalArgumentException("DOC-TARGET-SCOPE: outside the document inventory: " + input);
        return admitted;
    }

    public static boolean isReadme(Path file) {
        return file.getFileName().toString().equalsIgnoreCase("README.md");
    }

    public static boolean isLibraryGuide(Path root, Path file) {
        return file.getParent().equals(root.resolve("lib")) && LIBRARY_GUIDES.contains(file.getFileName().toString());
    }

    public static boolean isReleaseEvidence(Path root, Path file) throws IOException {
        Path relative = root.relativize(file);
        if (relative.getNameCount() < 3 || !relative.getName(0).toString().equals("artifacts")) return false;
        Path manifest = root.resolve(relative.subpath(0, 2)).resolve("release-validation.json");
        if (!Files.isRegularFile(manifest)) return false;
        String artifact = relative.subpath(2, relative.getNameCount()).toString().replace('\\', '/');
        var files = new ObjectMapper().readTree(manifest.toFile()).at("/integrity/files");
        for (var entry : files) if (entry.path("path").asText().equals(artifact)) return true;
        return false;
    }

    /** Machine-produced indexes inside a sealed release report are evidence metadata, not owner guides. */
    public static boolean isReleaseReportIndex(Path root, Path file) throws IOException {
        Path relative = root.relativize(file);
        boolean romanianCompanion = relative.getNameCount() == 4
                && relative.getFileName().toString().equals("README.ro.md");
        return relative.getNameCount() >= 4
                && relative.getName(0).toString().equals("artifacts")
                && relative.getName(2).toString().equals("reports")
                && (isReadme(file) || romanianCompanion)
                && isReleaseEvidence(root, file);
    }

    private static boolean governed(Path root, Path file) {
        return file.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".md");
    }

    private static boolean excluded(Path root, Path entry) {
        Path relative = root.relativize(entry);
        String name = entry.getFileName().toString();
        if (relative.getName(0).toString().equals("artifacts")) {
            if (relative.getNameCount() == 1) return false;
            if (relative.getNameCount() == 2) {
                return !Set.of("README.md", "WEB", "qualification").contains(name)
                        && !name.matches("[0-9]+\\.[0-9]+(?:\\.[0-9]+)?(?:-[\\w.-]+)?")
                        && !name.matches("[a-z][a-z0-9-]*-adoption");
            }
        }
        return EXCLUDED.contains(name.toLowerCase(java.util.Locale.ROOT));
    }

    private DocumentationInventory() { }
}
