package atf.tests.governance.documentation.capability;

import atf.governance.documentation.links.MarkdownLinkSyntax;
import atf.governance.markdown.MarkdownSource;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

/** Binds the capability map to Whist's Gradle catalogs and existing proof sources. */
public final class CapabilityEvidenceRules {
    private static final String APP_TASKS = "whist-lab-app/gradle/app-component-collections.gradle";
    private static final String CORE_BUILD = "whist-lab-app/game-core/build.gradle";
    private static final Pattern SOURCE = Pattern.compile(
            "\\.\\./\\.\\./whist-lab-app/(app|game-core)/src/test/java/(ro/whistlab/[A-Za-z0-9_/]+Test)\\.java");
    private static final Pattern LEVEL_TASK = Pattern.compile(
            "(Unit|Unitar|Component|Componentă) · " + '`' + "(:[a-z-]+:[A-Za-z]+)" + '`');
    private static final List<List<String>> HEADERS = List.of(
            List.of("Capability", "Level and task", "Existing proof", "Evidence"),
            List.of("Funcție", "Nivel și task", "Dovadă existentă", "Dovezi de execuție"));
    private static final Set<String> REQUIRED = Set.of(
            "ro.whistlab.app.screens.MatchSetupComponentTest",
            "ro.whistlab.app.bidding.HumanBidMatrixComponentTest",
            "ro.whistlab.core.rules.RomanianWhistRulesTest",
            "ro.whistlab.app.lifecycle.AutoGameHandComponentTest",
            "ro.whistlab.core.scoring.RomanianScoringUnitTest",
            "ro.whistlab.app.score.ScoreHistoryOutcomeComponentTest",
            "ro.whistlab.core.session.GameSessionTest",
            "ro.whistlab.app.achievements.WhistContractAchievementsComponentTest",
            "ro.whistlab.app.persistence.GamePersistenceRankingComponentTest");

    private CapabilityEvidenceRules() { }

    public static List<String> inspect(Path root, String markdown) throws Exception {
        var document = MarkdownSource.parse(markdown);
        var tables = document.tables().stream().filter(table -> HEADERS.contains(table.rows().getFirst()))
                .filter(table -> document.lines().get(table.start() - 1).depth() == 0).toList();
        if (tables.size() != 1) return List.of(hint("Keep one visible capability evidence table in the testing guide."));

        var auditedLevels = properties(root.resolve("config/gradle-audit-collections.properties"));
        var appOwners = properties(root.resolve("config/gradle-app-collections.properties"));
        var collections = new ObjectMapper().readTree(root.resolve("config/test-collections.json").toFile()).required("collections");
        var quick = "";
        var regression = "";
        for (var collection : collections) {
            var task = collection.required("task").asText();
            switch (collection.required("id").asText()) {
                case "quick" -> quick = task;
                case "regression" -> regression = task;
                default -> { }
            }
        }
        var tasks = new Tasks(Files.readString(root.resolve(APP_TASKS)), Files.readString(root.resolve(CORE_BUILD)),
                appOwners, quick, regression);
        var seen = new HashSet<String>();
        var findings = new ArrayList<String>();
        var rows = tables.getFirst().rows();
        if (rows.size() < 2) return List.of(hint("Keep the capability table header and separator."));
        for (var row : rows.subList(2, rows.size())) {
            if (row.size() != 4) {
                findings.add(hint("Use all four columns for each capability."));
                continue;
            }
            var sourceLink = destination(row.get(2));
            var source = SOURCE.matcher(sourceLink);
            if (!source.matches() || !Files.isRegularFile(root.resolve("docs/testing").resolve(sourceLink).normalize())) {
                findings.add(hint("Link " + row.getFirst() + " to its existing application or game-core test source."));
                continue;
            }
            var type = source.group(2).replace('/', '.');
            if (!REQUIRED.contains(type) || !seen.add(type)) {
                findings.add(hint("Use each declared capability proof exactly once: " + type));
            }
            var selection = LEVEL_TASK.matcher(row.get(1));
            if (!selection.matches()) {
                findings.add(hint("Declare the verification level and native Gradle task for " + type));
                continue;
            }
            var level = selection.group(1).startsWith("Unit") ? "unit" : "component";
            var module = source.group(1);
            if (!level.equals(auditedLevels.getProperty(type)) || !matrixContains(document, module, level)) {
                findings.add(hint("Match the audited test level and module matrix for " + type));
            }
            if (!selection.group(2).equals(tasks.owner(module, type, level))) {
                findings.add(hint("Use the native Gradle collection that owns " + type + " in " + module));
            }
            var evidence = level.equals("unit") ? "execution/ATF_Collections.md#" : "components/ATF_GradleComponents.md#";
            if (!destination(row.get(3)).startsWith(evidence)) {
                findings.add(hint("Link to the owning evidence section for " + type));
            }
        }
        REQUIRED.stream().filter(type -> !seen.contains(type)).sorted()
                .map(type -> hint("Restore the missing capability proof " + type)).forEach(findings::add);
        return List.copyOf(findings);
    }

