import atf.android.evidence.component.snapshot.ComponentCaptureJournal;
import atf.tests.execution.recovery.InvocationRecovery;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;

/** Derive a resume input from two independently admitted sources. */
public class ComposeCheckpoint {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String CHECKPOINT = "invocation-checkpoint.json";

    public static void main(String[] args) throws Exception {
        Path partialDir = Path.of(args[0]);
        Path publishedDir = Path.of(args[1]);
        Path previousGit = Path.of(args[2]);
        Path currentGit = Path.of(args[3]);
        Path inventory = Path.of(args[4]);
        Path output = Path.of(args[5]);
        Path originalProvenance = partialDir.getParent().resolve("source-provenance.json");
        byte[] current = Files.readAllBytes(originalProvenance);
        ObjectNode interrupted = (ObjectNode) JSON.readTree(partialDir.resolve(CHECKPOINT).toFile());
        String suite = interrupted.required("suite").asText();

        var partial = InvocationRecovery.admitSuite(partialDir, suite, current);
        var published = InvocationRecovery.admitRepairSuite(publishedDir, suite, current, previousGit, currentGit, inventory);
        if (!partial.populationComplete() || !published.plan().populationComplete()) throw new IllegalStateException("Unsealed test population");
        var assessed = rows(interrupted);
        var baseline = rows(JSON.readTree(publishedDir.resolve(CHECKPOINT).toFile()));
        var admissiblePending = new TreeSet<>(published.plan().retry());
        if (!admissiblePending.equals(assessed.keySet())) throw new IllegalStateException("Original launch differs from published admission");
        var freshPass = new TreeSet<String>();
        partial.reused().forEach(row -> freshPass.add(row.id()));
        var inherited = new TreeSet<String>();
        published.plan().reused().forEach(row -> inherited.add(row.id()));
        var expected = new TreeSet<>(admissiblePending);
        expected.addAll(inherited);
        if (!expected.equals(baseline.keySet())) throw new IllegalStateException("Combined population differs from original");

        Files.createDirectory(output);
        Files.createDirectory(output.resolve("captures"));
        ObjectNode combined = interrupted.deepCopy();
        var result = combined.putArray("invocations");
        var origins = new ArrayList<Map<String, String>>();
        for (String id : baseline.keySet()) {
            boolean carried = inherited.contains(id);
            JsonNode row = carried ? baseline.get(id) : assessed.get(id);
            result.add(row);
            if (row.hasNonNull("captureSha256")) {
                var name = ComponentCaptureJournal.name(id);
                var owner = carried ? publishedDir : partialDir;
                Files.copy(owner.resolve("captures").resolve(name), output.resolve("captures").resolve(name));
                origins.add(Map.of("id", id, "captureSha256", row.get("captureSha256").asText(),
                        "origin", carried ? "PUBLISHED" : "INTERRUPTED"));
            }
        }
        var pending = new TreeSet<>(admissiblePending);
        pending.removeAll(freshPass);
        var receipt = new LinkedHashMap<String,Object>();
        receipt.put("kind", "WHIST_COMPONENT_RESUME_FROM_ADMITTED_EVIDENCE");
        receipt.put("suite", suite);
        receipt.put("publishedCheckpointSha256", published.plan().checkpointSha256());
        receipt.put("publishedReportSha256", published.plan().originalReportSha256());
        receipt.put("interruptedCheckpointSha256", partial.checkpointSha256());
        receipt.put("publishedSelection", published.selection());
        receipt.put("publishedPass", inherited);
        receipt.put("retainedCurrentPass", freshPass);
        receipt.put("resumeIds", pending);
        receipt.put("captureOrigins", origins);
        byte[] bytes = JSON.writerWithDefaultPrettyPrinter().writeValueAsBytes(receipt);
        combined.put("derivedFromAdmissionSha256", ComponentCaptureJournal.sha256(bytes));
        Path combinedPath = output.resolve(CHECKPOINT);
        Files.write(combinedPath, JSON.writerWithDefaultPrettyPrinter().writeValueAsBytes(combined));
        var accepted = InvocationRecovery.admitSuite(output, suite, current);
        if (accepted.reused().size() != freshPass.size() + inherited.size()
                || !new TreeSet<>(accepted.retry()).equals(pending)) throw new IllegalStateException("Composed checkpoint failed resume admission");
        Files.write(output.resolve("handoff.json"), bytes);
        System.out.printf("%d published, %d preserved from interrupted attempt, %d pending%n", inherited.size(),freshPass.size(),pending.size());
    }

    private static Map<String, JsonNode> rows(JsonNode checkpoint) {
        var values = new LinkedHashMap<String, JsonNode>();
        checkpoint.required("invocations").forEach(row -> {
            if (values.put(row.required("id").asText(), row) != null) throw new IllegalArgumentException("Duplicate invocation identity");
        });
        return values;
    }
}
