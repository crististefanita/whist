package atf.tests.reporting.autonomy;

import atf.android.evidence.component.ComponentInputs;
import atf.testkit.AtfComponentTest;
import atf.tests.reporting.GameReportAudit;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest
class StandaloneReportContractComponentTest {
    @RegisterExtension static final GameReportAudit AUDIT = new GameReportAudit();
    @TempDir Path root;
    private static final String SOURCE = "<!doctype html><html><head><style>.value{color:#222}</style></head><body>"
            + "<details><summary>Original comparison</summary><pre>Expected: 41; actual: 42; FINAL_♠</pre></details></body></html>";

    @Test void detachedBytesRemainAuditableWithoutTheirFormerDirectory(ComponentInputs inputs) throws Exception {
        Path original = Files.writeString(root.resolve("source.html"), SOURCE);
        String sha = hash(original); Path detached = Files.copy(original, Files.createDirectory(root.resolve("alone")).resolve("report.html"));
        Files.delete(original);
        inputs.add("Preconditions", "One HTML copied alone; original removed; no network or auxiliary inputs in the handoff verifier.");
        var result = StandaloneReportContract.verify(detached, sha);
        assertEquals(sha, result.sha256(), "The accepted detached report retains its qualified source hash");
        assertTrue(Files.readString(detached).contains("actual: 42; FINAL_♠"), "The original last value is retained");
        assertEquals(0, result.inlineReferences(), "A text-only component has no invented screenshots");

        Files.writeString(detached, SOURCE.replace("actual: 42", "actual: 41"));
        assertEquals("REPORT_BYTES_CHANGED",
                assertThrows(IOException.class, () -> StandaloneReportContract.verify(detached, sha)).getMessage());
        assertEquals("REPORT_ORIGINAL_SEAL_REQUIRED",
                assertThrows(IOException.class, () -> StandaloneReportContract.verify(detached, null)).getMessage());

        Files.writeString(detached, SOURCE.replace("</body>", "<a href='details.xml'>Original input</a></body>"));
        String freshSeal = hash(detached);
        assertEquals("REPORT_EXTERNAL_EVIDENCE_LINK: details.xml",
                assertThrows(IOException.class, () -> StandaloneReportContract.verify(detached, freshSeal)).getMessage(),
                "Matching the current bytes cannot authorize external evidence");

        Files.delete(detached);
        assertEquals("REPORT_DETACHED_FILE_REQUIRED",
                assertThrows(IOException.class, () -> StandaloneReportContract.verify(detached, sha)).getMessage());
    }

    private static String hash(Path file) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
}
