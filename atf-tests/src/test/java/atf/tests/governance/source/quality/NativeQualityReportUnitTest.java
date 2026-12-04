package atf.tests.governance.source.quality;

import atf.testkit.AtfUnitTest;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfUnitTest
class NativeQualityReportUnitTest {
    @Test
    void missingClassesRejectTheSpotBugsReportAndRepairPreservesItsFinding(@TempDir Path root) throws IOException {
        var fixture = new QualityReportFixture(root);

        var incomplete = fixture.report("spotbugs", fixture.spotbugs(1));
        var error = assertThrows(IOException.class, () -> fixture.inspect("spotbugs", incomplete));
        assertEquals("QUALITY-PROCESSING: incomplete class resolution; owner: docs/governance/source/ATF_StaticAnalysis.md",
                error.getMessage());

        var repaired = fixture.inspect("spotbugs", fixture.report("spotbugs", fixture.spotbugs()));
        assertEquals(1, repaired.findings().size());
        assertEquals("NP_NULL_ON_SOME_PATH", repaired.findings().getFirst().rule());
    }

    @Test
    void nativeErrorsAndInventoriesCannotTurnIntoACompleteAnalysis(@TempDir Path root) throws Exception {
        var fixture = new QualityReportFixture(root);
        for (String invalid : List.of(
                fixture.checkstyle().replace("<file name=\"" + fixture.test + "\"/>", ""),
                fixture.checkstyle().replace("version=\"14.5.0\"", "version=\"unknown\""),
                fixture.checkstyle().replace("EmptyStatementCheck", "TreeWalker"),
                fixture.checkstyle().replace("<checkstyle version", "<checkstyle xmlns=\"foreign\" version"),
                "<!DOCTYPE checkstyle [<!ENTITY x SYSTEM 'file:///unreadable'>]><checkstyle version=\"14.5.0\">&x;</checkstyle>",
                "<checkstyle")) {
            assertRejected(fixture, "checkstyle", invalid);
        }
        for (String invalid : List.of(
                fixture.pmd().replace("</pmd>", "<error filename=\"Card.java\" msg=\"parse failed\"/></pmd>"),
                fixture.pmd().replace("</pmd>", "<wrapper><violation rule=\"Unassigned\" beginline=\"1\">Finding without its file</violation></wrapper></pmd>"),
                fixture.pmd().replace(" timestamp=\"2026-12-02T00:00:00Z\"", ""),
                fixture.pmd().replace("beginline=\"4\"", "beginline=\"99999999999999999\""))) {
            assertRejected(fixture, "pmd", invalid);
        }
        for (String invalid : List.of(
                fixture.spotbugs().replace("total_bugs=\"1\"", "total_bugs=\"0\""),
                fixture.spotbugs().replace("<Jar>" + root.resolve("target/test-classes") + "</Jar>", ""),
                fixture.spotbugs().replace("</Project>", "<Jar>" + root.resolve("foreign-classes") + "</Jar></Project>"))) {
            assertRejected(fixture, "spotbugs", invalid);
        }
        assertEquals(0, fixture.inspect("spotbugs", fixture.report("spotbugs", fixture.spotbugs())).findings().getFirst().line());
        var cpd = fixture.cpd().replace("tokens=\"100\"", "tokens=\"99\"");
        assertRejected(fixture, "cpd", cpd);
        assertEquals(2, fixture.inspect("cpd", fixture.report("cpd", fixture.cpd())).findings().size());
    }

    private static void assertRejected(QualityReportFixture fixture, String tool, String content) throws IOException {
        var report = fixture.report(tool, content);
        assertThrows(IOException.class, () -> fixture.inspect(tool, report));
    }
}
