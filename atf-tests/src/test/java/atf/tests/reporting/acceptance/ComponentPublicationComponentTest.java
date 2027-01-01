package atf.tests.reporting.acceptance;

import atf.android.evidence.component.ComponentInputs;
import atf.android.evidence.component.publication.ComponentReportPublication;
import atf.testkit.AtfComponentTest;
import atf.tests.reporting.GameReportAudit;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import static atf.testkit.assertions.AuditedAssertions.assertEquals;
import static atf.testkit.assertions.AuditedAssertions.assertFalse;
import static atf.testkit.assertions.AuditedAssertions.assertSame;
import static atf.testkit.assertions.AuditedAssertions.assertThrows;
import static atf.testkit.assertions.AuditedAssertions.assertTrue;

@AtfComponentTest @ExtendWith(GameReportAudit.class)
class ComponentPublicationComponentTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    @TempDir Path root;

    @Test void verificationMustPassBeforeCanonicalReplacement(ComponentInputs inputs) throws Exception {
        Path report = Files.writeString(root.resolve("report.html"), "previous qualified report");
        inputs.add("Preconditions", "Existing canonical report; real private files; both verifiers receive staged bytes.");

        var original = new IOException("Authored evidence is incomplete");
        var failure = assertThrows(IOException.class, () -> ComponentReportPublication.publish(report, 1024,
                staged -> Files.writeString(staged, "unverified report"), staged -> {
                    assertFalse(staged.equals(report));
                    assertEquals("unverified report", Files.readString(staged));
                    throw original;
                }));
        assertSame(original, failure);
        assertEquals("previous qualified report", Files.readString(report));
        var rejected = receipt(report);
        inputs.add("Original verifier refusal", rejected.toPrettyString());
        assertEquals("FAIL", rejected.path("status").asText());
        assertEquals("VERIFY", rejected.path("failedStage").asText());
        assertEquals("unverified report", Files.readString(Path.of(rejected.path("staged").asText())));

        ComponentReportPublication.publish(report, 1024, staged -> Files.writeString(staged, "new complete report"),
                staged -> {
                    assertFalse(staged.equals(report));
                    assertEquals("new complete report", Files.readString(staged));
                    assertEquals("previous qualified report", Files.readString(report));
                });
        assertEquals("new complete report", Files.readString(report));
        var accepted = receipt(report);
        inputs.add("Original publication stages", accepted.toPrettyString());
        assertEquals("PASS", accepted.path("status").asText());
        assertEquals(List.of("RENDER_AND_FINALIZE", "VERIFY", "PROMOTE"),
                accepted.path("stages").findValuesAsText("name"));
        assertTrue(accepted.path("sha256").asText().matches("[a-f0-9]{64}"), "Streaming seal identifies the accepted bytes");
    }

    private static JsonNode receipt(Path file) throws IOException {
        return JSON.readTree(file.resolveSibling(file.getFileName() + ".publication.json").toFile());
    }
}
