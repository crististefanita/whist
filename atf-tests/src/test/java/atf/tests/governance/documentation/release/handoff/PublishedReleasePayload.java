package atf.tests.governance.documentation.release.handoff;

import atf.android.process.CommandProcess;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Provides the original audit inputs to readers that operate on files. */
public final class PublishedReleasePayload {
    public static final String COMPACT_DIRECTORY = "reports/compact";

    private PublishedReleasePayload() { }

    public static Path canonicalDirectory(Path project, Path dossier, Path scratch) throws Exception {
        if (!Files.exists(dossier.resolve(COMPACT_DIRECTORY), LinkOption.NOFOLLOW_LINKS)) return dossier;
        Path destination = scratch.resolve(dossier.getFileName());
        var output = CommandProcess.execute(List.of("node",
                        project.resolve("atf-tests/tools/compact-report-store.mjs").toString(),
                        "restore-published", "--store", dossier.toString(), "--output", destination.toString()),
                project, Map.of(), Duration.ofSeconds(120), false);
        if (output.exitCode() != 0 || !Files.isRegularFile(destination.resolve("release-validation.json"))) {
            throw new IOException("RELEASE-COMPACT-RESTORE: " + output.stderr().strip());
        }
        return destination;
    }
}
