package atf.tests.governance.documentation.release.rag.nativeproof;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.tests.governance.documentation.release.rag.scope.NodeReleaseContracts;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static atf.testkit.assertions.AuditedAssertions.assertTrue;

@AtfComponentTest
class ZeroMatchQualificationComponentTest {
    @RegisterExtension
    static final GameReportAudit AUDIT = new GameReportAudit();

    @Test void admitsDistinctCohortsWithIndependentDenominators(ComponentInputs inputs) throws Exception {
        prove("admits distinct cohorts and keeps controlled focal denominators", inputs);
    }

    @Test void refusesOverlapBeforePublishingTheSummary(ComponentInputs inputs) throws Exception {
        prove("refuses overlapping cohorts before publishing a summary", inputs);
    }

    private static void prove(String selector, ComponentInputs inputs) throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        var test = root.resolve("whist-lab-app/ai-lab/tools/qualification/zero-match-summary.test.mjs");
        var output = NodeReleaseContracts.runNode(List.of("node", "--test", "--test-name-pattern", selector,
                test.toString()), root, value -> inputs.add("Original cohort admission checks", value));
        assertTrue(output.contains(selector) && output.contains("pass 1"), output);
    }
}
