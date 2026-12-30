package ro.cardtable.testing.browser.reporting;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.HashSet;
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

    @Test void emptyStepAssertionsCannotEnterPublication() {
        var step = recordedStep();
        step.putArray("assertions");
        assertStepRefusal(step, "Each step requires captured assertions");
    }

    @Test void missingBeforeStateCannotEnterPublication() {
        var step = recordedStep();
        step.remove("before");
        assertTrue(rejectStep(step).getMessage().contains("before"));
    }

    @Test void nullBeforeStateCannotEnterPublication() {
        var step = recordedStep();
        step.putNull("before");
        assertTrue(rejectStep(step).getMessage().contains("NullNode"));
    }

    @Test void duplicateStepIdsCannotEnterPublication() {
        var step = recordedStep();
        var ids = new HashSet<String>();
        BrowserEvidenceShape.checkStep(step, ids, true);
        var duplicate = assertThrows(IllegalArgumentException.class,
                () -> BrowserEvidenceShape.checkStep(step.deepCopy(), ids, true));
        assertEquals("Duplicate step ID", duplicate.getMessage());
    }

    @Test void stepAssertionVerdictsMustBeBoolean() {
        var step = recordedStep();
        firstAssertion(step).put("passed", "true");
        assertStepRefusal(step, "Assertion verdict must be Boolean");
    }

    @Test void stepOutcomeMustMatchItsAssertions() {
        var step = recordedStep();
        step.put("status", "FAIL");
        assertStepRefusal(step, "Step outcome contradicts assertions");
    }

    @Test void passingCaseCannotContainAFailedStep() {
        var step = recordedStep();
        firstAssertion(step).put("passed", false);
        step.put("status", "FAIL");
        assertStepRefusal(step, "Passing case contains a failed step");
    }

    @Test void negativeObservedDurationCannotEnterPublication() {
        var step = recordedStep();
        step.put("durationMillis", -1);
        assertStepRefusal(step, "Observed step duration is required");
    }

    private static ObjectNode recordedStep() {
        var step = JSON.createObjectNode().put("id", "DEPOSIT-1").put("name", "Human deposits a card")
                .put("action", "Click the legal card").put("url", "https://example.invalid/whist/")
                .put("keyword", "WHEN").put("source", "ACTION").put("durationMillis", 37).put("status", "PASS");
        step.putObject("before").put("identity", "before");
        step.putObject("after").put("identity", "after");
        step.putArray("assertions").addObject().put("name", "Frame is stable")
                .put("expected", "Same anchors").put("observed", "Same anchors").put("passed", true);
        return step;
    }

    private static ObjectNode firstAssertion(ObjectNode step) {
        return (ObjectNode) step.withArray("assertions").get(0);
    }

    private static IllegalArgumentException rejectStep(ObjectNode step) {
        return assertThrows(IllegalArgumentException.class,
                () -> BrowserEvidenceShape.checkStep(step, new HashSet<>(), true));
    }

    private static void assertStepRefusal(ObjectNode step, String diagnostic) {
        assertEquals(diagnostic, rejectStep(step).getMessage());
    }

    private static void assertImageRefusal(JsonNode recorded) {
        var refusal = assertThrows(IllegalArgumentException.class, () -> BrowserEvidenceShape.images(recorded));
        assertEquals("Captured images must be an array", refusal.getMessage());
    }
}
