package atf.tests.reporting.acceptance.heap;

import atf.android.evidence.component.publication.ComponentReportPublication;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfUnitTest
public class ReportHeapProfileUnitTest {
    @Test void invalidProfileCouplingIsRejectedBeforeAnyChildStarts() throws Exception {
        var profile = (ObjectNode) new ObjectMapper().readTree("""
                {
                    "kind": "WHIST_REPORT_HEAP_QUALIFICATION",
                    "childHeapMiB": 32,
                    "baseline": {"comparisons":8,"valueCharacters":16,"capturedFailures":1,"mediaImages":2},
                    "profiles": [
                        {"name":"baseline","comparisons":8,"valueCharacters":16,"capturedFailures":1,"mediaImages":2},
                        {"name":"comparison-volume","comparisons":16,"valueCharacters":16,"capturedFailures":1,"mediaImages":2},
                        {"name":"body-volume","comparisons":8,"valueCharacters":32,"capturedFailures":1,"mediaImages":2},
                        {"name":"failure-density","comparisons":8,"valueCharacters":16,"capturedFailures":2,"mediaImages":2},
                        {"name":"capture-volume","comparisons":8,"valueCharacters":16,"capturedFailures":1,"mediaImages":4},
                        {"name":"combined-envelope","comparisons":16,"valueCharacters":32,"capturedFailures":2,"mediaImages":4}
                    ]
                }
                """);
        profile.put("maximumReportBytes", ComponentReportPublication.DEFAULT_MAX_BYTES);
        assertDoesNotThrow(() -> ReportHeapProfileAssertions.assertOrthogonalProfileMatrix(profile));

        int baselineComparisons = profile.path("baseline").path("comparisons").asInt();
        var bodyVolume = (ObjectNode) profile.path("profiles").get(2);
        bodyVolume.put("comparisons", baselineComparisons * 2);
        var failure = assertThrows(AssertionFailedError.class,
                () -> ReportHeapProfileAssertions.assertOrthogonalProfileMatrix(profile),
                "A profile may vary exactly one declared resource axis from the baseline");
        assertEquals(baselineComparisons, failure.getExpected().getValue());
        assertEquals(baselineComparisons * 2, failure.getActual().getValue());
    }
}
