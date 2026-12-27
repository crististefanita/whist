package atf.tests.learning;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

final class EvidenceSelectionContractFixture {
    private EvidenceSelectionContractFixture() { }

    static ObjectNode capture(String id, String status, String role) {
        var receipt = JsonNodeFactory.instance.objectNode();
        receipt.put("schemaVersion", 1)
                .put("runId", "selection-contract")
                .put("invocationId", id)
                .put("className", "controlled.Selection")
                .put("methodName", "literalComparison")
                .put("startedAt", "2026-11-02T19:00:00Z")
                .put("endedAt", "2026-11-02T19:00:00.001Z")
                .put("durationNanos", 1000000)
                .put("status", status);
        receipt.putObject("parameters").put("role", role).put("opponent", "frozen");
        if (!status.equals("PASS")) receipt.put("failure", "CONTROLLED " + status);
        receipt.putObject("sourceHashes").put("policy", "a".repeat(64));
        var checkpoint = receipt.putArray("checkpoints").addObject();
        checkpoint.put("owner", id + "/row").put("title", "Literal independent integer comparison");
        checkpoint.putObject("context").put("input", 41);
        checkpoint.putArray("comparisons").addObject()
                .put("name", "Integer result")
                .put("expected", 41)
                .put("actual", status.equals("FAIL") ? 42 : 41)
                .put("passed", !status.equals("FAIL"));
        return receipt;
    }
}
