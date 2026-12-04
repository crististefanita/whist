package atf.tests.quality;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.w3c.dom.Element;

/** Configuration admission is independent of analyzer execution and findings. */
public final class StaticQualityPolicy {
    private static final Map<String, String> VERSIONS = Map.of(
            "spotbugs-maven-plugin", "4.10.5.0", "maven-pmd-plugin", "3.28.0", "maven-checkstyle-plugin", "3.6.0");
    private static final Map<String, Map<String, String>> OPTIONS = Map.of(
            "spotbugs-maven-plugin", Map.of("includeTests", "true", "failOnError", "true", "skip", "false",
                    "threshold", "Low", "effort", "Max", "xmlOutput", "true", "htmlOutput", "true",
                    "sarifOutput", "true", "skipEmptyReport", "false", "maxHeap", "768"),
            "maven-pmd-plugin", Map.of("includeTests", "true", "skip", "false", "skipPmdError", "false",
                    "minimumTokens", "100", "ignoreIdentifiers", "false", "ignoreLiterals", "false",
                    "skipEmptyReport", "false", "renderSuppressedViolations", "true", "renderProcessingErrors", "true"),
            "maven-checkstyle-plugin", Map.of("includeTestSourceDirectory", "true", "skip", "false",
                    "failsOnError", "false", "includeResources", "false", "includeTestResources", "false"));
    private static final Set<String> BYPASSES = Set.of("excludes", "excludeRoots", "excludeFilterFile", "excludeBugsFile",
            "excludeFromFailureFile", "suppressionsLocation", "onlyAnalyze", "visitors", "omitVisitors", "includes");

    private StaticQualityPolicy() { }

    public static List<String> inspect(Path root) throws IOException {
        var findings = new ArrayList<String>();
        var pom = QualityXml.read(root.resolve("pom.xml"), false);
        var profiles = QualityXml.children(QualityXml.child(pom, "profiles"), "profile").stream()
                .filter(profile -> "quality-audit".equals(QualityXml.text(profile, "id"))).toList();
        if (profiles.size() != 1) {
            return List.of(problem("QUALITY-PROFILE", "declare exactly one explicit quality-audit profile"));
        }
        var profile = profiles.getFirst();
        if (!QualityXml.children(profile, "activation").isEmpty()) {
            findings.add(problem("QUALITY-ACTIVATION", "keep discovery explicitly selected"));
        }
        var plugins = QualityXml.children(QualityXml.child(QualityXml.child(profile, "build"), "plugins"), "plugin");
        if (plugins.size() != VERSIONS.size()) {
            findings.add(problem("QUALITY-TOOL", "retain the three reviewed native producer plugins"));
        }
        for (var tool : VERSIONS.entrySet()) {
            var matching = plugins.stream().filter(plugin -> tool.getKey().equals(QualityXml.text(plugin, "artifactId"))).toList();
            if (matching.size() != 1) {
                findings.add(problem("QUALITY-TOOL", "declare exactly one " + tool.getKey()));
                continue;
            }
            inspectTool(matching.getFirst(), tool.getKey(), tool.getValue(), findings);
        }
        var dependencies = QualityXml.children(QualityXml.child(QualityXml.read(root.resolve("atf-tests/pom.xml"), false),
                "dependencies"), "dependency").stream().filter(dependency ->
                "com.tngtech.archunit".equals(QualityXml.text(dependency, "groupId"))
                        && "archunit".equals(QualityXml.text(dependency, "artifactId"))).toList();
        if (dependencies.size() != 1 || !"1.5.1".equals(QualityXml.text(dependencies.getFirst(), "version"))
                || !"test".equals(QualityXml.text(dependencies.getFirst(), "scope"))) {
            findings.add(problem("QUALITY-ARCHUNIT", "pin ArchUnit 1.5.1 in test scope only"));
        }
        QualityRuleSets.inspect(root, findings);
        return List.copyOf(findings);
    }

    private static void inspectTool(Element plugin, String tool, String version, List<String> findings) {
        String group = tool.equals("spotbugs-maven-plugin") ? "com.github.spotbugs" : "org.apache.maven.plugins";
        if (!group.equals(QualityXml.text(plugin, "groupId")) || !version.equals(QualityXml.text(plugin, "version"))) {
            findings.add(problem("QUALITY-VERSION", "restore the pinned plugin identity for " + tool));
        }
        if (!QualityXml.children(plugin, "executions").isEmpty()) {
            findings.add(problem("QUALITY-MODE", "keep discovery producers outside ordinary test execution"));
        }
        var configuration = QualityXml.child(plugin, "configuration");
        OPTIONS.get(tool).forEach((key, value) -> {
            if (!value.equals(QualityXml.text(configuration, key))) {
                findings.add(problem("QUALITY-SCOPE", tool + " requires " + key + '=' + value));
            }
        });
        for (String bypass : BYPASSES) {
            if (!QualityXml.children(configuration, bypass).isEmpty()) {
                findings.add(problem("QUALITY-EXCLUSION", "remove unreviewed narrowing: " + tool + '/' + bypass));
            }
        }
        if (tool.equals("maven-pmd-plugin")) {
            var rules = QualityXml.children(QualityXml.child(configuration, "rulesets"), "ruleset");
            if (rules.size() != 1 || !"${maven.multiModuleProjectDirectory}/config/quality/pmd.xml".equals(rules.getFirst().getTextContent().strip())) {
                findings.add(problem("QUALITY-RULESET", "use the project-relative PMD configuration"));
            }
        }
        if (tool.equals("maven-checkstyle-plugin")) {
            var engines = QualityXml.children(QualityXml.child(plugin, "dependencies"), "dependency");
            if (engines.size() != 1 || !"com.puppycrawl.tools".equals(QualityXml.text(engines.getFirst(), "groupId"))
                    || !"checkstyle".equals(QualityXml.text(engines.getFirst(), "artifactId"))
                    || !"14.5.0".equals(QualityXml.text(engines.getFirst(), "version"))
                    || !"${maven.multiModuleProjectDirectory}/config/quality/checkstyle.xml".equals(QualityXml.text(configuration, "configLocation"))) {
                findings.add(problem("QUALITY-ENGINE", "restore Checkstyle 14.5.0 and its project-relative configuration"));
            }
        }
    }

    static String problem(String code, String repair) {
        return code + ": " + repair + "; owner: docs/governance/source/ATF_StaticAnalysis.md";
    }
}
