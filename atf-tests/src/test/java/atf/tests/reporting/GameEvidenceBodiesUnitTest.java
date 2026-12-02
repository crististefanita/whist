package atf.tests.reporting;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@AtfUnitTest
class GameEvidenceBodiesUnitTest {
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
}
