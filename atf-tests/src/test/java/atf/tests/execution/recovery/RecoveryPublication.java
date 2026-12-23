package atf.tests.execution.recovery;

import atf.android.evidence.component.AndroidComponentRun;
import atf.android.evidence.component.ComponentInputs;
import atf.android.evidence.component.snapshot.CapturedInvocation;
import atf.android.evidence.component.snapshot.ComponentCaptureJournal;
import atf.reporting.configuration.AtfReportConfigurationLoader;
import atf.reporting.model.ReportObservation;
import atf.tests.reporting.aggregate.ComponentReportCoverage.Invocation;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Republishes admitted comparisons through Reporting with separate recovery receipts and attempt diagnostics. */
public final class RecoveryPublication {
    private static final ObjectMapper JSON = new ObjectMapper();

    public static Map<String,Object> publishSeeded(InvocationRecovery.Plan plan, List<Invocation> executed, Path output,
                                                   Map<String,Object> repairReceipt) throws IOException {
        return publish(plan, executed, output, plan.previous().getParent().resolve("source-provenance.json"), true, repairReceipt);
    }

    public static Map<String,Object> publish(InvocationRecovery.Plan plan,List<Invocation> executed,Path output,
                                              Path originalProvenance) throws IOException {
        return publish(plan, executed, output, originalProvenance, false, null);
    }

