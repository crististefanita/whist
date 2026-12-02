package atf.tests.quality.cli;

import atf.tests.quality.NativeQualityReports;
import atf.tests.quality.MavenQualitySources;
import atf.tests.quality.StaticQualityPolicy;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Read-only admission of analyzer policy or one original native report. */
public final class QualityAuditCli {
    private static final ObjectMapper JSON = new ObjectMapper().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    private QualityAuditCli() { }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    public static int run(String[] args, PrintStream out, PrintStream errors) {
        if (args.length != 2 || !List.of("policy", "report", "sources").contains(args[0])) {
            errors.println("Use: QualityAuditCli policy <project> | report <request.json> | sources <request.json>");
            return 1;
        }
        try {
            if (args[0].equals("policy")) {
                var findings = StaticQualityPolicy.inspect(Path.of(args[1]).toRealPath());
                out.println(JSON.writeValueAsString(Map.of("status", findings.isEmpty() ? "ADMITTED" : "BLOCKED", "diagnostics", findings)));
                return findings.isEmpty() ? 0 : 2;
            }
            if (args[0].equals("sources")) {
                var request = JSON.readValue(Path.of(args[1]).toFile(), SourceRequest.class);
                if (request.project() == null || request.project().isBlank() || request.module() == null || request.module().isBlank()) {
                    throw new IllegalArgumentException("QUALITY-SOURCE-OWNER: expected project and module");
                }
                out.println(JSON.writeValueAsString(Map.of("module", request.module(), "roots",
                        MavenQualitySources.inspect(Path.of(request.project()), request.module()).stream().map(source ->
                                Map.of("path", source.path().toString(), "sourceSet", source.sourceSet(), "declaration", source.declaration())).toList())));
                return 0;
            }
            var request = JSON.readValue(Path.of(args[1]).toFile(), Request.class);
            if (request.exitCode() == null || request.exitCode() != 0 || request.startedEpochMillis() == null
                    || request.tool() == null || request.report() == null
                    || request.sources() == null || request.sources().isEmpty() || request.bytecode() == null) {
                throw new IOException("QUALITY-PRODUCER: nonzero exit or incomplete invocation scope");
            }
            Path report = Path.of(request.report());
            if (!report.isAbsolute() || !Files.isRegularFile(report) || Files.isSymbolicLink(report)
                    || !report.toRealPath().equals(report.normalize()) || request.startedEpochMillis() < 1
                    || Files.getLastModifiedTime(report).toMillis() < request.startedEpochMillis()) {
                throw new IOException("QUALITY-FRESHNESS: missing, indirect or stale native output");
            }
            var sources = request.sources().stream().map(QualityAuditCli::absolute).collect(Collectors.toSet());
            var bytecode = request.bytecode().stream().map(QualityAuditCli::absolute).collect(Collectors.toSet());
            if (sources.size() != request.sources().size() || bytecode.size() != request.bytecode().size()) {
                throw new IOException("QUALITY-COVERAGE: duplicate invocation inputs");
            }
            var result = NativeQualityReports.inspect(request.tool(), report, sources, bytecode);
            out.println(JSON.writeValueAsString(Map.of("status", "COMPLETE", "report", result)));
            return 0;
        } catch (IOException | IllegalArgumentException invalid) {
            errors.println("QUALITY-INCOMPLETE: " + invalid.getMessage());
            return 2;
        }
    }

    private static Path absolute(String value) {
        Path path = Path.of(value);
        if (!path.isAbsolute()) {
            throw new IllegalArgumentException("QUALITY-COVERAGE: expected absolute invocation inputs");
        }
        return path.normalize();
    }

    private record Request(String tool, String report, Integer exitCode, Long startedEpochMillis,
                           List<String> sources, List<String> bytecode) { }

    private record SourceRequest(String project, String module) { }
}
