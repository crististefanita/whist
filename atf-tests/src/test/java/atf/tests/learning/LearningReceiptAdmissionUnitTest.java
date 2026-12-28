package atf.tests.learning;

import atf.tests.reporting.GameReportConfiguration;
import atf.tests.reporting.GameReportPolicy;
import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static atf.tests.learning.LearningRunReportContractFixture.fixture;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfUnitTest
public class LearningReceiptAdmissionUnitTest {
    @Test void missingComparisonsAndContradictoryPassCannotEnterTheReport() {
        var pass = fixture("nominal", "PASS");
        ((ArrayNode) pass.path("checkpoints")).removeAll();
        assertThrows(IllegalArgumentException.class, () -> LearningRunReport.validate(pass));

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

    private static LearningRunReport.Input input(String id, String status) {
        return new LearningRunReport.Input(Path.of(id + ".json"), fixture(id, status), "0".repeat(64));
    }
}