    private static Map<String,Object> publish(InvocationRecovery.Plan plan, List<Invocation> executed, Path output,
                                               Path originalProvenance, boolean seeded, Map<String,Object> repairReceipt) throws IOException {
        Path attempts = Files.createDirectory(output.resolve("attempts"));
        Path evidence = seeded ? Files.createDirectory(output.resolve("recovery")) : attempts;
        var lineage = new ArrayList<ReportObservation.Artifact>();
        var reportHashes = new LinkedHashMap<String,String>();
        Path original = attempts.resolve("original-report.html");
        if(!plan.originalReportSha256().isBlank()) Files.copy(plan.previous().resolve("component-report.html"),original);
        else if(!plan.captured().isEmpty()) {
            String current=System.getProperty(atf.android.evidence.component.AndroidComponentReports.PROVENANCE);
            try {
                System.setProperty(atf.android.evidence.component.AndroidComponentReports.PROVENANCE,Files.readString(originalProvenance));
                render(original,plan.captured(),List.of());
            } finally {
                if(current==null) System.clearProperty(atf.android.evidence.component.AndroidComponentReports.PROVENANCE);
                else System.setProperty(atf.android.evidence.component.AndroidComponentReports.PROVENANCE,current);
            }
        }
        if (Files.exists(original)) {
            String hash = sha256(original);
            if (!plan.originalReportSha256().isBlank() && !plan.originalReportSha256().equals(hash)) {
                throw InvocationRecovery.invalid("ORIGINAL_REPORT_CHANGED", original.toString());
            }
            reportHashes.put("originalReportSha256", hash);
            String label = plan.originalReportSha256().isBlank() ? "Original captured prefix (republication)" : "Original attempt (immutable)";
            lineage.add(new ReportObservation.Artifact(label, original.toUri(), hash));
        }
        Path retry = output.resolve("component-report.html");
        if (Files.exists(retry)) {
            Path target = attempts.resolve("retry-report.html");
            Files.move(retry, target);
            String hash = sha256(target);
            reportHashes.put("retryReportSha256", hash);
            lineage.add(new ReportObservation.Artifact("Retry execution (immutable)", target.toUri(), hash));
        } else if (!executed.isEmpty()) {
            throw InvocationRecovery.invalid("RETRY_REPORT", retry.toString());
        }
        Path originalCheckpoint = evidence.resolve("original-checkpoint.json");
        Files.copy(plan.previous().resolve("invocation-checkpoint.json"), originalCheckpoint);
        if (!plan.checkpointSha256().equals(sha256(originalCheckpoint))) {
            throw InvocationRecovery.invalid("ORIGINAL_CHECKPOINT_CHANGED", originalCheckpoint.toString());
        }
        var all=new LinkedHashMap<String,CapturedInvocation>();
        var journal=new ComponentCaptureJournal(output.resolve("captures"));
        for(var row:plan.reused()) {
            var inputs=new ArrayList<>(row.inputs());
            inputs.add(new ComponentInputs.Entry("Original invocation recovery",JSON.writeValueAsString(Map.of(
                    "originalCheckpointSha256",plan.checkpointSha256(),"originalReportSha256",plan.originalReportSha256(),
                    "mode","REUSED_ORIGINAL_COMPARISONS","originalInvocationId",row.id()))));
            var inherited=new CapturedInvocation(row.identity(),row.scenarioName(),inputs,row.phases(),row.outcome());
            if (!seeded) journal.append(inherited);
            all.put(row.id(),inherited);
        }
        for(var row:executed) {
            Path file=output.resolve("captures").resolve(ComponentCaptureJournal.name(row.id()));
            var capture=ComponentCaptureJournal.read(file.getParent(),row.id(),ComponentCaptureJournal.sha256(Files.readAllBytes(file)));
            if(!capture.outcome().name().equals(row.outcome())) throw InvocationRecovery.invalid("RETRY_CAPTURE",row.id());
            if(all.put(row.id(),capture)!=null) throw InvocationRecovery.invalid("DUPLICATE_RETRY",row.id());
        }
        var ordinals=new HashMap<String,Integer>();var ordered=new ArrayList<CapturedInvocation>();
        for(var row:plan.reconcile(executed)) {
            var value=Objects.requireNonNull(all.get(row.id()));
            String key=value.identity().testPackage()+"/"+value.identity().testClass()+"/"+value.identity().method();
            int ordinal=ordinals.merge(key,1,Integer::sum);
            ordered.add(new CapturedInvocation(value.identity(),value.identity().method()+" ["+ordinal+"]",value.inputs(),value.phases(),value.outcome()));
        }
        render(retry, ordered, lineage);
        var artifacts = new ArrayList<Map<String,String>>();
        if (!seeded) for (var attempt : lineage) {
            artifacts.add(Map.of("path", relative(output, Path.of(attempt.location())), "sha256", attempt.sha256()));
        }
        String checkpointPath = relative(output, originalCheckpoint);
        artifacts.add(Map.of("path", checkpointPath, "sha256", plan.checkpointSha256()));
        String repairLink = "";
        if (repairReceipt != null) {
            Path selection = evidence.resolve("source-repair.json");
            byte[] bytes = JSON.writerWithDefaultPrettyPrinter().writeValueAsBytes(repairReceipt);
            Files.write(selection, bytes, StandardOpenOption.CREATE_NEW);
            String selectionPath = relative(output, selection);
            artifacts.add(Map.of("path", selectionPath, "sha256", ComponentCaptureJournal.sha256(bytes)));
            repairLink = " · [Source repair](" + selectionPath + ")";
        }
        String originalLink = reportHashes.containsKey("originalReportSha256") ? "[Original observations](attempts/original-report.html) · " : "";
        String retryLink = reportHashes.containsKey("retryReportSha256") ? "[Retry execution](attempts/retry-report.html) · " : "";
        String diagnostics = seeded
                ? "The execution receipt records HTML hashes for diagnostics kept in the temporary run directory.\n\n"
                : originalLink + retryLink;
        Path guide = output.resolve("README.md");
        Files.writeString(guide, "# Component invocation recovery\n\n## Overview\n\n"
                + "The [canonical Extent](component-report.html) contains every admitted original comparison and fresh retry outcome. "
                + "Attempt identities and SHA-256 values are captured inside it.\n\n" + diagnostics
                + "[Original checkpoint](" + checkpointPath + ") · [Final execution](execution.json)" + repairLink + "\n\n"
                + "A captured prefix is explicitly a republication when interruption prevented original HTML publication. "
                + "The original failure is never edited or presented as an original PASS.\n");
        artifacts.add(Map.of("path", "README.md", "sha256", sha256(guide)));
        var result = new LinkedHashMap<String,Object>();
        result.put("schemaVersion", seeded ? 2 : 1);
        result.put("originalCheckpointSha256", plan.checkpointSha256());
        result.put("originalPopulationComplete", plan.populationComplete());
        result.put("rediscoveredContainers", plan.discoverContainers());
        result.put("reusedInvocationIds", plan.reused().stream().map(CapturedInvocation::id).toList());
        result.put("executedInvocationIds", executed.stream().map(Invocation::id).toList());
        result.put("artifacts", artifacts);
        if (seeded) result.put("attempts", reportHashes);
        return result;
    }

    private static String relative(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    private static String sha256(Path file) throws IOException {
        return ComponentCaptureJournal.sha256(Files.readAllBytes(file));
    }

    private static void render(Path file,List<CapturedInvocation> values,List<ReportObservation.Artifact> artifacts) {
        try(var run=new AndroidComponentRun(file,false,AtfReportConfigurationLoader.load().reportingSettings())) {
            run.includeCaptured(values,artifacts);
        }
    }

    private RecoveryPublication() { }
}
