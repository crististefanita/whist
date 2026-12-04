package atf.release.tools;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static atf.testkit.assertions.AuditedAssertions.assertTrue;

@AtfComponentTest
class LangGraphShadowCheckpointComponentTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String NODE_FIXTURE = """
            import { readFile, writeFile } from 'node:fs/promises';
            const [moduleUrl, checkpointFile] = process.argv.slice(1);
            const { bindProvenance, publishCheckpoint, readCheckpoint, sha256Of } = await import(moduleUrl);
            const binding = { sourceFingerprint: 'a'.repeat(64), pilotSha256: 'b'.repeat(64) };
            const tuple = { checkpoint: { id: 'planned' }, metadata: { step: 1 } };
            await publishCheckpoint(checkpointFile, binding, tuple);
            const original = await readFile(checkpointFile);
            """;

    @Test
    void checkpointPublicationPreservesBoundBytes(@TempDir Path scratch) throws Exception {
        JsonNode observed = runNode(scratch, """
                const restored = await readCheckpoint(checkpointFile, binding);
                let duplicate;
                try {
                    await publishCheckpoint(checkpointFile, binding, { ...tuple, metadata: { step: 2 } });
                } catch (error) {
                    duplicate = error.code;
                }
                console.log(JSON.stringify({
                    restored, duplicate, originalSha256: sha256Of(original),
                    retainedSha256: sha256Of(await readFile(checkpointFile))
                }));
                """);

        assertEquals("planned", observed.path("restored").path("checkpoint").path("id").asText(),
                "The saved tuple's checkpoint identity survives admission");
        assertEquals(1, observed.path("restored").path("metadata").path("step").asInt(),
                "The saved tuple's metadata survives admission");
        assertEquals("EEXIST", observed.path("duplicate").asText(),
                "Publishing a different tuple at the same path is refused");
        assertEquals(observed.path("originalSha256"), observed.path("retainedSha256"),
                "A refused duplicate leaves the original checkpoint bytes intact");
    }

    @Test
    void checkpointAdmissionRejectsForeignAndAlteredPayloads(@TempDir Path scratch) throws Exception {
        JsonNode observed = runNode(scratch, """
                const refusal = async action => {
                    try {
                        await action();
                        return 'accepted';
                    } catch (error) {
                        return error.message;
                    }
                };
                const foreignBinding = await refusal(() => readCheckpoint(checkpointFile, {
                    ...binding, sourceFingerprint: 'c'.repeat(64)
                }));
                const preserved = original.equals(await readFile(checkpointFile));
                const envelope = JSON.parse(original);
                envelope.payload += ' ';
                await writeFile(checkpointFile, JSON.stringify(envelope));
                const corrupt = await refusal(() => readCheckpoint(checkpointFile, binding));
                const releaseFingerprint = 'd'.repeat(64);
                const qualificationContext = { sourceSha256: binding.sourceFingerprint };
                const provenance = {
                    schemaVersion: 2, kind: 'live-source-components', qualificationContext,
                    sourceFingerprint: binding.sourceFingerprint, releaseFingerprint
                };
                const provenanceReceiptSha256 = sha256Of(JSON.stringify(provenance));
                const receipt = { ...provenance, provenanceReceiptSha256 };
                bindProvenance(receipt, { data: provenance, sha256: provenanceReceiptSha256 });
                const foreign = { ...provenance, releaseFingerprint: 'e'.repeat(64) };
                const foreignProvenance = await refusal(() => bindProvenance(receipt, {
                    data: foreign, sha256: sha256Of(JSON.stringify(foreign))
                }));
                console.log(JSON.stringify({ foreignBinding, preserved, corrupt, foreignProvenance }));
                """);

        assertEquals("The shadow checkpoint belongs to different inputs or pilot code.",
                observed.path("foreignBinding").asText(), "A foreign source cannot reuse the checkpoint");
        assertTrue(observed.path("preserved").asBoolean(), "Rejecting foreign input preserves the original");
        assertEquals("Invalid shadow checkpoint.", observed.path("corrupt").asText(),
                "Altered payload bytes fail the checksum check");
        assertEquals("The run receipt does not bind this source provenance.", observed.path("foreignProvenance").asText(),
                "An independently hashed but foreign provenance record is refused");
    }

    private static JsonNode runNode(Path scratch, String scenario) throws Exception {
        String module = Objects.requireNonNull(LangGraphShadowCheckpointComponentTest.class
                .getResource("/langgraph-shadow/checkpoint.mjs"), "Shadow checkpoint module").toExternalForm();
        Path log = scratch.resolve("node-checkpoint.log");
        Process child = new ProcessBuilder("node", "--input-type=module", "-e", NODE_FIXTURE + scenario,
                module, scratch.resolve("checkpoint.json").toString())
                .directory(scratch.toFile()).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            assertTrue(child.waitFor(30, TimeUnit.SECONDS), "The bounded Node checkpoint probe completed");
            String output = Files.readString(log);
            assertEquals(0, child.exitValue(), output);
            return JSON.readTree(output);
        } finally {
            if (child.isAlive()) child.destroyForcibly();
        }
    }
}
