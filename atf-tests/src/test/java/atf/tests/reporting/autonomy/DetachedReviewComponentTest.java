package atf.tests.reporting.autonomy;

import atf.android.evidence.component.ComponentInputs;
import atf.android.process.CommandProcess;
import atf.testkit.AtfComponentTest;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest
class DetachedReviewComponentTest {
    @RegisterExtension static final GameReportAudit AUDIT = new GameReportAudit();
    @Test void producerInventoryAndOfflineObservationsRejectMissingOrForeignQualification(ComponentInputs inputs) throws Exception {
        var source = GovernanceProject.locateProjectRoot();
        var script = source.resolve("atf-tests/tools/report-autonomy.test.mjs");
        var result = CommandProcess.execute(List.of("node", "--test", script.toString()),
                source, Map.of(), Duration.ofMinutes(3), true);
        String output = new String(result.stdout(), StandardCharsets.UTF_8);
        inputs.add("Preconditions", "Synthetic review receipts; no browser, images or historical report is required by this component.");
        inputs.add("Original contract output", output);
        assertEquals(0, result.exitCode(), "Positive identity and negative producer/interaction controls pass");
        assertTrue(output.contains("tests 3"), "The complete declared reader control population executes");
    }
}
