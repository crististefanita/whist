package atf.tests.learning;

import atf.reporting.configuration.ReportingSettings;
import atf.tests.reporting.GameReportConfiguration;
import atf.tests.reporting.GameReportPolicy;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static atf.tests.learning.LearningRunReportContractFixture.fixture;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
public class LearningReceiptAdmissionUnitTest {
    @Test void missingComparisonsAndContradictoryPassCannotEnterTheReport() {
        var pass = fixture("nominal", "PASS");
        ((ArrayNode) pass.path("checkpoints")).removeAll();
        assertThrows(IllegalArgumentException.class, () -> LearningRunReport.validate(pass));

        var unevaluated = fixture("unevaluated", "PASS");
        ((ArrayNode) unevaluated.path("checkpoints").get(0).path("comparisons")).removeAll();
        assertEquals("Contradictory captured PASS", assertThrows(IllegalArgumentException.class,
                () -> LearningRunReport.validate(unevaluated)).getMessage());

        var contradiction = fixture("contradiction", "FAIL");
        contradiction.put("status", "PASS");
        assertThrows(IllegalArgumentException.class, () -> LearningRunReport.validate(contradiction));
    }

    @Test void missingParametersAndUnknownSchemaCannotEnterTheReport() {
        var missingParameters = fixture("missing-parameters", "PASS");
        missingParameters.remove("parameters");
        assertThrows(IllegalArgumentException.class, () -> LearningRunReport.validate(missingParameters));

        var unknownSchema = fixture("unknown-schema", "PASS");
        unknownSchema.put("schemaVersion", 99);
        assertThrows(IllegalArgumentException.class, () -> LearningRunReport.validate(unknownSchema));
    }

    @Test void capturedErrorFailsTheSummaryAndOnlyEvaluatedRowsAreCounted() {
        var inputs = List.of(input("active", "PASS"), input("skip", "SKIP"), input("error", "ERROR"));

        var summary = LearningRunReport.capturedSummary(inputs);

        assertEquals(new LearningRunReport.Result(3, 2, 39_000_003, "FAIL"), summary);
    }

    @Test void emptyAndAllSkippedSelectionsAreRefusedBeforePublication() {
        var configuration = new GameReportConfiguration(GameReportPolicy.defaults());
        Path unused = Path.of("unused-report.html");

        var empty = assertThrows(IllegalArgumentException.class,
                () -> LearningRunReport.publish(unused, List.of(), configuration));
        var skipped = assertThrows(IllegalArgumentException.class,
                () -> LearningRunReport.publish(unused, List.of(input("only-skip", "SKIP")), configuration));

        assertEquals("Empty population", empty.getMessage());
        assertEquals("No active selected invocations", skipped.getMessage());
    }

    @Test void bothManifestFormatsRejectAChangedInvocationInventory() {
        var current = JsonNodeFactory.instance.objectNode().put("capturedInvocations", 2);
        var legacy = JsonNodeFactory.instance.objectNode()
                .put("capturedGameplayInvocations", 1).put("capturedQualityInvocations", 1);

        for (var manifest : List.of(current, legacy)) {
            assertDoesNotThrow(() -> LearningRunReport.verifyManifestInventory(manifest, 2));
            var refusal = assertThrows(IllegalArgumentException.class,
                    () -> LearningRunReport.verifyManifestInventory(manifest, 1));
            assertEquals("Selected invocation inventory changed", refusal.getMessage());
        }
    }

    @Test void explicitManifestCountMustBeAnIntegerAndTakesPrecedenceOverLegacyCounts() {
        var manifest = JsonNodeFactory.instance.objectNode()
                .put("capturedGameplayInvocations", 3).put("capturedQualityInvocations", 1);
        manifest.put("capturedInvocations", 2);
        assertDoesNotThrow(() -> LearningRunReport.verifyManifestInventory(manifest, 2));

        var json = JsonNodeFactory.instance;
        for (var invalid : List.of(json.textNode("4"), json.numberNode(4.5), json.numberNode(Integer.MAX_VALUE + 1L))) {
            manifest.set("capturedInvocations", invalid);
            var refusal = assertThrows(IllegalArgumentException.class,
                    () -> LearningRunReport.verifyManifestInventory(manifest, 4));
            assertEquals("Invalid captured count", refusal.getMessage());
        }
    }

    @Test void requiredEvidenceBodyFitsAtTheLimitAndIsRefusedAboveIt() {
        var settings = new ReportingSettings(240, 10);
        String exactBody = "a".repeat(10);

        assertDoesNotThrow(() -> LearningRunReport.requireBody(exactBody, settings));
        var refusal = assertThrows(IllegalArgumentException.class,
                () -> LearningRunReport.requireBody(exactBody + "b", settings));
        assertTrue(refusal.getMessage().startsWith("INCOMPLETE: required evidence exceeds configured body budget"));
    }

    @Test void publicationRequiresTheCapturedSourceBytes() {
        String original = "{\"captured\":41}\n";
        byte[] source = original.getBytes(StandardCharsets.UTF_8);
        String digest = "1d22f5b5e64ee8fc2431d4d59f0e365caea478b43fc309a2236beeca183f84ac";

        assertDoesNotThrow(() -> LearningRunReport.verifyPublicationSource(source, digest));
        for (String changed : List.of(original.replace("41", "42"), original.stripTrailing())) {
            var refusal = assertThrows(IllegalArgumentException.class, () ->
                    LearningRunReport.verifyPublicationSource(changed.getBytes(StandardCharsets.UTF_8), digest));
            assertEquals("Changed or repeated source invocation", refusal.getMessage());
        }
    }

    private static LearningRunReport.Input input(String id, String status) {
        return new LearningRunReport.Input(Path.of(id + ".json"), fixture(id, status), "0".repeat(64));
    }
}
