package atf.tests.learning;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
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
                () -> EvidencePolicyYaml.parse(document("unknown: 1")));
        assertTrue(unknown.getMessage().contains("Missing or unknown evidence policy settings"));
        assertTrue(unknown.getMessage().contains("unknown"));

        var repeated = assertThrows(JsonParseException.class,
                () -> EvidencePolicyYaml.parse(document("rowsPerGroup: 2\nrowsPerGroup: 3")));
        assertTrue(repeated.getOriginalMessage().contains("Duplicate field 'rowsPerGroup'"));
    }

    @Test void strictYamlRejectsInvalidModesRangesTypesAndTrailingDocuments() throws IOException {
        assertEquals(EvidencePolicy.DetailLevel.AUTO, EvidencePolicyYaml.parse(document("")).detailLevel());
        var invalidMode = assertThrows(IllegalArgumentException.class,
                () -> EvidencePolicyYaml.parse(bytes(POLICY.replace("AUTO", "auto"))));
        assertTrue(invalidMode.getMessage().contains("auto"));

        for (String invalid : List.of("0", "-1", "2147483648", "true")) {
            var failure = assertThrows(IllegalArgumentException.class,
                    () -> EvidencePolicyYaml.parse(bytes(POLICY.replace(
                            "maxDetailedInvocations: 3", "maxDetailedInvocations: " + invalid))), invalid);
            assertEquals("Positive 32-bit integer required: maxDetailedInvocations", failure.getMessage());
        }

        var repeated = assertThrows(JsonParseException.class,
                () -> EvidencePolicyYaml.parse(document("detailLevel: FULL")));
        assertTrue(repeated.getOriginalMessage().contains("Duplicate field 'detailLevel'"));

        var trailing = assertThrows(MismatchedInputException.class,
                () -> EvidencePolicyYaml.parse(document("---\ndetailLevel: FULL")));
        assertTrue(trailing.getOriginalMessage().contains("Trailing token"));
    }

    @Test void capturedPolicyRetainsModeAfterParserInputIsOverwritten() throws IOException {
        byte[] source = bytes(POLICY.replace("AUTO", "FULL"));
        var captured = EvidencePolicyYaml.parse(source);
        Arrays.fill(source, (byte) ' ');
        var malformed = bytes("broken: true\n");
        System.arraycopy(malformed, 0, source, 0, malformed.length);

        assertThrows(IllegalArgumentException.class, () -> EvidencePolicyYaml.parse(source));
        assertEquals(EvidencePolicy.DetailLevel.FULL, captured.detailLevel());
    }

    private static void assertInvalidLimit(String key, String value) {
        var failure = assertThrows(IllegalArgumentException.class,
                () -> EvidencePolicyYaml.parse(document(key + ": " + value)));
        assertEquals("Positive 32-bit integer required: " + key, failure.getMessage());
    }

    private static byte[] document(String extensions) {
        return bytes(POLICY + extensions + "\n");
    }

    private static byte[] bytes(String yaml) {
        return yaml.getBytes(StandardCharsets.UTF_8);
    }
}
