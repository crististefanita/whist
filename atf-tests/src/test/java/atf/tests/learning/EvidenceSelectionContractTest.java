package atf.tests.learning;

import atf.testkit.assertions.AuditedAssertions;

import atf.testkit.AtfComponentTest;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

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

    @Test void fullKeepsEveryCheckpointAndOriginalValuesEvenBeyondAdaptiveThresholds()throws Exception{
        var population=List.of(input("a","PASS","expert"),input("b","FAIL","expert"));var selection=EvidenceSelection.choose(population,policy(EvidencePolicy.DetailLevel.FULL,1,1,1,1));AuditedAssertions.assertEquals(2,selection.inputs().size());AuditedAssertions.assertEquals(population.get(1).receipt(),selection.inputs().get(1).receipt());Path html=folder.resolve("full.html");var defaults=atf.tests.reporting.GameReportPolicy.defaults();var presentation=new atf.tests.reporting.GameReportConfiguration(new atf.tests.reporting.GameReportPolicy(selection.policy().detailLevel(),defaults.rowsPerGroup(),defaults.fieldsPerGroup(),defaults.bodyMaxCharacters(),defaults.optionalMaxItems(),defaults.optionalMaxCharacters()),selection.policy());LearningRunReport.publish(html,selection.inputs(),presentation);AuditedAssertions.assertEquals(2,LearningReportHtmlAudit.verify(html,selection.inputs()));LearningReportHtmlAudit.verifyScope(html,selection);
        var doc=org.jsoup.Jsoup.parse(Files.readString(html));doc.select("pre").stream().filter(e->e.wholeText().contains("\"effectiveScope\"")).findFirst().orElseThrow().text("{}");Path mutant=folder.resolve("scope-mutant.html");Files.writeString(mutant,doc.outerHtml());AuditedAssertions.assertThrows(IllegalArgumentException.class,()->LearningReportHtmlAudit.verifyScope(mutant,selection));
    }

    @Test void strictYamlRejectsZeroUnknownEnumsWrongTypesOverflowAndUnknownKeys()throws Exception{
        String good="detailLevel: AUTO\nmaxDetailedInvocations: 2\nmaxDetailedComparisons: 3\nmaxDetailedContextCharacters: 40\npassingExamplesPerFamily: 1\noptionalContextBudgetCharacters: 100\n";Path file=folder.resolve("policy.yml");Files.writeString(file,good);AuditedAssertions.assertEquals(EvidencePolicy.DetailLevel.AUTO,EvidencePolicyYaml.load(file).detailLevel());
        for(String wrong:List.of(good.replace("AUTO","auto"),good.replace("Invocations: 2","Invocations: 0"),good.replace("Invocations: 2","Invocations: -1"),good.replace("Invocations: 2","Invocations: 2147483648"),good.replace("Invocations: 2","Invocations: true"),good+"unknown: 1\n",good+"detailLevel: FULL\n",good+"---\ndetailLevel: FULL\n")){Files.writeString(file,wrong);AuditedAssertions.assertThrows(Exception.class,()->EvidencePolicyYaml.load(file));}
    }

    @Test void capturedPolicyAndReceiptCannotBeChangedByLaterYamlOrCallerMutation()throws Exception{
        Path file=folder.resolve("policy.yml");Files.writeString(file,"detailLevel: FULL\nmaxDetailedInvocations: 2\nmaxDetailedComparisons: 3\nmaxDetailedContextCharacters: 40\npassingExamplesPerFamily: 1\noptionalContextBudgetCharacters: 100\n");var captured=EvidencePolicyYaml.load(file);Files.writeString(file,"broken: true");AuditedAssertions.assertEquals(EvidencePolicy.DetailLevel.FULL,captured.detailLevel());var input=input("a","PASS","expert");((ObjectNode)input.receipt()).put("status","FAIL");AuditedAssertions.assertEquals("PASS",input.receipt().path("status").asText());AuditedAssertions.assertThrows(UnsupportedOperationException.class,()->EvidenceSelection.choose(List.of(input),captured).inputs().clear());
    }

    @Test void tooSmallConfiguredBodyRefusesPublicationBeforeCreatingAnApparentlyCompleteReport()throws Exception{
        var selected=EvidenceSelection.choose(List.of(input("a","PASS","expert")),policy(EvidencePolicy.DetailLevel.FULL,99,99,9999,100));Path config=folder.resolve("atf.yml"),html=folder.resolve("incomplete.html");Files.writeString(config,"reporting:\n  assertionMaxDisplayCharacters: 240\n  bodyMaxDisplayCharacters: 10\n");String previous=System.getProperty("atf.report.config");try{System.setProperty("atf.report.config",config.toString());var error=AuditedAssertions.assertThrows(IllegalArgumentException.class,()->LearningRunReport.publish(html,selected));AuditedAssertions.assertTrue(error.getMessage().contains("INCOMPLETE"));AuditedAssertions.assertFalse(Files.exists(html));}finally{if(previous==null)System.clearProperty("atf.report.config");else System.setProperty("atf.report.config",previous);}
    }

}
