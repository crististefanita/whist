package atf.tests.governance.source.changes;

import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.reporting.GameReportAudit;
import atf.tests.testchange.TestChangeProof;
import atf.tests.testchange.TestChangeReview;
import atf.tests.testchange.TestChangeAdmissionCli;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static atf.tests.governance.source.changes.TestChangeGitFixture.BASELINE;
import static atf.tests.governance.source.changes.TestChangeGitFixture.FEEDBACK;
import static atf.tests.governance.source.changes.TestChangeGitFixture.RESOURCE;
import static atf.tests.governance.source.changes.TestChangeGitFixture.TEST;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class TestChangeProofComponentTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 15);
    private static final String ID = "FIXTURE-TEST-PROOF";
    private static final String POSITIVE = "example.component.ValidReviewTest#acceptsExactInputs";
    private static final String NEGATIVE = "example.component.ValidReviewTest#rejectsStaleInput";
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test void admissionUsesTheSameProofVerdictAndDiagnosticsAsFinalGovernance(@TempDir Path root) throws Exception {
        var fixture = fixture(root);
        AuditedAssertions.assertEquals("PASS", admission(fixture, Map.of(TestChangeProof.ROOT_ENV,
                fixture.directory().getParent().toString())).path("status").asText());
        AuditedAssertions.assertEquals(List.of(), fixture.verify().diagnostics());
        byte[] original = Files.readAllBytes(fixture.directory().resolve(TestChangeProof.RECEIPT));
        for (String defect : List.of("COMMIT", "NEGATIVE", "REPORT", "MISSING")) {
            var receipt = (ObjectNode) JSON.readTree(original);
            Files.writeString(fixture.directory().resolve(TestChangeProof.REPORT), "<html>fixture report</html>");
            if (defect.equals("COMMIT")) ((ObjectNode) receipt.get("identity")).put("commit", "a".repeat(40));
            if (defect.equals("NEGATIVE")) receipt.putArray("negative");
            fixture.write(receipt);
            if (defect.equals("REPORT")) Files.writeString(fixture.directory().resolve(TestChangeProof.REPORT), "altered");
            Map<String,String> environment = defect.equals("MISSING") ? Map.of()
                    : Map.of(TestChangeProof.ROOT_ENV, fixture.directory().getParent().toString());
            var canonical = AuditedAssertions.assertThrows(IOException.class,
                    () -> TestChangeReview.verify(fixture.git().root, fixture.git().base, environment, TODAY));
            var response = admission(fixture, environment);
            AuditedAssertions.assertEquals("BLOCKED", response.path("status").asText(), defect);
            AuditedAssertions.assertEquals(canonical.getMessage(), response.path("diagnostics").get(0).asText(), defect);
        }
    }

    @Test void admissionRechecksChangedSourcesAndSeparatesProofGeneration(@TempDir Path root,
                                                                          atf.android.evidence.component.ComponentInputs inputs) throws Exception {
        var fixture = fixture(root);
        Map<String,String> environment = Map.of(TestChangeProof.ROOT_ENV, fixture.directory().getParent().toString());
        AuditedAssertions.assertEquals("PASS", admission(fixture, environment).path("status").asText());
        fixture.git().put(RESOURCE, "changed after early admission");
        var changed = admission(fixture, environment);
        AuditedAssertions.assertEquals("BLOCKED", changed.path("status").asText());
        AuditedAssertions.assertTrue(changed.path("diagnostics").get(0).asText().contains("TEST-CHANGE-PROOF-DIRTY"));
        fixture.git().git("restore", "--", RESOURCE);
        var bytes = new ByteArrayOutputStream();
        int exit = TestChangeAdmissionCli.run(new String[]{"--root", fixture.git().root.toString(), "--base",
                fixture.git().base, "--generate", "--control", ID}, Map.of(), TODAY, new PrintStream(bytes));
        var generated = JSON.readTree(bytes.toByteArray());
        AuditedAssertions.assertEquals(0, exit);
        AuditedAssertions.assertEquals("GENERATE", generated.path("mode").asText());
        AuditedAssertions.assertEquals(ID, generated.path("controls").get(0).asText());
        AuditedAssertions.assertEquals(1, generated.path("measurements").path("snapshotPasses").asInt(),
                "One protected Git snapshot is shared by the generation decision");
        AuditedAssertions.assertEquals(1, generated.path("measurements").path("reviewPasses").asInt(),
                "Control parsing and static selector validation run once per generation");
        AuditedAssertions.assertEquals(1, generated.path("measurements").path("protectedDiffDigests").asInt(),
                "One exact protected diff digest is shared by every selected control");
        AuditedAssertions.assertEquals(2, generated.path("measurements").path("stableCheckoutChecks").asInt(),
                "A clean-state and HEAD check surrounds the shared digest without rescanning all source inputs");
        AuditedAssertions.assertTrue(generated.path("measurements").path("elapsedMs").asLong() >= 0);
        inputs.add("Proof-generation phase counts", generated.path("measurements").toPrettyString());
        inputs.add("Cost reduction boundary", "The former generation path performed one raw Git snapshot, a full requiredProofs review and a full inspect review. The new path performs one source/control review, shares one protected raw-diff digest across all controls, then checks the clean checkout and HEAD without re-enumerating source inputs. The Extent records the actual elapsed time; it does not claim a build-time speedup.");
        AuditedAssertions.assertEquals("BLOCKED", admission(fixture, Map.of()).path("status").asText(),
                "Generation admission never becomes authorization for a normal collection");
        fixture.git().put(BASELINE, verified(fixture.git(), ID, RESOURCE)
                .replace(TODAY.toString(), TODAY.minusDays(1).toString()));
        var canonical = TestChangeReview.verify(fixture.git().root, fixture.git().base, environment, TODAY);
        AuditedAssertions.assertEquals(canonical.diagnostics().getFirst(),
                admission(fixture, environment).path("diagnostics").get(0).asText());
        AuditedAssertions.assertTrue(canonical.diagnostics().getFirst().startsWith("TEST-CHANGE-EXPIRED"));
    }

    private static com.fasterxml.jackson.databind.JsonNode admission(Fixture fixture, Map<String,String> environment) throws Exception {
        var bytes = new ByteArrayOutputStream();
        int exit = TestChangeAdmissionCli.run(new String[]{"--root", fixture.git().root.toString(), "--base", fixture.git().base},
                environment, TODAY, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        var result = JSON.readTree(bytes.toByteArray());
        AuditedAssertions.assertEquals(result.path("status").asText().equals("PASS") ? 0 : 2, exit);
        return result;
    }


    @Test void proofMatchesExactGitReviewAndDeclaredCases(@TempDir Path root) throws Exception {
        var fixture = fixture(root);
        var plan = fixture.plan();
        AuditedAssertions.assertEquals(fixture.git().base, plan.identity().base());
        AuditedAssertions.assertEquals(fixture.git().git("rev-parse", "HEAD"), plan.identity().commit());
        AuditedAssertions.assertTrue(plan.identity().diffSha256().matches("[a-f0-9]{64}"));
        AuditedAssertions.assertEquals(List.of(), fixture.verify().diagnostics());
    }

    @Test void proofFromAnotherCommitCannotBeReused(@TempDir Path root) throws Exception {
        var fixture = fixture(root);
        fixture.git().put(RESOURCE, "{\"revision\":2}\n");
        fixture.git().commit("second candidate with the same paths");
        refused(fixture, "COMMIT");
        var changed = fixture.receipt();
        ((ObjectNode) changed.get("identity")).put("commit", fixture.git().git("rev-parse", "HEAD"));
        fixture.write(changed);
        refused(fixture, "DIFF");
    }

    @Test void requiredProofsIncludeEveryVerifiedControlOfTheCommittedDiff(@TempDir Path root) throws Exception {
        var git = new TestChangeGitFixture(Files.createDirectory(root.resolve("checkout")));
        git.put(RESOURCE, "{\"revision\":1}\n");
        git.put(TEST, "package demo;\nclass Changed {}\n");
        git.put("pom.xml", "<project><!-- new --> </project>\n");
        String second = "ANOTHER-TEST-PROOF";
        git.put(BASELINE, verified(git, ID, RESOURCE) + "\n" + verified(git, second, TEST));
        git.put(FEEDBACK, git.control("ACTIVE-ONLY", "ACTIVE", git.base, TODAY.toString(), false, "pom.xml"));
        git.commit("two verified controls and one approved control");
        String head = git.git("rev-parse", "HEAD");
        AuditedAssertions.assertEquals(List.of(second, ID), TestChangeReview.requiredProofs(git.root, git.base, head, TODAY));
        var plans = TestChangeReview.requiredProofPlans(git.root, git.base, head, TODAY);
        AuditedAssertions.assertEquals(List.of(second, ID), plans.stream().map(plan -> plan.identity().id()).toList());
        for (var plan : plans) {
            AuditedAssertions.assertEquals(git.base, plan.identity().base());
            AuditedAssertions.assertEquals(head, plan.identity().commit());
            AuditedAssertions.assertTrue(plan.identity().diffSha256().matches("[a-f0-9]{64}"));
            AuditedAssertions.assertTrue(!plan.checks().positive().isEmpty() && !plan.checks().negative().isEmpty());
        }
        git.put("README.md", "changed during proof generation");
        var error = AuditedAssertions.assertThrows(IOException.class,
                () -> TestChangeReview.requiredProofs(git.root, git.base, head, TODAY));
        AuditedAssertions.assertTrue(error.getMessage().contains("TEST-CHANGE-PROOF-DIRTY"), error.getMessage());
    }

    @Test void proofWithoutPassingNegativeControlIsRefused(@TempDir Path root) throws Exception {
        var fixture = fixture(root);
        var receipt = fixture.receipt();
        receipt.remove("negative");
        refusedAfterEdit(fixture, receipt, "negative");
        receipt.putArray("negative");
        refusedAfterEdit(fixture, receipt, "TEST-CHANGE-PROOF-NEGATIVE");
        receipt.withArray("negative").addObject().put("selector", NEGATIVE).put("verdict", "ABORTED");
        refusedAfterEdit(fixture, receipt, "TEST-CHANGE-PROOF-NEGATIVE");
        ((ObjectNode) receipt.withArray("negative").get(0)).put("verdict", "PASS");
        fixture.write(receipt);
        AuditedAssertions.assertEquals(List.of(), fixture.verify().diagnostics());
    }

    @Test void proofRequiresTheSameIdentityAndReportBytes(@TempDir Path root) throws Exception {
        var fixture = fixture(root);
        var receipt = fixture.receipt();
        ((ObjectNode) receipt.get("identity")).put("id", "ANOTHER-CONTROL");
        refusedAfterEdit(fixture, receipt, "TEST-CHANGE-PROOF-ID");
        ((ObjectNode) receipt.get("identity")).put("id", ID).put("base", "b".repeat(40));
        refusedAfterEdit(fixture, receipt, "TEST-CHANGE-PROOF-BASE");
        ((ObjectNode) receipt.get("identity")).put("base", fixture.git().base);
        fixture.write(receipt);
        Files.writeString(fixture.directory().resolve(TestChangeProof.REPORT), "<html>changed</html>");
        refused(fixture, "REPORT");
    }

    @Test void verifiedControlNeedsProofAndCleanCommittedInputs(@TempDir Path root) throws Exception {
        var fixture = fixture(root);
        var missing = AuditedAssertions.assertThrows(IOException.class, () -> TestChangeReview.verify(fixture.git().root,
                fixture.git().base, Map.of(), TODAY));
        AuditedAssertions.assertTrue(missing.getMessage().contains("TEST-CHANGE-PROOF-MISSING"));
        fixture.git().put(RESOURCE, "dirty");
        refused(fixture, "DIRTY");
        fixture.git().git("restore", "--", RESOURCE);
        fixture.git().put(TestChangeGitFixture.IGNORED, "uncommitted source");
        // The ignored input must be covered by the diff gate before proof eligibility is considered.
        AuditedAssertions.assertTrue(fixture.verify().diagnostics().stream()
                .anyMatch(message -> message.startsWith("TEST-CHANGE-UNCOVERED")));
        Files.delete(fixture.git().root.resolve(TestChangeGitFixture.IGNORED));
        fixture.git().put(BASELINE, fixture.git().control(ID, "VERIFIED", fixture.git().base, TODAY.toString(), false, RESOURCE));
        fixture.git().commit("declaration without checks");
        refused(fixture, "CHECKS");
    }

    @Test void generatedIgnoredOutputsDoNotInvalidateProofButIgnoredProtectedSourcesDo(@TempDir Path root) throws Exception {
        var fixture = fixture(root);
        Path exclude = fixture.git().root.resolve(".git/info/exclude");
        Files.writeString(exclude, "\n**/build/**\n", java.nio.file.StandardOpenOption.APPEND);
        Path generatedPom = fixture.git().root.resolve("whist-lab-app/game-core/build/tmp/.cache/expanded/fixture/pom.xml");
        Files.createDirectories(generatedPom.getParent());
        Files.writeString(generatedPom, "generated Gradle cache metadata");
        var plan = TestChangeReview.proofPlan(fixture.git().root, fixture.git().base, ID, TODAY);
        AuditedAssertions.assertTrue(plan.identity().diffSha256().matches("[a-f0-9]{64}"),
                "Ignored build output does not invalidate a proof over the same reviewed source diff");

        String ignoredSource = "nested/module/src/test/java/demo/Ignored.java";
        Path source = fixture.git().root.resolve(ignoredSource);
        Files.createDirectories(source.getParent());
        Files.writeString(source, "class Ignored {}\n");
        Files.writeString(exclude, "\n" + ignoredSource + "\n", java.nio.file.StandardOpenOption.APPEND);
        var review = TestChangeReview.inspect(fixture.git().root, fixture.git().base, Map.of(), TODAY);
        AuditedAssertions.assertTrue(review.diagnostics().stream()
                .anyMatch(message -> message.startsWith("TEST-CHANGE-UNCOVERED")),
                "An ignored protected source remains visible to fail-closed control selection");
    }

    private static Fixture fixture(Path root) throws Exception {
        var git = new TestChangeGitFixture(Files.createDirectory(root.resolve("checkout")));
        git.put(RESOURCE, "{\"revision\":1}\n");
        git.put(BASELINE, verified(git, ID, RESOURCE));
        git.commit("review candidate");
        Path directory = Files.createDirectories(root.resolve("proofs").resolve(ID)).toRealPath();
        var fixture = new Fixture(git, directory);
        Files.writeString(directory.resolve(TestChangeProof.REPORT), "<html>fixture report</html>");
        TestChangeProof.stage(fixture.plan(), List.of(new TestChangeProof.Outcome(POSITIVE, "PASS")),
                List.of(new TestChangeProof.Outcome(NEGATIVE, "PASS")), directory);
        Files.move(directory.resolve(TestChangeProof.PENDING), directory.resolve(TestChangeProof.RECEIPT));
        return fixture;
    }

    private static String verified(TestChangeGitFixture git, String id, String path) {
        return git.control(id, "VERIFIED", git.base, TODAY.toString(), false, path)
                .replace("    paths:", "    checks:\n      positive: ['" + POSITIVE
                        + "']\n      negative: ['" + NEGATIVE + "']\n    paths:");
    }

    private static void refused(Fixture fixture, String code) {
        var error = AuditedAssertions.assertThrows(IOException.class, fixture::verify);
        AuditedAssertions.assertTrue(error.getMessage().contains("TEST-CHANGE-PROOF-" + code), error.getMessage());
    }

    private static void refusedAfterEdit(Fixture fixture, ObjectNode receipt, String diagnostic) throws IOException {
        fixture.write(receipt);
        var error = AuditedAssertions.assertThrows(IOException.class, fixture::verify);
        AuditedAssertions.assertTrue(error.getMessage().contains(diagnostic), error.getMessage());
    }

    private record Fixture(TestChangeGitFixture git, Path directory) {
        TestChangeProof.Plan plan() throws Exception {
            return TestChangeReview.proofPlan(git.root, git.base, ID, TODAY);
        }

        TestChangeReview.Result verify() throws Exception {
            return TestChangeReview.verify(git.root, git.base,
                    Map.of(TestChangeProof.ROOT_ENV, directory.getParent().toString()), TODAY);
        }

        ObjectNode receipt() throws IOException {
            return (ObjectNode) JSON.readTree(directory.resolve(TestChangeProof.RECEIPT).toFile());
        }

        void write(ObjectNode receipt) throws IOException {
            JSON.writeValue(directory.resolve(TestChangeProof.RECEIPT).toFile(), receipt);
        }
    }
}
