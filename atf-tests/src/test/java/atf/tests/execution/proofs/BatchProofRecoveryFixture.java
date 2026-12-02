package atf.tests.execution.proofs;

import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.testchange.TestChangeProof;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Real static-proof execution; only the review and the transient failure are controlled. */
public final class BatchProofRecoveryFixture {
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]), output = Path.of(args[2]);
        String id = args[1];
        System.setProperty("atf.proof.batch.root", root.toString());
        System.setProperty("atf.proof.batch.control", id);
        var json = new ObjectMapper();
        var context = json.readTree(root.resolve("context.json").toFile());
        ((com.fasterxml.jackson.databind.node.ObjectNode) context.path("testChangeCompiler")).set("jvmArguments",
                json.valueToTree(ProofRuntimeIdentity.arguments(java.lang.management.ManagementFactory.getRuntimeMXBean().getInputArguments(),
                        output.getParent().getParent().resolve("project"))));
        var identity = new TestChangeProof.Identity(id, "a".repeat(40), "b".repeat(40), "c".repeat(64));
        ((com.fasterxml.jackson.databind.node.ObjectNode) context).set("testChangeReview", json.valueToTree(identity));
        var selectors = List.of(Cases.class.getName() + "#positive", Cases.class.getName() + "#negative");
        ((com.fasterxml.jackson.databind.node.ObjectNode) context).set("testChangeChecks",
                json.valueToTree(Map.of("positive", selectors.subList(0, 1), "negative", selectors.subList(1, 2))));
        Files.createDirectory(output);
        var observed = StaticProofRun.execute(id, selectors, output, json.writeValueAsBytes(context),
                args.length == 4 ? Path.of(args[3]) : null);
        var plan = new TestChangeProof.Plan(identity, new atf.tests.testchange.TestChangeProofChecks(
                selectors.subList(0, 1), selectors.subList(1, 2)));
        TestChangeProof.stage(plan, List.of(new TestChangeProof.Outcome(selectors.getFirst(), observed.get(selectors.getFirst()))),
                List.of(new TestChangeProof.Outcome(selectors.getLast(), observed.get(selectors.getLast()))), output);
    }

    @AtfComponentTest
    public static class Cases {
        @Test void positive() throws Exception {
            record("positive");
            AuditedAssertions.assertEquals(2, 1 + 1, "Original independent positive comparison");
        }

        @Test void negative() throws Exception {
            Path root = record("negative");
            AuditedAssertions.assertTrue(!System.getProperty("atf.proof.batch.control").equals("SECOND-CONTROL")
                    || Files.exists(root.resolve("allow-pass")), "The injected transient condition must be corrected");
        }

        private static Path record(String role) throws Exception {
            Path root = Path.of(System.getProperty("atf.proof.batch.root"));
            Files.writeString(root.resolve(System.getProperty("atf.proof.batch.control") + "-" + role + ".count"),
                    "executed\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return root;
        }
    }

    private BatchProofRecoveryFixture() { }
}
