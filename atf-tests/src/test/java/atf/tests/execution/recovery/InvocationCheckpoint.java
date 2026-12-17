package atf.tests.execution.recovery;

import atf.android.evidence.component.snapshot.ComponentCaptureJournal;
import atf.tests.execution.components.ComponentExecutionListener;
import atf.tests.reporting.aggregate.ComponentReportCoverage.Invocation;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.*;

/** Independent JUnit state, replaced after every registration/outcome; captured values have separate seals. */
public final class InvocationCheckpoint {
    private static final ObjectMapper JSON=new ObjectMapper();
    private static final int MOVE_ATTEMPTS = 5;
    private final Path output;
    private final String suite,provenanceHash;
    private final JsonNode context;
    private final Map<String,String> carriedHashes=new LinkedHashMap<>();
    private InvocationRecovery.Plan recovery;
    private JsonNode publishedRepair;
    private IOException failure;
    public InvocationCheckpoint(Path output,String suite,byte[] provenance) throws IOException {
        this.output=output; this.suite=suite; provenanceHash=ComponentCaptureJournal.sha256(provenance);
        context=JSON.readTree(provenance);
    }

    /** Seal accepted captures before dispatch so a later resume has the entire population. */
    public void seed(InvocationRecovery.Plan plan, Map<String,Object> repairSelection) throws IOException {
        Path previous = plan.previous().resolve("invocation-checkpoint.json");
        byte[] bytes = Files.readAllBytes(previous);
        if (!ComponentCaptureJournal.sha256(bytes).equals(plan.checkpointSha256()))
            throw InvocationRecovery.invalid("SEED_CHECKPOINT_CHANGED",suite);
        var source = JSON.readTree(bytes);
        var hashes = new HashMap<String,String>();
        for (var row : source.required("invocations"))
            if (row.hasNonNull("captureSha256")) hashes.put(row.required("id").asText(),row.get("captureSha256").asText());
        var target = output.resolve("captures");
        new ComponentCaptureJournal(target);
        for (var row : plan.reused()) {
            var origin = plan.previous().resolve("captures").resolve(ComponentCaptureJournal.name(row.id()));
            ComponentCaptureJournal.direct(origin);
            byte[] capture = Files.readAllBytes(origin);
            if (!ComponentCaptureJournal.sha256(capture).equals(hashes.get(row.id())))
                throw InvocationRecovery.invalid("SEED_CAPTURE_CHANGED",row.id());
            Files.write(target.resolve(origin.getFileName()),capture,StandardOpenOption.CREATE_NEW);
            carriedHashes.put(row.id(),hashes.get(row.id()));
        }
        publishedRepair = source.path("recoveryAdmission").get("publishedRepair");
        if (repairSelection != null) publishedRepair = JSON.valueToTree(Map.of(
                "kind",repairSelection.get("kind"),"checkpointSha256",plan.checkpointSha256(),
                "reportSha256",plan.originalReportSha256(),"reusedIds",List.copyOf(carriedHashes.keySet())));
        recovery = plan;
        save(List.of(),false,List.of(),Set.of());
    }

    public void save(ComponentExecutionListener listener) {
        save(listener.invocations(),listener.populationComplete(),listener.containerFailures(),listener.discoveredContainers());
    }

    public void save(List<Invocation> invocations,
            boolean complete,java.util.List<String> failures) {
        save(invocations,complete,failures,Set.of());
    }

    private synchronized void save(List<Invocation> invocations,
            boolean complete,java.util.List<String> failures,Set<String> completedMethods) {
        try {
            var progress=new LinkedHashMap<String,Invocation>();
            if (recovery != null) for (var row : recovery.original())
                progress.put(row.id(),new Invocation(row.id(),carriedHashes.containsKey(row.id())?"PASS":"NOT_EXECUTED"));
            for (var row : invocations) progress.put(row.id(),row);
            var rows=new ArrayList<Map<String,Object>>();
            for(var row:progress.values()) {
                var item=new LinkedHashMap<String,Object>(); item.put("id",row.id());item.put("outcome",row.outcome());
                Path capture=output.resolve("captures").resolve(ComponentCaptureJournal.name(row.id()));
                if(carriedHashes.containsKey(row.id())) item.put("captureSha256",carriedHashes.get(row.id()));
                else if(!row.outcome().equals("NOT_EXECUTED") && Files.isRegularFile(capture))
                    item.put("captureSha256",ComponentCaptureJournal.sha256(Files.readAllBytes(capture)));
                rows.add(item);
            }
            var value=new LinkedHashMap<String,Object>();
            value.put("schemaVersion",1);value.put("kind","COMPONENT_INVOCATION_CHECKPOINT");value.put("suite",suite);
            value.put("provenanceSha256",provenanceHash);value.put("sourceContext",context);
            value.put("populationComplete",complete || recovery!=null && recovery.populationComplete());
            value.put("containerFailures",failures);value.put("invocations",rows);
            var sealedMethods=new TreeSet<>(completedMethods);
            if (recovery != null) {
                sealedMethods.addAll(recovery.completedMethodContainers());
                var admission=new LinkedHashMap<String,Object>();
                admission.put("checkpointSha256",recovery.checkpointSha256());
                admission.put("reportSha256",recovery.originalReportSha256());
                admission.put("carriedIds",List.copyOf(carriedHashes.keySet()));
                if (publishedRepair != null) admission.put("publishedRepair",publishedRepair);
                value.put("recoveryAdmission",admission);
            }
            if(!sealedMethods.isEmpty()) value.put("completedMethodContainers",sealedMethods);
            Path target=output.resolve("invocation-checkpoint.json"),temporary=output.resolve("invocation-checkpoint.writing");
            JSON.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(),value);
            replaceCheckpoint(temporary, target, (source, destination) ->
                    Files.move(source, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING));
        } catch(IOException error) {if(failure==null) failure=error;throw new UncheckedIOException(error);}
    }

    public void requireSaved() throws IOException {if(failure!=null) throw new IOException("COMPONENT_INVOCATION_CHECKPOINT_WRITE",failure);}

    @FunctionalInterface
    interface CheckpointMove {
        void replace(Path source, Path destination) throws IOException;
    }

    static void replaceCheckpoint(Path temporary, Path target, CheckpointMove move) throws IOException {
        for (int attempt = 1; ; attempt++) {
            try {
                move.replace(temporary, target);
                return;
            } catch (AccessDeniedException locked) {
                if (attempt == MOVE_ATTEMPTS) throw locked;
                try {
                    Thread.sleep(25L * attempt);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IOException("COMPONENT_INVOCATION_CHECKPOINT_INTERRUPTED", interrupted);
                }
            }
        }
    }
}
