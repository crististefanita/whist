package atf.tests.reporting.browser;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.tests.reporting.GameReportAudit;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest
public class BrowserExtentPublicationComponentTest {
    @RegisterExtension static final GameReportAudit AUDIT = new GameReportAudit();
    private static URLClassLoader publisher;
    @TempDir Path root;
    @BeforeAll static void compilePublisher(@TempDir Path classes) throws Exception { publisher = BrowserReportFixture.compile(classes); }

    @AfterAll static void closePublisher() throws Exception { if (publisher != null) publisher.close(); }

    @Test void standardOverviewKeepsEnglishNarrativeAndScenarioOwnedCaptures(ComponentInputs inputs) throws Exception {
        BrowserReportFixture.write(root);
        inputs.add("Publisher fixture", "Three synthetic cases: PASS and FAIL, three distinct PNGs, long text and JSON with a large integer.");
        BrowserReportFixture.publish(publisher, root);
        String html = Files.readString(root.resolve("report.html"));
        Document doc = Jsoup.parse(html);
        Element overview = doc.selectFirst("#dashboard-view");
        assertNotNull(overview, "Standard Overview remains available");
        assertTrue(overview.children().first().hasClass("row"), "Overview begins with the native summary cards");
        assertTrue(overview.text().contains("Started"), "Native Overview keeps English summary captions");
        assertEquals(0, overview.select("#atf-ui-evidence, img, a[href^=data:image]").size(), "No custom capture gallery in Overview");
        assertFalse(overview.text().contains("First captured frame") || overview.text().contains("Last captured frame"),
                "Capture captions belong to their tests, independently of native Overview disclosures");
        assertFalse(html.contains("Playwright exploratory evidence"), "The global exploratory gallery is not injected");
        assertTrue(doc.text().contains("Browser components"), "Browser suite is named in English");
        assertTrue(doc.text().contains("Android components"), "Native consumer evidence has its own English suite");
        assertTrue(doc.text().contains("Recorded comparisons"), "Comparison phase is named in English");
        assertFalse(html.contains("Rezultatul verificării") || html.contains("Componente browser") || html.contains("Comparație cu Android"),
                "Publisher narration does not use the previous Romanian labels");
        Element first = scenario(doc, BrowserReportFixture.FIRST), last = scenario(doc, BrowserReportFixture.LAST);
        String a = BrowserReportFixture.payload(root.resolve("first.png")), b = BrowserReportFixture.payload(root.resolve("second.png")), c = BrowserReportFixture.payload(root.resolve("last.png"));
        assertTrue(first.outerHtml().contains(a) && first.outerHtml().contains(b), "Both frames stay in their original case");
        assertFalse(first.outerHtml().contains(c), "Another case's frame cannot be assigned to the first case");
        assertTrue(last.outerHtml().contains(c), "The final case retains its own frame");
        assertFalse(last.outerHtml().contains(a), "The final case does not inherit the first capture");
        assertTrue(last.text().contains("EXPECTED_FINAL_♠") && last.text().contains("OBSERVED_FINAL_♥"), "Long expected and observed values remain complete");
        assertTrue(last.text().contains("Mâna următoare"), "English report narration preserves original Romanian application evidence");
        var structured = new atf.tests.reporting.GameReportTextAudit(scenario(doc, BrowserReportFixture.LARGE_CASE).outerHtml());
        assertTrue(structured.contains(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(BrowserReportFixture.LARGE)),
                "Structured input beyond 12000 characters retains the final scalar and exact large integer");
        assertTrue(last.outerHtml().contains("fail"), "A failed recorded comparison retains its outcome");
        assertEquals(0, doc.select("img[src]:not([src^=data:]), a[data-img]:not([data-img^=data:])").size(), "Captures need no external files");
    }

    @Test void capturePreflightRejectsMissingExternalAndInvalidImages(ComponentInputs inputs) throws Exception {
        inputs.add("Negative controls",
                "A missing late capture, an existing PNG outside the evidence directory, and invalid local PNG bytes.");

        Path missing = root.resolve("missing-late-capture");
        BrowserReportFixture.write(missing);
        Files.delete(missing.resolve("last.png"));
        var absent = assertThrows(NoSuchFileException.class, () -> BrowserReportFixture.publish(publisher, missing));
        assertEquals("last.png", Path.of(absent.getFile()).getFileName().toString());
        assertFalse(Files.exists(missing.resolve("report.html")), "A missing late capture cannot leave a partial report");

        Path outside = root.resolve("external-capture");
        BrowserReportFixture.write(outside);
        Files.copy(outside.resolve("first.png"), root.resolve("outside.png"));
        BrowserReportFixture.change(outside, "image", "../outside.png");
        var escaped = assertThrows(IllegalArgumentException.class, () -> BrowserReportFixture.publish(publisher, outside));
        assertEquals("Image escaped evidence root", escaped.getMessage());
        assertFalse(Files.exists(outside.resolve("report.html")), "An external capture cannot leave a partial report");

        Path invalid = root.resolve("invalid-png");
        BrowserReportFixture.write(invalid);
        Files.writeString(invalid.resolve("first.png"), "not a PNG");
        var badPng = assertThrows(IllegalArgumentException.class, () -> BrowserReportFixture.publish(publisher, invalid));
        assertEquals("Invalid PNG: first.png", badPng.getMessage());
        assertFalse(Files.exists(invalid.resolve("report.html")), "Invalid image bytes cannot leave a partial report");
    }

