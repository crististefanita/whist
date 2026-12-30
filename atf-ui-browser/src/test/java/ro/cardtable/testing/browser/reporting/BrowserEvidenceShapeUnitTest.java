package ro.cardtable.testing.browser.reporting;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
public class BrowserEvidenceShapeUnitTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test void knownOwnersUseTheirExistingReportSuites() {
        assertEquals("Browser components", BrowserEvidenceShape.suite("component"));
        assertEquals("Browser UI", BrowserEvidenceShape.suite("ui"));
        assertEquals("Android components", BrowserEvidenceShape.suite("android-component"));
        assertEquals("Android and Web comparison", BrowserEvidenceShape.suite("android-comparison"));
    }

    @Test void unknownOwnerCannotEnterPublication() {
        var refusal = assertThrows(IllegalArgumentException.class, () -> BrowserEvidenceShape.suite("unknown"));
        assertEquals("Unknown evidence layer: unknown", refusal.getMessage());
    }

    @Test void imageInventoryMayBeAbsentOrAnOriginalArray() {
        assertTrue(BrowserEvidenceShape.images(JSON.createObjectNode()).isMissingNode());
        var recorded = JSON.createObjectNode();
        var images = recorded.putArray("images");
        images.addObject().put("file", "board.png").put("title", "Captured board");
        assertSame(images, BrowserEvidenceShape.images(recorded));
    }

    @Test void nonArrayImageInventoryCannotEnterPublication() {
        var recorded = JSON.createObjectNode().put("images", "invalid");
        assertImageRefusal(recorded);
        recorded.putObject("images").put("file", "board.png");
        assertImageRefusal(recorded);
        recorded.putNull("images");
        assertImageRefusal(recorded);
    }

    private static void assertImageRefusal(com.fasterxml.jackson.databind.JsonNode recorded) {
        var refusal = assertThrows(IllegalArgumentException.class, () -> BrowserEvidenceShape.images(recorded));
        assertEquals("Captured images must be an array", refusal.getMessage());
    }
}
