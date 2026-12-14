package atf.tests.governance.documentation.diagram;

import atf.testkit.AtfUnitTest;
import atf.tests.documentation.DocumentationGovernance;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Parser combinations stay below the audited project/CLI collaboration. */
@AtfUnitTest
class DocumentationLegendRulesUnitTest {
    private static final String DIAGRAM = "```mermaid\nflowchart LR\nA -->|owns| B\n```\n";
    @TempDir Path project;

    @ParameterizedTest
    @ValueSource(strings = {"Legend: contract", "Legendă: contract", "<strong>Legend — scope</strong>",
            "<strong>Legendă — domeniu</strong>"})
    void acceptsLocalizedSummariesAndWrappedBullets(String summary) throws Exception {
        assertEquals(List.of(), scan(DIAGRAM + "\n<details>\n<summary>" + summary + "</summary>\n\n"
                + "- The application owns the decision.\n  The adapter observes its result.\n\n"
                + "- Byte identity does not prove behavior.\n\n</details>\n"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"A prose paragraph.", "| Owner | Scope |", "1. Ordered explanation.",
            "* Alternate marker.", "```text", "<p>HTML prose</p>", "  A detached paragraph."})
    void rejectsNonSchematicBodiesAtTheirActualLine(String body) throws Exception {
        var violations = scan(DIAGRAM + "<details>\n<summary>Legend: scope</summary>\n\n"
                + body + "\n</details>\n");
        assertEquals("DOC-DIAG-LEGEND-BULLETS", violations.getFirst().code());
        assertEquals(Path.of("Guide.md"), violations.getFirst().file());
        assertEquals(8, violations.getFirst().line());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "<details open>\n<summary>Legend: scope</summary>\n- Point.\n</details>",
            "<details>\nLegend appears only in prose.\n</details>",
            "<details>\n<summary>Other scope</summary>\n- Legend appears only in the body.\n</details>",
            "<details>\n<summary><strong>Legend: scope</summary>\n- Point.\n</details>",
            "<details>\n<summary><strong>Legend</strong> — scope</summary>\n- Point.\n</details>",
            "<details>\n<summary>Legend: scope</summary>\n- Point.",
            "<details>\n<summary>Legend: scope</summary>\n<details>\n</details>\n</details>",
            "<details>\n<summary>Legend: scope</summary>\n- Point.\n## Next section\n"})
    void rejectsMissingExpandedMisidentifiedAndUnclosedLegends(String legend) throws Exception {
        assertTrue(scan(DIAGRAM + legend).stream().anyMatch(row -> row.code().equals("DOC-DIAG-LEGEND")));
    }

    @Test void rejectsAnEmptyLegend() throws Exception {
        assertEquals("DOC-DIAG-LEGEND-BULLETS", scan(DIAGRAM
                + "<details>\n<summary>Legend: scope</summary>\n</details>\n").getFirst().code());
    }

    @Test void aBulletDoesNotAuthorizeAFollowingParagraphOrIndentedTable() throws Exception {
        for (String body : List.of("- Contract.\n\nUnstructured continuation.", "- Contract.\n  | Hidden | Table |")) {
            assertTrue(scan(DIAGRAM + "<details>\n<summary>Legend: scope</summary>\n"
                    + body + "\n</details>\n").stream().anyMatch(row -> row.code().equals("DOC-DIAG-LEGEND-BULLETS")));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"~~~~markdown", "````markdown"})
    void literalDiagramExamplesDoNotBecomeRealDiagrams(String fence) throws Exception {
        assertEquals(List.of(), scan(fence + "\n" + DIAGRAM + fence.substring(0, 4) + "\n"));
    }

    @Test void tildeDiagramsAreGovernedAndRequireMatchingClosingFences() throws Exception {
        String legend = "<details>\n<summary>Legend: scope</summary>\n- Contract.\n</details>\n";
        assertEquals(List.of(), scan(DIAGRAM.replace("```", "~~~") + legend));
        assertEquals("DOC-DIAG-FENCE", scan("~~~~mermaid\nflowchart LR\n~~~\n").getFirst().code());
        assertEquals("DOC-DIAG-LEGEND", scan(DIAGRAM.replace("```", "~~~")).getFirst().code());
    }

    @Test void checksEveryDiagramWithoutChangingTheDocument() throws Exception {
        String text = DIAGRAM + "<details>\n<summary>Legend: scope</summary>\n- Contract.\n</details>\n\n" + DIAGRAM;
        var violations = scan(text);
        assertEquals(1, violations.size());
        assertEquals("DOC-DIAG-LEGEND", violations.getFirst().code());
        assertEquals(text, Files.readString(project.resolve("Guide.md")));
    }

    private List<atf.tests.documentation.DocumentationGovernanceSupport.Violation> scan(String text) throws Exception {
        Files.writeString(project.resolve("Guide.md"), text);
        return DocumentationGovernance.scanFile(project, "Guide.md", DocumentationGovernance.Rule.DIAGRAM).violations();
    }
}
