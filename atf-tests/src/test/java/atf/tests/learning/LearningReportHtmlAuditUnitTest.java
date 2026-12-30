package atf.tests.learning;

import static atf.tests.learning.LearningRunReportContractFixture.fixture;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@AtfUnitTest
public class LearningReportHtmlAuditUnitTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private Document report;
    private List<LearningRunReport.Input> captures;

    @BeforeEach
    void canonicalReport() throws Exception {
        captures = List.of(capture(fixture("owner-a", "PASS")), capture(fixture("owner-b", "FAIL")));
        report = Jsoup.parseBodyFragment("<section id=test-view><ul class=test-list-item></ul></section>");
        var scenarios = report.selectFirst(".test-list-item");
        for (var input : captures) {
            addScenario(scenarios, input);
        }
    }

    @Test void acceptsTheCanonicalRowsForBothInvocations() throws Exception {
        assertEquals(4, LearningReportHtmlAudit.verify(report, captures));
    }

    @Test void refusesAMissingFinalComparison() {
        lastComparison().remove();
        assertRefusal("Last row/count changed under owner-b/checkpoint-1");
    }

    @Test void refusesCheckpointContextFromAnotherInvocation() {
        var foreign = report.selectFirst("div[data-atf-node-role=observation]");
        failedScenario().selectFirst("div[data-atf-node-role=observation]").replaceWith(foreign.clone());
        assertRefusal("Checkpoint owner/order changed");
    }

    @Test void refusesAChangedFinalVerdict() {
        lastComparison().child(3).text("✅");
        assertRefusal("Comparison verdict changed");
    }

    @Test void refusesAChangedCapturedDuration() {
        failedScenario().selectFirst("[data-atf-execution-duration-nanos]")
                .attr("data-atf-execution-duration-nanos", "0");
        assertRefusal("Captured timing changed");
    }

    @Test void refusesChangedTypedCheckpointContext() {
        failedScenario().selectFirst("pre").text("{\"wrongOwner\":true}");
        assertRefusal("Typed context changed under owner-b/checkpoint-1");
    }

    @Test void refusesAChangedActualValue() {
        lastComparison().child(2).text("999");
        assertRefusal("Native assertion scalar changed");
    }

    private void assertRefusal(String diagnostic) {
        var refusal = assertThrows(IllegalArgumentException.class, () -> LearningReportHtmlAudit.verify(report, captures));
        assertEquals(diagnostic, refusal.getMessage());
    }

    private Element failedScenario() {
        return report.select("li.test-item").last();
    }

    private Element lastComparison() {
        return failedScenario().select("table.helm-validation-table > tbody > tr").last();
    }

    private static LearningRunReport.Input capture(ObjectNode receipt) throws Exception {
        return new LearningRunReport.Input(Path.of(receipt.path("invocationId").asText() + ".json"),
                receipt, LearningRunReport.hash(JSON.writeValueAsBytes(receipt)));
    }

    private static void addScenario(Element scenarios, LearningRunReport.Input input) {
        var receipt = input.receipt();
        String status = receipt.path("status").asText();
        var scenario = scenarios.appendElement("li").addClass("test-item").attr("status", status.toLowerCase(Locale.ROOT));
        var metadata = scenario.appendElement("table").appendElement("tbody");
        addCells(metadata, "Invocation ID", receipt.path("invocationId").asText());
        addCells(metadata, "Source receipt SHA-256", input.sha256());
        addCells(metadata, "Original outcome", status);
        scenario.appendElement("span").attr("data-atf-execution-duration-nanos", receipt.path("durationNanos").asText());

        var checkpoint = receipt.path("checkpoints").get(0);
        String owner = checkpoint.path("owner").asText();
        var context = scenario.appendElement("div").attr("data-atf-node-role", "observation");
        addCells(context.appendElement("table").appendElement("tbody"), "Checkpoint owner", owner);
        var body = context.appendElement("details");
        body.appendElement("summary").text("Complete checkpoint input and observed state");
        body.appendElement("pre").text(checkpoint.path("context").toString());

        var assertions = scenario.appendElement("div").addClass("card");
        assertions.appendElement("span").addClass("node").text(owner + " — " + checkpoint.path("title").asText());
        var rows = assertions.appendElement("table").addClass("helm-validation-table").appendElement("tbody");
        for (var comparison : checkpoint.path("comparisons")) {
            addCells(rows, comparison.path("name").asText(), comparison.path("expected").asText(),
                    comparison.path("actual").asText(), comparison.path("passed").asBoolean() ? "✅" : "❌");
        }
    }

    private static void addCells(Element tableBody, String... values) {
        var row = tableBody.appendElement("tr");
        for (String value : values) {
            row.appendElement("td").text(value);
        }
    }
}
