package atf.tests.documentation;

import atf.tests.documentation.DocumentationGovernanceSupport.Violation;
import atf.governance.documentation.DocumentationProfile;
import atf.tests.documentation.policy.DocumentationContentPolicy;
import atf.tests.documentation.policy.DocumentationTerminologyRules;
import atf.tests.documentation.policy.FeedbackIndexRules;
import atf.tests.documentation.ownership.DocumentationOwnershipRules;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.regex.Pattern;

import static atf.tests.documentation.DocumentationGovernanceSupport.violation;

/** Executes the same editorial rules for a project inventory or an explicit list of files. */
public final class DocumentationGovernance {
    private static final Pattern EMPHASIZED_SUMMARY = Pattern.compile(
            "^([ \\t]*)<summary><strong>([^<]*)</strong></summary>([ \\t]*)$");

    public enum Rule { STRUCTURE, LINKS, DIAGRAM, STYLE, PROSE, PATHS, ARTIFACT_NAMES, CONTENT,
        TERMINOLOGY, FEEDBACK_ROWS, FEEDBACK_PRIORITIES, OWNERSHIP }

    public record Result(List<String> files, List<Violation> violations) {
        public Result {
            files = List.copyOf(files);
            violations = List.copyOf(violations);
        }
    }

    public static Result scan(Path project, List<String> selectedFiles) throws IOException {
        return scan(project, selectedFiles, EnumSet.allOf(Rule.class));
    }

    public static Result scanProject(Path project, Rule first, Rule... rest) throws IOException {
        return scan(project, List.of(), EnumSet.of(first, rest));
    }

    public static Result scanFile(Path project, String file, Rule first, Rule... rest) throws IOException {
        return scan(project, List.of(file), EnumSet.of(first, rest));
    }

    private static Result scan(Path project, List<String> selectedFiles, EnumSet<Rule> rules) throws IOException {
        Path root = project.toRealPath();
        List<Path> documents = (selectedFiles.isEmpty() ? DocumentationInventory.documents(root) : select(root, selectedFiles))
                .stream().sorted(java.util.Comparator.comparing(file -> relative(root, file))).toList();
        if (documents.isEmpty()) throw new IOException("DOC-INVENTORY-EMPTY: " + root);

        var context = rules.contains(Rule.CONTENT) ? DocumentationContentPolicy.Context.load(root) : null;
        String language = rules.contains(Rule.STRUCTURE) || rules.contains(Rule.TERMINOLOGY)
                ? (context == null ? DocumentationContentPolicy.documentationLanguage(root) : context.language()) : null;
        List<Violation> violations = new ArrayList<>();
        var ownership = rules.contains(Rule.OWNERSHIP) ? DocumentationOwnershipRules.load(root) : null;
        if (ownership != null) violations.addAll(ownership.diagnostics());
        for (Path file : documents) {
            List<String> lines;
            try { lines = Files.readAllLines(file); }
            catch (IOException unreadable) {
                violations.add(violation("DOC-READ", root, file, 1, "documentation could not be read: " + unreadable.getMessage(),
                        "every governed document is readable UTF-8", "fix the file encoding or filesystem access"));
                continue;
            }
            for (Rule rule : rules) switch (rule) {
                case STRUCTURE, LINKS, DIAGRAM, STYLE, PATHS, ARTIFACT_NAMES -> shared(file, root, lines, language, rule, violations);
                case PROSE -> {
                    if (!DocumentationInventory.isReleaseReportIndex(root, file))
                        shared(file, root, lines, language, rule, violations);
                }
                case CONTENT -> DocumentationContentPolicy.validate(file, root, lines, context, violations);
                case TERMINOLOGY -> DocumentationTerminologyRules.validate(file, root, lines, language, violations);
                case FEEDBACK_ROWS -> { if (isFeedbackIndex(root, file)) FeedbackIndexRules.inspectRows(lines, file, root, violations); }
                case FEEDBACK_PRIORITIES -> { if (isFeedbackIndex(root, file)) FeedbackIndexRules.inspectPriorities(lines, file, root, violations); }
                case OWNERSHIP -> DocumentationOwnershipRules.validate(root, file, lines, ownership, violations);
            }
        }
        return new Result(documents.stream().map(file -> relative(root, file)).toList(), violations);
    }

    private static void shared(Path file, Path root, List<String> lines, String language, Rule rule, List<Violation> violations) throws IOException {
        String edition = language == null ? "ro" : language;
        var profile = new DocumentationProfile(edition, List.of(edition.equals("en") ? "Overview" : "Pe scurt"),
            rule != Rule.STRUCTURE || !DocumentationInventory.isReleaseEvidence(root, file), true);
        var input = rule == Rule.DIAGRAM ? diagramLegendInput(lines) : lines;
        atf.governance.documentation.DocumentationGovernance.validate(root, file, input, profile,
            atf.governance.documentation.DocumentationGovernance.Rule.valueOf(rule.name())).stream()
            .map(item -> new Violation(item.code(), item.file(), item.line(), item.finding(), item.rule(), item.fix()))
            .forEach(violations::add);
    }

    // The pinned Governance Kit reads plain summary labels. Keep validation on semantic legend text.
    private static List<String> diagramLegendInput(List<String> lines) {
        return lines.stream().map(line -> EMPHASIZED_SUMMARY.matcher(line)
                .replaceFirst("$1<summary>$2</summary>$3")).toList();
    }

    private static List<Path> select(Path root, List<String> selectedFiles) throws IOException {
        var files = new ArrayList<Path>();
        for (String selection : selectedFiles) files.add(DocumentationInventory.selectedDocument(root, selection));
        var canonical = files.stream().distinct().map(file -> relative(root, file)).toList();
        return atf.governance.ProjectScope.required(root, canonical).files().stream().sorted().toList();
    }

    private static String relative(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    private static boolean isFeedbackIndex(Path root, Path file) {
        return file.equals(root.resolve("docs/feedback/README.md"));
    }

    private DocumentationGovernance() { }
}
