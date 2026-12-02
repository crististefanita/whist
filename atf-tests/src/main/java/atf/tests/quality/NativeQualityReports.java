package atf.tests.quality;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.w3c.dom.Element;

/** Observations remain native findings, never synthesized JUnit passes or failures. */
public final class NativeQualityReports {
    private static final Map<String, String> ROOTS = Map.of("checkstyle", "checkstyle", "pmd", "pmd",
            "cpd", "pmd-cpd", "spotbugs", "BugCollection");

    private NativeQualityReports() { }

    public static Report inspect(String tool, Path file, Set<Path> expectedSources, Set<Path> expectedBytecode)
            throws IOException {
        require(ROOTS.containsKey(tool), "QUALITY-TOOL: unknown producer");
        var root = QualityXml.read(file, false);
        require(ROOTS.get(tool).equals(root.getLocalName()), "QUALITY-XML: unexpected native root");
        String namespace = Map.of("checkstyle", "", "spotbugs", "", "pmd", "http://pmd.sourceforge.net/report/2.0.0",
                "cpd", "https://pmd-code.org/schema/cpd-report").get(tool);
        require(namespace.equals(root.getNamespaceURI() == null ? "" : root.getNamespaceURI()), "QUALITY-XML: unexpected report namespace");
        var elements = root.getElementsByTagName("*");
        for (int index = 0; index < elements.getLength(); index++) {
            require(java.util.Objects.equals(root.getNamespaceURI(), elements.item(index).getNamespaceURI()),
                    "QUALITY-XML: foreign observation namespace");
        }
        String version = root.getAttribute(tool.equals("cpd") ? "pmdVersion" : "version");
        require(version.matches("[0-9]+(?:\\.[0-9]+)+"), "QUALITY-ENGINE: missing native engine identity");
        for (String error : List.of("configerror", "processingerror", "fileerror", "Error", "MissingClass")) {
            require(QualityXml.descendants(root, error).isEmpty(), "QUALITY-PROCESSING: " + error);
        }
        if (!tool.equals("checkstyle")) {
            require(QualityXml.descendants(root, "error").isEmpty(), "QUALITY-PROCESSING: producer error");
        }
        var observed = new LinkedHashSet<Path>();
        var findings = new ArrayList<Finding>();
        if (tool.equals("spotbugs")) {
            inspectBytecode(root, expectedBytecode, findings);
        } else if (tool.equals("cpd")) {
            for (var input : QualityXml.children(root, "file")) {
                require(observed.add(source(input.getAttribute("path"), expectedSources)), "QUALITY-COVERAGE: duplicate source");
            }
            for (var duplicate : QualityXml.descendants(root, "duplication")) {
                require(integer(duplicate, "tokens") >= 100, "QUALITY-COVERAGE: CPD token threshold narrowed");
                var occurrences = QualityXml.children(duplicate, "file");
                require(occurrences.size() >= 2, "QUALITY-XML: duplication needs at least two occurrences");
                for (var occurrence : occurrences) {
                    findings.add(new Finding("CPD_DUPLICATION", source(occurrence.getAttribute("path"), expectedSources).toString(),
                            integer(occurrence, "line"), duplicate.getAttribute("tokens") + " duplicated tokens"));
                }
            }
        } else {
            for (var input : QualityXml.children(root, "file")) {
                var path = source(input.getAttribute("name"), expectedSources);
                require(observed.add(path), "QUALITY-COVERAGE: duplicate source");
                for (var finding : QualityXml.children(input, tool.equals("checkstyle") ? "error" : "violation")) {
                    String rule = finding.getAttribute(tool.equals("checkstyle") ? "source" : "rule");
                    String message = tool.equals("checkstyle") ? finding.getAttribute("message") : finding.getTextContent().strip();
                    require(!rule.isBlank() && !message.isBlank(), "QUALITY-XML: missing rule or explanation");
                    require(!rule.endsWith("TreeWalker") && !rule.endsWith("Checker"), "QUALITY-PROCESSING: source parse failure");
                    findings.add(new Finding(rule, path.toString(), integer(finding, tool.equals("checkstyle") ? "line" : "beginline"), message));
                }
            }
            if (tool.equals("pmd")) {
                require(!root.getAttribute("timestamp").isBlank(), "QUALITY-XML: PMD timestamp is missing");
            }
        }
        if (tool.equals("checkstyle") || tool.equals("cpd")) {
            require(observed.equals(expectedSources), "QUALITY-COVERAGE: frozen main/test input population differs");
        }
        return new Report(tool, version, expectedSources.size(), findings,
                QualityXml.descendants(root, "suppressedviolation").size());
    }

    private static void inspectBytecode(Element root, Set<Path> expected, List<Finding> findings) throws IOException {
        var actual = new LinkedHashSet<Path>();
        for (var jar : QualityXml.descendants(root, "Jar")) {
            actual.add(Path.of(jar.getTextContent()).toAbsolutePath().normalize());
        }
        require(!expected.isEmpty() && actual.equals(expected), "QUALITY-COVERAGE: main/test bytecode population differs");
        var errors = QualityXml.descendants(root, "Errors");
        require(errors.size() == 1 && integer(errors.getFirst(), "errors") == 0
                && integer(errors.getFirst(), "missingClasses") == 0, "QUALITY-PROCESSING: incomplete class resolution");
        for (var bug : QualityXml.descendants(root, "BugInstance")) {
            var types = QualityXml.descendants(bug, "Class");
            var messages = QualityXml.descendants(bug, "LongMessage");
            require(!types.isEmpty() && !messages.isEmpty() && !bug.getAttribute("type").isBlank(),
                    "QUALITY-XML: missing native bug context");
            findings.add(new Finding(bug.getAttribute("type"), types.getFirst().getAttribute("classname"), 0,
                    messages.getFirst().getTextContent().strip()));
        }
        var summaries = QualityXml.descendants(root, "FindBugsSummary");
        require(summaries.size() == 1 && integer(summaries.getFirst(), "total_bugs") == findings.size(),
                "QUALITY-XML: SpotBugs summary differs from observations");
    }

    private static Path source(String name, Set<Path> expected) throws IOException {
        require(!name.isBlank(), "QUALITY-XML: missing source path");
        Path path = Path.of(name).toAbsolutePath().normalize();
        require(expected.contains(path), "QUALITY-COVERAGE: foreign source " + path);
        return path;
    }

    private static int integer(Element element, String attribute) throws IOException {
        String value = element.getAttribute(attribute);
        require(value.matches("[0-9]+"), "QUALITY-XML: invalid count or line " + attribute);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException overflow) {
            throw new IOException("QUALITY-XML: overflowing native count", overflow);
        }
    }

    private static void require(boolean valid, String message) throws IOException {
        if (!valid) {
            throw new IOException(message + "; owner: docs/governance/ATF_StaticAnalysis.md");
        }
    }

    public record Finding(String rule, String location, int line, String message) { }

    public record Report(String tool, String engineVersion, int inputFiles, List<Finding> findings, int suppressed) {
        public Report {
            findings = List.copyOf(findings);
        }
    }
}
