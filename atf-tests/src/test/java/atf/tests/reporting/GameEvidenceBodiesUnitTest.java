package atf.tests.reporting;

import atf.reporting.model.ReportObservation;
import atf.reporting.security.SensitiveDataRedactor;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class GameEvidenceBodiesUnitTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test
    void mergedArrayRetainsOrderAndDetachesNestedInputValues() throws IOException {
        var json = new ObjectMapper();
        var left = json.createArrayNode();
        var leftScores = left.addObject().put("seat", "left").putArray("scores").add(7);
        var right = json.createArrayNode();
        var rightScores = right.addObject().put("seat", "right").putArray("scores").add(19);

        var merged = GameEvidenceBodies.merge(left, right);
        assertEquals(json.readTree("""
                [{"seat":"left","scores":[7]},{"seat":"right","scores":[19]}]
                """), merged, "The merged array preserves left-to-right evidence order");

        leftScores.add(8);
        rightScores.add(20);
        assertEquals(json.readTree("[7]"), merged.get(0).path("scores"), "Later edits to the left input preserve the merge");
        assertEquals(json.readTree("[19]"), merged.get(1).path("scores"), "Later edits to the right input preserve the merge");

        assertInstanceOf(ArrayNode.class, merged.get(0).path("scores")).add(9);
        assertInstanceOf(ArrayNode.class, merged.get(1).path("scores")).add(21);
        assertEquals(json.readTree("[7,8]"), leftScores, "Edits to the merge preserve the left input");
        assertEquals(json.readTree("[19,20]"), rightScores, "Edits to the merge preserve the right input");
    }

    @Test void exactTextBoundariesRetainEveryCharacterAndUnicodeScalar() {
        for (int length : new int[] { 15, 16, 17 }) {
            String original = "x".repeat(length) + "\r\n♠😀last & &#13;";
            var parts = GameEvidenceBodies.prepare(body(original, ReportObservation.Format.TEXT), 16, new SensitiveDataRedactor());
            assertEquals(original, parts.stream().map(ReportObservation.Body::text).reduce("", String::concat));
            assertTrue(parts.stream().allMatch(p -> p.text().length() <= 16));
            assertTrue(parts.stream().noneMatch(p -> !p.text().isEmpty() && Character.isHighSurrogate(p.text().charAt(p.text().length() - 1))));
        }
    }

    @Test void jsonFragmentsRemainWholeTypedDocumentsWithEveryOrderedArrayValue() throws Exception {
        var expected = JSON.createObjectNode();
        expected.put("integer", "9007199254740993");
        var values = expected.putObject("game").putArray("scores");
        for (int index = 0; index < 31; index++) values.add(-index);
        int limit = 100;
        var parts = GameEvidenceBodies.prepare(body(expected.toString(), ReportObservation.Format.JSON), limit, new SensitiveDataRedactor());

        assertTrue(parts.size() > 1, "The budget forces the scores to be split across complete documents");
        JsonNode combined = JSON.createObjectNode();
        for (var part : parts) {
            assertTrue(part.text().length() <= limit, "Each native JSON fragment respects the budget");
            combined = GameEvidenceBodies.merge(combined, JSON.readTree(part.text()));
        }
        assertEquals(expected, combined, "Merging the fragments preserves the input document and score order");
        assertEquals(-30, combined.at("/game/scores/30").asInt(), "The final score remains at the original position");
    }

    @Test void anIndivisibleJsonValueIsRefusedInsteadOfPublishingHalfJsonOrAnExternalEscape() {
        assertThrows(IllegalArgumentException.class, () -> GameEvidenceBodies.prepare(
                body("{\"state\":\"" + "x".repeat(600) + "\"}", ReportObservation.Format.JSON), 100, new SensitiveDataRedactor()));
    }

    @Test void emptyContainersCannotDisappearWhenTheBudgetIsTooSmall() {
        for (String value : List.of("{}", "[]")) assertThrows(IllegalArgumentException.class,
                () -> GameEvidenceBodies.prepare(body(value, ReportObservation.Format.JSON), 1, new SensitiveDataRedactor()));
    }

    @Test void secretsAreRedactedBeforeSplittingAndBudgeting() {
        var parts = GameEvidenceBodies.prepare(body("{\"password\":\"keep-secret-out\",\"value\":-7}", ReportObservation.Format.JSON),
                100, new SensitiveDataRedactor());
        assertFalse(parts.toString().contains("keep-secret-out"));
        assertTrue(parts.toString().contains("***REDACTED***"));
    }

    @Test void nativeNumericSpellingsSurviveWholeAndFragmentedJsonBodies() {
        String value="{\"negative\":-0,\"decimal\":9007199254740993.0100,\"exponent\":1E+400,\"values\":["
                +java.util.stream.IntStream.range(0,31).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","))+"]}";
        for(int limit:List.of(4096,128)){
            var parts=GameEvidenceBodies.prepare(body(value,ReportObservation.Format.JSON),limit,new SensitiveDataRedactor());
            String serialized=parts.stream().map(ReportObservation.Body::text).reduce("",String::concat);
            assertTrue(serialized.contains("9007199254740993.0100"));assertTrue(serialized.contains("1E+400"));
            assertTrue(java.util.regex.Pattern.compile("\\\"negative\\\"\\s*:\\s*-0(?:\\s|,|})").matcher(serialized).find());
            assertTrue(parts.stream().allMatch(part->part.text().length()<=limit));
            assertEquals(limit==128,parts.size()>1);
        }
    }

    @Test void ambiguousJsonAndConflictingFragmentsAreRejected() throws Exception {
        var invalid = List.of("{\"n\":1,\"n\":2}", "{} {}", " ");
        String first = "{\"game\":{\"round\":1}}";
        String second = "{\"game\":{\"round\":2}}";
        for (String value : invalid) {
            assertThrows(IllegalArgumentException.class,
                    () -> GameEvidenceBodies.prepare(body(value, ReportObservation.Format.JSON), 512, new SensitiveDataRedactor()));
        }
        var left = JSON.readTree(first);
        var right = JSON.readTree(second);
        var error = assertThrows(IllegalArgumentException.class, () -> GameEvidenceBodies.merge(left, right));
        assertEquals("Conflicting JSON evidence fragments", error.getMessage());
    }

    private static ReportObservation.Body body(String value, ReportObservation.Format format) {
        return new ReportObservation.Body("Captured state", value, format);
    }
}
