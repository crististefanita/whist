package ro.cardtable.testing.browser.reporting;

import atf.android.evidence.flow.UiSanityPlan;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;

/** Verifies the hand, step and capture declarations in a recorded browser report case. */
final class BrowserFlowBudget {
    private BrowserFlowBudget() { }

    static void verify(JsonNode test) throws IOException {
        var observed = test.required("observed");
        var rounds = observed.required("rounds");
        var deals = observed.required("profile").required("deals");
        var budget = observed.required("flowBudget");
        var plan = UiSanityPlan.parse(budget.required("plan").toString());
        boolean completed = test.required("status").asText().equals("PASS");
        if (!rounds.isArray() || rounds.size() > plan.deals().size() || !deals.equals(plan.specification().get("deals"))
                || (completed && rounds.size() != plan.deals().size())
                || !budget.path("contract").asText().equals("MINIMAL_TABLE_FLOW_V1")
                || !budget.path("scenarioId").asText().equals(plan.id())
                || budget.path("hands").asInt(-1) != rounds.size() || budget.path("maximumHands").asInt(-1) != 2
                || budget.path("maximumNormalCaptures").asInt(-1) != plan.maximumNormalCaptures())
            throw new IllegalArgumentException("E2E_HAND_BUDGET");
        for (int i = 0; i < rounds.size(); i++) {
            var round = rounds.get(i);
            if (!round.path("hand").isIntegralNumber() || round.path("hand").asInt() != i + 1
                    || !deals.get(i).isIntegralNumber() || deals.get(i).asInt() <= 0
                    || !round.path("cards").equals(deals.get(i)))
                throw new IllegalArgumentException("E2E_EXECUTION_SEQUENCE");
        }
        var images = new ArrayList<JsonNode>();
        test.path("images").forEach(images::add);
        test.path("steps").forEach(step -> step.path("images").forEach(images::add));
        var files = new HashSet<String>();
        for (var image : images) if (!files.add(image.path("file").asText()))
            throw new IllegalArgumentException("E2E_CAPTURE_BUDGET");
        var frames = new ArrayList<UiSanityPlan.Frame>();
        if (!budget.required("frames").isArray()) throw new IllegalArgumentException("E2E_EXECUTION_SEQUENCE");
        for (var frame : budget.get("frames")) frames.add(new UiSanityPlan.Frame(text(frame, "id"),
                frame.path("capture").isNull() ? null : text(frame, "capture")));
        plan.verify(frames, completed);
        var declaredRoles = frames.stream().map(UiSanityPlan.Frame::id).filter(plan.steps()::contains).toList();
        var publishedRoles = new ArrayList<String>();
        for (var step : test.path("steps")) if (step.path("id").asText().startsWith("FLOW-"))
            publishedRoles.add(step.get("id").asText().substring(5));
        if (!declaredRoles.equals(publishedRoles)) throw new IllegalArgumentException("E2E_EXECUTION_SEQUENCE");
        var frameFiles = new HashSet<String>();
        for (var frame : frames) if (frame.capture() != null) frameFiles.add(frame.capture());
        if (!files.equals(frameFiles)) throw new IllegalArgumentException("E2E_CAPTURE_OWNERSHIP");
        for (var image : images) if (frames.stream().noneMatch(f -> image.path("file").asText().equals(f.capture())
                && image.path("role").asText().equals(f.id()))) throw new IllegalArgumentException("E2E_CAPTURE_OWNERSHIP");
        long failures = frames.stream().filter(f -> f.id().equals("failure") && f.capture() != null).count();
        if (budget.path("normalCaptures").asInt(-1) != images.size() - failures
                || budget.path("failureCaptures").asInt(-1) != failures)
            throw new IllegalArgumentException("E2E_CAPTURE_BUDGET");
    }

    private static String text(JsonNode input, String field) {
        var value = input.required(field);
        if (!value.isTextual() || value.asText().isBlank()) throw new IllegalArgumentException("Nonempty text required: " + field);
        return value.asText();
    }
}
