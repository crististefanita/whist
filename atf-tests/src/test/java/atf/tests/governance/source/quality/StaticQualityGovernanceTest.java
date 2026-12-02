package atf.tests.governance.source.quality;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.quality.StaticQualityPolicy;
import atf.tests.reporting.GameReportAudit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class StaticQualityGovernanceTest {
    @Test
    void liveProfilePinsNativeToolsAndPreservesProductionAndTestScope(ComponentInputs inputs) throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        inputs.add("Maintained producers", "SpotBugs 4.10.5.0, Maven PMD 3.28.0, Checkstyle plugin 3.6.0 / engine 14.5.0; ArchUnit 1.5.1 in test scope");
        AuditedAssertions.assertEquals(List.of(), StaticQualityPolicy.inspect(root),
                "Pinned analyzer identities, test scope and reviewed rulesets remain explicit");
    }

    @Test
    void narrowingToolScopeIsRejectedAndTheOriginalPolicyRepairsIt(@TempDir Path fixture, ComponentInputs inputs)
            throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        for (String file : List.of("pom.xml", "atf-tests/pom.xml", "config/quality/pmd.xml", "config/quality/checkstyle.xml")) {
            Path destination = fixture.resolve(file);
            Files.createDirectories(destination.getParent());
            Files.copy(root.resolve(file), destination);
        }
        String original = Files.readString(fixture.resolve("pom.xml"));
        String invalid = original.replace("<includeTests>true</includeTests>", "<includeTests>false</includeTests>");
        inputs.add("Injected configuration defect", "Disable test discovery in the native SpotBugs and PMD producers");
        Files.writeString(fixture.resolve("pom.xml"), invalid);
        AuditedAssertions.assertTrue(StaticQualityPolicy.inspect(fixture).stream().anyMatch(value -> value.contains("QUALITY-SCOPE")),
                "Dropping test code cannot create a passing quality admission");
        Files.writeString(fixture.resolve("pom.xml"), original);
        AuditedAssertions.assertEquals(List.of(), StaticQualityPolicy.inspect(fixture), "Restoring the actual policy repairs admission");
    }
}
