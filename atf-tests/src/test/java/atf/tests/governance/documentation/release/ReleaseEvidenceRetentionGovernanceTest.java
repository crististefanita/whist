package atf.tests.governance.documentation.release;

import atf.testkit.assertions.AuditedAssertions;

import atf.testkit.AtfComponentTest;
import atf.tests.governance.documentation.release.handoff.PublishedReleasePayload;
import atf.tests.governance.support.GovernanceProject;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Release-store retention only; inline presence does not certify visibility or complete HTML autonomy. */
@AtfComponentTest
class ReleaseEvidenceRetentionGovernanceTest {
    @org.junit.jupiter.api.extension.RegisterExtension
    static final atf.tests.reporting.GameReportAudit AUDIT = new atf.tests.reporting.GameReportAudit();
    @TempDir Path temporary;
    private Path attributeRepository;

    @Test void activeReleasesDoNotRetainExactCopiesOfImagesAlreadyEmbeddedInTheirHtml() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        for (Path folder : ReleaseArtifactCatalog.folders(root)) {
            Path canonical = PublishedReleasePayload.canonicalDirectory(root, folder, temporary);
            AuditedAssertions.assertEquals(List.of(), unapprovedCopies(canonical), "RELEASE-DUPLICATE-INLINE-IMAGE: " + folder);
        }
    }

    @Test void everyDuplicatePathIsReportedIncludingNestedAndUppercaseImages() throws Exception {
        byte[] image = {1, 3, 5, 7};
        Files.writeString(temporary.resolve("report.html"), "<img src=\"" + inline(image) + "\">");
        Files.createDirectory(temporary.resolve("captures"));
        Files.write(temporary.resolve("captures/first.png"), image);
        Files.write(temporary.resolve("second.PNG"), image);
        AuditedAssertions.assertEquals(List.of(Path.of("captures/first.png"), Path.of("second.PNG")), duplicates(temporary));
        AuditedAssertions.assertTrue(Files.isRegularFile(temporary.resolve("captures/first.png")), "Inspection never deletes evidence");
    }

    @Test void filenamesHashesAndExternalLinksDoNotProveThatTheBytesWereEmbedded() throws Exception {
        Files.write(temporary.resolve("original.png"), new byte[]{1, 3, 5, 7});
        Files.writeString(temporary.resolve("report.html"),
                "<img src=\"original.png\"><p>original.png SHA-256=example</p>");
        AuditedAssertions.assertEquals(List.of(), duplicates(temporary));
    }

    @Test void differentBytesAndIndependentDiagnosticImagesRemainSeparate() throws Exception {
        Files.writeString(temporary.resolve("report.html"), "<img src=\"" + inline(new byte[]{1, 3, 5, 7}) + "\">");
        Files.write(temporary.resolve("browser-review.png"), new byte[]{1, 3, 5, 8});
        Files.write(temporary.resolve("prefix.png"), new byte[]{1, 3, 5});
        Files.writeString(temporary.resolve("diagnostic.log"), "Independent process diagnostic");
        AuditedAssertions.assertEquals(List.of(), duplicates(temporary));
    }

    @Test void releasePayloadDisablesGitTextConversionForEveryRegisteredFile() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        for (Path folder : ReleaseArtifactCatalog.folders(root)) {
            var manifest = new com.fasterxml.jackson.databind.ObjectMapper().readTree(folder.resolve("release-validation.json").toFile());
            var paths = new ArrayList<String>();
            paths.add(root.relativize(folder.resolve("release-validation.json")).toString().replace('\\', '/'));
            for (var file : manifest.required("integrity").required("files"))
                paths.add(root.relativize(folder.resolve(file.required("path").asText())).toString().replace('\\', '/'));
            Path compact = folder.resolve(PublishedReleasePayload.COMPACT_DIRECTORY);
            if (Files.exists(compact)) {
                try (var files = Files.walk(compact)) {
                    files.filter(Files::isRegularFile).map(root::relativize)
                            .map(path -> path.toString().replace('\\', '/')).sorted().forEach(paths::add);
                }
            }
            AuditedAssertions.assertEquals(List.of(), textConversions(root, paths),
                    "RELEASE-GIT-BYTES: effective attributes must disable checkout and index text conversion");
        }
    }

    @Test void missingAutomaticForcedAndNestedTextRulesAreRejected() throws Exception {
        Path fixture = Files.createDirectory(temporary.resolve("repository with spaces"));
        AuditedAssertions.assertFalse(Files.exists(fixture.resolve(".git")), "TMP source copies do not require repository metadata");
        String evidence = "artifacts/1.2.0/reports/report.html";
        for (String policy : List.of("", "artifacts/** text=auto\n", "artifacts/** text eol=crlf\n",
                "artifacts/** -text\nartifacts/1.2.0/reports/*.html text\n")) {
            Files.writeString(fixture.resolve(".gitattributes"), policy);
            AuditedAssertions.assertFalse(textConversions(fixture, List.of(evidence)).isEmpty(),
                    "Missing or overriding attributes must not qualify immutable evidence");
        }
        Files.writeString(fixture.resolve(".gitattributes"), "artifacts/** -text\n");
        AuditedAssertions.assertEquals(List.of(), textConversions(fixture, List.of(evidence)),
                "The healthy neighboring policy preserves evidence bytes");
    }

    private List<String> textConversions(Path root, List<String> paths) throws Exception {
        if (attributeRepository == null) {
            attributeRepository = Files.createDirectory(temporary.resolve("attribute inspection"));
            git(attributeRepository, List.of("init", "--quiet"), null);
        }
        Path input = Files.createTempFile(temporary, "git-attribute-paths-", ".nul");
        try (var writer = Files.newBufferedWriter(input, StandardCharsets.UTF_8)) {
            for (String path : paths) {
                writer.write(path);
                writer.write(0);
            }
        }
        var arguments = List.of("--git-dir=" + attributeRepository.resolve(".git"),
                "--work-tree=" + root, "-c", "core.autocrlf=true", "-c", "core.longpaths=true",
                "check-attr", "-z", "--stdin", "text");
        String[] records = git(attributeRepository, arguments, input).split("\\x00");
        if (records.length != paths.size() * 3) throw new IllegalStateException("RELEASE-GIT-ATTR: incomplete Git output");
        var errors = new ArrayList<String>();
        for (int index = 0; index < paths.size(); index++) {
            if (!paths.get(index).equals(records[index * 3]) || !"text".equals(records[index * 3 + 1]))
                throw new IllegalStateException("RELEASE-GIT-ATTR: mismatched evidence identity");
            if (!"unset".equals(records[index * 3 + 2])) errors.add(paths.get(index) + ": " + records[index * 3 + 2]);
        }
        return List.copyOf(errors);
    }

    private String git(Path root, List<String> arguments, Path input) throws Exception {
        Path output = Files.createTempFile(temporary, "git-attributes-", ".out");
        var command = new ArrayList<>(List.of("git", "-C", root.toString()));
        command.addAll(arguments);
        var builder = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(output.toFile());
        if (input != null) builder.redirectInput(input.toFile());
        var process = builder.start();
        try {
            if (!process.waitFor(30, TimeUnit.SECONDS))
                throw new IllegalStateException("RELEASE-GIT-ATTR: Git did not finish within 30 seconds");
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
        String result = Files.readString(output);
        if (process.exitValue() != 0) throw new IllegalStateException("RELEASE-GIT-ATTR: " + result);
        return result;
    }

    private static List<Path> duplicates(Path folder) throws Exception {
        List<Path> files;
        try (var stream = Files.walk(folder)) { files = stream.filter(Files::isRegularFile).sorted().toList(); }
        var payloads = new HashSet<String>();
        var pattern = Pattern.compile("data:image/png;base64,([A-Za-z0-9+/]*={0,2})(?![A-Za-z0-9+/=])");
        for (Path file : files)
            if (file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".html")) {
                var matches = pattern.matcher(Files.readString(file));
                while (matches.find()) payloads.add(matches.group(1));
            }
        var result = new ArrayList<Path>();
        for (Path file : files) {
            if (!file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png")) continue;
            String bytes = Base64.getEncoder().encodeToString(Files.readAllBytes(file));
            if (payloads.contains(bytes)) result.add(folder.relativize(file));
        }
        return List.copyOf(result);
    }

    // Preserve the published 0.32.1 pair and its byte-identical originals until normal retirement.
    private static List<Path> unapprovedCopies(Path folder) throws Exception {
        var duplicates = duplicates(folder);
        if (duplicates.isEmpty() || !folder.getFileName().toString().equals("0.32.1")) return duplicates;
        byte[] manifest = Files.readAllBytes(folder.resolve("release-validation.json"));
        var sealedManifests = Set.of(
                "dccfb3ee56d9b3928585bc6793450b79a492b04bacbb195b9c41a20816fd7b52",
                "0ddf0a1d5048dfc67b8315e4ae872392996839ff29264ff630d699af12fae960");
        if (!sealedManifests.contains(sha256(manifest))) return duplicates;
        var tree = new com.fasterxml.jackson.databind.ObjectMapper().readTree(manifest);
        var hashes = new HashMap<String, String>();
        for (var entry : tree.required("integrity").required("files"))
            hashes.put(entry.required("path").asText(), entry.required("sha256").asText());
        var pair = Path.of("reports", "diagnostics", "native-pair");
        var extent = pair.resolve("extent-browser.html");
        if (!matchesSealedBytes(folder, extent, hashes)) return duplicates;
        var unapproved = new ArrayList<Path>();
        for (var duplicate : duplicates) {
            if (!pair.equals(duplicate.getParent()) || !matchesSealedBytes(folder, duplicate, hashes))
                unapproved.add(duplicate);
        }
        return List.copyOf(unapproved);
    }

    private static boolean matchesSealedBytes(Path folder, Path file, java.util.Map<String, String> hashes) throws Exception {
        String key = file.toString().replace('\\', '/');
        return hashes.containsKey(key) && Files.isRegularFile(folder.resolve(file))
                && hashes.get(key).equals(sha256(Files.readAllBytes(folder.resolve(file))));
    }

    private static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private static String inline(byte[] bytes) { return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes); }
}
