package atf.tests.governance.source.workspace;

import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.governance.support.GovernanceProject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@AtfComponentTest
class PrimaryBranchGovernanceTest {
    private static final Pattern LEGACY_PRIMARY_REFERENCE = Pattern.compile(
            "(?i)(?:\\borigin/|\\brefs/heads/|\\bbranches\\s*:\\s*\\[\\s*|/(?:blob|tree)/|"
                    + "\\bHEAD:|\\bdefault[- ]branch\\s*(?:[:=]|\\bis\\b)\\s*|"
                    + "\\bgit\\s+push\\s+\\S+\\s+)master\\b");
    private static final Set<String> GOVERNED_EXTENSIONS = Set.of(".md", ".mjs", ".ps1", ".yml", ".yaml");

    @Test void iosWorkflowRunsOnTheOfficialMainBranch() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        String workflow = Files.readString(root.resolve(".github/workflows/ios.yml")).replace("\r\n", "\n");
        AuditedAssertions.assertTrue(Pattern.compile("(?m)^\\s*branches:\\s*\\[\\s*main\\s*]\\s*$")
                .matcher(workflow).find(), "The iOS push workflow follows the official branch");
        AuditedAssertions.assertFalse(containsLegacyPrimaryReference(workflow), "No push workflow targets master");
    }

    @Test void releaseGuidanceAndRepositoryDocumentsUseMainWithoutStaleBranchTargets() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        String releaseGuide = Files.readString(root.resolve("docs/testing/ATF_ReleaseQualification.md"));
        String language = GovernanceProject.policy(root).required("documentationLanguage").asText();
        AuditedAssertions.assertEquals(List.of(), releaseMainGuidance(language).missingFrom(releaseGuide),
                "Release qualification guide must declare the official branch and the push to main in " + language);
        var stale = legacyReferences(root);
        AuditedAssertions.assertEquals(List.of(), stale, "Remove obsolete primary-branch references from docs, release notes and automation");
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "ro"})
    void releaseGuidanceRequiresBothMainClaimsInTheDeclaredLanguage(String language) {
        var guidance = releaseMainGuidance(language);
        String official = guidance.officialBranch();
        String publication = guidance.publication();
        AuditedAssertions.assertEquals(List.of(), guidance.missingFrom(official + "\n" + publication));
        AuditedAssertions.assertEquals(List.of(official),
                guidance.missingFrom(official.replace("`main`", "`master`") + "\n" + publication));
        AuditedAssertions.assertEquals(List.of(publication),
                guidance.missingFrom(official + "\n" + publication.replace("`main`", "`main_RO`")));
        AuditedAssertions.assertEquals(List.of(publication), guidance.missingFrom(official));
        AuditedAssertions.assertEquals(List.of(official), guidance.missingFrom(publication));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "branches: [master]",
            "origin/master",
            "refs/heads/master",
            "https://github.com/example/repo/blob/master/README.md",
            "git push origin HEAD:master",
            "default branch: master"
    })
    void obsoletePrimaryBranchFormsAreDetected(String content) {
        AuditedAssertions.assertTrue(containsLegacyPrimaryReference(content), content);
    }

    @Test void gameTerminologyAboutMasterTrumpsIsNotARepositoryBranchReference() {
        AuditedAssertions.assertFalse(containsLegacyPrimaryReference("Master trumps remain a public lower bound."));
    }

    private static ReleaseMainGuidance releaseMainGuidance(String language) {
        return switch (language) {
            case "en" -> new ReleaseMainGuidance("The official repository branch is `main`", "push the commit to `main`");
            case "ro" -> new ReleaseMainGuidance("Ramura oficială a proiectului este `main`", "împinge commit-ul pe `main`");
            default -> throw new IllegalArgumentException("Unsupported release documentation language: " + language);
        };
    }

    private record ReleaseMainGuidance(String officialBranch, String publication) {
        List<String> missingFrom(String guide) {
            return Stream.of(officialBranch, publication).filter(claim -> !guide.contains(claim)).toList();
        }
    }
    private static List<String> legacyReferences(Path root) throws IOException {
        List<Path> scopes = List.of(root.resolve("README.md"), root.resolve(".github"), root.resolve("docs"),
                root.resolve("artifacts"), root.resolve("scripts"));
        List<String> findings = new ArrayList<>();
        for (Path scope : scopes) {
            if (!Files.exists(scope)) continue;
            try (Stream<Path> paths = Files.isDirectory(scope) ? Files.walk(scope) : Stream.of(scope)) {
                paths.filter(Files::isRegularFile)
                        .filter(PrimaryBranchGovernanceTest::isGovernedDocument)
                        .forEach(file -> inspect(root, file, findings));
            }
        }
        return findings.stream().sorted().toList();
    }

    private static void inspect(Path root, Path file, List<String> findings) {
        try {
            String[] lines = Files.readString(file).split("\\R", -1);
            for (int index = 0; index < lines.length; index++) {
                if (containsLegacyPrimaryReference(lines[index])) {
                    findings.add(root.relativize(file) + ":" + (index + 1));
                }
            }
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot inspect primary-branch guidance: " + file, failure);
        }
    }

    private static boolean isGovernedDocument(Path file) {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        int extension = name.lastIndexOf('.');
        return extension >= 0 && GOVERNED_EXTENSIONS.contains(name.substring(extension));
    }

    private static boolean containsLegacyPrimaryReference(String content) {
        return LEGACY_PRIMARY_REFERENCE.matcher(content).find();
    }
}
