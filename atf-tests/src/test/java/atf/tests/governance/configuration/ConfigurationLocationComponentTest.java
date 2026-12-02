package atf.tests.governance.configuration;

import atf.android.evidence.component.ComponentInputs;
import atf.console.AtfConsoleConfigurationLoader;
import atf.core.config.module.AtfModuleConfigurationLoader;
import atf.reporting.configuration.AtfReportConfigurationContext;
import atf.reporting.configuration.AtfReportConfigurationLoader;
import atf.testkit.AtfComponentTest;
import atf.testkit.config.AtfTestKitConfigurationLoader;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class ConfigurationLocationComponentTest {
    @TempDir Path temporary;

    @Test void allProjectModulesDiscoverTheCanonicalFileAndRetainReportingLimits(ComponentInputs inputs) throws Exception {
        Path root = GovernanceProject.locateProjectRoot(), expected = root.resolve("config/atf.yaml");
        inputs.add("Given: project-owned configuration", expected.toString());
        inputs.add("Expected: original reporting limits", "assertions=240; body=32768; paths remain project-relative");
        assertEquals(List.of(), ConfigurationLayout.inspect(root));
        var starts = new java.util.ArrayList<Path>(); starts.add(root);
        for (var module : GovernanceProject.policy(root).required("mavenModules")) starts.add(root.resolve(module.asText()));
        for (Path start : starts) {
            assertEquals(expected, AtfModuleConfigurationLoader.discover(start), "Core: " + start);
            assertEquals(expected, AtfReportConfigurationLoader.discover(start), "Reporting: " + start);
            assertEquals(expected, AtfConsoleConfigurationLoader.discover(start), "Console: " + start);
            assertEquals(expected, AtfTestKitConfigurationLoader.discover(start), "Kit: " + start);
            var report = AtfReportConfigurationLoader.load(new AtfReportConfigurationContext(start, null, null));
            assertEquals(240, report.reportingSettings().assertionMaxDisplayCharacters());
            assertEquals(32768, report.reportingSettings().bodyMaxDisplayCharacters());
            assertEquals(root.resolve("target"), report.outputDirectory());
        }
        assertEquals(root, AtfTestKitConfigurationLoader.load(expected).baseDirectory());
    }

    @ParameterizedTest
    @ValueSource(strings = {"atf.yaml", "atf.yml", "config/atf.yml"})
    void competingDefaultsAreRejectedWithoutRewritingEitherFile(String duplicate, ComponentInputs inputs) throws Exception {
        Path canonical = prepare();
        Path competitor = temporary.resolve(duplicate);
        Files.writeString(competitor, "reporting: {}\n");
        byte[] before = Files.readAllBytes(canonical);
        inputs.add("Given: a competing discovered default", duplicate);
        assertTrue(ConfigurationLayout.inspect(temporary).stream().anyMatch(value -> value.startsWith("CONFIG-DUPLICATE " + duplicate)));
        assertArrayEquals(before, Files.readAllBytes(canonical));
        assertEquals("reporting: {}\n", Files.readString(competitor));
    }

    @Test void aMissingCanonicalFileIsAnActionableFailure(ComponentInputs inputs) {
        inputs.add("Given: no canonical YAML", temporary.toString());
        assertEquals(List.of("CONFIG-CANONICAL-MISSING config/atf.yaml: restore the canonical project configuration"),
                ConfigurationLayout.inspect(temporary));
    }

    @Test void explicitOverridesRemainIndependentAndProjectRelativeEscapesAreRejected(ComponentInputs inputs) throws Exception {
        Path canonical = prepare(), nested = Files.createDirectories(temporary.resolve("module/src/test"));
        Path override = temporary.resolve("override.yaml");
        Files.writeString(override, "reporting:\n  assertionMaxDisplayCharacters: 80\n");
        inputs.add("Given: canonical YAML and an explicit override", "canonical=240; override=80");
        assertEquals(canonical, AtfReportConfigurationLoader.discover(nested));
        var selected = AtfReportConfigurationLoader.load(new AtfReportConfigurationContext(nested, override.toString(), null));
        assertEquals(80, selected.reportingSettings().assertionMaxDisplayCharacters());
        assertEquals(List.of(), ConfigurationLayout.inspect(temporary));
        Files.writeString(canonical, "reporting:\n  extent:\n    outputDirectoryBase: project\n    outputDirectory: ../outside\n");
        assertThrows(IllegalStateException.class, () -> AtfReportConfigurationLoader.load(canonical));
    }

    @Test void stagingLaunchersCopyTheCanonicalDirectoryWithoutReintroducingARootYaml(ComponentInputs inputs) throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        inputs.add("Given: existing Android staging launchers", "responsive sanity and complete match; source inspection only");
        for (String file : List.of("scripts/run-whist-responsive-sanity.ps1", "scripts/run-complete-match.ps1")) {
            String source = Files.readString(root.resolve(file));
            assertTrue(source.contains("(Join-Path $root 'config')"), file);
            assertFalse(source.contains("(Join-Path $root 'atf.yaml')"), file);
        }
    }

    private Path prepare() throws Exception {
        Path canonical = Files.createDirectories(temporary.resolve("config")).resolve("atf.yaml");
        return Files.writeString(canonical, Files.readString(GovernanceProject.locateProjectRoot().resolve("config/atf.yaml")));
    }
}
