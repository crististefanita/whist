package atf.tests.governance.documentation.release;

import atf.testkit.assertions.AuditedAssertions;

import atf.testkit.AtfComponentTest;
import atf.tests.governance.support.GovernanceProject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import static atf.testkit.assertions.AuditedAssertions.*;

/** The generic strategy stays stable while each release owns its captured results. */
@AtfComponentTest
class ReleaseArtifactLayoutGovernanceTest {
    @org.junit.jupiter.api.extension.RegisterExtension
    static final atf.tests.reporting.GameReportAudit AUDIT = new atf.tests.reporting.GameReportAudit();
    @TempDir Path temporary;

    @Test void registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        String projectGuide = Files.readString(root.resolve("README.md"));
        AuditedAssertions.assertTrue(projectGuide.contains("(artifacts/README.md)"), "The project entry points to the release catalog");
        AuditedAssertions.assertFalse(projectGuide.contains("(dist/"), "The project entry must not revive the retired distribution directory");
        String catalog = Files.readString(root.resolve("artifacts/README.md"));
        var releaseIndex = new com.fasterxml.jackson.databind.ObjectMapper().readTree(root.resolve("artifacts/index.json").toFile());
        String current = releaseIndex.required("currentVersion").asText();
        String advertised = releaseIndex.path("candidateVersion").asText(current);
        Path advertisedFolder = root.resolve("artifacts").resolve(advertised);
        Path validationPath = releaseIndex.path("candidateVersion").isTextual()
                ? root.resolve("artifacts/candidate.json") : advertisedFolder.resolve("release-validation.json");
        var validation = new com.fasterxml.jackson.databind.ObjectMapper().readTree(validationPath.toFile());
        String repository = GovernanceProject.policy(root).required("publicRepository").asText();
        String download = ReleaseCatalogPresentation.downloadTarget(advertisedFolder, validation, repository);
        AuditedAssertions.assertDoesNotThrow(() -> ReleaseCatalogPresentation.projectLinks(root.resolve("README.md"), projectGuide,
                releaseIndex, repository, download));
        String currentSection = ReleaseCatalogPresentation.currentSection(root.resolve("artifacts/README.md"), catalog);
        AuditedAssertions.assertTrue(hasReleaseOverview(currentSection, current), "The current entry follows the structured index");
        String language = GovernanceProject.policy(root).required("documentationLanguage").asText();
        for (Path folder : ReleaseArtifactCatalog.folders(root)) {
            AuditedAssertions.assertTrue(hasReleaseOverview(catalog, folder.getFileName().toString()), folder.toString());
            AuditedAssertions.assertDoesNotThrow(() -> requireAuditRoute(folder, language), folder.toString());
        }
    }

    private static void requireAuditRoute(Path folder, String language) throws IOException {
        String reportIndex = switch (language) {
            case "en" -> "reports/README.md";
            case "ro" -> "reports/README.ro.md";
            default -> throw new IllegalArgumentException("Unsupported release documentation language: " + language);
        };
        if (!linksTo(Files.readString(folder.resolve("README.md")), reportIndex)) {
            throw new IOException("RELEASE-AUDIT-LINK: " + folder.resolve(reportIndex));
        }
        requireStrategyLink(folder, reportIndex);
        if (!reportIndex.equals("reports/README.md")) {
            requireStrategyLink(folder, "reports/README.md");
        }
    }

    private static void requireStrategyLink(Path folder, String reportIndex) throws IOException {
        Path index = folder.resolve(reportIndex);
        if (!Files.isRegularFile(index) || !index.toRealPath().equals(folder.toRealPath().resolve(reportIndex))) {
            throw new IOException("RELEASE-AUDIT-INDEX: " + index);
        }
        if (!linksTo(Files.readString(index), "../../../docs/testing/README.md")) {
            throw new IOException("RELEASE-AUDIT-STRATEGY: " + index);
        }
    }

    private static boolean linksTo(String markdown, String target) {
        return Pattern.compile("(?<!!)\\[[^\\]\\r\\n]+\\]\\(" + Pattern.quote(target) + "\\)")
                .matcher(markdown).find();
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "ro"})
    void auditRouteRejectsMissingForeignAndWrongLanguageIndexes(String language) throws Exception {
        Path root = project("1.2.0", List.of("1.2.0", "1.1.0"));
        Path folder = root.resolve("artifacts/1.2.0");
        String canonical = "reports/README.md";
        String translated = "reports/README.ro.md";
        String expected = language.equals("ro") ? translated : canonical;
        String otherLanguage = language.equals("ro") ? canonical : translated;
        String strategy = "[Strategy](../../../docs/testing/README.md)";
        Files.writeString(folder.resolve(canonical), strategy);
        Files.writeString(folder.resolve(translated), strategy);
        Files.writeString(root.resolve("artifacts/1.1.0").resolve(expected), strategy);
        Path overview = folder.resolve("README.md");
        String goodLink = "[Audit](" + expected + ")";
        Files.writeString(overview, goodLink);
        assertDoesNotThrow(() -> requireAuditRoute(folder, language));

        for (String invalid : List.of("# Audit", "[Audit](" + otherLanguage + ")",
                "[Audit](../1.1.0/" + expected + ")", "!" + goodLink)) {
            Files.writeString(overview, invalid);
            var failure = assertThrows(IOException.class, () -> requireAuditRoute(folder, language));
            assertTrue(failure.getMessage().startsWith("RELEASE-AUDIT-LINK"), invalid);
        }
        Files.writeString(overview, goodLink);
        Path index = folder.resolve(expected);
        Files.writeString(index, "[Strategy](../../../docs/README.md)");
        var noStrategy = assertThrows(IOException.class, () -> requireAuditRoute(folder, language));
        assertTrue(noStrategy.getMessage().startsWith("RELEASE-AUDIT-STRATEGY"));
        Files.delete(index);
        var missing = assertThrows(IOException.class, () -> requireAuditRoute(folder, language));
        assertTrue(missing.getMessage().startsWith("RELEASE-AUDIT-INDEX"));
    }

    private static boolean hasReleaseOverview(String markdown, String version) {
        return markdown.contains("(" + version + "/README.md)") || markdown.contains("(" + version + "/README.en.md)");
    }

    @Test void theGameSectionHasOnlyTheDirectApkAndTheOnlineGame() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        String guide = Files.readString(root.resolve("README.md")).replace("\r\n", "\n");
        String heading = GovernanceProject.policy(root).required("documentationLanguage").asText().equals("en")
                ? "Game" : "Jocul";
        int start = guide.indexOf("\n## " + heading + "\n");
        AuditedAssertions.assertTrue(start >= 0, "The product entry has its own section");
        int end = guide.indexOf("\n## ", start + 1);
        String section = guide.substring(start, end < 0 ? guide.length() : end);
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        var index = json.readTree(root.resolve("artifacts/index.json").toFile());
        String version = index.path("candidateVersion").asText(index.required("currentVersion").asText());
        String repository = GovernanceProject.policy(root).required("publicRepository").asText();
        Path releaseFolder = root.resolve("artifacts").resolve(version);
        Path manifestPath = index.path("candidateVersion").isTextual()
                ? root.resolve("artifacts/candidate.json") : releaseFolder.resolve("release-validation.json");
        var manifest = json.readTree(manifestPath.toFile());
        var ownerAndProject = java.net.URI.create(repository).getPath().substring(1).split("/", 2);
        String onlineGame = "https://" + ownerAndProject[0] + ".github.io/" + ownerAndProject[1] + "/";
        var links = Pattern.compile("\\]\\(([^)]+)\\)")
                .matcher(section).results().map(result -> result.group(1)).toList();
        var expected = List.of(ReleaseCatalogPresentation.downloadTarget(releaseFolder, manifest, repository), onlineGame);
        AuditedAssertions.assertEquals(expected, links, "Two product actions; catalog and audit details belong to documentation");
    }

    @Test void theMainReadmeOmitsRawApkDigestWhileTheVersionManifestRetainsIt() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        String projectGuide = Files.readString(root.resolve("README.md"));
        AuditedAssertions.assertFalse(Pattern.compile("(?i)\\b[0-9a-f]{64}\\b").matcher(projectGuide).find(),
                "The public project README must not expose a raw APK digest");
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        var index = json.readTree(root.resolve("artifacts/index.json").toFile());
        String version = index.path("candidateVersion").asText(index.required("currentVersion").asText());
        Path manifestPath = index.path("candidateVersion").isTextual()
                ? root.resolve("artifacts/candidate.json") : root.resolve("artifacts/" + version + "/release-validation.json");
        var release = json.readTree(manifestPath.toFile()).required("release");
        AuditedAssertions.assertTrue(release.required("apkSha256").asText().matches("[0-9a-f]{64}"),
                "The versioned release manifest retains the machine-verifiable digest");
    }

    @ParameterizedTest
    @ValueSource(strings = {"README.md", "reports/README.md"})
    void releaseOverviewAndReportIndexAreBothRequired(String missing) throws Exception {
        Path root = project("1.2.0", List.of("1.2.0"));
        Files.delete(root.resolve("artifacts/1.2.0").resolve(missing));
        rejected(root, "REQUIRED");
    }

    @Test void currentAndPreviousRegisteredVersionsRemainInTheActiveStore() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0", "1.1.0"));
        AuditedAssertions.assertEquals(2, ReleaseArtifactCatalog.folders(root).size());
    }

    @Test void aThirdRegisteredVersionCannotRemainInTheActiveStore() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0", "1.1.0", "1.0.0"));
        rejected(root, "RETENTION");
    }

    @Test void aSecondDistributionDirectoryCannotReappearBesideTheReleaseCatalog() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0"));
        Files.createDirectory(root.resolve("dist"));
        rejected(root, "LEGACY-DIST");
    }

    @Test void theOldCatalogDirectoryCannotReappearEvenWhenEmpty() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0"));
        Files.createDirectory(root.resolve("release"));
        rejected(root, "LEGACY-RELEASE");
    }

    @Test void theMainReadmeAlwaysTargetsTheCurrentVersionLocallyThenOnGitHub() throws Exception {
        var index = downloadIndex();
        AuditedAssertions.assertDoesNotThrow(() -> ReleaseCatalogPresentation.projectLinks(Path.of("README.md"),
                downloadGuide(), index, "https://github.com/example/game", "artifacts/1.2.0/WhistLab-1.2.0.apk"));
        String published = downloadGuide().replace("(artifacts/1.2.0/WhistLab-1.2.0.apk)",
                "(https://github.com/example/game/releases/download/v1.2.0/WhistLab-1.2.0.apk)");
        AuditedAssertions.assertDoesNotThrow(() -> ReleaseCatalogPresentation.projectLinks(Path.of("README.md"),
                published, index, "https://github.com/example/game",
                "https://github.com/example/game/releases/download/v1.2.0/WhistLab-1.2.0.apk"));
    }

    @Test void aPreparedAuthenticatedCandidateMayDeclareOnlyItsExactFutureGithubAsset() throws Exception {
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        var manifest = json.createObjectNode();
        manifest.putObject("release").put("versionName", "1.2.0").put("apkName", "WhistLab-1.2.0.apk");
        manifest.putObject("publication").put("state", "PREPARED").put("accessMode", "AUTHENTICATED")
                .put("targetUrl", "https://github.com/example/game/releases/download/v1.2.0/WhistLab-1.2.0.apk");
        String repository = "https://github.com/example/game";
        AuditedAssertions.assertEquals("https://github.com/example/game/releases/download/v1.2.0/WhistLab-1.2.0.apk",
                ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
        ((com.fasterxml.jackson.databind.node.ObjectNode) manifest.path("publication"))
                .put("targetUrl", "https://github.com/example/game/releases/download/v1.1.0/WhistLab-1.2.0.apk");
        AuditedAssertions.assertThrows(IOException.class,
                () -> ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
    }

    @ParameterizedTest
    @ValueSource(strings = {"wrong-current", "latest", "wrong-label", "wrong-asset", "duplicate", "old-extra-asset", "published-local"})
    void staleAmbiguousAndUnpublishedDownloadClaimsAreRejected(String defect) throws Exception {
        var index = downloadIndex();String guide = downloadGuide();boolean currentPublished = false;
        switch (defect) {
            case "wrong-current" -> guide = guide.replace("artifacts/1.2.0/", "artifacts/1.1.0/");
            case "latest" -> guide = guide.replace("artifacts/1.2.0/WhistLab-1.2.0.apk", "https://github.com/example/game/releases/latest");
            case "wrong-label" -> guide = guide.replace("Descarcă APK 1.2.0", "Descarcă APK 1.1.0");
            case "wrong-asset" -> guide = guide.replace("WhistLab-1.2.0.apk", "WhistLab-1.1.0.apk");
            case "duplicate" -> guide += "\n" + guide;
            case "old-extra-asset" -> guide += "\n[Model](https://github.com/example/game/releases/download/v1.1.0/WhistLab-1.1.0.apk)";
            case "published-local" -> currentPublished = true;
            default -> throw new IllegalArgumentException(defect);
        }
        String observed = guide;
        String repository = "https://github.com/example/game";
        String target = ReleaseCatalogPresentation.releaseDownload(repository, "1.2.0", currentPublished);
        var failure = AuditedAssertions.assertThrows(IOException.class, () -> ReleaseCatalogPresentation.projectLinks(
                Path.of("README.md"), observed, index, repository, target));
        AuditedAssertions.assertTrue(failure.getMessage().startsWith("RELEASE-PROJECT-LINK-"), "Specific release-link diagnostic");
    }

    @Test void aPublicDownloadMustMatchThePublishedVersionAndHash() throws Exception {
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        var manifest = json.createObjectNode();
        manifest.putObject("release").put("versionName", "1.2.0").put("apkBytes", 50).put("apkSha256", "a".repeat(64));
        manifest.putObject("publication").put("state", "PUBLISHED_SITE");
        Path receipt = Files.createDirectories(temporary.resolve("reports")).resolve("distribution-verification.json");
        var record = json.createObjectNode();
        var mirror = record.putObject("publicDownload").put("url", "https://example.org/v1.2.0/WhistLab-1.2.0.apk")
                .put("httpStatus", 200).put("bytes", 50).put("sha256", "a".repeat(64));
        json.writeValue(receipt.toFile(), record);
        String repository = "https://github.com/example/game";
        AuditedAssertions.assertEquals(mirror.path("url").asText(),
                ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
        mirror.put("sha256", "b".repeat(64));
        json.writeValue(receipt.toFile(), record);
        AuditedAssertions.assertThrows(IOException.class,
                () -> ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
        Files.delete(receipt);
        AuditedAssertions.assertThrows(IOException.class,
                () -> ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
    }

    @Test void authenticatedDownloadMustMatchADeclaredAccountChannelAndApk() throws Exception {
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        var manifest = json.createObjectNode();
        manifest.putObject("release").put("versionName", "1.2.0").put("apkName", "WhistLab-1.2.0.apk")
                .put("apkBytes", 50).put("apkSha256", "a".repeat(64));
        manifest.putObject("publication").put("state", "PUBLISHED").put("accessMode", "AUTHENTICATED");
        Path receipt = Files.createDirectories(temporary.resolve("reports")).resolve("distribution-verification.json");
        var record = json.createObjectNode();
        com.fasterxml.jackson.databind.node.ObjectNode download = record.putObject("authenticatedDownload")
                .put("url", "https://github.com/example/game/releases/download/v1.2.0/WhistLab-1.2.0.apk")
                .put("authenticated", true).put("authMode", "GITHUB_ACCOUNT").put("httpStatus", 200)
                .put("bytes", 50).put("sha256", "a".repeat(64)).put("zipCrc", "PASS")
                .put("channel", "GitHub API authenticated");
        json.writeValue(receipt.toFile(), record);
        String repository = "https://github.com/example/game";
        AuditedAssertions.assertEquals(download.path("url").asText(),
                ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
        download.remove("httpStatus");
        download.put("channel", "Browser MCP authenticated").put("downloadCompleted", true);
        json.writeValue(receipt.toFile(), record);
        AuditedAssertions.assertEquals(download.path("url").asText(),
                ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
        download.put("channel", "Unconfigured authenticated route");
        json.writeValue(receipt.toFile(), record);
        AuditedAssertions.assertThrows(IOException.class,
                () -> ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
        download.remove("downloadCompleted");
        download.put("channel", "GitHub API authenticated").put("httpStatus", 200);
        download.put("sha256", "b".repeat(64));
        json.writeValue(receipt.toFile(), record);
        AuditedAssertions.assertThrows(IOException.class,
                () -> ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
        download.put("sha256", "a".repeat(64)).put("authMode", "ANONYMOUS");
        json.writeValue(receipt.toFile(), record);
        AuditedAssertions.assertThrows(IOException.class,
                () -> ReleaseCatalogPresentation.downloadTarget(temporary, manifest, repository));
    }

    private static com.fasterxml.jackson.databind.node.ObjectNode downloadIndex() throws Exception {
        return new com.fasterxml.jackson.databind.ObjectMapper().createObjectNode().put("currentVersion", "1.2.0");
    }

    private static String downloadGuide() {
        return "[Catalog](artifacts/README.md)\n[Candidat](artifacts/1.2.0/README.md)\n[Descarcă APK 1.2.0](artifacts/1.2.0/WhistLab-1.2.0.apk)";
    }

    @Test void emptyDuplicateEscapingAndUnknownCurrentVersionsAreRejected() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0"));
        for (String[] sample : List.of(new String[]{"1.2.0", "[]", "POPULATION"},
                new String[]{"1.2.0", "[\"1.2.0\",\"1.2.0\"]", "DUPLICATE"},
                new String[]{"1.2.0", "[\"../outside\"]", "VERSION"},
                new String[]{"1.1.0", "[\"1.2.0\"]", "CURRENT"})) {
            index(root, sample[0], sample[1]);
            rejected(root, sample[2]);
        }
    }

    @Test void missingMetadataAndDivergentVersionOrTagCannotPass() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0"));
        Path folder = root.resolve("artifacts/1.2.0");
        Files.delete(folder.resolve("release-validation.json"));
        rejected(root, "REQUIRED");
        manifest(folder, "1.1.0");
        rejected(root, "IDENTITY");
        manifest(folder, "1.2.0");
        Files.writeString(folder.resolve("github-release.json"), "{\"tag\":\"v1.1.0\"}");
        rejected(root, "TAG");
    }

    @Test void aLegacyVersionFolderCannotBeSilentlyExcludedFromThePopulation() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0"));
        Files.createDirectories(root.resolve("artifacts/legacy-retired"));
        rejected(root, "UNREGISTERED");
    }

    @Test void aPreparedCandidateReceiptIsRegisteredOnlyByItsMatchingAnnouncement() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0"));
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        var index = json.createObjectNode().put("schemaVersion", 2).put("currentVersion", "1.2.0");
        index.putArray("versions").add("1.2.0");
        index.put("candidateVersion", "1.3.0");
        json.writeValue(root.resolve("artifacts/index.json").toFile(), index);
        var candidate = json.createObjectNode();
        candidate.putObject("release").put("versionName", "1.3.0");
        json.writeValue(root.resolve("artifacts/candidate.json").toFile(), candidate);

        AuditedAssertions.assertDoesNotThrow(() -> ReleaseArtifactCatalog.folders(root));
        ((com.fasterxml.jackson.databind.node.ObjectNode) candidate.path("release")).put("versionName", "1.2.0");
        json.writeValue(root.resolve("artifacts/candidate.json").toFile(), candidate);
        rejected(root, "CANDIDATE-IDENTITY");
    }

    @Test void candidateReceiptAndAnnouncementMustBePresentTogether() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0"));
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        json.writeValue(root.resolve("artifacts/candidate.json").toFile(), json.createObjectNode());
        rejected(root, "UNREGISTERED");

        Files.delete(root.resolve("artifacts/candidate.json"));
        var index = json.createObjectNode().put("schemaVersion", 2).put("currentVersion", "1.2.0");
        index.putArray("versions").add("1.2.0");
        index.put("candidateVersion", "1.3.0");
        json.writeValue(root.resolve("artifacts/index.json").toFile(), index);
        rejected(root, "CANDIDATE-REQUIRED");
    }

    @Test void anUnregisteredRetiredRunCannotRemainInsideReports() throws Exception {
        Path root = project("1.2.0", List.of("1.2.0"));
        Files.createDirectories(root.resolve("artifacts/1.1.0"));
        rejected(root, "UNREGISTERED");
    }

    @Test void renamingAnOldRunDoesNotQualifyANewVersion() throws Exception {
        Path root = project("0.10.0", List.of("0.10.0"));
        manifest(root.resolve("artifacts/0.10.0"), "1.9.2");
        rejected(root, "IDENTITY");
    }

    @Test void theTestingStrategyLinksTheCatalogWithoutFixingAReleaseOrItsResults() throws Exception {
        String strategy = Files.readString(GovernanceProject.locateProjectRoot().resolve("docs/testing/ATF_TestingStrategy.md"));
        AuditedAssertions.assertTrue(strategy.contains("(../../artifacts/README.md)"));
        AuditedAssertions.assertTrue(strategy.contains("(../../artifacts/index.json)"));
        AuditedAssertions.assertFalse(Pattern.compile("\\b[0-9]+\\.[0-9]+\\.[0-9]+\\b").matcher(strategy).find(), "The strategy must not fix the current release");
        AuditedAssertions.assertFalse(Pattern.compile("(?iu)\\b[0-9]+\\s+(?:teste|tests)\\s*[:—]|\\b[0-9]+/[0-9]+\\s+(?:trecute|PASS)").matcher(strategy).find(), "Run totals belong to release evidence");
    }

    @Test void currentSectionCannotBorrowAnEntryFromTheVersionsTable() throws Exception {
        String current = "## Versiunea curentă\n\n[1.2.0](1.2.0/README.md)\n\n";
        String available = "## Versiuni disponibile\n\n[1.1.0](1.1.0/README.md)\n";
        AuditedAssertions.assertEquals(current, ReleaseCatalogPresentation.currentSection(
                Path.of("catalog.md"), "# Catalog\n\n" + current + available));
    }

    @ParameterizedTest
    @ValueSource(strings = {"missing-current", "missing-versions", "reversed"})
    void absentOrReversedSectionsHaveAnExplicitCatalogDiagnostic(String defect) {
        String current = "## Versiunea curentă\n";
        String available = "## Versiuni disponibile\n";
        String catalog = switch (defect) {
            case "missing-current" -> available;
            case "missing-versions" -> current;
            case "reversed" -> available + current;
            default -> throw new IllegalArgumentException(defect);
        };
        Path file = Path.of("catalog.md");
        var failure = AuditedAssertions.assertThrows(IOException.class,
                () -> ReleaseCatalogPresentation.currentSection(file, catalog));
        AuditedAssertions.assertTrue(failure.getMessage().startsWith("RELEASE-CATALOG-SECTIONS: " + file));
    }

    @Test void onlyTheExplicitTypedWebFolderIsAcceptedBesideAndroidVersions(atf.android.evidence.component.ComponentInputs inputs) throws Exception {
        Path root = project("0.1.0", List.of("0.1.0")), release = root.resolve("artifacts");
        Path web = Files.createDirectory(release.resolve("WEB"));
        Files.writeString(web.resolve("README.md"), "Synthetic Web index");
        Files.writeString(web.resolve("index.json"), "{\"schemaVersion\":1,\"kind\":\"WHIST_WEB_TEST_DOSSIER\"}");
        inputs.add("Controlled catalog", "One valid Android edition; test an unregistered folder, wrong registration, missing index and wrong Web type.");
        rejected(root, "UNREGISTERED");
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        var index = (com.fasterxml.jackson.databind.node.ObjectNode) json.readTree(release.resolve("index.json").toFile());
        index.put("webDossier", "OTHER/index.json"); json.writeValue(release.resolve("index.json").toFile(), index);
        rejected(root, "WEB-REGISTRATION");
        index.put("webDossier", "WEB/index.json"); json.writeValue(release.resolve("index.json").toFile(), index);
        assertEquals(1, ReleaseArtifactCatalog.folders(root).size(), "Typed Web scope does not add an Android edition");
        Files.delete(web.resolve("index.json"));
        rejected(root, "WEB-REQUIRED");
        Files.writeString(web.resolve("index.json"), "{\"schemaVersion\":1,\"kind\":\"OTHER\"}");
        rejected(root, "WEB-SCHEMA");
    }

    @Test void qualificationDossierNeedsCanonicalRegistrationAndGuide() throws Exception {
        Path root = project("0.1.0", List.of("0.1.0"));
        Path catalog = root.resolve("artifacts/index.json");
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        var index = (com.fasterxml.jackson.databind.node.ObjectNode) json.readTree(catalog.toFile());

        assertEquals(1, ReleaseArtifactCatalog.folders(root).size(), "Prior catalogs still open");
        Path dossier = Files.createDirectory(root.resolve("artifacts/qualification"));
        rejected(root, "UNREGISTERED");
        index.put("qualificationDossier", "../qualification/README.md");
        json.writeValue(catalog.toFile(), index);
        rejected(root, "QUALIFICATION-REGISTRATION");
        index.put("qualificationDossier", "qualification/README.md");
        json.writeValue(catalog.toFile(), index);
        rejected(root, "QUALIFICATION-REQUIRED");

        Files.writeString(dossier.resolve("README.md"), "# Qualification");
        assertEquals(1, ReleaseArtifactCatalog.folders(root).size(),
                "The dossier does not add an Android edition");
    }

    private Path project(String current, List<String> versions) throws Exception {
        Path root = Files.createDirectory(temporary.resolve("project"));
        Files.createDirectories(root.resolve("artifacts"));

        for (String version : versions) {
            Path folder = Files.createDirectories(root.resolve("artifacts").resolve(version));
            Files.writeString(folder.resolve("README.md"), "# Livrare");
            Files.createDirectories(folder.resolve("reports"));
            Files.writeString(folder.resolve("reports/README.md"), "# Dovezi");
            manifest(folder, version);
        }
        Files.writeString(root.resolve("artifacts/README.md"), "# Catalog");
        index(root, current, new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(versions));
        return root;
    }

    private static void manifest(Path folder, String version) throws Exception {
        Files.writeString(folder.resolve("release-validation.json"), "{\"release\":{\"versionName\":\"" + version + "\"}}");
    }

    private static void index(Path root, String current, String versions) throws Exception {
        Files.writeString(root.resolve("artifacts/index.json"), "{\"schemaVersion\":2,\"currentVersion\":\"" + current + "\",\"versions\":" + versions + "}");
    }

    private static void rejected(Path root, String code) {
        AuditedAssertions.assertTrue(AuditedAssertions.assertThrows(IOException.class, () -> ReleaseArtifactCatalog.folders(root)).getMessage().contains("RELEASE-" + code));
    }
}
