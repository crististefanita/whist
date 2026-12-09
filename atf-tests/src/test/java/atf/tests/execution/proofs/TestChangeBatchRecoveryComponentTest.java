package atf.tests.execution.proofs;

import atf.android.evidence.component.ComponentInputs;
import atf.android.process.CommandProcess;
import atf.testkit.AtfComponentTest;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.governance.support.GovernanceProject;
import atf.tests.reporting.GameReportAudit;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(GameReportAudit.class)
class TestChangeBatchRecoveryComponentTest {
    private static final List<String> IDS = List.of("FIRST-CONTROL", "SECOND-CONTROL");
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Duration BATCH_DEADLINE = Duration.ofMinutes(5);
    @TempDir Path scratch;

    @Test void mixedBatchRecoveryExecutesOnlyTheFailedBodyAndPreservesOriginalReports(ComponentInputs inputs) throws Exception {
        prepare();
        inputs.add("Precondition", "Two real static-proof controls share a frozen source, compiler, classpath and runtime context. Only one negative body has a controlled transient failure. The PowerShell batch and JUnit recovery are production implementations; the Git review and transient condition are fixtures.");
        var first = run("initial", "", inputs);
        AuditedAssertions.assertEquals(1, first.exitCode(), diagnostic(first));
        var originals = hashes(scratch.resolve("initial/proofs.pending"));
        Files.writeString(scratch.resolve("allow-pass"), "corrected transient condition");
        var retry = run("retry", "initial", inputs);
        AuditedAssertions.assertEquals(0, retry.exitCode(), diagnostic(retry));
        for (String id : IDS) {
            var execution = JSON.readTree(scratch.resolve("retry/proofs/" + id + "/execution.json").toFile());
            int fresh = id.equals("SECOND-CONTROL") ? 1 : 0;
            AuditedAssertions.assertEquals(fresh, execution.at("/recovery/executedInvocationIds").size(), id);
            AuditedAssertions.assertEquals(2 - fresh, execution.at("/recovery/reusedInvocationIds").size(), id);
            AuditedAssertions.assertEquals(1L, count(id, "positive"));
            AuditedAssertions.assertEquals(id.equals("SECOND-CONTROL") ? 2L : 1L, count(id, "negative"));
            var proof = JSON.readTree(scratch.resolve("retry/proofs/" + id + "/proof.json").toFile());
            AuditedAssertions.assertEquals(id, proof.at("/identity/id").asText());
            AuditedAssertions.assertEquals("b".repeat(40), proof.at("/identity/commit").asText());
            inputs.add("Reused and executed population " + id, execution.path("recovery").toPrettyString());
        }
        AuditedAssertions.assertEquals(originals, hashes(scratch.resolve("initial/proofs.pending")),
                "Neither successful nor failed original attempt evidence is rewritten");
        var fallback = run("fallback", "", inputs);
        AuditedAssertions.assertEquals(0, fallback.exitCode(), diagnostic(fallback));
        for (String id : IDS) {
            AuditedAssertions.assertEquals(2L, count(id, "positive"));
            AuditedAssertions.assertEquals(id.equals("SECOND-CONTROL") ? 3L : 2L, count(id, "negative"));
        }
        inputs.add("Observed execution saving", "The corrected attempt executes 1 of 4 bodies; conservative fallback executes all 4. Original reports, checkpoints, captures and receipts remain byte-identical. Process timings are observations, not a release speed guarantee.");
        inputs.add("Original child diagnostics", diagnostic(first) + "\n" + diagnostic(retry) + "\n" + diagnostic(fallback));
    }

    @Test void sharedContextDriftAndAmbiguousBundlesCannotPromoteRecoveredProofs(ComponentInputs inputs) throws Exception {
        prepare();
        Files.writeString(scratch.resolve("allow-pass"), "ready");
        AuditedAssertions.assertEquals(0, run("initial", "", inputs).exitCode());
        var originals = hashes(scratch.resolve("initial/proofs"));
        Path firstControl = scratch.resolve("initial/proofs/FIRST-CONTROL");
        var originalContext = JSON.readTree(firstControl.resolve("proof-provenance.json").toFile());
        for (String field : List.of("sourceFingerprint", "releaseFingerprint", "qualificationContext",
                "testChangeReview", "testChangeChecks", "testChangeCompiler")) {
            var foreign = originalContext.deepCopy();
            ((com.fasterxml.jackson.databind.node.ObjectNode) foreign).put(field, "foreign identity");
            var rejected = AuditedAssertions.assertThrows(java.io.IOException.class,
                    () -> atf.tests.execution.recovery.InvocationRecovery.admit(firstControl, "testChanges:FIRST-CONTROL",
                            JSON.writeValueAsBytes(foreign), firstControl.resolve("proof-provenance.json"),
                            List.of("testChangeReview", "testChangeChecks", "testChangeCompiler")));
            inputs.add("Rejected input domain " + field, rejected.getMessage());
        }
        var context = JSON.readTree(scratch.resolve("context.json").toFile());
        ((com.fasterxml.jackson.databind.node.ObjectNode) context).put("sourceFingerprint", "d".repeat(64));
        JSON.writeValue(scratch.resolve("context.json").toFile(), context);
        var changed = run("changed", "initial", inputs);
        AuditedAssertions.assertEquals(1, changed.exitCode(), diagnostic(changed));
        AuditedAssertions.assertFalse(Files.exists(scratch.resolve("changed/proofs")));
        for (String id : IDS) {
            AuditedAssertions.assertEquals(1L, count(id, "positive"));
            AuditedAssertions.assertEquals(1L, count(id, "negative"));
        }
        Files.createDirectory(scratch.resolve("initial/proofs.pending"));
        var ambiguous = run("ambiguous", "initial", inputs);
        AuditedAssertions.assertEquals(1, ambiguous.exitCode(), diagnostic(ambiguous));
        AuditedAssertions.assertTrue(diagnostic(ambiguous).contains("TEST-CHANGE-BATCH-RESUME"));
        AuditedAssertions.assertFalse(Files.exists(scratch.resolve("ambiguous/proofs.pending")));
        AuditedAssertions.assertEquals(originals, hashes(scratch.resolve("initial/proofs")));
        inputs.add("Precondition and rejection", "All original controls passed. A changed shared source fingerprint rejects reuse before any body; an ambiguous prior bundle rejects before output preparation. The prior evidence remains unchanged.");
        inputs.add("Original rejection diagnostics", diagnostic(changed) + "\n" + diagnostic(ambiguous));
    }

