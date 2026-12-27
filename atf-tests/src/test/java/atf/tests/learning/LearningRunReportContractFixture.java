package atf.tests.learning;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

final class LearningRunReportContractFixture {
    private static final ObjectMapper JSON = new ObjectMapper();

    private LearningRunReportContractFixture() {}

    static ObjectNode fixture(String id, String status) {
        var receipt = JSON.createObjectNode();
        receipt.put("schemaVersion", 1);
        receipt.put("runId", "controlled-report-contract");
        receipt.put("invocationId", id);
        receipt.put("className", "controlled.Component");
        receipt.put("methodName", "sameName");
        receipt.putObject("parameters").put("caseId", id);
        receipt.put("startedAt", "2026-11-02T17:00:00Z");
        receipt.put("endedAt", "2026-11-02T17:00:00.013Z");
        receipt.put("durationNanos", 13_000_001);
        receipt.put("status", status);
        if (!status.equals("PASS")) {
            receipt.put("failure", "CONTROLLED " + status + "; no business/device failure claimed");
        }
        var checkpoints = receipt.putArray("checkpoints");
        if (status.equals("PASS") || status.equals("FAIL")) {
            var checkpoint = checkpoints.addObject();
            checkpoint.put("owner", id + "/checkpoint-1");
            checkpoint.put("title", "Controlled component state");
            checkpoint.putObject("context")
                    .put("seed", "9223372036854775807")
                    .put("literal", "first\r\nlast & &#13; <x>");
            var assertions = checkpoint.putArray("comparisons");
            assertions.addObject().put("name", "Exact integer text")
                    .put("expected", "9223372036854775807")
                    .put("actual", "9223372036854775807")
                    .put("passed", true);
            assertions.addObject().put("name", "Final comparison")
                    .put("expected", 41)
                    .put("actual", status.equals("PASS") ? 41 : 42)
                    .put("passed", status.equals("PASS"));
        }
        return receipt;
    }
}
