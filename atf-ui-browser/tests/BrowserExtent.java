package ro.cardtable.testing.browser.reporting;

import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.evidence.ReportScreenshotPolicy;
import atf.reporting.evidence.profile.ReportEvidenceProfile;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.model.ReportField;
import atf.reporting.model.ReportObservation;
import atf.reporting.model.ReportScreenshot;
import atf.reporting.ui.UiExtentReportSession;
import atf.reporting.ui.model.AtfUiActionRecord;
import atf.reporting.ui.model.AtfUiEvidenceSource;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.HashSet;

import static ro.cardtable.testing.browser.reporting.BrowserEvidenceShape.display;
import static ro.cardtable.testing.browser.reporting.BrowserEvidenceShape.text;

/** Publishes recorded comparisons and scenario-owned captures using the pinned Reporting API. */
class BrowserExtent {
    record Check(JsonNode result, String layer, List<ReportScreenshot> captures, List<Step> steps) { }
    record Step(JsonNode input, List<AtfAssertion> assertions, List<ReportScreenshot> captures, AtfReportStatus status) { }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Evidence directory and new Extent path required");
        Path directory = Path.of(args[0]).toRealPath();
        Path report = Path.of(args[1]).toAbsolutePath().normalize();
        if (!report.getParent().equals(directory) || Files.exists(report)) {
            throw new IllegalArgumentException("Use a new report inside the evidence directory");
        }
        var mapper = new ObjectMapper();
        var checks = new ArrayList<Check>();
        readCases(mapper, directory, "browser-checks.json", "component", checks);
        readCases(mapper, directory, "browser-ui-checks.json", "ui", checks);
        Path parity = directory.resolve("whist-parity.json");
        if (Files.isRegularFile(parity)) checks.add(check(mapper.readTree(parity.toFile()), "component", directory));
        readCases(mapper, directory, "paired-android.json", "android-comparison", checks);
        if (checks.isEmpty()) throw new IllegalArgumentException("No recorded cases");
        var identities = new HashSet<String>();
        for (var check : checks) if (!identities.add(check.layer() + ":" + text(check.result(), "id")))
            throw new IllegalArgumentException("Duplicate recorded case identity");
        var profile = ReportEvidenceProfile.forScreenshotPolicy(ReportScreenshotPolicy.EACH_CHECKPOINT);
        // Keep standard comparison previews; original bodies must remain complete in their disclosures.
        var settings = new ReportingSettings(ReportingSettings.DEFAULT_ASSERTION_MAX_DISPLAY_CHARACTERS,
                ReportingSettings.DISABLE_BODY_DISPLAY_LIMIT);
        try (var session = new ExtentReportSession(report, settings)) {
            for (var check : checks) {
                var test = check.result();
                String title = test.required("name").asText();
                var status = AtfReportStatus.valueOf(test.required("status").asText());
                var raw = session.startScenario(BrowserEvidenceShape.suite(check.layer()), "Card Table", title,
                        List.of(check.layer(), "recorded-evidence"));
                try (var scenario = UiExtentReportSession.adaptScenario(raw, profile, title);
                     var phase = scenario.startPhase("TEST BODY")) {
                    phase.observation(new ReportObservation("Recorded inputs and identity", List.of(
                            new ReportField("Case ID", test.path("id").asText(title)),
                            new ReportField("Evidence layer", check.layer()),
                            new ReportField("Flow detail", check.steps().isEmpty() ? "Aggregate summary; no per-action trace was recorded" : "Ordered before/after checkpoints"),
                            new ReportField("Original outcome", status.name())), List.of(
                            body("Original expected", test.required("expected")),
                            body("Original observed", test.required("observed"))), List.of()));
                    if (check.steps().isEmpty()) phase.uiValidation("Recorded comparisons", "Captured test result", null,
                            List.of(new AtfAssertion(title, display(test.required("expected")),
                                    display(test.required("observed")), status == AtfReportStatus.PASS, status)), status);
                    int sequence = 0;
                    for (var step : check.steps()) publishStep(phase, step, ++sequence);
                    for (var capture : check.captures()) {
                        phase.uiValidationAsMedia(capture.title(), "Captured checkpoint", capture.base64Png(),
                                List.of(), List.of(), status);
                    }
                    phase.complete(status);
                    scenario.complete(status);
                }
            }
        }
        System.out.println(report);
    }

    private static void readCases(ObjectMapper mapper, Path directory, String file, String layer,
                                  List<Check> checks) throws Exception {
        Path source = directory.resolve(file);
        if (!Files.isRegularFile(source)) return;
        var cases = mapper.readTree(source.toFile());
        if (!cases.isArray() || cases.isEmpty()) throw new IllegalArgumentException("No cases in " + file);
        for (var result : cases) checks.add(check(result, layer, directory));
    }

    private static Check check(JsonNode test, String defaultLayer, Path directory) throws Exception {
        if (!test.isObject() || test.required("name").asText().isBlank())
            throw new IllegalArgumentException("Recorded case name is required");
        AtfReportStatus.valueOf(test.required("status").asText());
        text(test, "id");
        test.required("expected"); test.required("observed");
        if (test.path("id").asText().startsWith("MATCH-ANCHORS-"))
            BrowserFlowBudget.verify(test);
        String layer = test.path("layer").asText(defaultLayer);
        BrowserEvidenceShape.suite(layer);
        var steps = new ArrayList<Step>();
        var ids = new HashSet<String>();
        boolean passingCase = test.get("status").asText().equals("PASS");
        for (var step : BrowserEvidenceShape.steps(test)) {
            var admitted = BrowserEvidenceShape.checkStep(step, ids, passingCase);
            steps.add(new Step(step, admitted.assertions(), captures(step, directory), admitted.outcome()));
        }
        return new Check(test, layer, captures(test, directory), List.copyOf(steps));
    }

    private static void publishStep(UiExtentReportSession.UiPhase phase, Step step, int sequence) {
        var input = step.input();
        String name = input.get("id").asText() + " · " + input.get("name").asText();
        phase.observation(new ReportObservation(name + " — original before/after", List.of(),
                List.of(body("Before", input.get("before")), body("After", input.get("after"))), List.of()));
        var action = new AtfUiActionRecord(sequence, input.get("action").asText(), input.get("url").asText(),
                "Observe the recorded before/after comparison", "Captured state transition", input.get("durationMillis").longValue(), step.status(),
                AtfUiEvidenceSource.valueOf(input.get("source").asText()));
        phase.step(AtfGherkinKeyword.valueOf(input.get("keyword").asText()), name, input.get("url").asText(), "",
                step.assertions(), List.of(action), step.status());
        for (var capture : step.captures()) phase.uiValidationAsMedia(capture.title(), name, capture.base64Png(),
                List.of(), List.of(), step.status());
    }

    private static List<ReportScreenshot> captures(JsonNode test, Path directory) throws Exception {
        var captures = new ArrayList<ReportScreenshot>();
        for (var image : BrowserEvidenceShape.images(test)) {
            Path png = directory.resolve(image.required("file").asText()).toRealPath();
            if (!png.getParent().equals(directory)) throw new IllegalArgumentException("Image escaped evidence root");
            String payload = Base64.getEncoder().encodeToString(Files.readAllBytes(png));
            if (!ReportScreenshot.hasPngSignature(payload)) throw new IllegalArgumentException("Invalid PNG: " + png.getFileName());
            captures.add(new ReportScreenshot(image.required("title").asText(), payload));
        }
        return List.copyOf(captures);
    }

    private static ReportObservation.Body body(String label, JsonNode value) {
        return new ReportObservation.Body(label, display(value), value.isTextual()
                ? ReportObservation.Format.TEXT : ReportObservation.Format.JSON);
    }
}
