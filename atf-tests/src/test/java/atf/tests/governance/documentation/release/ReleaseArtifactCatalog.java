package atf.tests.governance.documentation.release;

import atf.tests.distribution.ReleaseDownloadSelection;
import atf.tests.distribution.ReleaseVersion;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Retains the current and immediately preceding release; older evidence lives outside the active catalog. */
final class ReleaseArtifactCatalog {
    private static final ObjectMapper JSON = new ObjectMapper();
    private ReleaseArtifactCatalog() { }

    static List<Path> folders(Path project) throws IOException {
        require(!Files.exists(project.resolve("dist")), "LEGACY-DIST", project.resolve("dist"));
        require(!Files.exists(project.resolve("release"), java.nio.file.LinkOption.NOFOLLOW_LINKS),
                "LEGACY-RELEASE", project.resolve("release"));
        Path root = project.resolve("artifacts");
        require(Files.isDirectory(root) && root.toRealPath().startsWith(project.toRealPath()), "ROOT", root);
        var index = JSON.readTree(root.resolve("index.json").toFile());
        require(index.path("schemaVersion").isIntegralNumber() && index.path("schemaVersion").asInt() == 2, "SCHEMA", root);
        var versions = index.path("versions");
        require(versions.isArray() && !versions.isEmpty(), "POPULATION", root);
        var names = new HashSet<String>();
        var result = new ArrayList<Path>();
        for (var entry : versions) {
            String version = entry.asText();
            require(entry.isTextual() && ReleaseVersion.isValid(version), "VERSION", root);
            require(names.add(version), "DUPLICATE", root);
            Path folder = root.resolve(version);
            require(Files.isDirectory(folder) && folder.toRealPath().getParent().equals(root.toRealPath()), "FOLDER", folder);
            for (String file : List.of("README.md", "reports/README.md", "release-validation.json"))
                require(Files.isRegularFile(folder.resolve(file)) && folder.resolve(file).toRealPath().startsWith(folder.toRealPath()), "REQUIRED", folder.resolve(file));
            var validation = JSON.readTree(folder.resolve("release-validation.json").toFile());
            require(version.equals(validation.path("release").path("versionName").asText()), "IDENTITY", folder);
            if (Files.exists(folder.resolve("github-release.json"))) {
                var release = JSON.readTree(folder.resolve("github-release.json").toFile());
                require(("v" + version).equals(release.path("tag").asText()), "TAG", folder);
            }
            result.add(folder);
        }
        require(index.path("currentVersion").isTextual() && names.contains(index.path("currentVersion").asText()), "CURRENT", root);
        require(names.size() >= 1 && names.size() <= 2, "RETENTION", root);
        require(Files.isRegularFile(root.resolve("README.md")), "README", root);
        Set<String> expected = new HashSet<>(names);
        expected.addAll(Set.of("README.md", "index.json"));
        if (index.has("webDossier")) {
            require("WEB/index.json".equals(index.get("webDossier").asText()), "WEB-REGISTRATION", root);
            Path web = root.resolve("WEB");
            require(Files.isDirectory(web) && !Files.isSymbolicLink(web)
                    && web.toRealPath().getParent().equals(root.toRealPath()), "WEB-FOLDER", web);
            require(Files.isRegularFile(web.resolve("README.md")) && Files.isRegularFile(web.resolve("index.json")), "WEB-REQUIRED", web);
            var dossier = JSON.readTree(web.resolve("index.json").toFile());
            require(dossier.path("schemaVersion").asInt() == 1
                    && "WHIST_WEB_TEST_DOSSIER".equals(dossier.path("kind").asText()), "WEB-SCHEMA", web);
            expected.add("WEB");
        }
        if (index.has("qualificationDossier")) {
            require("qualification/README.md".equals(index.get("qualificationDossier").asText()),
                    "QUALIFICATION-REGISTRATION", root);
            Path dossier = root.resolve("qualification");
            require(Files.isDirectory(dossier, java.nio.file.LinkOption.NOFOLLOW_LINKS)
                    && dossier.toRealPath().equals(root.toRealPath().resolve("qualification")),
                    "QUALIFICATION-FOLDER", dossier);
            Path guide = dossier.resolve("README.md");
            require(Files.isRegularFile(guide, java.nio.file.LinkOption.NOFOLLOW_LINKS)
                    && guide.toRealPath().equals(dossier.toRealPath().resolve("README.md")),
                    "QUALIFICATION-REQUIRED", guide);
            expected.add("qualification");
        }
        var adoptions = index.path("libraryAdoptions");
        require(adoptions.isMissingNode() || adoptions.isArray(), "LIBRARY-REGISTRATION", root);
        for (var entry : adoptions) {
            String name = entry.asText();
            require(entry.isTextual() && name.matches("[a-z][a-z0-9-]*-adoption") && expected.add(name),
                    "LIBRARY-REGISTRATION", root);
            Path folder = root.resolve(name);
            require(Files.isDirectory(folder, java.nio.file.LinkOption.NOFOLLOW_LINKS), "LIBRARY-FOLDER", folder);
            for (String file : List.of("README.md", "verification.json")) {
                require(Files.isRegularFile(folder.resolve(file), java.nio.file.LinkOption.NOFOLLOW_LINKS),
                        "LIBRARY-REQUIRED", folder.resolve(file));
            }
        }
        var candidateVersion = index.path("candidateVersion");
        if (!candidateVersion.isMissingNode()) {
            String version = candidateVersion.asText();
            require(candidateVersion.isTextual()
                    && ReleaseVersion.isValid(version)
                    && !names.contains(version), "CANDIDATE-VERSION", root);
            Path receipt = root.resolve("candidate.json");
            require(Files.isRegularFile(receipt) && receipt.toRealPath().getParent().equals(root.toRealPath()),
                    "CANDIDATE-REQUIRED", receipt);
            var candidate = JSON.readTree(receipt.toFile());
            require(version.equals(candidate.path("release").path("versionName").asText()), "CANDIDATE-IDENTITY", receipt);
            expected.add("candidate.json");
            if (ReleaseDownloadSelection.isMainBranchCandidate(candidate)) {
                Path folder = root.resolve(version);
                require(Files.isDirectory(folder) && folder.toRealPath().getParent().equals(root.toRealPath()),
                        "CANDIDATE-FOLDER", folder);
                String apk = "WhistLab-" + version + ".apk";
                var allowed = Set.of("README.md", apk, apk + ".sha256");
                try (var files = Files.list(folder)) {
                    require(files.map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toSet())
                            .equals(allowed), "CANDIDATE-PAYLOAD", folder);
                }
                for (String file : allowed) {
                    Path entry = folder.resolve(file);
                    require(Files.isRegularFile(entry) && !Files.isSymbolicLink(entry), "CANDIDATE-FILE", entry);
                }
                expected.add(version);
            }
        }
        try (var files = Files.list(root)) {
            var actual = files.filter(path -> !path.getFileName().toString().equals("runs")
                            || !Files.isDirectory(path, java.nio.file.LinkOption.NOFOLLOW_LINKS))
                    .map(path -> path.getFileName().toString()).collect(java.util.stream.Collectors.toSet());
            require(expected.equals(actual), "UNREGISTERED", root);
        }
        return List.copyOf(result);
    }

    private static void require(boolean condition, String code, Path path) throws IOException {
        if (!condition) throw new IOException("RELEASE-" + code + ": " + path);
    }
}
