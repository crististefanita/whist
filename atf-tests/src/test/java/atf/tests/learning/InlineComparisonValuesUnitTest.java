package atf.tests.learning;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
public class InlineComparisonValuesUnitTest {
    @Test void localInterningPreservesDifferentLongValuesWithoutUsingTheirVerdict() {
        var checkpoint = new ObjectMapper().createObjectNode();
        checkpoint.putObject("context").put("scores", "a".repeat(500));
        var rows = checkpoint.putArray("comparisons");
        rows.addObject()
                .put("name", "Different after preview")
                .put("expected", "a".repeat(500))
                .put("actual", "a".repeat(499) + "b")
                .put("passed", false);
        rows.addObject()
                .put("name", "Same payload")
                .put("expected", "a".repeat(500))
                .put("actual", "a".repeat(500))
                .put("passed", true);

        var encoded = InlineComparisonValues.encode(checkpoint);
        assertEquals(1, encoded.path("values").size());
        assertEquals(rows, InlineComparisonValues.decode(encoded, checkpoint.path("context")));

        ((ObjectNode) encoded.path("rows").get(0).path("actual")).put("valueRef", "missing");
        assertThrows(IllegalArgumentException.class,
                () -> InlineComparisonValues.decode(encoded, checkpoint.path("context")));
    }

    @Test void shortJsonStaysInlineAndBoundedTextAndJsonDecodeWithoutLosingTheirTypes() {
        var json = new ObjectMapper();
        var checkpoint = json.createObjectNode();
        var context = checkpoint.putObject("context");
        var rows = checkpoint.putArray("comparisons");
        var shortJson = json.valueToTree(List.of(1, 2, 3));
        var shortRow = rows.addObject().put("name", "Short JSON").put("passed", true);
        shortRow.set("expected", shortJson);
        shortRow.set("actual", shortJson.deepCopy());

        String text = "z".repeat(600);
        var longText = rows.addObject().put("name", "Long text").put("passed", false)
                .put("expected", text + "41").put("actual", text + "42");
        var longJson = json.valueToTree(Collections.nCopies(12, Map.of("seat", 0, "total", -12, "contract", 3)));
        context.set("orderedScores", longJson);
        var longRow = rows.addObject().put("name", "Long JSON").put("passed", true);
        longRow.set("expected", longJson);
        longRow.set("actual", longJson.deepCopy());

        assertFalse(InlineComparisonValues.bounded(shortRow));
        assertTrue(InlineComparisonValues.bounded(longText));
        assertTrue(InlineComparisonValues.bounded(longRow));
        var encoded = InlineComparisonValues.encode(checkpoint);
        assertEquals(2, encoded.path("rows").size());
        assertEquals("/orderedScores", encoded.path("rows").get(1).path("actual").path("contextPointer").asText());
        assertEquals(json.createArrayNode().add(longText).add(longRow), InlineComparisonValues.decode(encoded, context));
    }
}
