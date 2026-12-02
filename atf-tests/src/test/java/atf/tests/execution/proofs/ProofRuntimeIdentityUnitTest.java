package atf.tests.execution.proofs;

import atf.testkit.AtfUnitTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class ProofRuntimeIdentityUnitTest {
    @TempDir Path root;

    @Test void distinctOwnedTemporaryDirectoriesKeepTheSameRuntimeIdentity() throws Exception {
        Path first = stage("first"), second = stage("second");
        assertNotEquals(options(first), options(second), "Raw JVM arguments differ between attempts");
        assertEquals(ProofRuntimeIdentity.arguments(options(first), first), ProofRuntimeIdentity.arguments(options(second), second));
    }

    @Test void runtimeBudgetsAndOtherPropertiesRemainSignificant() throws Exception {
        Path stage = stage("attempt");
        var original = ProofRuntimeIdentity.arguments(options(stage), stage);
        assertNotEquals(original, ProofRuntimeIdentity.arguments(List.of("-Xmx512m", options(stage).getLast()), stage));
        assertNotEquals(original, ProofRuntimeIdentity.arguments(List.of("-Xmx256m", "-Dpolicy=changed", options(stage).getLast()), stage));
    }

    @Test void missingDuplicateForeignAndRelativeTemporaryDirectoriesAreRejected() throws Exception {
        Path stage = stage("attempt");
        for (var arguments : List.of(List.of("-Xmx256m"), List.of(options(stage).getLast(), options(stage).getLast()),
                List.of("-Djava.io.tmpdir=" + root), List.of("-Djava.io.tmpdir=component-jvm-temp")))
            assertThrows(java.io.IOException.class, () -> ProofRuntimeIdentity.arguments(arguments, stage), arguments.toString());
    }

    private Path stage(String name) throws Exception {
        Path parent = Files.createDirectory(root.resolve(name));
        Files.createDirectory(parent.resolve("component-jvm-temp"));
        return Files.createDirectory(parent.resolve("project"));
    }

    private static List<String> options(Path stage) {
        return List.of("-Xmx256m", "-Djava.io.tmpdir=" + stage.getParent().resolve("component-jvm-temp"));
    }
}
