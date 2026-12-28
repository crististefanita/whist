package atf.tests.reporting.acceptance;

import static org.junit.jupiter.api.Assertions.assertTrue;

import atf.reporting.contract.AtfReportStatus;

import org.w3c.dom.Element;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/** Reads native results without losing failures, omissions or source files. */
public final class NativeModuleResults {
    private NativeModuleResults() {}

    public static org.w3c.dom.Document parse(Path xml) throws Exception {
        return newResultParser().parse(xml.toFile());
    }

    static DocumentBuilder newResultParser() throws ParserConfigurationException {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory.newDocumentBuilder();
    }

    public static long number(Element element, String attribute) {
        return Long.parseLong(element.getAttribute(attribute));
    }

    public static double decimal(Element element, String attribute) {
        return Double.parseDouble(element.getAttribute(attribute));
    }

    public record ModuleStats(
            String name,
            long tests,
            long failures,
            long errors,
            long skipped,
            Duration duration,
            AtfReportStatus status,
            List<Path> xmlFiles,
            List<Path> resultFiles) {}

    record Totals(long tests, long failures, long errors, long skipped, double seconds) {
        static final Totals EMPTY = new Totals(0, 0, 0, 0, 0);

        Totals include(Element suite) {
            return new Totals(
                    tests + number(suite, "tests"),
                    failures + number(suite, "failures"),
                    errors + number(suite, "errors"),
                    skipped + number(suite, "skipped"),
                    seconds + decimal(suite, "time"));
        }

        Duration duration() {
            return Duration.ofMillis((long) (seconds * 1_000));
        }

        AtfReportStatus status() {
            return failures + errors == 0 ? AtfReportStatus.PASS : AtfReportStatus.FAIL;
        }
    }

    public static List<ModuleStats> readAll(Path componentResults, List<String> moduleNames)
            throws Exception {
        List<ModuleStats> modules = new ArrayList<>();
        for (String module : moduleNames) {
            Path reports = componentResults.resolve(module);
            List<Path> xmlFiles;
            try (var paths = Files.list(reports)) {
                xmlFiles =
                        paths.filter(
                                        file ->
                                                file.getFileName().toString().startsWith("TEST-")
                                                        && file.getFileName()
                                                                .toString()
                                                                .endsWith(".xml"))
                                .toList();
            }
            assertTrue(
                    !xmlFiles.isEmpty(),
                    "No Surefire XML results found for " + module + " under " + reports);
            List<Path> resultFiles = new ArrayList<>(xmlFiles);
            try (var paths = Files.list(reports)) {
                resultFiles.addAll(
                        paths.filter(file -> file.getFileName().toString().endsWith(".txt"))
                                .toList());
            }
            var totals = Totals.EMPTY;
            for (Path xml : xmlFiles) {
                totals = totals.include(parse(xml).getDocumentElement());
            }
            modules.add(
                    new ModuleStats(
                            module,
                            totals.tests(),
                            totals.failures(),
                            totals.errors(),
                            totals.skipped(),
                            totals.duration(),
                            totals.status(),
                            xmlFiles,
                            resultFiles));
        }
        return modules;
    }
}
