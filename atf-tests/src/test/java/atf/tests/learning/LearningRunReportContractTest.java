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
import org.junit.jupiter.api.DisplayName;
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
        var inputs = List.of(input("owner-a", "PASS"), input("owner-b", "FAIL"),
                input("skip", "SKIP"), input("error", "ERROR"), input("owner-c", "PASS"));
        var policy = new EvidencePolicy(EvidencePolicy.DetailLevel.FULL, 1, 1, 1, 1, 1);
        var selection = EvidenceSelection.choose(inputs, policy);
        var configuration = GameReportConfiguration.from(policy, FIXTURE_REPORT.settings());
        Path html = folder.resolve("standalone.html");
        var result = LearningRunReport.publish(html, inputs, configuration);
        AuditedAssertions.assertEquals(5, result.invocations());
        AuditedAssertions.assertEquals(6, result.comparisons());
        AuditedAssertions.assertEquals(65_000_005, result.executionNanos());
        AuditedAssertions.assertEquals(6, LearningReportHtmlAudit.verify(html, inputs));
        LearningReportHtmlAudit.verifyScope(html, selection);

        var altered = Jsoup.parse(Files.readString(html));
        altered.select("pre").stream().filter(pre -> pre.wholeText().contains("\"effectiveScope\""))
                .findFirst().orElseThrow().text("{}");
        Path mutant = folder.resolve("scope-mutant.html");
        Files.writeString(mutant, altered.outerHtml());
        var refusal = AuditedAssertions.assertThrows(IllegalArgumentException.class,
                () -> LearningReportHtmlAudit.verifyScope(mutant, selection));
        AuditedAssertions.assertEquals("Selection policy or omissions inventory changed", refusal.getMessage());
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

    @Test void shortJsonAndLongBoundedCellsRetainTheirFullOwnedComparisonBody()throws Exception{
        var receipt=fixture("structured","PASS");var rows=(ArrayNode)receipt.path("checkpoints").get(0).path("comparisons");var structured=rows.addObject();structured.put("name","Structured sequence");structured.set("expected",
            JSON.valueToTree(List.of(1,2,3)));structured.set("actual",JSON.valueToTree(List.of(1,2,3)));structured.put("passed",true);rows.addObject().put("name","Long text").put("expected","z".repeat(600)).put("actual",
            "z".repeat(600)).put("passed",true);var longJson=rows.addObject();longJson.put("name","Long structured sequence");longJson.set("expected",JSON.valueToTree(Collections.nCopies(12,Map.of("seat",0,"total",-12,"contract",
            3))));longJson.set("actual",longJson.path("expected").deepCopy());longJson.put("passed",true);
        Path file=folder.resolve("structured.json");byte[] bytes=JSON.writeValueAsBytes(receipt);Files.write(file,bytes);var inputs=List.of(new LearningRunReport.Input(file,receipt,LearningRunReport.hash(bytes)));Path
            html=folder.resolve("structured.html");LearningRunReport.publish(html,inputs,FIXTURE_REPORT);AuditedAssertions.assertEquals(5,LearningReportHtmlAudit.verify(html,inputs));
    }

    @Test @DisplayName("Changed closed source is refused during report publication")
    void zeroDetailContradictoryPassAndChangedClosedSourceAreRefused() throws Exception {
        var source = input("immutable", "PASS");
        Files.writeString(source.source(), "{}");
        AuditedAssertions.assertThrows(IllegalArgumentException.class,
                () -> LearningRunReport.publish(folder.resolve("changed.html"), List.of(source), FIXTURE_REPORT));
    }

    @Test void missingSelectedReceiptCannotBeTurnedIntoASmallerAcceptedSuite()throws Exception{
        var inputs=List.of(input("selected-a","PASS"),input("selected-b","PASS"));var manifest=JSON.createObjectNode();manifest.put("schemaVersion",1);manifest.put("capturedGameplayInvocations",2);manifest.put(
            "capturedQualityInvocations",0);var
            entries=manifest.putArray("receipts");for(var input:inputs)entries.addObject().put("file",input.source().getFileName().toString()).put("sha256",input.sha256()).put("invocationId",
            input.receipt().path("invocationId").asText());Path file=folder.resolve("selection.json");Files.writeString(file,manifest.toString());AuditedAssertions.assertEquals(2,LearningRunReport.load(folder,file).size());entries.remove(1);
            Files.writeString(file,manifest.toString());AuditedAssertions.assertThrows(IllegalArgumentException.class,()->LearningRunReport.load(folder,file));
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

    private LearningRunReport.Input input(String id,String status)throws Exception{var receipt=fixture(id,status);Path file=folder.resolve(id+".json");byte[] data=JSON.writeValueAsBytes(receipt);Files.write(file,data);return new
        LearningRunReport.Input(file,receipt,LearningRunReport.hash(data));}

}
