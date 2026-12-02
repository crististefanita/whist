package atf.tests.execution.proofs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Only the validated, attempt-owned temporary address is incidental to JVM identity. */
public final class ProofRuntimeIdentity {
    public static List<String> arguments(List<String> arguments, Path stage) throws IOException {
        Path expected = stage.toRealPath().getParent().resolve("component-jvm-temp");
        var result = new ArrayList<String>();
        int temporaryOptions = 0;
        for (String argument : arguments) {
            if (!argument.startsWith("-Djava.io.tmpdir=")) { result.add(argument); continue; }
            temporaryOptions++;
            Path supplied = Path.of(argument.substring("-Djava.io.tmpdir=".length()));
            if (!supplied.isAbsolute() || !supplied.normalize().equals(expected) || !Files.isDirectory(supplied)
                    || !supplied.toRealPath().equals(expected))
                throw new IOException("TEST-CHANGE-PROOF-RUNTIME: expected the direct, attempt-owned suite temp directory");
            result.add("-Djava.io.tmpdir=<owned-external-suite-temp>");
        }
        if (temporaryOptions != 1)
            throw new IOException("TEST-CHANGE-PROOF-RUNTIME: expected exactly one suite temp option");
        return List.copyOf(result);
    }

    private ProofRuntimeIdentity() { }
}
