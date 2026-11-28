package atf.tests.reporting.browser;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest @ExtendWith(GameReportAudit.class)
class WebTableContinuityComponentTest {
    private static final Pattern SUMMARY = Pattern.compile("(?m)^# (tests|pass|fail) (\\d+)$");
    private static final String STABLE_TRACE = "accepted card removal|player frames stay fixed|successive eight-to-one-card hands";
    private static final String REJECTION_TRACE = "ordinary AI changes|empty, malformed and unconfirmed-removal traces";

    @TempDir Path root;

    @Test void successiveDealContinuityOraclePassesInTheWebComponentOwner(ComponentInputs inputs) throws Exception {
        verifyNodeSelection(inputs, STABLE_TRACE, 3, "stable-deals");
    }

    @Test void aiDriftAndMalformedTracesAreRejectedByTheSameContinuityOracle(ComponentInputs inputs) throws Exception {
        verifyNodeSelection(inputs, REJECTION_TRACE, 2, "rejection-cases");
    }

    private void verifyNodeSelection(ComponentInputs inputs, String pattern, int expectedTests, String name) throws Exception {
        Path source = GovernanceProject.locateProjectRoot();
        Path scenario = source.resolve("atf-ui-browser/tests/table-continuity.test.mjs");
        Path output = root.resolve(name + ".tap");
        inputs.add("Preconditions", "Production tableContinuity oracle with controlled 3–6 seat traces. Stable traces cover successive 8, 5 and 1 card deals, bidding, AI action, human turn, confirmed deposit and collection. Rejection traces inject one-unit drift and malformed or unconfirmed changes. No browser, APK, emulator or screenshots.");
        inputs.add("Node test selection", pattern);
        inputs.add("Source owner", source.relativize(scenario).toString());

        Process process = new ProcessBuilder("node", "--test", "--test-reporter=tap", "--test-name-pattern=" + pattern, scenario.toString())
                .directory(source.toFile()).redirectErrorStream(true).redirectOutput(output.toFile()).start();
        boolean finished;
        try {
            finished = process.waitFor(45, TimeUnit.SECONDS);
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
                process.waitFor(10, TimeUnit.SECONDS);
            }
        }
        String tap = Files.readString(output);
        inputs.add("Original Node TAP transcript", tap);
        assertTrue(finished, "The deterministic component oracle completes within its bounded process budget");
        assertEquals(0, process.exitValue(), "Node's original component result remains successful");

        int tests = -1, passed = -1, failed = -1;
        var matcher = SUMMARY.matcher(tap);
        while (matcher.find()) {
            int count = Integer.parseInt(matcher.group(2));
            switch (matcher.group(1)) {
                case "tests" -> tests = count;
                case "pass" -> passed = count;
                case "fail" -> failed = count;
                default -> throw new AssertionError("Unknown TAP summary row");
            }
        }
        assertEquals(expectedTests, tests, "The selected component cases ran exactly once");
        assertEquals(tests, passed, "Every original Node component assertion passed");
        assertEquals(0, failed, "No browser-only acceptance is inferred from this component result");
    }
}
