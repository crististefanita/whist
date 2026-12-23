package atf.tests.quality;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.w3c.dom.Element;

import static atf.tests.quality.QualityXml.child;
import static atf.tests.quality.QualityXml.children;
import static atf.tests.quality.QualityXml.text;

/** Governs JaCoCo wiring independently of the measured test population. */
public final class MavenCoverageProfile {
    private static final String AGENT = "jacoco-maven-plugin";
    private static final Pattern PROJECT_PROPERTY = Pattern.compile("\\$\\{([A-Za-z0-9_.-]+)}");
    private static final String DATA_FILE = "${project.build.directory}/coverage/jacoco.exec";
    private static final String JVM_OPTIONS = "${atf.test.jvm.options}";
    private static final String ARGUMENTS = "@{atf.coverage.argLine} " + JVM_OPTIONS + " ${argLine}";

    private MavenCoverageProfile() { }

    public static List<String> inspect(Path pomFile) throws IOException {
        Element pom = QualityXml.read(pomFile, false);
        var profiles = matching(children(child(pom, "profiles"), "profile"), "id", "coverage-audit");
        if (profiles.size() != 1) {
            return List.of("COVERAGE-PROFILE: declare exactly one opt-in coverage-audit profile");
        }
        Element profile = profiles.getFirst();
        Element properties = child(profile, "properties");
        var findings = new ArrayList<String>();
        if (!children(profile, "activation").isEmpty() || !configured(properties,
                Map.of("argLine", "", "atf.coverage.argLine", ""))) {
            findings.add("COVERAGE-MODE: use explicit activation and empty JVM argument defaults");
        }

        var agents = matching(plugins(profile), "artifactId", AGENT);
        if (agents.size() != 1 || matching(QualityXml.descendants(pom, "plugin"), "artifactId", AGENT).size() != 1) {
            findings.add("COVERAGE-TOOL: declare JaCoCo exclusively in coverage-audit");
        } else {
            inspectAgent(agents.getFirst(), child(pom, "properties"), findings);
        }
        inspectForks(pom, profile, findings);
        return List.copyOf(findings);
    }

    private static void inspectAgent(Element agent, Element projectProperties, List<String> findings) {
        String version = text(agent, "version");
        var reference = PROJECT_PROPERTY.matcher(version);
        if (reference.matches()) {
            version = text(projectProperties, reference.group(1));
        }
        if (!"org.jacoco".equals(text(agent, "groupId")) || !version.matches("[0-9]+(?:\\.[0-9]+)+")) {
            findings.add("COVERAGE-VERSION: pin a numeric org.jacoco Maven plugin version");
        }
        var executions = children(child(agent, "executions"), "execution");
        if (!children(agent, "configuration").isEmpty() || executions.size() != 2) {
            findings.add("COVERAGE-SCOPE: retain only the capture and report executions without plugin-wide overrides");
        }
        Element capture = configuration(executions, "coverage-data", "initialize", "prepare-agent");
        if (!configured(capture, Map.of("propertyName", "atf.coverage.argLine", "destFile", DATA_FILE, "append", "false"))) {
            findings.add("COVERAGE-CAPTURE: replace the execution file and set the late agent property in initialize");
        }
        Element report = configuration(executions, "coverage-report", "verify", "report");
        List<Element> formats = children(child(report, "formats"), "format");
        if (!configured(report, Map.of("dataFile", DATA_FILE, "outputDirectory", "${project.build.directory}/coverage/report",
                "formats", text(report, "formats"))) || formats.size() != 3 || !formats.stream()
                .map(Element::getTextContent).map(String::strip).collect(Collectors.toSet()).equals(Set.of("HTML", "XML", "CSV"))) {
            findings.add("COVERAGE-REPORT: report the unfiltered module in HTML, XML and CSV during verify");
        }
    }

    private static void inspectForks(Element pom, Element profile, List<String> findings) {
        var instrumentedForks = matching(plugins(profile), "artifactId", "maven-surefire-plugin");
        var normalForks = matching(plugins(pom), "artifactId", "maven-surefire-plugin");
        if (instrumentedForks.size() != 1 || normalForks.size() != 1 || !configured(child(instrumentedForks.getFirst(), "configuration"),
                Map.of("argLine", ARGUMENTS, "forkCount", "1", "reuseForks", "true"))
                || !JVM_OPTIONS.equals(text(child(normalForks.getFirst(), "configuration"), "argLine"))
                || !text(child(pom, "properties"), "atf.test.jvm.options").contains("-Xmx${atf.test.heap.max}")) {
            findings.add("COVERAGE-FORK: retain one reused fork, the test memory budget and caller JVM arguments");
        }
    }

    private static Element configuration(List<Element> executions, String id, String phase, String goal) {
        var matching = matching(executions, "id", id);
        if (matching.size() != 1) {
            return null;
        }
        Element execution = matching.getFirst();
        return phase.equals(text(execution, "phase")) && configured(child(execution, "goals"), Map.of("goal", goal))
                ? child(execution, "configuration") : null;
    }

    private static boolean configured(Element element, Map<String, String> expected) {
        if (element == null) {
            return false;
        }
        var fields = element.getChildNodes();
        int elementCount = 0;
        for (int index = 0; index < fields.getLength(); index++) {
            if (fields.item(index) instanceof Element) {
                elementCount++;
            }
        }
        return elementCount == expected.size() && expected.entrySet().stream().allMatch(entry -> {
            Element setting = child(element, entry.getKey());
            return setting != null && setting.getTextContent().strip().equals(entry.getValue());
        });
    }

    private static List<Element> plugins(Element parent) {
        return children(child(child(parent, "build"), "plugins"), "plugin");
    }

    private static List<Element> matching(List<Element> elements, String field, String value) {
        return elements.stream().filter(element -> value.equals(text(element, field))).toList();
    }
}