    private record Tasks(String app, String core, Properties appOwners, String quick, String regression) {
        String owner(String module, String type, String level) {
            if (module.equals("app")) {
                var prefix = type.split("\\.")[3];
                var collection = appOwners.getProperty(prefix, "");
                if (collection.isBlank()) return "";
                var suffix = collection.substring(0, 1).toUpperCase(Locale.ROOT) + collection.substring(1);
                if (!app.contains("def variant = 'Debug'") || !app.contains(collection + ": '" + suffix + "'")
                        || !app.contains("tasks.register(\"test${variant}${suffix}Components\", Test)")) return "";
                return ":app:testDebug" + suffix + "Components";
            }
            var source = type.replace('.', '/') + ".class";
            if (level.equals("unit")) {
                return core.lines().anyMatch(line -> line.startsWith("def unitTestClasses =") && line.contains("\"" + source + "\""))
                        && core.contains("tasks.register(\"unitTest\", Test)") ? ":game-core:unitTest" : "";
            }
            var className = type.substring(type.lastIndexOf('.') + 1);
            int start = core.indexOf("tasks.register(\"quickRegressionTest\", Test)");
            int end = core.indexOf("def ruleDocuments", Math.max(0, start));
            if (start >= 0 && end > start && core.substring(start, end).contains("\"" + className + "\"")) {
                return ":game-core:quickRegressionTest".equals(quick) ? quick : "";
            }
            boolean session = source.startsWith("ro/whistlab/core/session/")
                    && core.lines().anyMatch(line -> line.stripLeading().startsWith("Session:") && line.contains("\"ro/whistlab/core/session/**\""));
            return session && ":game-core:regressionTest".equals(regression)
                    && core.contains("tasks.register(\"regression${name}Test\", Test)")
                    && core.contains("tasks.register(\"regressionTest\")")
                    && core.contains("exclude(base.excludes)")
                    && !core.contains("exclude \"**/" + className + ".class\"") ? ":game-core:regressionSessionTest" : "";
        }
    }

    private static Properties properties(Path file) throws Exception {
        var values = new Properties();
        try (var reader = Files.newBufferedReader(file)) {
            values.load(reader);
        }
        return values;
    }

    private static boolean matrixContains(MarkdownSource document, String module, String level) {
        String key = '`' + "whist-lab-app/" + module + '`';
        int column = level.equals("unit") ? 1 : 2;
        return document.tables().stream().filter(table -> document.lines().get(table.start() - 1).depth() == 0)
                .flatMap(table -> table.rows().stream())
                .anyMatch(row -> row.size() == 6 && row.getFirst().equals(key) && row.get(column).equals("✅"));
    }

    private static String destination(String cell) {
        var link = MarkdownLinkSyntax.INLINE.matcher(cell);
        return link.find() ? link.group(1) : "";
    }

    private static String hint(String task) {
        return "DOC-CAPABILITY-EVIDENCE | Repair hint: " + task + " | Owner: docs/testing/ATF_TestingGuide.md";
    }
}