    private void prepare() throws Exception {
        var context = JSON.createObjectNode();
        context.put("sourceFingerprint", "a".repeat(64)).put("releaseFingerprint", "b".repeat(64));
        context.putObject("qualificationContext").put("identitySha256", "c".repeat(64));
        context.put("inputPartCharacters", 16384);
        context.putObject("testChangeCompiler").put("compilerFingerprint", "1".repeat(64))
                .put("toolFingerprint", "2".repeat(64)).put("buildFingerprint", "3".repeat(64))
                .put("classpathSha256", "4".repeat(64)).put("javaRuntime", "fixture-jdk");
        JSON.writeValue(scratch.resolve("context.json").toFile(), context);
    }

    private CommandProcess.Output run(String attempt, String previous, ComponentInputs inputs) throws Exception {
        Path output = Files.createDirectory(scratch.resolve(attempt));
        Path launcher = scratch.resolve("batch.ps1");
        Files.writeString(launcher, """
                $ErrorActionPreference='Stop'
                . $env:ATF_TEST_BATCH_HELPER
                [IO.Directory]::CreateDirectory((Join-Path $env:ATF_TEST_BATCH_OUTPUT 'project')) | Out-Null
                $suiteTemp = Join-Path $env:ATF_TEST_BATCH_OUTPUT 'component-jvm-temp'
                [IO.Directory]::CreateDirectory($suiteTemp) | Out-Null
                Invoke-AtfTestChangeBatch -RunRoot $env:ATF_TEST_BATCH_OUTPUT -PreviousRoot $env:ATF_TEST_BATCH_PREVIOUS -ReadPlan {
                    foreach($id in @('FIRST-CONTROL','SECOND-CONTROL')) {
                        [pscustomobject]@{id=$id;base=('a'*40);commit=('b'*40);diffSha256=('c'*64)}
                    }
                } -RunControl {
                    param($id,$output,$previous)
                    $arguments=@('-Xmx256m','-XX:ActiveProcessorCount=2',"-Djava.io.tmpdir=$suiteTemp",'-cp',$env:ATF_TEST_BATCH_CLASSPATH,
                        'atf.tests.execution.proofs.BatchProofRecoveryFixture',$env:ATF_TEST_BATCH_ROOT,$id,$output)
                    if($previous) {$arguments += $previous}
                    & $env:ATF_TEST_BATCH_JAVA @arguments *> (Join-Path $env:ATF_TEST_BATCH_OUTPUT "$id.log")
                    $LASTEXITCODE
                } -CheckSnapshot {}
                """);
        long started = System.nanoTime();
        try {
            return CommandProcess.execute(List.of("pwsh", "-NoProfile", "-NonInteractive", "-File", launcher.toString()),
                Map.of("ATF_TEST_BATCH_HELPER", GovernanceProject.locateProjectRoot().resolve("scripts/AtfTestChangeBatch.ps1").toString(),
                        "ATF_TEST_BATCH_ROOT", scratch.toString(), "ATF_TEST_BATCH_OUTPUT", output.toString(),
                        "ATF_TEST_BATCH_PREVIOUS", previous.isEmpty() ? "" : scratch.resolve(previous).toString(),
                        "ATF_TEST_BATCH_JAVA", Path.of(System.getProperty("java.home"), "bin/java.exe").toString(),
                        "ATF_TEST_BATCH_CLASSPATH", System.getProperty("java.class.path")), BATCH_DEADLINE, true);
        } finally {
            var observation = new StringBuilder("budgetSeconds=%d; elapsedNanos=%d".formatted(
                    BATCH_DEADLINE.toSeconds(), System.nanoTime() - started));
            for (String id : IDS) {
                Path log = output.resolve(id + ".log");
                if (Files.isRegularFile(log)) observation.append("\n").append(id).append(": ").append(Files.readString(log));
            }
            inputs.add("Original batch attempt " + attempt, observation.toString());
        }
    }

    private long count(String id, String role) throws Exception { return Files.readAllLines(scratch.resolve(id + "-" + role + ".count")).size(); }

    private static Map<String, String> hashes(Path root) throws Exception {
        var hashes = new LinkedHashMap<String, String>();
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(Files::isRegularFile).sorted().toList())
                hashes.put(root.relativize(file).toString(), HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))));
        }
        return hashes;
    }

    private static String diagnostic(CommandProcess.Output output) { return new String(output.stdout(), StandardCharsets.UTF_8) + output.stderr(); }
}
