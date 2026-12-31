package atf.tests.reporting.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import atf.reporting.contract.AtfReportStatus;
import atf.testkit.AtfUnitTest;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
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

    @Test
    void readingNativeResultsKeepsOutcomeAndDiagnosticFiles(@TempDir Path root)
            throws Exception {
        List<String> modules = List.of("fixture-module");
        Path module = Files.createDirectories(root.resolve(modules.getFirst()));
        var missing = assertThrows(
                AssertionError.class, () -> NativeModuleResults.readAll(root, modules));
        assertTrue(missing.getMessage().contains("No Surefire XML results found for fixture-module"));

        Files.writeString(
                module.resolve("TEST-first.xml"),
                "<testsuite tests=\"2\" failures=\"1\" errors=\"0\" skipped=\"1\" time=\"0.500\"/>");
        Files.writeString(
                module.resolve("TEST-second.xml"),
                "<testsuite tests=\"3\" failures=\"0\" errors=\"1\" skipped=\"0\" time=\"1.250\"/>");
        Files.writeString(module.resolve("console.txt"), "retained native diagnostic");
        var summary = NativeModuleResults.readAll(root, modules).getFirst();
        assertEquals(5, summary.tests());
        assertEquals(AtfReportStatus.FAIL, summary.status());
        assertEquals(Set.of("TEST-first.xml", "TEST-second.xml"), names(summary.xmlFiles()));
        assertEquals(
                Set.of("TEST-first.xml", "TEST-second.xml", "console.txt"), names(summary.resultFiles()));

        Files.writeString(
                module.resolve("TEST-invalid.xml"),
                "<!DOCTYPE testsuite><testsuite tests=\"1\" failures=\"0\" errors=\"0\" skipped=\"0\" time=\"0\"/>");
        var refusal = assertThrows(
                SAXParseException.class, () -> NativeModuleResults.readAll(root, modules));
        assertTrue(refusal.getMessage().contains("disallow-doctype-decl"));
    }

    private static Set<String> names(List<Path> files) {
        return files.stream().map(path -> path.getFileName().toString()).collect(Collectors.toSet());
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
