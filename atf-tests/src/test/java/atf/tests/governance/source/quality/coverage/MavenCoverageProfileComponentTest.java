package atf.tests.governance.source.quality.coverage;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.quality.MavenCoverageProfile;
import atf.tests.reporting.GameReportAudit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class MavenCoverageProfileComponentTest {
    private static final String JACOCO_VERSION = "<version>${jacoco.version}</version>";
    private static final String JACOCO_PIN = "<jacoco.version>([0-9]+(?:\\.[0-9]+)+)</jacoco.version>";

    @Test
    void liveProfileCapturesUnfilteredCoverageInOneOptInFork(ComponentInputs inputs) throws Exception {
        Path pom = GovernanceProject.locateProjectRoot().resolve("pom.xml");
        inputs.add("Profile", "coverage-audit");
        inputs.add("Lifecycle", "initialize captures one reused test fork; verify reports HTML, XML and CSV per module");
        AuditedAssertions.assertEquals(List.of(), MavenCoverageProfile.inspect(pom),
                "The live Maven reactor pins JaCoCo and retains explicit activation, fork arguments and native reports");
    }

    @Test
    void rejectsActivationStaleDataFilteringAndIncompleteReports(@TempDir Path temp, ComponentInputs inputs) throws Exception {
        String livePom = Files.readString(GovernanceProject.locateProjectRoot().resolve("pom.xml"));
        Path fixture = temp.resolve("pom.xml");
        var pinned = Pattern.compile(JACOCO_PIN).matcher(livePom);
        AuditedAssertions.assertTrue(pinned.find(), "The live POM pins the central JaCoCo property");
        String property = pinned.group();
        String version = pinned.group(1);
        var defects = List.of(
                new Defect("<id>coverage-audit</id>", "<id>coverage-audit</id><activation><activeByDefault>true</activeByDefault></activation>",
                        "COVERAGE-MODE"),
                new Defect(property, "<jacoco.version>LATEST</jacoco.version>", "COVERAGE-VERSION"),
                new Defect(property, "<jacoco.version>${junit.version}</jacoco.version>", "COVERAGE-VERSION"),
                new Defect(JACOCO_VERSION, "<version>${missing.jacoco.version}</version>", "COVERAGE-VERSION"),
                new Defect("<append>false</append>", "<append>true</append>", "COVERAGE-CAPTURE"),
                new Defect("<append>false</append>", "<append>false</append><excludes><exclude>**</exclude></excludes>",
                        "COVERAGE-CAPTURE"),
                new Defect("@{atf.coverage.argLine} ${atf.test.jvm.options} ${argLine}",
                        "@{atf.coverage.argLine} ${argLine}", "COVERAGE-FORK"),
                new Defect("<format>XML</format>", "<format>HTML</format>", "COVERAGE-REPORT"));
        inputs.add("Negative controls", "Implicit activation, floating or unresolved JaCoCo pin, merged cohorts, filtered classes, lost memory options, missing XML");
        for (Defect defect : defects) {
            AuditedAssertions.assertTrue(livePom.contains(defect.original()), "The fixture changes the live declaration for " + defect.diagnostic());
            Files.writeString(fixture, livePom.replace(defect.original(), defect.invalid()));
            var findings = MavenCoverageProfile.inspect(fixture);
            AuditedAssertions.assertTrue(findings.stream().anyMatch(finding -> finding.startsWith(defect.diagnostic() + ":")),
                    "The altered profile is rejected with " + defect.diagnostic());
        }
        Files.writeString(fixture, livePom.replace(JACOCO_VERSION, "<version>" + version + "</version>"));
        AuditedAssertions.assertEquals(List.of(), MavenCoverageProfile.inspect(fixture), "A direct numeric pin remains valid");
        Files.writeString(fixture, livePom);
        AuditedAssertions.assertEquals(List.of(), MavenCoverageProfile.inspect(fixture), "Restoring the live profile repairs all controls");
    }

    private record Defect(String original, String invalid, String diagnostic) { }
}
