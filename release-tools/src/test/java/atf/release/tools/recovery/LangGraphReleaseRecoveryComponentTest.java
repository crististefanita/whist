package atf.release.tools.recovery;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static atf.testkit.assertions.AuditedAssertions.assertTrue;

@AtfComponentTest
class LangGraphReleaseRecoveryComponentTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String EVIDENCE = "admit-evidence";
    private static final String EVALUATE = "evaluate";
    private static final String VERIFY = "verify-verdict";
    private static final String READY = "READY_FOR_HUMAN_REVIEW";
    private static final String SUBPROCESS = """
            import { appendFile } from 'node:fs/promises';
            const [moduleUrl, root, commandLog, source, resume, stopAfter, publishCompletion] = process.argv.slice(1);
            const { executeReleaseFlow } = await import(moduleUrl);
            const verdict = { exitCode: 0, verdict: 'READY_FOR_HUMAN_REVIEW', verdictSha256: 'a'.repeat(64) };
            const execute = async stage => {
              await appendFile(commandLog, stage + '\\n');
              return stage === 'admit-evidence' ? { exitCode: 0 } : verdict;
            };
            const graphRunner = async ({pending, dispatch}) => {
              if (!pending.length) throw new Error('Empty graph was dispatched');
              for (const stage of pending) await dispatch(stage);
            };
            try {
              const result = await executeReleaseFlow({
                root, binding: {source}, resume: resume === 'true', stopAfter: stopAfter || undefined,
                publishCompletion: publishCompletion === 'true', execute, graphRunner
              });
              console.log(JSON.stringify({result}));
            } catch (error) {
              console.log(JSON.stringify({error: error.message}));
            }
            """;

    @Test
    void reusesSealedStagesAcrossProcesses(@TempDir Path scratch) throws Exception {
        Path uninterrupted = Files.createDirectory(scratch.resolve("uninterrupted"));
        Path interrupted = Files.createDirectory(scratch.resolve("interrupted"));
        Path directLog = scratch.resolve("direct.commands");
        Path resumedLog = scratch.resolve("resumed.commands");
        JsonNode direct = result(run(uninterrupted, directLog, "source", false, ""));
        assertEquals("COMPLETE", direct.path("status").asText(), "The uninterrupted execution completes");
        assertEquals(READY, direct.path("verdict").asText(), "The fixture evaluator's verdict is preserved");

        JsonNode first = result(run(interrupted, resumedLog, "source", false, EVIDENCE));
        assertEquals("PAUSED", first.path("status").asText(), "The initial process pauses after evidence admission");
        assertStages(List.of(EVIDENCE), first.path("executed"), "Only evidence admission ran before the first interruption");
        Path evidenceReceipt = interrupted.resolve("01-admit-evidence.json");
        String evidenceHash = digest(evidenceReceipt);

        JsonNode second = result(run(interrupted, resumedLog, "source", true, EVALUATE));
        assertEquals("PAUSED", second.path("status").asText(), "The new process pauses after evaluation");
        assertStages(List.of(EVIDENCE), second.path("reused"), "The admitted evidence is reused after restart");
        assertStages(List.of(EVALUATE), second.path("executed"), "Only the pending evaluator ran before the second interruption");
        Path evaluatorReceipt = interrupted.resolve("02-evaluate.json");
        String evaluatorHash = digest(evaluatorReceipt);

        JsonNode resumed = result(run(interrupted, resumedLog, "source", true, ""));
        assertEquals("COMPLETE", resumed.path("status").asText(), "The second restart completes verification");
        assertStages(List.of(VERIFY), resumed.path("executed"), "Final verification is the only pending command");
        assertStages(List.of(EVIDENCE, EVALUATE), resumed.path("reused"), "Both sealed stages were reused");
        assertEquals(direct.path("verdict"), resumed.path("verdict"), "The two interruptions preserve the final verdict");
        assertEquals(evidenceHash, digest(evidenceReceipt), "Recovery keeps the original evidence receipt bytes");
        assertEquals(evaluatorHash, digest(evaluatorReceipt), "Recovery keeps the original evaluator receipt bytes");
        assertEquals(List.of(EVIDENCE, EVALUATE, VERIFY), Files.readAllLines(directLog), "The direct run calls each command once in order");
        JsonNode reopened = result(run(interrupted, resumedLog, "source", true, ""));
        assertEquals(resumed.path("receipts"), reopened.path("receipts"), "Reopening preserves every accepted receipt and its timing");
        assertEquals(resumed.path("verdict"), reopened.path("verdict"), "Reopening returns the accepted verdict");
        assertStages(List.of(EVIDENCE, EVALUATE, VERIFY), reopened.path("reused"), "The complete prefix is reused");
        assertStages(List.of(), reopened.path("executed"), "A completed replay schedules no graph work");
        assertEquals(Files.readAllLines(directLog), Files.readAllLines(resumedLog), "Across processes, no command is repeated or lost");
    }

    @Test
    void publishesOnlyAnAlreadyCompletedReplay(@TempDir Path scratch) throws Exception {
        Path root = Files.createDirectory(scratch.resolve("attempt"));
        Path commands = scratch.resolve("commands.log");
        Path publication = root.resolve("completed-replay.json");
        result(run(root, commands, "source", false, EVIDENCE));
        JsonNode pending = run(root, commands, "source", true, "", true);
        assertEquals("RELEASE_RECOVERY_COMPLETION_REQUIRES_REPLAY", pending.path("error").asText());
        assertTrue(Files.notExists(publication), "A partial run publishes no completion file");
        assertEquals(List.of(EVIDENCE), Files.readAllLines(commands), "Publication cannot dispatch pending work");
        JsonNode accepted = result(run(root, commands, "source", true, ""));
        JsonNode replay = result(run(root, commands, "source", true, "", true));
        JsonNode envelope = JSON.readTree(Files.readAllBytes(publication));
        JsonNode bound = JSON.readTree(envelope.path("payload").asText());
        assertEquals(replay, bound.path("tuple"), "The complete result is published with the checkpoint envelope");
        assertEquals(accepted.path("receipts").get(2).path("sha256"), bound.at("/binding/lastReceiptSha256"));
        assertStages(List.of(), replay.path("executed"), "Publishing the replay repeats no commands");
        assertEquals(List.of(EVIDENCE, EVALUATE, VERIFY), Files.readAllLines(commands));
    }

    @Test
    void preservesAnUnadmittedVerdictAndResumesAtEvaluation(@TempDir Path scratch) throws Exception {
        Path root = Files.createDirectory(scratch.resolve("attempt"));
        Path commands = scratch.resolve("commands.log");
        result(run(root, commands, "source", false, EVIDENCE));
        Path verdict = root.resolve("verdict.json");
        Files.writeString(verdict, "{\"partial\":true}");
        String oldVerdict = digest(verdict);
        String evidence = digest(root.resolve("01-admit-evidence.json"));

        JsonNode resumed = result(run(root, commands, "source", true, ""));
        assertStages(List.of(EVIDENCE), resumed.path("reused"), "The evidence receipt is still admitted");
        assertStages(List.of(EVALUATE, VERIFY), resumed.path("executed"), "Only the pending stages execute");
        try (var files = Files.list(root)) {
            var archived = files.filter(path -> path.getFileName().toString().startsWith("unadmitted-verdict-")).toList();
            assertEquals(1, archived.size(), "The verdict without an evaluator receipt is retained once");
            assertEquals(oldVerdict, digest(archived.getFirst()), "Recovery preserves the exact unfinished output");
        }
        assertTrue(Files.notExists(verdict), "The old verdict cannot be read as this evaluator's output");
        assertEquals(evidence, digest(root.resolve("01-admit-evidence.json")), "The admitted evidence bytes stay unchanged");
        assertEquals(List.of(EVIDENCE, EVALUATE, VERIFY), Files.readAllLines(commands), "No accepted command repeats");
    }

    @Test
    void resumeRequiresAnExistingAttemptAndInitCannotRestartIt(@TempDir Path scratch) throws Exception {
        Path root = Files.createDirectory(scratch.resolve("attempt"));
        Path commands = scratch.resolve("commands.log");
        JsonNode missing = run(root, commands, "source", true, "");
        assertEquals("RELEASE_RECOVERY_RUN_REQUIRED", missing.path("error").asText(), "Resume on an empty root fails visibly");
        assertTrue(Files.notExists(commands) && Files.notExists(root.resolve("run.json")), "Missing recovery identity starts no stage and creates no attempt");

        JsonNode first = result(run(root, commands, "source", false, EVIDENCE));
        String identity = digest(root.resolve("run.json"));
        JsonNode fresh = run(root, commands, "source", false, "");
        assertEquals("RELEASE_RECOVERY_RUN_ALREADY_INITIALIZED", fresh.path("error").asText(), "A second initialization must use another root");
        assertEquals(List.of(EVIDENCE), Files.readAllLines(commands), "Rejected initialization cannot repeat evidence admission");
        assertEquals(identity, digest(root.resolve("run.json")), "The attempt identity stays byte-identical");

        JsonNode resumed = result(run(root, commands, "source", true, ""));
        assertEquals(first.path("runId"), resumed.path("runId"), "Resume continues the initialized attempt");
        assertStages(List.of(EVALUATE, VERIFY), resumed.path("executed"), "Only pending commands run");
        assertEquals(List.of(EVIDENCE, EVALUATE, VERIFY), Files.readAllLines(commands), "Each stage dispatches exactly once");
    }

    @Test
    void rejectsTamperedOrForeignRecoveryBeforeCommands(@TempDir Path scratch) throws Exception {
        Path root = Files.createDirectory(scratch.resolve("attempt"));
        Path commands = scratch.resolve("commands.log");
        result(run(root, commands, "original", false, EVIDENCE));
        Path evidenceReceipt = root.resolve("01-admit-evidence.json");
        String originalDigest = digest(evidenceReceipt);

        JsonNode foreign = run(root, commands, "foreign", true, "");
        assertEquals("The shadow checkpoint belongs to different inputs or pilot code.",
                foreign.path("error").asText(), "A different source cannot resume the saved attempt");
        assertEquals(originalDigest, digest(evidenceReceipt), "Refusing a foreign attempt preserves the receipt");
        assertEquals(List.of(EVIDENCE), Files.readAllLines(commands), "Foreign input was refused before any command");

        String original = Files.readString(evidenceReceipt);
        ObjectNode envelope = (ObjectNode) JSON.readTree(original);
        JsonNode payload = JSON.readTree(envelope.path("payload").asText());
        ((ObjectNode) payload.at("/tuple/outcome")).put("exitCode", 2);
        envelope.put("payload", payload.toString());
        Files.writeString(evidenceReceipt, envelope.toString());
        JsonNode tampered = run(root, commands, "original", true, "");
        assertEquals("Invalid shadow checkpoint.", tampered.path("error").asText(), "The altered command receipt is refused");
        assertEquals(List.of(EVIDENCE), Files.readAllLines(commands), "The invalid receipt was refused before evaluation or verifier");
    }

    private static JsonNode run(Path root, Path commands, String source, boolean resume, String stopAfter) throws Exception {
        return run(root, commands, source, resume, stopAfter, false);
    }

    private static JsonNode run(Path root, Path commands, String source, boolean resume, String stopAfter, boolean publishCompletion) throws Exception {
        String module = Objects.requireNonNull(LangGraphReleaseRecoveryComponentTest.class
                .getResource("/langgraph-shadow/release-recovery.mjs"), "Release recovery module").toExternalForm();
        Path output = Files.createTempFile(root.getParent(), "release-recovery-node-", ".log");
        Process child = new ProcessBuilder("node", "--input-type=module", "-e", SUBPROCESS, module,
                root.toString(), commands.toString(), source, Boolean.toString(resume), stopAfter, Boolean.toString(publishCompletion))
                .directory(root.getParent().toFile()).redirectErrorStream(true).redirectOutput(output.toFile()).start();
        try {
            child.waitFor();
            String response = Files.readString(output);
            assertEquals(0, child.exitValue(), response);
            return JSON.readTree(response);
        } finally {
            if (child.isAlive()) child.destroyForcibly();
        }
    }

    private static JsonNode result(JsonNode response) {
        assertTrue(response.has("result"), response.toString());
        return response.path("result");
    }

    private static void assertStages(List<String> expected, JsonNode observed, String message) {
        assertEquals(JSON.valueToTree(expected), observed, message);
    }

    private static String digest(Path receipt) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(receipt)));
    }
}
