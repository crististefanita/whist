package atf.tests.reporting.autonomy;

import atf.android.process.CommandProcess;
import atf.testkit.AtfUnitTest;
import atf.tests.governance.support.GovernanceProject;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
public class DetachedReviewUnitTest {
    @Test void producerInventoryAndOfflineObservationsRejectMissingOrForeignQualification() throws Exception {
        var source = GovernanceProject.locateProjectRoot();
        var script = source.resolve("atf-tests/tools/report-autonomy.test.mjs");
        var result = CommandProcess.execute(List.of("node", script.toString()),
                source, Map.of(), Duration.ofMinutes(3), true);
        String output = new String(result.stdout(), StandardCharsets.UTF_8);
        assertEquals(0, result.exitCode(), output);
        assertTrue(output.lines().anyMatch(line -> line.endsWith(" tests 3")), output);
        assertTrue(output.lines().anyMatch(line -> line.endsWith(" pass 3")), output);
    }
}
