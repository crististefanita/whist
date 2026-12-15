import atf.android.evidence.component.snapshot.CapturedInvocation;
import atf.android.evidence.component.snapshot.ComponentCaptureJournal;
import atf.tests.execution.recovery.InvocationCheckpoint;
import atf.tests.execution.recovery.InvocationRecovery;
import atf.tests.reporting.aggregate.ComponentReportCoverage.Invocation;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SeedInterruptedOrchestration {
    public static void main(String[] args) throws Exception {
        String suite = "atf.tests.suites.components.AtfOrchestrationComponentSuite";
        Path sealed = Path.of(args[0]), interrupted = Path.of(args[1]), target = Path.of(args[2]);
        Path published = Path.of(args[3]), oldRoot = Path.of(args[4]), proof = Path.of(args[5]);
        byte[] provenance = Files.readAllBytes(sealed.resolve("source-provenance.json"));
        var archive = InvocationRecovery.admitRepairSuite(published,suite,provenance,oldRoot,
                Path.of(args[6]),sealed.resolve("source-inputs.json"));
        var partial = InvocationRecovery.admitSuite(interrupted,suite,provenance);
        if (!archive.plan().populationComplete() || partial.populationComplete()) {
            throw new IllegalStateException("Expected a complete published population and an interrupted local one");
        }
        Map<String,CapturedInvocation> publishedPass = new HashMap<>();
        archive.plan().reused().forEach(row -> publishedPass.put(row.id(),row));
        Map<String,CapturedInvocation> partialCaptures = new HashMap<>();
        partial.captured().forEach(row -> partialCaptures.put(row.id(),row));
        var roster = archive.plan().original().stream().map(Invocation::id).collect(java.util.stream.Collectors.toSet());
        if (!roster.containsAll(partialCaptures.keySet()) || partialCaptures.keySet().stream().anyMatch(publishedPass::containsKey)) {
            throw new IllegalStateException("The selected and carried origins do not form the reviewed population");
        }
        Files.createDirectory(target);
        var journal = new ComponentCaptureJournal(target.resolve("captures"));
        var outcomes = new ArrayList<Invocation>();
        var decisions = new ArrayList<Map<String,String>>();
        for (String id : archive.plan().original().stream().map(Invocation::id).toList()) {
            var observed = partialCaptures.get(id);
            var carried = publishedPass.get(id);
            var capture = observed != null ? observed : carried;
            String outcome = capture == null ? "NOT_EXECUTED" : capture.outcome().name();
            if (capture != null) journal.append(capture);
            outcomes.add(new Invocation(id,outcome));
            decisions.add(Map.of("id",id,"outcome",outcome,"origin", observed != null ? "INTERRUPTED_ATTEMPT" :
                    carried != null ? "PUBLISHED_REPAIR_ADMISSION" : "PENDING"));
        }
        new InvocationCheckpoint(target,suite,provenance).save(outcomes,true,List.of());
        var evidence = new LinkedHashMap<String,Object>();
        evidence.put("schemaVersion",1);
        evidence.put("kind","COMPONENT_INTERRUPTED_REPAIR_RECOVERY");
        evidence.put("publishedReview",archive.selection());
        evidence.put("publishedCheckpointSha256",archive.plan().checkpointSha256());
        evidence.put("interruptedCheckpointSha256",partial.checkpointSha256());
        evidence.put("seededCheckpointSha256",ComponentCaptureJournal.sha256(Files.readAllBytes(target.resolve("invocation-checkpoint.json"))));
        evidence.put("decisions",decisions);
        Files.write(proof,new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsBytes(evidence),StandardOpenOption.CREATE_NEW);
    }
}
