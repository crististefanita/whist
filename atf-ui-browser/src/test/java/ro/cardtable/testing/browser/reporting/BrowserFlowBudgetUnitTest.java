package ro.cardtable.testing.browser.reporting;

import atf.android.evidence.flow.UiSanityPlan;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
public class BrowserFlowBudgetUnitTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final UiSanityPlan PLAN = new UiSanityPlan("UNIT-TABLE-BUDGET-V1",
            List.of("bidding", "before-human", "after-human", "manual-score", "auto-bidding", "auto-score", "return-control"),
            List.of("bidding", "before-human", "after-human", "auto-score"), List.of("notice"), List.of(1, 1), 4, 1);

    @Test void completePassingFlowMatchesTheDeclaredPlan() {
        assertDoesNotThrow(() -> BrowserFlowBudget.verify(passingFlow()));
    }

    @Test void extraHandExceedsTheDeclaredBudget() {
        var test = passingFlow();
        observed(test).withArray("rounds").addObject().put("hand", 3).put("cards", 1);
        assertRefusal(test, "E2E_HAND_BUDGET");
    }

    @Test void alteredDealBreaksTheExecutionSequence() {
        var test = passingFlow();
        ((ObjectNode) observed(test).withArray("rounds").get(1)).put("cards", 2);
        assertRefusal(test, "E2E_EXECUTION_SEQUENCE");
    }

    @Test void claimedCaptureCountMustMatchTheOriginalReferences() {
        var test = passingFlow();
        budget(test).put("normalCaptures", 1);
        assertRefusal(test, "E2E_CAPTURE_BUDGET");
    }

    @Test void passingFlowRequiresTheBudgetReceipt() {
        var test = passingFlow();
        observed(test).remove("flowBudget");
        var refusal = assertThrows(IllegalArgumentException.class, () -> BrowserFlowBudget.verify(test));
        assertTrue(refusal.getMessage().contains("flowBudget"));
    }

    @Test void captureCannotBeAssignedToAForeignStep() {
        var test = passingFlow();
        var image = (ObjectNode) test.withArray("steps").get(0).required("images").get(0);
        image.put("role", "foreign");
        assertRefusal(test, "E2E_CAPTURE_OWNERSHIP");
    }

    @Test void omittedFrameBreaksTheExecutionSequence() {
        var test = passingFlow();
        budget(test).withArray("frames").remove(3);
        assertRefusal(test, "E2E_EXECUTION_SEQUENCE");
    }

    private static ObjectNode passingFlow() {
        var test = JSON.createObjectNode().put("status", "PASS");
        var observed = test.putObject("observed");
        observed.putObject("profile").set("deals", JSON.valueToTree(PLAN.deals()));
        ArrayNode rounds = observed.putArray("rounds");
        rounds.addObject().put("hand", 1).put("cards", 1);
        rounds.addObject().put("hand", 2).put("cards", 1);
        var budget = observed.putObject("flowBudget").put("contract", "MINIMAL_TABLE_FLOW_V1").put("scenarioId", PLAN.id())
                .put("hands", 2).put("maximumHands", 2).put("normalCaptures", 4).put("failureCaptures", 0)
                .put("maximumNormalCaptures", 4);
        budget.set("plan", PLAN.specification());
        var frames = budget.putArray("frames");
        var steps = test.putArray("steps");
        for (String role : PLAN.steps()) {
            var frame = frames.addObject().put("id", role);
            var images = steps.addObject().put("id", "FLOW-" + role).putArray("images");
            if (PLAN.captureSteps().contains(role)) {
                String file = role + ".png";
                frame.put("capture", file);
                images.addObject().put("file", file).put("role", role);
            } else frame.putNull("capture");
        }
        return test;
    }

    private static ObjectNode observed(ObjectNode test) {
        return (ObjectNode) test.required("observed");
    }

    private static ObjectNode budget(ObjectNode test) {
        return (ObjectNode) observed(test).required("flowBudget");
    }

    private static void assertRefusal(ObjectNode test, String reason) {
        var refusal = assertThrows(IllegalArgumentException.class, () -> BrowserFlowBudget.verify(test));
        assertEquals(reason, refusal.getMessage());
    }
}
