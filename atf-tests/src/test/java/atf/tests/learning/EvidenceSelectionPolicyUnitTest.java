package atf.tests.learning;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
public class EvidenceSelectionPolicyUnitTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test void autoThresholdsAreInclusiveAtMinusExactAndPlusOne() throws Exception {
        var all = List.of(input("a", "PASS", "expert"), input("b", "PASS", "expert"), input("c", "PASS", "expert"));
        for (int count : List.of(1, 2, 3)) {
            var selected = EvidenceSelection.choose(all.subList(0, count),
                    policy(EvidencePolicy.DetailLevel.AUTO, 2, 99, 9999, 100));
            assertEquals(count <= 2 ? count : 1, selected.inputs().size());
        }
        for (int limit : List.of(2, 3, 4)) {
            var selected = EvidenceSelection.choose(all, policy(EvidencePolicy.DetailLevel.AUTO, 99, limit, 9999, 100));
            assertEquals(limit < 3 ? 1 : 3, selected.inputs().size());
        }
        int length = all.get(0).receipt().path("checkpoints").get(0).path("context").toString().length() * 3;
        for (int limit : List.of(length - 1, length, length + 1)) {
            assertEquals(limit < length ? 1 : 3, EvidenceSelection.choose(all,
                    policy(EvidencePolicy.DetailLevel.AUTO, 99, 99, limit, 100)).inputs().size());
        }
    }

    @Test void summaryRetainsAllOutcomesAndGateWithoutCherryPickingPassingScores() throws Exception {
        var gate = input("z-gate", "PASS", "gate");
        var r = (ObjectNode) gate.receipt();
        r.put("executionKind", "NODE_COMPONENT_GATE");
        gate = snapshot(gate.source(), r);
        var population = List.of(input("b", "PASS", "expert"), input("a", "PASS", "expert"),
                input("failure", "FAIL", "expert"), input("error", "ERROR", "expert"),
                input("skip", "SKIP", "expert"), gate);
        var selection = EvidenceSelection.choose(population, policy(EvidencePolicy.DetailLevel.SUMMARY, 99, 99, 9999, 100));
        assertEquals(List.of("a", "failure", "error", "skip", "z-gate"),
                selection.inputs().stream().map(i -> i.receipt().path("invocationId").asText()).toList());
        assertEquals(1, selection.scope().get("omittedInvocations"));
        assertEquals(List.of("b"), selection.scope().get("omittedIds"));
        assertTrue(selection.scope().get("effectiveScope").toString().contains("NOT individually audited"));
    }

    @Test void fullKeepsEveryOriginalReceiptInOrderBeyondAdaptiveThresholds() throws Exception {
        var population = List.of(input("a", "PASS", "expert"), input("b", "FAIL", "expert"),
                input("c", "PASS", "expert"));
        var full = EvidenceSelection.choose(population, policy(EvidencePolicy.DetailLevel.FULL, 1, 1, 1, 1));
        var automatic = EvidenceSelection.choose(population, policy(EvidencePolicy.DetailLevel.AUTO, 1, 1, 1, 1));

        assertEquals(population, full.inputs());
        assertEquals(List.of("a", "b", "c"), full.scope().get("includedIds"));
        assertEquals(List.of(), full.scope().get("omittedIds"));
        assertEquals(List.of("c"), automatic.scope().get("omittedIds"));
    }

    @Test void optionalBudgetKeepsWholeDeduplicatedRecordsAtBoundary() throws Exception {
        var population = List.of(input("a", "PASS", "expert"), input("b", "PASS", "player"));
        int size = population.get(0).receipt().path("sourceHashes").toString().length();
        for (int limit : List.of(size - 1, size, size + 1)) {
            var selection = EvidenceSelection.choose(population,
                    policy(EvidencePolicy.DetailLevel.FULL, 99, 99, 9999, limit));
            assertEquals((long) size, selection.scope().get("optionalDiagnosticsOriginalCharacters"));
            assertEquals(limit < size ? 0L : (long) size, selection.scope().get("optionalDiagnosticsRetainedCharacters"));
            assertEquals(2, selection.inputs().size());
        }
    }

    @Test void configuredRegressionsStayCompleteWhenLearningIsSampled() throws Exception {
        var a = input("learn-a", "PASS", "expert");
        var b = input("learn-b", "PASS", "expert");
        var c = input("aaa-reg", "PASS", "expert");
        var d = input("aab-reg", "PASS", "expert");
        var population = new ArrayList<LearningRunReport.Input>();
        for (var original : List.of(a, b, c, d)) {
            var r = (ObjectNode) original.receipt();
            if (r.path("invocationId").asText().contains("-reg"))
                ((ObjectNode) r.path("parameters")).put("collection", "regression");
            population.add(snapshot(original.source(), r));
        }
        var selected = EvidenceSelection.choose(population, policy(EvidencePolicy.DetailLevel.SUMMARY, 1, 1, 1, 100));
        assertEquals(List.of("learn-a", "aaa-reg", "aab-reg"), selected.inputs().stream()
                .map(i -> i.receipt().path("invocationId").asText()).toList());
        assertEquals(List.of("learn-b"), selected.scope().get("omittedIds"));
        assertThrows(UnsupportedOperationException.class, () -> selected.policy().alwaysIncludeCollections().clear());
    }

    @Test void callerCannotChangeCapturedReceiptOrSelectedInputs() throws Exception {
        var original = input("a", "PASS", "expert");
        ((ObjectNode) original.receipt()).put("status", "FAIL");
        assertEquals("PASS", original.receipt().path("status").asText());

        var selection = EvidenceSelection.choose(List.of(original),
                policy(EvidencePolicy.DetailLevel.FULL, 2, 3, 40, 100));
        assertEquals("PASS", selection.inputs().getFirst().receipt().path("status").asText());
        assertThrows(UnsupportedOperationException.class, () -> selection.inputs().clear());
    }

    private static EvidencePolicy policy(EvidencePolicy.DetailLevel level, int invocations, int rows, int context, int optional) {
        return new EvidencePolicy(level, invocations, rows, context, 1, optional);
    }

    private static LearningRunReport.Input input(String id, String status, String role) throws Exception {
        return snapshot(Path.of(id + ".json"), EvidenceSelectionContractFixture.capture(id, status, role));
    }

    private static LearningRunReport.Input snapshot(Path source, ObjectNode receipt) throws Exception {
        return new LearningRunReport.Input(source, receipt, LearningRunReport.hash(JSON.writeValueAsBytes(receipt)));
    }
}
