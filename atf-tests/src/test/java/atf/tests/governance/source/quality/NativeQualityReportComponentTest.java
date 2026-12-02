package atf.tests.governance.source.quality;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.quality.NativeQualityReports;
import atf.tests.quality.cli.QualityAuditCli;
import atf.tests.reporting.GameReportAudit;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class NativeQualityReportComponentTest {
    @Test
    void nativeFindingsRemainObservationsWithOriginalLocations(@TempDir Path root, ComponentInputs inputs) throws Exception {
        var fixture = new QualityReportFixture(root);
        inputs.add("Native Checkstyle input", fixture.checkstyle());
        var report = NativeQualityReports.inspect("checkstyle", fixture.report("checkstyle", fixture.checkstyle()), fixture.sources, fixture.bytecode);
        AuditedAssertions.assertEquals(2, report.inputFiles(), "The accepted inventory includes both production and test sources");
        AuditedAssertions.assertEquals(1, report.findings().size(), "One native finding remains one observation rather than a synthetic test failure");
        AuditedAssertions.assertEquals(7, report.findings().getFirst().line(), "The source location is preserved");
        AuditedAssertions.assertEquals("EmptyStatementCheck", report.findings().getFirst().rule(), "The native rule ID is preserved");
        var pmd = NativeQualityReports.inspect("pmd", fixture.report("pmd", fixture.pmd()), fixture.sources, fixture.bytecode);
        AuditedAssertions.assertEquals(1, pmd.findings().size(), "PMD preserves its independently reported observation");
        var cpd = NativeQualityReports.inspect("cpd", fixture.report("cpd", fixture.cpd()), fixture.sources, fixture.bytecode);
        AuditedAssertions.assertEquals(2, cpd.findings().size(), "CPD retains both occurrence locations");
        var bugs = NativeQualityReports.inspect("spotbugs", fixture.report("spotbugs", fixture.spotbugs()), fixture.sources, fixture.bytecode);
        AuditedAssertions.assertEquals("NP_NULL_ON_SOME_PATH", bugs.findings().getFirst().rule(), "SpotBugs retains its bytecode observation");
    }

    @Test
    void partialCoverageAndMissingClassesAreRejected(@TempDir Path root, ComponentInputs inputs) throws Exception {
        var fixture = new QualityReportFixture(root);
        String invalid = fixture.spotbugs().replace("missingClasses=\"0\"", "missingClasses=\"1\"");
        inputs.add("Injected native processing failure", invalid);
        var file = fixture.report("spotbugs", invalid);
        var error = AuditedAssertions.assertThrows(IOException.class,
                () -> NativeQualityReports.inspect("spotbugs", file, fixture.sources, fixture.bytecode));
        AuditedAssertions.assertTrue(error.getMessage().contains("QUALITY-PROCESSING"), "Incomplete class resolution cannot produce a complete audit");
        AuditedAssertions.assertEquals(1, NativeQualityReports.inspect("spotbugs", fixture.report("spotbugs", fixture.spotbugs()),
                fixture.sources, fixture.bytecode).findings().size(), "A corrected native report remains interpretable");
    }

    @Test
    void cliRejectsFailedProducersMissingMetadataAndStaleReports(@TempDir Path root, ComponentInputs inputs) throws Exception {
        var fixture = new QualityReportFixture(root);
        var report = fixture.report("checkstyle", fixture.checkstyle());
        var values = new java.util.LinkedHashMap<String, Object>(Map.of("tool", "checkstyle", "report", report.toString(),
                "exitCode", 0, "startedEpochMillis", 1, "sources", fixture.sources.stream().map(Path::toString).toList(), "bytecode", java.util.List.of()));
        Path request = root.resolve("request.json");
        var json = new ObjectMapper();
        json.writeValue(request.toFile(), values);
        inputs.add("Invocation boundary", "A fresh complete native report is admitted; nonzero producer exit, missing exit metadata and stale bytes are rejected");
        AuditedAssertions.assertEquals(0, invoke(request), "Native findings do not masquerade as a failed analyzer process");
        values.put("exitCode", 1);
        json.writeValue(request.toFile(), values);
        AuditedAssertions.assertEquals(2, invoke(request), "A failed producer is incomplete even when XML exists");
        values.remove("exitCode");
        json.writeValue(request.toFile(), values);
        AuditedAssertions.assertEquals(2, invoke(request), "Missing process metadata cannot default to success");
        values.put("exitCode", 0);
        json.writeValue(request.toFile(), values);
        Files.setLastModifiedTime(report, FileTime.fromMillis(0));
        AuditedAssertions.assertEquals(2, invoke(request), "An earlier native file cannot be reused as a fresh producer result");
    }

    private static int invoke(Path request) {
        try (var out = new PrintStream(new ByteArrayOutputStream()); var errors = new PrintStream(new ByteArrayOutputStream())) {
            return QualityAuditCli.run(new String[]{"report", request.toString()}, out, errors);
        }
    }
}
