package atf.tests.governance.source.quality;

import atf.testkit.AtfUnitTest;
import atf.tests.quality.NativeQualityReports;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfUnitTest
class NativeQualityReportUnitTest {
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
            var file = fixture.report("checkstyle", invalid);
            assertThrows(IOException.class, () -> NativeQualityReports.inspect("checkstyle", file, fixture.sources, fixture.bytecode));
        }
        for (String invalid : List.of(
                fixture.pmd().replace("</pmd>", "<error filename=\"Card.java\" msg=\"parse failed\"/></pmd>"),
                fixture.pmd().replace(" timestamp=\"2026-12-02T00:00:00Z\"", ""),
                fixture.pmd().replace("beginline=\"4\"", "beginline=\"99999999999999999\""))) {
            var file = fixture.report("pmd", invalid);
            assertThrows(IOException.class, () -> NativeQualityReports.inspect("pmd", file, fixture.sources, fixture.bytecode));
        }
        for (String invalid : List.of(fixture.spotbugs().replace("missingClasses=\"0\"", "missingClasses=\"1\""),
                fixture.spotbugs().replace("total_bugs=\"1\"", "total_bugs=\"0\""),
                fixture.spotbugs().replace("<Jar>" + root.resolve("target/test-classes") + "</Jar>", ""))) {
            var file = fixture.report("spotbugs", invalid);
            assertThrows(IOException.class, () -> NativeQualityReports.inspect("spotbugs", file, fixture.sources, fixture.bytecode));
        }
        var cpd = fixture.report("cpd", fixture.cpd().replace("tokens=\"100\"", "tokens=\"99\""));
        assertThrows(IOException.class, () -> NativeQualityReports.inspect("cpd", cpd, fixture.sources, fixture.bytecode));
    }
}
