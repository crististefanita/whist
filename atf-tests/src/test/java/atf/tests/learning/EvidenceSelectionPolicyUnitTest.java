package atf.tests.learning;

import atf.testkit.AtfUnitTest;
import atf.tests.governance.support.GovernanceProject;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Evidence policy parsing and its selection decisions. */
@AtfUnitTest
public class EvidenceSelectionPolicyUnitTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String POLICY = """
            detailLevel: AUTO
            maxDetailedInvocations: 3
            maxDetailedComparisons: 11
            maxDetailedContextCharacters: 120
            passingExamplesPerFamily: 2
            optionalContextBudgetCharacters: 90
            """;

    @Test void selectorCostProfilePinsTheDeclaredWorkloadAndChildLimits() throws IOException {
        var file = GovernanceProject.locateProjectRoot().resolve("config/report-selection-profile.json");
        var declared = JSON.readTree(file.toFile());
        var expected = JSON.readTree("""
                {
                    "kind": "WHIST_SELECTION_COST_QUALIFICATION",
                    "childHeapMiB": 128,
                    "childActiveProcessors": 2,
                    "timeoutSeconds": 45,
                    "populations": [64, 512, 2048],
                    "compositions": ["mixed", "mostly-failed"],
                    "checkpointContextCharacters": 256
                }
                """);
        for (var field : expected.properties()) {
            assertEquals(field.getValue(), declared.path(field.getKey()), field.getKey());
        }
    }

    @Test void duplicateInvocationAtDifferentSourcePathsCannotInflatePopulation() throws Exception {
        var original = input("duplicate", "PASS", "expert");
        var copy = new LearningRunReport.Input(Path.of("separate-copy.json"), original.receipt(), original.sha256());
        var full = policy(EvidencePolicy.DetailLevel.FULL, 2, 3, 40, 100);
        var refusal = assertThrows(IllegalArgumentException.class, () -> EvidenceSelection.choose(List.of(original, copy), full));
        assertEquals("Repeated population invocation", refusal.getMessage());
    }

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

    @Test void everyModeRetainsTheCompleteFailedCheckpointBeyondSamplingLimits() throws Exception {
        var receipt = EvidenceSelectionContractFixture.capture("original-failure", "FAIL", "expert");
        var checkpoint = (ObjectNode) receipt.path("checkpoints").get(0);
        ((ObjectNode) checkpoint.path("context")).putArray("orderedScores").add(0).add(-3).add(-5);
        var comparisons = (ArrayNode) checkpoint.path("comparisons");
        comparisons.addObject().put("name", "Independent final mismatch")
                .put("expected", "x".repeat(600) + "41").put("actual", "x".repeat(600) + "42")
                .put("passed", false);

        var failed = snapshot(Path.of("original-failure.json"), receipt);
        var population = List.of(input("a-retained", "PASS", "expert"),
                input("b-omitted", "PASS", "expert"), failed);

        for (var mode : EvidencePolicy.DetailLevel.values()) {
            var selection = EvidenceSelection.choose(population, policy(mode, 1, 1, 1, 100));
            assertEquals(mode == EvidencePolicy.DetailLevel.FULL ? List.of() : List.of("b-omitted"),
                    selection.scope().get("omittedIds"), mode.name());
            assertEquals(failed.sha256(), selection.inputs().getLast().sha256(), mode.name());
            assertEquals(receipt, selection.inputs().getLast().receipt(), mode.name());
        }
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

    @Test void configuredPresentationLimitsAreCapturedTogether() throws IOException {
        var policy = EvidencePolicyYaml.parse(document("""
                rowsPerGroup: 7
                fieldsPerGroup: 5
                optionalMaxItems: 9
                """));

        assertEquals(7, policy.rowsPerGroup());
        assertEquals(5, policy.fieldsPerGroup());
        assertEquals(9, policy.optionalMaxItems());
    }

    @Test void zeroAndNegativePresentationLimitsAreRejected() {
        assertInvalidLimit("rowsPerGroup", "0");
        assertInvalidLimit("fieldsPerGroup", "-1");
    }

    @Test void fractionalAndOverflowingItemLimitsAreRejected() {
        assertInvalidLimit("optionalMaxItems", "1.5");
        assertInvalidLimit("optionalMaxItems", "2147483648");
    }

    @Test void unknownAndRepeatedSettingsAreRejected() {
        var unknown = assertThrows(IllegalArgumentException.class,
                () -> EvidencePolicyYaml.parse(document("unknown: 1")));
        assertTrue(unknown.getMessage().contains("Missing or unknown evidence policy settings"));
        assertTrue(unknown.getMessage().contains("unknown"));

        var repeated = assertThrows(JsonParseException.class,
                () -> EvidencePolicyYaml.parse(document("rowsPerGroup: 2\nrowsPerGroup: 3")));
        assertTrue(repeated.getOriginalMessage().contains("Duplicate field 'rowsPerGroup'"));
    }

    @Test void strictYamlRejectsInvalidModesRangesTypesAndTrailingDocuments() throws IOException {
        assertEquals(EvidencePolicy.DetailLevel.AUTO, EvidencePolicyYaml.parse(document("")).detailLevel());
        var invalidMode = assertThrows(IllegalArgumentException.class,
                () -> EvidencePolicyYaml.parse(bytes(POLICY.replace("AUTO", "auto"))));
        assertTrue(invalidMode.getMessage().contains("auto"));

        for (String invalid : List.of("0", "-1", "2147483648", "true")) {
            var failure = assertThrows(IllegalArgumentException.class,
                    () -> EvidencePolicyYaml.parse(bytes(POLICY.replace(
                            "maxDetailedInvocations: 3", "maxDetailedInvocations: " + invalid))), invalid);
            assertEquals("Positive 32-bit integer required: maxDetailedInvocations", failure.getMessage());
        }

        var repeated = assertThrows(JsonParseException.class,
                () -> EvidencePolicyYaml.parse(document("detailLevel: FULL")));
        assertTrue(repeated.getOriginalMessage().contains("Duplicate field 'detailLevel'"));

        var trailing = assertThrows(MismatchedInputException.class,
                () -> EvidencePolicyYaml.parse(document("---\ndetailLevel: FULL")));
        assertTrue(trailing.getOriginalMessage().contains("Trailing token"));
    }

    @Test void capturedPolicyRetainsModeAfterParserInputIsOverwritten() throws IOException {
        byte[] source = bytes(POLICY.replace("AUTO", "FULL"));
        var captured = EvidencePolicyYaml.parse(source);
        Arrays.fill(source, (byte) ' ');
        var malformed = bytes("broken: true\n");
        System.arraycopy(malformed, 0, source, 0, malformed.length);

        assertThrows(IllegalArgumentException.class, () -> EvidencePolicyYaml.parse(source));
        assertEquals(EvidencePolicy.DetailLevel.FULL, captured.detailLevel());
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

    private static void assertInvalidLimit(String key, String value) {
        var failure = assertThrows(IllegalArgumentException.class,
                () -> EvidencePolicyYaml.parse(document(key + ": " + value)));
        assertEquals("Positive 32-bit integer required: " + key, failure.getMessage());
    }

    private static byte[] document(String extensions) {
        return bytes(POLICY + extensions + "\n");
    }

    private static byte[] bytes(String yaml) {
        return yaml.getBytes(StandardCharsets.UTF_8);
    }
}
