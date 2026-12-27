import atf.reporting.contract.AtfReportPorts;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.model.ReportField;
import atf.reporting.model.ReportObservation;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

public final class NativeDistributionExtent {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final List<String> RECEIPTS = List.of(
            "device-controlled-rejections.json", "device-transfer.json", "device-failure.json");

    private NativeDistributionExtent() { }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Expected the external DownloadManager run directory");
        Path run = Path.of(args[0]).toRealPath();
        Path receipt = RECEIPTS.stream().map(run::resolve).filter(Files::exists).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("The run has no device receipt"));
        byte[] receiptBytes = readReceipt(receipt);
        byte[] preparationBytes = readReceipt(run.resolve("prepare.json"));
        JsonNode evidence = JSON.readTree(receiptBytes);
        JsonNode prepare = JSON.readTree(preparationBytes);
        AtfReportStatus status = outcome(evidence);
        Path output = run.resolve("downloadmanager-extent.html");
        if (Files.exists(output, LinkOption.NOFOLLOW_LINKS)) {
            throw new IllegalArgumentException("Use a fresh external directory for report publication");
        }

        try (var session = new ExtentReportSession(output);
                var scenario = session.startScenario("ro.atf.whist.downloadproof.DownloadManagerProof",
                        "ro.atf.whist.downloadproof", "Android DownloadManager qualification", List.of("Android"))) {
            var fields = new ArrayList<ReportField>();
            fields.add(new ReportField("Device receipt", receipt.getFileName().toString()));
            fields.add(new ReportField("Device receipt SHA-256", sha256(receiptBytes)));
            fields.add(new ReportField("Preparation SHA-256", sha256(preparationBytes)));
            add(fields, prepare.path("identity"), "versionName", "Published version");
            add(fields, prepare, "helperSha256", "Prepared helper SHA-256");
            add(fields, evidence, "failure", "Original cause");
            add(fields, evidence, "cause", "Original cause");
            if (receipt.getFileName().toString().equals("device-failure.json")) {
                addInstrumentationAbort(fields, run.resolve("instrumentation-return.json"));
            }
            JsonNode cases = evidence.path("cases");
            publish(scenario, "Device receipt", fields, cases.isArray() ? null : evidence, status);
            if (cases.isArray()) {
                for (JsonNode observation : cases) {
                    var caseFields = new ArrayList<ReportField>();
                    add(caseFields, observation, "expectedCause", "Expected outcome");
                    add(caseFields, observation, "cause", "Original cause");
                    add(caseFields, observation, "cleanupFailure", "Cleanup cause");
                    JsonNode transfer = observation.path("transfer").path("downloadManager");
                    add(caseFields, transfer, "status", "DownloadManager status");
                    add(caseFields, transfer, "reason", "DownloadManager reason");
                    publish(scenario, observation.required("case").asText(), caseFields, observation,
                            outcome(observation));
                }
            }
            scenario.complete(status);
        }
        System.out.println(output);
    }

    private static void addInstrumentationAbort(List<ReportField> fields, Path transcript) throws Exception {
        if (!Files.isRegularFile(transcript, LinkOption.NOFOLLOW_LINKS)) return;
        byte[] bytes = readReceipt(transcript);
        String output = JSON.readTree(bytes).path("Output").asText();
        var abort = java.util.regex.Pattern.compile("(?m)^INSTRUMENTATION_ABORTED:[^\\r\\n]{1,512}$").matcher(output);
        if (abort.find()) {
            fields.add(new ReportField("Android instrumentation", abort.group().strip()));
            fields.add(new ReportField("Instrumentation receipt SHA-256", sha256(bytes)));
        }
    }

    private static byte[] readReceipt(Path file) throws Exception {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || Files.size(file) > 1024 * 1024) {
            throw new IllegalArgumentException("Expected a bounded file for " + file.getFileName());
        }
        return Files.readAllBytes(file);
    }

    private static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private static AtfReportStatus outcome(JsonNode observation) {
        return switch (observation.required("status").asText()) {
            case "PASS" -> AtfReportStatus.PASS;
            case "FAIL", "FAILED" -> AtfReportStatus.FAIL;
            default -> throw new IllegalArgumentException("Unknown observed device outcome");
        };
    }

    private static void add(List<ReportField> fields, JsonNode node, String key, String title) {
        if (node.hasNonNull(key) && node.get(key).isValueNode() && !node.get(key).asText().isBlank()) {
            fields.add(new ReportField(title, node.get(key).asText()));
        }
    }

    private static void publish(AtfReportPorts.Scenario scenario, String title, List<ReportField> fields,
            JsonNode body, AtfReportStatus status) {
        List<ReportObservation.Body> bodies = body == null ? List.of() : List.of(
                new ReportObservation.Body("Observed device evidence", body.toPrettyString(), ReportObservation.Format.TEXT));
        try (var phase = scenario.startPhase(title)) {
            phase.observation(new ReportObservation(title, fields, bodies, List.of()));
            phase.complete(status);
        }
    }
}
