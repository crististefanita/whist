package atf.tests.learning;

import atf.testkit.assertions.AuditedAssertions;

import atf.tests.reporting.GameReportConfiguration;
import atf.tests.reporting.GameReportPolicy;

import atf.testkit.AtfComponentTest;

import static atf.tests.learning.LearningRunReportContractFixture.fixture;
import atf.tests.reporting.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.nio.file.*;
import java.util.*;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
class LearningRunReportContractTest {
    private static final ObjectMapper JSON=new ObjectMapper();
    private static final GameReportConfiguration FIXTURE_REPORT = new GameReportConfiguration(GameReportPolicy.defaults());
    @TempDir Path folder;
    @BeforeEach void retainOwnedArtifacts(TestInfo info)throws Exception{String output=System.getProperty("atf.learning.contractOutput","");
        if(!output.isBlank()){folder=Path.of(output).resolve(info.getTestMethod().orElseThrow().getName());Files.createDirectories(folder);}}

    @Test void standaloneInvocationsPreserveFullTypedContextOutcomeAndTiming() throws Exception {
        var structured = fixture("owner-a", "PASS");
        var rows = (ArrayNode) structured.path("checkpoints").get(0).path("comparisons");
        var shortJson = JSON.valueToTree(List.of(1, 2, 3));
        var shortRow = rows.addObject().put("name", "Structured sequence").put("passed", true);
        shortRow.set("expected", shortJson);
        shortRow.set("actual", shortJson.deepCopy());
        var longJson = JSON.valueToTree(Collections.nCopies(12, Map.of("seat", 0, "total", -12, "contract", 3)));
        var longRow = rows.addObject().put("name", "Long structured sequence").put("passed", true);
        longRow.set("expected", longJson);
        longRow.set("actual", longJson.deepCopy());

        var inputs = List.of(input(structured), input("owner-b", "FAIL"),
                input("skip", "SKIP"), input("error", "ERROR"), input("owner-c", "PASS"));
        var policy = new EvidencePolicy(EvidencePolicy.DetailLevel.FULL, 1, 1, 1, 1, 1);
        var selection = EvidenceSelection.choose(inputs, policy);
        var configuration = GameReportConfiguration.from(policy, FIXTURE_REPORT.settings());
        Path html = folder.resolve("standalone.html");
        var result = LearningRunReport.publish(html, inputs, configuration);
        AuditedAssertions.assertEquals(5, result.invocations());
        AuditedAssertions.assertEquals(8, result.comparisons());
        AuditedAssertions.assertEquals(65_000_005, result.executionNanos());
        AuditedAssertions.assertEquals(8, LearningReportHtmlAudit.verify(html, inputs));
        LearningReportHtmlAudit.verifyScope(html, selection);

        var altered = Jsoup.parse(Files.readString(html));
        altered.select("pre").stream().filter(pre -> pre.wholeText().contains("\"effectiveScope\""))
                .findFirst().orElseThrow().text("{}");
        Path mutant = folder.resolve("scope-mutant.html");
        Files.writeString(mutant, altered.outerHtml());
        var refusal = AuditedAssertions.assertThrows(IllegalArgumentException.class,
                () -> LearningReportHtmlAudit.verifyScope(mutant, selection));
        AuditedAssertions.assertEquals("Missing or repeated selection scope", refusal.getMessage());
    }

