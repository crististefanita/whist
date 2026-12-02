package atf.tests.quality.gradle;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;

/** Validates the Gradle compiler inventory before any native analyzer consumes it. */
public final class GradleQualityCli {
    private GradleQualityCli() { }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    static int run(String[] args, PrintStream out, PrintStream errors) {
        if (args.length != 4 || !args[0].equals("inventory")) {
            errors.println("Use: GradleQualityCli inventory <checkout> <build-root> <inventory.tsv>");
            return 1;
        }
        try {
            var compilations = GradleQualityInventory.read(Path.of(args[1]), Path.of(args[2]), Path.of(args[3]));
            out.println(new ObjectMapper().writeValueAsString(compilations));
            return 0;
        } catch (IOException | IllegalArgumentException invalid) {
            errors.println("QUALITY-INCOMPLETE: " + invalid.getMessage());
            return 2;
        }
    }
}
