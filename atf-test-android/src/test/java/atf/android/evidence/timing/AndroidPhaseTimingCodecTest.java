package atf.android.evidence.timing;

import atf.testkit.AtfUnitTest;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@AtfUnitTest
class AndroidPhaseTimingCodecTest {
    @Test void roundTripRetainsOriginalOffsetsAndAllEvidenceAxes() {
        var source = new AndroidPhaseTiming("flow", "TEST BODY", 1,
                List.of(new AndroidPhaseTiming.Interval(1_000_000_000L, 5_000_000_000L, 200_000_000L, 100_000_000L)), true);
        var properties = new Properties(); AndroidPhaseTimingCodec.write(properties, "phase.1.timing", source);
        var actual = AndroidPhaseTimingCodec.read(properties, "phase.1.timing", "flow", "TEST BODY", 1).orElseThrow();
        assertEquals(source, actual);
        assertEquals(3_700_000_000L, actual.executionNanos());
        assertTrue(actual.partial());
    }

    @ParameterizedTest
    @ValueSource(strings = {"flowId", "phaseName", "ordinal", "schema", "state", "intervalCount", "interval.0.endedNanos", "interval.0.captureNanos"})
    void missingDeclaredScalarIsNeverTreatedAsLegacyTiming(String field) {
        var properties = recorded();
        String key = "phase.0.timing." + field;
        properties.remove(key);
        var refusal = assertThrows(IllegalArgumentException.class,
                () -> AndroidPhaseTimingCodec.read(properties, "phase.0.timing", "flow", "SETUP", 0));
        assertEquals("Missing Android timing field: " + key, refusal.getMessage());
    }

    @ParameterizedTest
    @CsvSource({"flowId,unrelated-flow", "phaseName,TEST BODY", "ordinal,1"})
    void timingIdentityMustMatchEachDeclaredOwnerField(String field, String foreignValue) {
        var properties = recorded();
        properties.setProperty("phase.0.timing." + field, foreignValue);
        var refusal = assertThrows(IllegalArgumentException.class,
                () -> AndroidPhaseTimingCodec.read(properties, "phase.0.timing", "flow", "SETUP", 0));
        assertEquals("Android phase timing owner/schema mismatch: phase.0.timing", refusal.getMessage());
    }

    @Test void timingCannotClaimAnotherPhaseInTheSameCapturedFlow() {
        var properties = recorded();
        var setup = AndroidPhaseTimingCodec.read(properties, "phase.0.timing", "flow", "SETUP", 0).orElseThrow();
        var body = new AndroidPhaseTiming("flow", "TEST BODY", 1,
                List.of(new AndroidPhaseTiming.Interval(100, 200, 30, 10)), false);
        AndroidPhaseTimingCodec.write(properties, "phase.1.timing", body);
        assertEquals(body, AndroidPhaseTimingCodec.read(properties, "phase.1.timing", "flow", "TEST BODY", 1).orElseThrow());

        properties.setProperty("phase.1.timing.phaseName", "SETUP");

        var refusal = assertThrows(IllegalArgumentException.class,
                () -> AndroidPhaseTimingCodec.read(properties, "phase.1.timing", "flow", "TEST BODY", 1));
        assertEquals("Android phase timing owner/schema mismatch: phase.1.timing", refusal.getMessage());
        assertEquals(setup, AndroidPhaseTimingCodec.read(properties, "phase.0.timing", "flow", "SETUP", 0).orElseThrow());
    }

    @Test void impossibleIntervalsAndOverBudgetEvidenceAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new AndroidPhaseTiming.Interval(10, 9, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new AndroidPhaseTiming.Interval(0, 10, 8, 3));
        var properties = recorded(); properties.setProperty("phase.0.timing.interval.0.captureNanos", "-1");
        assertThrows(IllegalArgumentException.class, () -> AndroidPhaseTimingCodec.read(properties, "phase.0.timing", "flow", "SETUP", 0));
    }

    @Test void absentLegacyRemainsUnavailableAndUnfinishedCaptureCannotClaimCompletion() {
        var properties = new Properties();
        assertTrue(AndroidPhaseTimingCodec.read(properties, "phase.0.timing", "flow", "SETUP", 0).isEmpty());
        AndroidPhaseTimingCodec.running(properties, "phase.0.timing", "flow", "SETUP", 0);
        assertThrows(IllegalArgumentException.class, () -> AndroidPhaseTimingCodec.read(properties, "phase.0.timing", "flow", "SETUP", 0));
    }

    private static Properties recorded() {
        var properties = new Properties();
        AndroidPhaseTimingCodec.write(properties, "phase.0.timing", new AndroidPhaseTiming("flow", "SETUP", 0,
                List.of(new AndroidPhaseTiming.Interval(0, 100, 20, 10)), false));
        return properties;
    }
}