    @Test void orderedStepsKeepEachActionBeforeAfterAndAssertionsInTheirOriginalOwner(ComponentInputs inputs) throws Exception {
        var ordered = BrowserReportFixture.steps(root);
        var paired = BrowserReportFixture.sanity(root, ordered);
        BrowserReportFixture.writeSteps(root, ordered, paired);
        inputs.add("Ordered flow fixture", "Two deposits with distinct actions, observations, assertions and original frames.");
        inputs.add("Synthetic paired scenario", paired.get("observed").toString());
        BrowserReportFixture.publish(publisher, root);

        Document report = Jsoup.parse(Files.readString(root.resolve("report.html")));
        var orderedFlow = scenario(report, ordered.path("name").asText());
        var pairedFlow = scenario(report, paired.path("name").asText());
        assertFalse(orderedFlow.text().contains(paired.path("steps").get(0).path("id").asText()),
                "Planned sanity roles cannot appear under the ordered-flow owner");
        assertFalse(pairedFlow.text().contains("Human deposits A♠") || pairedFlow.text().contains("AI deposits K♥"),
                "Ordered deposits cannot appear under the paired-flow owner");

        verifyOrderedFlow(report, orderedFlow, ordered.path("name").asText());
        var plannedRoles = new ArrayList<String>();
        var pairedImages = new ArrayList<Path>();
        for (var step : paired.path("steps")) {
            plannedRoles.add(step.path("id").asText());
            for (var image : step.path("images")) {
                pairedImages.add(root.resolve(image.path("file").asText()));
            }
        }
        assertEquals(plannedRoles, orderedMarkers(pairedFlow.text(), plannedRoles),
                "Planned roles retain their order under the paired scenario");
        assertEquals(4, pairedImages.size(), "The plan keeps its four capture roles");
        assertOriginalImageReferences(report, pairedFlow, paired.path("name").asText(), pairedImages);
        assertFalse(report.selectFirst("#dashboard-view").text().contains("FRAME_ASSERTION"), "Overview remains standard");

        Path understated = root.resolve("understated-capture-count");
        var badBudget = BrowserReportFixture.sanity(understated, BrowserReportFixture.steps(understated));
        badBudget.withObject("/observed/flowBudget").put("normalCaptures", 1);
        BrowserReportFixture.writeSteps(understated, badBudget);
        assertRefusesBeforeHtml(understated, "E2E_CAPTURE_BUDGET");

        Path contradictory = root.resolve("passing-case-with-failed-step");
        var badVerdict = BrowserReportFixture.steps(contradictory);
        var failedStep = (ObjectNode) badVerdict.withArray("steps").get(0);
        ((ObjectNode) failedStep.withArray("assertions").get(0)).put("passed", false);
        failedStep.put("status", "FAIL");
        BrowserReportFixture.writeSteps(contradictory, badVerdict);
        assertRefusesBeforeHtml(contradictory, "Passing case contains a failed step");
    }

    private void verifyOrderedFlow(Document report, Element flow, String owner) throws Exception {
        String text = flow.text();
        var markers = new ArrayList<>(List.of("Human deposits A♠", "AI deposits K♥",
                "Click the legal A♠", "Observe the AI deposit"));
        for (int i = 0; i < 2; i++) {
            markers.addAll(List.of("BEFORE_DEPOSIT_" + i, "AFTER_DEPOSIT_" + i,
                    "FRAME_ASSERTION_" + i, "DEPOSIT_CAPTURE_" + i));
        }
        assertEquals(markers, markers.stream().filter(text::contains).toList(),
                "The ordered scenario retains its actions, observations, states, assertions and captures");

        var sequence = List.of("Human deposits A♠", "DEPOSIT_CAPTURE_0", "AI deposits K♥", "DEPOSIT_CAPTURE_1");
        assertEquals(sequence, orderedMarkers(flow.outerHtml(), sequence),
                "The original captures remain between their own step and the next step");
        assertOriginalImageReferences(report, flow, owner, List.of(root.resolve("first.png"), root.resolve("second.png")));
        assertFalse(text.contains("Recorded comparisons"), "Stepped flows do not add a synthetic aggregate assertion");
    }

    private static List<String> orderedMarkers(String text, List<String> expected) {
        return expected.stream().filter(text::contains)
                .sorted(Comparator.comparingInt(text::indexOf)).toList();
    }

    private static void assertOriginalImageReferences(Document report, Element flow, String owner, List<Path> originals)
            throws Exception {
        var expectedNames = originals.stream().map(path -> path.getFileName().toString()).toList();
        var actualNames = new ArrayList<String>();
        var links = flow.select("a[data-atf-screenshot-ref]");
        for (int i = 0; i < links.size(); i++) {
            if (i >= originals.size()) {
                actualNames.add("Unexpected reference #" + (i + 1));
                continue;
            }

            String name = expectedNames.get(i);
            String ref = links.get(i).attr("data-atf-screenshot-ref");
            var image = report.getElementById("atf-screenshot-" + ref);
            if (image == null) {
                actualNames.add("Unresolved: " + name);
                continue;
            }

            String expected = "data:image/png;base64," + BrowserReportFixture.payload(originals.get(i));
            actualNames.add(expected.equals(image.attr("href")) ? name : "Different PNG bytes: " + name);
        }
        assertEquals(expectedNames, actualNames, "Original PNG references in order for " + owner);
    }

    private static void assertRefusesBeforeHtml(Path input, String diagnosis) {
        var refusal = assertThrows(IllegalArgumentException.class, () -> BrowserReportFixture.publish(publisher, input));
        assertEquals(diagnosis, refusal.getMessage());
        assertFalse(Files.exists(input.resolve("report.html")), "Refused evidence cannot leave partial HTML");
    }

    private static Element scenario(Document doc, String title) {
        Element node = doc.select("a.node").stream().filter(element -> element.text().equals(title)).findFirst().orElseThrow();
        while (!node.hasClass("card")) node = node.parent();
        return node;
    }
}
