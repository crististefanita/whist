package atf.tests.governance.documentation.release.rag.scope;

import atf.android.process.CommandProcess;
import atf.testkit.assertions.AuditedAssertions;
import atf.tests.governance.support.GovernanceProject;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class NodeReleaseContracts {
    private NodeReleaseContracts() { }

    public static String runContracts(String... scripts) throws Exception {
        return runContracts(ignored -> { }, scripts);
    }

    public static String runContracts(Consumer<String> capture, String... scripts) throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        var args = new ArrayList<>(List.of("node", "--test", "--test-concurrency=1"));
        for (String script : scripts) args.add(root.resolve("atf-tests/tools").resolve(script).toString());
        return runNode(args, root, capture);
    }

    public static String runNode(List<String> args, Path directory) throws Exception {
        return runNode(args, directory, ignored -> { });
    }

    public static String runNode(List<String> args, Path directory, Consumer<String> capture) throws Exception {
        String diagnosticRoot = System.getenv().getOrDefault("WHIST_FIXTURE_DIAGNOSTICS",
                System.getenv().getOrDefault("WHIST_EVIDENCE_ROOT", System.getProperty("java.io.tmpdir")));
        var result = CommandProcess.execute(args, directory, Map.of("WHIST_FIXTURE_DIAGNOSTICS", diagnosticRoot), true);
        String output = new String(result.stdout(), StandardCharsets.UTF_8);
        capture.accept("STDOUT\n" + output + "\nSTDERR\n" + result.stderr());
        AuditedAssertions.assertEquals(0, result.exitCode(),
                result.exitCode() == 0 ? "The Node child completed successfully" : String.join(" ", args) + "\n" + output);
        return output;
    }
}
