package atf.tests.learning;

import atf.reporting.configuration.ReportingSettings;
import atf.tests.reporting.GameReportConfiguration;
import atf.testkit.assertions.AuditedAssertions;

import atf.testkit.AtfComponentTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
class EvidenceSelectionContractTest {
    @TempDir Path folder;private static final ObjectMapper JSON=new ObjectMapper();
    @org.junit.jupiter.api.BeforeEach void retain(org.junit.jupiter.api.TestInfo info)throws Exception {String out=System.getProperty("atf.learning.contractOutput","");if(!out.isBlank()){folder=Path.of(out,info.getTestMethod().orElseThrow().getName());Files.createDirectories(folder);}}

    private EvidencePolicy policy(EvidencePolicy.DetailLevel level,int invocations,int rows,int context,int optional){return new EvidencePolicy(level,invocations,rows,context,1,optional);}

    private LearningRunReport.Input input(String id, String status, String role) throws Exception {
        var receipt = EvidenceSelectionContractFixture.capture(id, status, role);
        var bytes = JSON.writeValueAsBytes(receipt);
        var file = folder.resolve(id + ".json");
        Files.write(file, bytes);
        return new LearningRunReport.Input(file, receipt, LearningRunReport.hash(bytes));
    }

    @Test
    void sampledHtmlKeepsTheOriginalFailureAndRejectsErasedOmissionInventory() throws Exception {
        var population = List.of(input("a-retained", "PASS", "expert"),
                input("b-omitted", "PASS", "expert"), input("original-failure", "FAIL", "expert"));
        var selection = EvidenceSelection.choose(population,
                policy(EvidencePolicy.DetailLevel.SUMMARY, 1, 1, 1, 100));
        AuditedAssertions.assertEquals(List.of("a-retained", "original-failure"), selection.scope().get("includedIds"));
        AuditedAssertions.assertEquals(List.of("b-omitted"), selection.scope().get("omittedIds"));

        var smallBodyBudget = GameReportConfiguration.from(selection.policy(), new ReportingSettings(240, 10));
        Path refusedReport = folder.resolve("budget-refused.html");
        var refusal = AuditedAssertions.assertThrows(IllegalArgumentException.class,
                () -> LearningRunReport.publish(refusedReport, population, smallBodyBudget));
        AuditedAssertions.assertTrue(refusal.getMessage().startsWith("INCOMPLETE:"));
        AuditedAssertions.assertFalse(Files.exists(refusedReport));

        Path html = folder.resolve("sampled-report.html");
        LearningRunReport.publish(html, selection);
        AuditedAssertions.assertEquals(2, LearningReportHtmlAudit.verify(html, selection.inputs()));
        LearningReportHtmlAudit.verifyScope(html, selection);

        var document = org.jsoup.Jsoup.parse(Files.readString(html));
        var scope = document.select("pre").stream()
                .filter(element -> element.wholeText().contains("\"omittedIds\"")).findFirst().orElseThrow();
        var erased = (ObjectNode) JSON.readTree(scope.wholeText());
        erased.set("omittedIds", JSON.createArrayNode());
        scope.text(JSON.writeValueAsString(erased));
        Path mutant = folder.resolve("erased-omission.html");
        Files.writeString(mutant, document.outerHtml());

        AuditedAssertions.assertEquals(2, LearningReportHtmlAudit.verify(mutant, selection.inputs()));
        AuditedAssertions.assertThrows(IllegalArgumentException.class,
                () -> LearningReportHtmlAudit.verifyScope(mutant, selection));
    }

}
