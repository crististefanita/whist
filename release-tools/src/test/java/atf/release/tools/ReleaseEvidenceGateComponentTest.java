package atf.release.tools;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.Tag;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

import static atf.testkit.assertions.AuditedAssertions.*;

@Tag("component")
@AtfComponentTest
class ReleaseEvidenceGateComponentTest {
    @Test void verifiesTheExactBytesForEveryDeclaredEvidenceFile(@TempDir Path scratch) throws Exception {
        Path candidate = Files.createDirectory(scratch.resolve("candidate"));
        byte[] receipt = "component receipt".getBytes(StandardCharsets.UTF_8);
        Files.createDirectories(candidate.resolve("reports"));
        String[] rows = new String[5];
        for (int i = 0; i < rows.length; i++) {
            String relative = "reports/component-" + i;
            byte[] content = i == 0 ? new byte[128 * 1024 + 1] : receipt;
            Files.write(candidate.resolve(relative), content);
            rows[i] = row(relative, content.length, sha256(content));
        }
        Path manifest = writeManifest(candidate, rows);
        byte[] original = Files.readAllBytes(manifest);

        ReleaseEvidenceGate.Result result = new ReleaseEvidenceGate().verify(candidate, manifest);

        assertEquals(rows.length, result.filesVerified());
        assertEquals(sha256(original), result.manifestSha256());
        assertArrayEquals(original, Files.readAllBytes(manifest));
    }

    @Test void changedBytesAndEscapingOrPrivatePathsAreRejected(@TempDir Path scratch) throws Exception {
        Path candidate = Files.createDirectory(scratch.resolve("candidate"));
        Files.createDirectories(candidate.resolve("reports"));
        Files.writeString(candidate.resolve("reports/component.json"), "changed bytes");
        Path wrongHash = writeManifest(candidate, "reports/component.json", 12, "0".repeat(64));
        assertEquals("RELEASE_EVIDENCE_BYTES_OR_HASH:reports/component.json",
                assertThrows(IllegalArgumentException.class, () -> new ReleaseEvidenceGate().verify(candidate, wrongHash)).getMessage());

        Path traversal = writeManifest(candidate, "../outside.json", 1, "0".repeat(64));
        assertEquals("RELEASE_EVIDENCE_PATH_INVALID",
                assertThrows(IllegalArgumentException.class, () -> new ReleaseEvidenceGate().verify(candidate, traversal)).getMessage());

        Path privateKey = writeManifest(candidate, "release-tools/.atf-signing/whist-android-test.keystore", 1, "0".repeat(64));
        assertEquals("RELEASE_EVIDENCE_PRIVATE_SIGNING_PATH",
                assertThrows(IllegalArgumentException.class, () -> new ReleaseEvidenceGate().verify(candidate, privateKey)).getMessage());
    }

    @Test void concurrentChecksReportTheFirstManifestFailure(@TempDir Path scratch) throws Exception {
        Path candidate = Files.createDirectory(scratch.resolve("candidate"));
        byte[] receipt = new byte[128 * 1024 + 1];
        String wrongHash = sha256(receipt);
        receipt[receipt.length - 1] = 1;
        Files.write(candidate.resolve("first.bin"), receipt);
        Path manifest = writeManifest(candidate,
                row("first.bin", receipt.length, wrongHash),
                row("missing.bin", 1, "0".repeat(64)),
                row("invalid.bin", -1, "0".repeat(64)));

        assertEquals("RELEASE_EVIDENCE_BYTES_OR_HASH:first.bin",
                assertThrows(IllegalArgumentException.class, () -> new ReleaseEvidenceGate().verify(candidate, manifest)).getMessage());
    }

    private static Path writeManifest(Path candidate, String path, long bytes, String hash) throws Exception {
        return writeManifest(candidate, row(path, bytes, hash));
    }

    private static String row(String path, long bytes, String hash) {
        return "{\"path\":\"" + path + "\",\"bytes\":" + bytes + ",\"sha256\":\"" + hash + "\"}";
    }

    private static Path writeManifest(Path candidate, String... rows) throws Exception {
        String json = "{\"integrity\":{\"files\":[" + String.join(",", rows) + "]}}";
        Path manifest = candidate.resolve("release-validation.json");
        Files.writeString(manifest, json);
        return manifest;
    }

    private static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
}