    @Test void missingLastRowCrossOwnerFailedVerdictAndTimingMutantsAreRefused()throws Exception{
        var inputs=List.of(input("owner-a","PASS"),input("owner-b","FAIL"));Path html=folder.resolve("mutant-source.html");LearningRunReport.publish(html,inputs,FIXTURE_REPORT);String source=Files.readString(html);
            AuditedAssertions.assertDoesNotThrow(()->LearningReportHtmlAudit.verify(html,inputs));
        for(String mutation:List.of("last-row","owner","verdict","timing","context","actual-cell")){
            var doc=Jsoup.parse(source);var second=doc.select("#test-view .test-list-item > li.test-item").get(1);
            switch(mutation){case "last-row"->second.select("table.helm-validation-table > tbody > tr").last().remove();case "owner"->{var a=doc.select("#test-view .test-list-item > li.test-item").get(0);var
                context=a.select("div[data-atf-node-role=observation]").stream().filter(e->e.select("td").stream().anyMatch(td->td.text().equals("CHECKPOINT OWNER"))).findFirst().orElseThrow();second.appendChild(context);}case
                "verdict"->second.select("table.helm-validation-table > tbody > tr").last().select("> td").last().text("✅");case
                "timing"->second.select("[data-atf-execution-duration-nanos]").attr("data-atf-execution-duration-nanos","0");case "context"->second.select("pre").get(1).text("{\"wrongOwner\":true}");case
                "actual-cell"->second.select("table.helm-validation-table > tbody > tr").last().select("> td").get(2).text("999");}
            AuditedAssertions.assertThrows(IllegalArgumentException.class,()->LearningReportHtmlAudit.verify(doc,inputs),mutation);
        }
    }

    @ParameterizedTest @EnumSource(EvidencePolicy.DetailLevel.class)
    void everyModePreservesChunkedCheckpointAndIndependentLastFailure(EvidencePolicy.DetailLevel mode)throws Exception{
        var receipt=fixture("segmented-"+mode,"FAIL");
        var checkpoint=(ObjectNode)receipt.path("checkpoints").get(0);
        var array=((ObjectNode)checkpoint.path("context")).putArray("orderedScores");for(int i=0;i<1001;i++)array.add(-i);
        var rows=(ArrayNode)checkpoint.path("comparisons");
        for(int i=0;i<19;i++)rows.addObject().put("name","Retained row "+i).put("expected",i).put("actual",i).put("passed",true);
        rows.addObject().put("name","Independent final mismatch").put("expected","x".repeat(600)+"41")
                .put("actual","x".repeat(600)+"42").put("passed",false);
        byte[] bytes=JSON.writeValueAsBytes(receipt);Path source=folder.resolve("segmented-"+mode+".json");Files.write(source,bytes);
        var inputs=List.of(new LearningRunReport.Input(source,receipt,LearningRunReport.hash(bytes)));
        var configuration=new GameReportConfiguration(new GameReportPolicy(mode,5,20,4096,10,10_000));
        Path report=folder.resolve("segmented-"+mode+".html");var result=LearningRunReport.publish(report,inputs,configuration);
        AuditedAssertions.assertEquals(22,result.comparisons());AuditedAssertions.assertEquals("FAIL",result.capturedStatus());
        AuditedAssertions.assertEquals(22,LearningReportHtmlAudit.verify(report,inputs));
        var doc=Jsoup.parse(Files.readString(report));var scenario=doc.select("#test-view .test-list-item > li.test-item").first();
        AuditedAssertions.assertEquals(5,scenario.select("table.helm-validation-table").size());
        AuditedAssertions.assertTrue(scenario.select("table.helm-validation-table").stream().allMatch(t->t.select("tbody > tr").size()<=5));
        var context=scenario.select("div[data-atf-node-role=observation]").stream()
                .filter(e->e.select("td").stream().anyMatch(td->td.text().equals("CHECKPOINT OWNER"))).findFirst().orElseThrow();
        var parts=context.select("pre");AuditedAssertions.assertTrue(parts.size()>2);
        parts.first().remove();AuditedAssertions.assertThrows(IllegalArgumentException.class,()->LearningReportHtmlAudit.verify(doc,inputs));
    }

    private LearningRunReport.Input input(String id, String status) throws Exception {
        return input(fixture(id, status));
    }

    private LearningRunReport.Input input(ObjectNode receipt) throws Exception {
        Path file = folder.resolve(receipt.path("invocationId").asText() + ".json");
        byte[] data = JSON.writeValueAsBytes(receipt);
        Files.write(file, data);
        return new LearningRunReport.Input(file, receipt, LearningRunReport.hash(data));
    }

}
