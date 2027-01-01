package atf.tests.reporting.acceptance;

import atf.android.evidence.component.publication.ComponentReportPublication;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@AtfUnitTest
public class ComponentPublicationRefusalUnitTest {
    private static final String ORIGINAL_JUNIT = "<testsuite tests='1' failures='1'/>";
    private final ObjectMapper json = new ObjectMapper();
    @TempDir Path root;
    private Path report;
    private Path junit;

    @BeforeEach void qualifiedEvidence() throws IOException {
        report = Files.writeString(root.resolve("report.html"), "qualified");
        junit = Files.writeString(root.resolve("TEST-original.xml"), ORIGINAL_JUNIT);
    }

    @Test void renderFailureKeepsOriginalCauseAndStagedBytes() throws IOException {
        var original = new IOException("Original render failure");
        var failure = assertThrowsExactly(IOException.class, () -> ComponentReportPublication.publish(report, 1024,
                staged -> {
                    stageCandidate(staged);
                    throw original;
                }, staged -> fail("Failed rendering must prevent verification")));
        assertSame(original, failure);
        assertRefusal("RENDER_AND_FINALIZE", failure, "candidate");
    }

    @Test void verifierFailureKeepsOriginalCauseAndStagedBytes() throws IOException {
        var original = new IOException("Original verifier failure");
        var failure = assertThrowsExactly(IOException.class, () -> ComponentReportPublication.publish(report, 1024,
                ComponentPublicationRefusalUnitTest::stageCandidate, staged -> { throw original; }));
        assertSame(original, failure);
        assertRefusal("VERIFY", failure, "candidate");
    }

    @Test void byteLimitRefusesBeforeTheVerifierRuns() throws IOException {
        var failure = assertThrowsExactly(IOException.class, () -> ComponentReportPublication.publish(report, 1,
                ComponentPublicationRefusalUnitTest::stageCandidate,
                staged -> fail("Over-budget output must be refused before verification")));
        assertEquals("COMPONENT_REPORT_BYTE_LIMIT: 9 > 1", failure.getMessage());
        assertRefusal("VERIFY", failure, "candidate");
    }

    @Test void verificationCannotPromoteChangedBytes() throws IOException {
        var failure = assertThrowsExactly(IOException.class, () -> ComponentReportPublication.publish(report, 1024,
                ComponentPublicationRefusalUnitTest::stageCandidate, staged -> Files.writeString(staged, "changed")));
        assertEquals("COMPONENT_REPORT_CHANGED_DURING_VERIFICATION", failure.getMessage());
        assertRefusal("VERIFY", failure, "changed");
    }

    @Test void injectedRendererHeapErrorKeepsTheOriginalError() throws IOException {
        var original = new OutOfMemoryError("Injected renderer failure");
        var failure = assertThrowsExactly(OutOfMemoryError.class, () -> ComponentReportPublication.publish(report, 1024,
                staged -> {
                    stageCandidate(staged);
                    throw original;
                }, staged -> fail("Failed rendering must prevent verification")));
        assertSame(original, failure);
        assertRefusal("RENDER_AND_FINALIZE", failure, "candidate");
    }

    private static void stageCandidate(Path staged) throws IOException {
        Files.writeString(staged, "candidate");
    }

    private void assertRefusal(String stage, Throwable cause, String stagedContent) throws IOException {
        assertEquals("qualified", Files.readString(report));
        assertEquals(ORIGINAL_JUNIT, Files.readString(junit));
        var receipt = json.readTree(report.resolveSibling("report.html.publication.json").toFile());
        assertEquals("FAIL", receipt.path("status").asText());
        assertEquals(stage, receipt.path("failedStage").asText());
        assertEquals(cause.getClass().getName(), receipt.path("causeType").asText());
        var staged = Path.of(receipt.path("staged").asText());
        assertTrue(Files.isRegularFile(staged));
        assertEquals(stagedContent, Files.readString(staged));
    }
}
