package atf.tests.learning;

import atf.testkit.AtfUnitTest;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.junit.jupiter.api.Test;

import static atf.tests.learning.LearningRunReportContractFixture.fixture;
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
}
