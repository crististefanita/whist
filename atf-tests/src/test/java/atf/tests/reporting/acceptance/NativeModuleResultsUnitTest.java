package atf.tests.reporting.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import atf.reporting.contract.AtfReportStatus;
import atf.testkit.AtfUnitTest;
import java.time.Duration;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

@AtfUnitTest
public class NativeModuleResultsUnitTest {
    @Test
    void nativeTotalsPreserveFailuresErrorsSkipsAndFractionalSeconds() throws Exception {
        var document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        var totals = NativeModuleResults.Totals.EMPTY
                .include(suite(document, "2", "1", "0", "1", "0.500"))
                .include(suite(document, "3", "0", "1", "0", "1.250"));

        assertEquals(new NativeModuleResults.Totals(5, 1, 1, 1, 1.75), totals);
        assertEquals(Duration.ofMillis(1750), totals.duration());
        assertEquals(AtfReportStatus.FAIL, totals.status());
        assertEquals(AtfReportStatus.PASS, NativeModuleResults.Totals.EMPTY
                .include(suite(document, "2", "0", "0", "1", "0.500")).status());
    }

    private static Element suite(Document document, String tests, String failures, String errors, String skipped,
            String seconds) {
        var suite = document.createElement("testsuite");
        suite.setAttribute("tests", tests);
        suite.setAttribute("failures", failures);
        suite.setAttribute("errors", errors);
        suite.setAttribute("skipped", skipped);
        suite.setAttribute("time", seconds);
        return suite;
    }
}
