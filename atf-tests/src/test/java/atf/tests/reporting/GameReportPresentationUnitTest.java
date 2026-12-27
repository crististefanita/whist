package atf.tests.reporting;

import atf.reporting.configuration.ReportingSettings;
import atf.reporting.model.ReportField;
import atf.reporting.model.ReportObservation;
import atf.testkit.AtfUnitTest;
import atf.tests.learning.EvidencePolicy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
class GameReportPresentationUnitTest {
    @Test void typedSettingsRejectUnlimitedBodyOrBelowMinimumAssertionWidth() {
        var evidence = new EvidencePolicy(EvidencePolicy.DetailLevel.AUTO, 2, 2, 100, 1, 100);
        assertThrows(IllegalArgumentException.class, () -> GameReportConfiguration.from(evidence,
                new ReportingSettings(240, 0)));
        assertThrows(IllegalArgumentException.class, () -> GameReportConfiguration.from(evidence,
                new ReportingSettings(239, 100)));
    }

    @Test void optionalBudgetHasExactBoundaryAndNeverUsesRawSensitiveValues() {
        for (var mode : EvidencePolicy.DetailLevel.values()) for (int length : new int[] { 7, 8, 9 }) {
            var p = new GameReportPresentation(new GameReportPolicy(mode, 2, 2, 512, 1, 8));
            var evidence = observation("x".repeat(length));
            if (mode == EvidencePolicy.DetailLevel.FULL && length > 8)
                assertThrows(IllegalArgumentException.class, () -> p.retainOptional(evidence));
            else assertEquals(mode != EvidencePolicy.DetailLevel.SUMMARY && length <= 8, p.retainOptional(evidence));
            assertEquals(length, p.originalCharacters);
        }
        var p = new GameReportPresentation(new GameReportPolicy(EvidencePolicy.DetailLevel.AUTO, 2, 2, 512, 1, 14));
        var secret = new ReportObservation("secret", List.of(
                new ReportField("password", "sensitive-value-that-must-never-be-counted-as-retained")),
                List.of(), List.of());
        assertTrue(p.retainOptional(secret));
        assertEquals(14, p.retainedCharacters);
    }

    private static ReportObservation observation(String value) {
        return new ReportObservation("optional", List.of(new ReportField("note", value)),
                List.of(), List.of());
    }
}
