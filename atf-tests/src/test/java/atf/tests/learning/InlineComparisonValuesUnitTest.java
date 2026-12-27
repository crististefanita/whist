package atf.tests.learning;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
