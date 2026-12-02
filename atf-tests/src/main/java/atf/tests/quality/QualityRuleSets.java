package atf.tests.quality;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Reviewed discovery scope: narrowing a category or adding a filter requires a policy change. */
final class QualityRuleSets {
    private QualityRuleSets() { }

    static void inspect(Path root, List<String> findings) throws IOException {
        var checker = QualityXml.read(root.resolve("config/quality/checkstyle.xml"), true);
        var modules = QualityXml.children(checker, "module");
        var checks = modules.size() == 1 ? QualityXml.children(modules.getFirst(), "module") : List.<org.w3c.dom.Element>of();
        var expected = Set.of("AvoidStarImport", "RedundantImport", "UnusedImports", "OneStatementPerLine",
                "NeedBraces", "EmptyStatement", "FallThrough", "EqualsHashCode");
        if (!"Checker".equals(checker.getAttribute("name")) || modules.size() != 1
                || !"TreeWalker".equals(modules.getFirst().getAttribute("name")) || checks.size() != expected.size()
                || QualityXml.descendants(checker, "module").size() != expected.size() + 1
                || !checks.stream().map(check -> check.getAttribute("name")).collect(Collectors.toSet()).equals(expected)
                || checks.stream().anyMatch(check -> check.hasChildNodes() && !check.getTextContent().isBlank())) {
            findings.add(StaticQualityPolicy.problem("QUALITY-RULESET", "restore all eight Checkstyle rules without filters"));
        }
        if (!QualityXml.descendants(checker, "property").stream().allMatch(property ->
                "charset".equals(property.getAttribute("name")) && "UTF-8".equals(property.getAttribute("value")))) {
            findings.add(StaticQualityPolicy.problem("QUALITY-RULESET", "keep only the reviewed UTF-8 Checker property"));
        }
        var pmd = QualityXml.read(root.resolve("config/quality/pmd.xml"), false);
        var rules = QualityXml.children(pmd, "rule");
        var categories = Set.of("category/java/bestpractices.xml", "category/java/design.xml",
                "category/java/errorprone.xml", "category/java/multithreading.xml", "category/java/performance.xml",
                "category/java/design.xml/LoosePackageCoupling");
        boolean valid = rules.size() == categories.size()
                && rules.stream().map(rule -> rule.getAttribute("ref")).collect(Collectors.toSet()).equals(categories)
                && QualityXml.children(pmd, "exclude-pattern").isEmpty();
        for (var rule : rules) {
            var exclusions = QualityXml.children(rule, "exclude");
            if ("category/java/design.xml".equals(rule.getAttribute("ref"))) {
                valid &= exclusions.size() == 1 && "LoosePackageCoupling".equals(exclusions.getFirst().getAttribute("name"));
            } else {
                valid &= exclusions.isEmpty();
                if (!rule.getAttribute("ref").endsWith("/LoosePackageCoupling")) {
                    valid &= QualityXml.children(rule, "properties").isEmpty();
                }
            }
            if (rule.getAttribute("ref").endsWith("/LoosePackageCoupling")) {
                var properties = QualityXml.children(QualityXml.child(rule, "properties"), "property");
                valid &= properties.size() == 1 && "packages".equals(properties.getFirst().getAttribute("name"))
                        && "atf.tests.quality".equals(properties.getFirst().getAttribute("value"));
            }
        }
        if (!valid) {
            findings.add(StaticQualityPolicy.problem("QUALITY-RULESET", "restore five PMD categories and the configured coupling replacement"));
        }
    }
}
