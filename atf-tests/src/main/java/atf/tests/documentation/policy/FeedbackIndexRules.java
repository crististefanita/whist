package atf.tests.documentation.policy;

import atf.governance.documentation.profiled.FeedbackTableRules;
import atf.governance.markdown.MarkdownChecks.Check;
import atf.tests.documentation.DocumentationGovernanceSupport.Violation;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import static atf.tests.documentation.DocumentationGovernanceSupport.violation;

/** Whist feedback vocabulary; table, completion and owner mechanics belong to the shared library. */
public final class FeedbackIndexRules {
    private static final Pattern NEVER = Pattern.compile("(?!)");
    private static final String EMPTY = "<!-- feedback:empty -->";
    private static final FeedbackTableRules.Profile PROFILE = new FeedbackTableRules.Profile(
            4, 0, 1, 3, 3, Pattern.compile("[A-Z][A-Z0-9]*-[0-9]{2}"),
            Pattern.compile("^\\|\\s*ID\\s*\\|[^|]*\\|\\s*(?:Score|Scor)\\s*\\|.*$"),
            List.of("P1", "P2"), NEVER, NEVER, Set.of(), NEVER,
            Pattern.compile(".*\\[[^]]+]\\([^)]+\\).*"), 1, List.of(EMPTY), false, false,
            new FeedbackTableRules.Options(new FeedbackTableRules.Score(2, 1, 100, true),
                    EMPTY, false, true, true, true, true));

    private FeedbackIndexRules() { }

    public static void inspectRows(List<String> lines, Path file, Path root, List<Violation> violations) {
        append(FeedbackTableRules.inspect(root, file, String.join("\n", lines), PROFILE), file, root, violations);
    }

    public static void inspectPriorities(List<String> lines, Path file, Path root, List<Violation> violations) {
        append(FeedbackTableRules.inspectSection(root, file, String.join("\n", lines), PROFILE,
                List.of("## Prioritized ToDos", "## ToDo-uri prioritizate")), file, root, violations);
    }

    private static void append(List<Check> checks, Path file, Path root, List<Violation> violations) {
        for (Check check : checks) violations.add(violation("DOC-FEEDBACK-INDEX", root, file, check.line(), finding(check),
                "all active feedback tables have unique IDs, valid priorities, ordered scores and local owners; an empty backlog is explicit",
                "correct the row or its owner; remove completed work without retaining an artificial minimum count"));
    }

    private static String finding(Check check) {
        return switch (check.code()) {
            case "FEEDBACK-ID" -> "duplicate ID " + check.observed();
            case "FEEDBACK-PRIORITY" -> "invalid priority: " + check.observed();
            case "FEEDBACK-SCORE" -> "score violates its required range or order; score must be between 1 and 100; "
                    + "scores must be in descending order: " + check.observed();
            case "FEEDBACK-OWNER" -> "owner link must be a local project document; owner link does not resolve or its anchor does not resolve: "
                    + check.observed();
            case "FEEDBACK-INDEX" -> "ToDo table is missing or the empty-state contradicts active rows: " + check.observed();
            default -> check.observed();
        };
    }
}
