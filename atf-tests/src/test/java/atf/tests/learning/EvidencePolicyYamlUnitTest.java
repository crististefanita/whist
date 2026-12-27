package atf.tests.learning;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.core.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
public class EvidencePolicyYamlUnitTest {
    private static final String POLICY = """
            detailLevel: AUTO
            maxDetailedInvocations: 3
            maxDetailedComparisons: 11
            maxDetailedContextCharacters: 120
            passingExamplesPerFamily: 2
            optionalContextBudgetCharacters: 90
            """;

    @Test void configuredPresentationLimitsAreCapturedTogether() throws IOException {
        var policy = EvidencePolicyYaml.parse(document("""
                rowsPerGroup: 7
                fieldsPerGroup: 5
                optionalMaxItems: 9
                """));

        assertEquals(7, policy.rowsPerGroup());
        assertEquals(5, policy.fieldsPerGroup());
        assertEquals(9, policy.optionalMaxItems());
    }

    @Test void zeroAndNegativePresentationLimitsAreRejected() {
        assertInvalidLimit("rowsPerGroup", "0");
        assertInvalidLimit("fieldsPerGroup", "-1");
    }

    @Test void fractionalAndOverflowingItemLimitsAreRejected() {
        assertInvalidLimit("optionalMaxItems", "1.5");
        assertInvalidLimit("optionalMaxItems", "2147483648");
    }

    @Test void unknownAndRepeatedSettingsAreRejected() {
        var unknown = assertThrows(IllegalArgumentException.class,
                () -> EvidencePolicyYaml.parse(document("unknown: 3")));
        assertTrue(unknown.getMessage().contains("Missing or unknown evidence policy settings"));
        assertTrue(unknown.getMessage().contains("unknown"));

        var repeated = assertThrows(JsonParseException.class,
                () -> EvidencePolicyYaml.parse(document("rowsPerGroup: 2\nrowsPerGroup: 3")));
        assertTrue(repeated.getOriginalMessage().contains("Duplicate field 'rowsPerGroup'"));
    }

    private static void assertInvalidLimit(String key, String value) {
        var failure = assertThrows(IllegalArgumentException.class,
                () -> EvidencePolicyYaml.parse(document(key + ": " + value)));
        assertEquals("Positive 32-bit integer required: " + key, failure.getMessage());
    }

    private static byte[] document(String extensions) {
        return (POLICY + extensions + "\n").getBytes(StandardCharsets.UTF_8);
    }
}
