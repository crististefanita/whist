package atf.tests.reporting.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import atf.reporting.contract.AtfReportStatus;
import atf.testkit.AtfUnitTest;
import java.io.StringReader;
import java.time.Duration;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;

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

    @Test
    void nativeXmlParserPreservesDeclaredSurefireValues() throws Exception {
        var input = new InputSource(new StringReader(
                "<testsuite tests=\"2\" failures=\"1\" errors=\"0\" skipped=\"1\" time=\"0.500\"/>"));
        var suite = NativeModuleResults.newResultParser().parse(input).getDocumentElement();

        assertEquals("testsuite", suite.getTagName());
        assertEquals(new NativeModuleResults.Totals(2, 1, 0, 1, 0.5),
                NativeModuleResults.Totals.EMPTY.include(suite));
    }

    @Test
    void nativeXmlParserRefusesAnExternalDoctypeBeforeResolution() throws Exception {
        var parser = NativeModuleResults.newResultParser();
        parser.setEntityResolver((publicId, systemId) -> {
            throw new AssertionError("A declared DOCTYPE must be refused before resolution");
        });
        var input = new InputSource(new StringReader(
                "<!DOCTYPE testsuite SYSTEM \"urn:atf:native-results-test\"><testsuite tests=\"1\"/>"));

        var refusal = assertThrows(SAXParseException.class, () -> parser.parse(input));
        assertEquals(1, refusal.getLineNumber());
        assertTrue(refusal.getMessage().contains("disallow-doctype-decl"));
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
