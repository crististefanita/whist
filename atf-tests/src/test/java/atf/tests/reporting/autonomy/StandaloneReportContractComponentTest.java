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
        String sha = hash(original);
        Path directory = Files.createDirectory(root.resolve("alone"));
        Path detached = Files.copy(original, directory.resolve("report.html"));
        Files.delete(original);
        inputs.add("Preconditions", "The original report was removed after copying its sealed HTML into a separate directory.");

        var result = StandaloneReportContract.verify(detached, sha);
        assertEquals(sha, result.sha256(), "The detached report retains its original seal");
        assertTrue(Files.readString(detached).contains("actual: 42; FINAL_♠"), "The original last value is retained");
        assertEquals(0, result.inlineReferences(), "Expected inline references for the detached text fixture");

        Path linked = Files.writeString(directory.resolve("linked-report.html"),
                SOURCE.replace("</body>", "<a href='details.xml'>Original input</a></body>"));
        String freshSeal = hash(linked);
        inputs.add("Refused linked report SHA-256", freshSeal);
        assertEquals("REPORT_EXTERNAL_EVIDENCE_LINK: details.xml",
                assertThrows(IOException.class, () -> StandaloneReportContract.verify(linked, freshSeal)).getMessage(),
                "The linked report is refused with its own matching seal");

        Path missing = directory.resolve("missing.html");
        assertEquals("REPORT_DETACHED_FILE_REQUIRED",
                assertThrows(IOException.class, () -> StandaloneReportContract.verify(missing, sha)).getMessage());
    }

    private static String hash(Path file) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
}
