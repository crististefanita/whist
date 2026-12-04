package atf.tests.governance.documentation;

import atf.testkit.AtfComponentTest;
import atf.tests.documentation.DocumentationGovernance;
import atf.tests.governance.documentation.support.DocumentationAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static atf.tests.governance.support.GovernanceProject.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
public class DocumentationDiagramGovernanceTest {
    @Test
    void nonRootReadmeDiagramsKeepTheDocumentedVisualContract() throws Exception {
        var result = DocumentationGovernance.scanProject(locateProjectRoot(), DocumentationGovernance.Rule.DIAGRAM);
        DocumentationAssertions.assertNoViolations("README diagram governance", result.violations());
    }

    @Test
    void canonicalBoldLegendKeepsTheSharedLabelAndStructureChecks(@TempDir Path root) throws Exception {
        Path guide = root.resolve("README.md");
        String diagram = "```mermaid\nflowchart LR\n    A -->|owns| B\n```\n\n";
        String valid = "<details>\n<summary><strong>Legend — ownership</strong></summary>\n\n- A owns B.\n\n</details>\n";
        Files.writeString(guide, diagram + valid);
        DocumentationAssertions.assertNoViolations("bold legend",
                DocumentationGovernance.scanFile(root, "README.md", DocumentationGovernance.Rule.DIAGRAM).violations());
        for (String invalid : java.util.List.of(valid.replace("Legend", "Reference"), valid.replace("</strong>", ""),
                valid.replace("- A owns B.", "A owns B."))) {
            Files.writeString(guide, diagram + invalid);
            assertTrue(DocumentationGovernance.scanFile(root, "README.md", DocumentationGovernance.Rule.DIAGRAM)
                    .violations().stream().anyMatch(finding -> finding.code().startsWith("DOC-DIAG-LEGEND")));
        }
    }
}
