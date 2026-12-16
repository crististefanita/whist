import atf.android.evidence.component.AndroidComponentReports;
import atf.android.evidence.component.AndroidComponentRun;
import atf.android.evidence.component.snapshot.CapturedInvocation;
import atf.android.evidence.component.snapshot.ComponentCaptureJournal;
import atf.reporting.configuration.AtfReportConfigurationLoader;
import atf.tests.execution.recovery.InvocationRecovery;
import atf.tests.reporting.aggregate.ComponentReportCoverage;
import atf.tests.reporting.aggregate.ComponentReportCoverage.Invocation;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.*;
import java.util.*;

/** Composes admitted captures after the documented failure to publish original HTML. */
public class ComposeDocumentationCaptures {
    private static final String GROUP="atf-tests-documentation";
    private static final String SUITE="atf.tests.suites.components.AtfDocumentationComponentSuite";
    private static final ObjectMapper JSON=new ObjectMapper();
    public static void main(String[] args) throws Exception {
        Path run=Path.of(args[0]);
        Path initial=run.resolve("components"); Path source=Path.of(read(initial.resolve("component-workspace.json")).required("path").asText()).resolve("project");
        Path archived=run.resolve("checkpoint-0321/repair-originals").resolve(GROUP);
        Path priorRoot=Path.of(args[1]);
        Path prefix=initial.resolve(GROUP), checkpoint=prefix.resolve("invocation-checkpoint.json");
        Path out=run.resolve("composed-doc-repair").resolve(GROUP);
        byte[] sourceBytes=Files.readAllBytes(initial.resolve("source-provenance.json"));
        var sourceContext=JSON.readTree(sourceBytes);
        System.setProperty("atf.governance.root",source.toString());
        System.setProperty(AndroidComponentReports.PROVENANCE,sourceContext.toString());
        var initialPlan=InvocationRecovery.admitRepairSuite(archived,SUITE,sourceBytes,priorRoot,source,
                initial.resolve("source-inputs.json")).plan();
        var partial=read(checkpoint);
        require(partial.at("/provenanceSha256").asText().equals(hash(sourceBytes))
                && partial.at("/sourceContext").equals(sourceContext),"Partial capture source differs");
        require(partial.path("populationComplete").asBoolean() && !Files.exists(prefix.resolve("execution.json")),
                "Expected an unsealed complete selected invocation population");
        var failures=partial.path("containerFailures");
        require(failures.isArray() && failures.size()==1 && failures.toString().contains("Failed to close extension context"),
                "The prior failure was not an isolated publication failure");
        require(Files.readString(initial.resolve(GROUP+".log")).contains("Published component report differs from captured intent"),
                "The failed publisher did not retain the expected diagnostic");
        var expected=new LinkedHashSet<>(initialPlan.retry());
        var passing=new LinkedHashMap<String,CapturedInvocation>();
        var retained=new ArrayList<Map<String,String>>();
        var failed=new LinkedHashMap<String,JsonNode>();
        for (var row:initialPlan.reused()) {
            passing.put(row.id(),row);
            retained.add(Map.of("id",row.id(),"source","PUBLISHED_0.32.1","captureSha256",
                    hash(Files.readAllBytes(archived.resolve("captures").resolve(ComponentCaptureJournal.name(row.id()))))));
        }
        for(var row:partial.required("invocations")) {
            String id=row.required("id").asText(), sha=row.required("captureSha256").asText();
            require(expected.remove(id),"Unexpected selected invocation: "+id);
            var capture=ComponentCaptureJournal.read(prefix.resolve("captures"),id,sha);
            require(capture.outcome().name().equals(row.required("outcome").asText()),"Capture outcome differs: "+id);
            if(capture.outcome().name().equals("PASS")) {
                require(passing.put(id,capture)==null,"Duplicate retained invocation: "+id);
                retained.add(Map.of("id",id,"source","PARTIAL_0.32.2","captureSha256",sha));
            } else {
                failed.put(id,row);
            }
        }
        require(expected.isEmpty() && initialPlan.reused().size()==54 && passing.size()==208 && failed.size()==2,
                "Reviewed capture population differs");
        Files.createDirectories(out);
        var journal=new ComponentCaptureJournal(out.resolve("captures"));
        var reasons=new ArrayList<CapturedInvocation>();
        var ordered=new ArrayList<Invocation>();
        var doc=JSON.createObjectNode();
        doc.put("schemaVersion",1).put("kind","COMPONENT_INVOCATION_CHECKPOINT").put("suite",SUITE)
                .put("provenanceSha256",hash(sourceBytes)).put("populationComplete",true);
        doc.set("sourceContext",sourceContext);doc.putArray("containerFailures");
        var invocations=doc.putArray("invocations");
        for(var original:initialPlan.original()) {
            String id=original.id();
            var row=invocations.addObject().put("id",id);
            var capture=passing.get(id);
            if(capture==null) {
                require(failed.containsKey(id),"Missing failed invocation: "+id);
                row.put("outcome",failed.get(id).required("outcome").asText());
            } else {
                journal.append(capture);
                String sha=hash(Files.readAllBytes(out.resolve("captures").resolve(ComponentCaptureJournal.name(id))));
                row.put("outcome","PASS").put("captureSha256",sha);
                ordered.add(new Invocation(id,"PASS"));
                reasons.add(capture);
            }
        }
        Path composed=out.resolve("invocation-checkpoint.json");
        write(composed,doc);
        Path report=out.resolve("component-report.html");
        try(var rendered=new AndroidComponentRun(report,false,AtfReportConfigurationLoader.load().reportingSettings())) {
            rendered.includeCaptured(reasons,List.of());
        }
        require(ComponentReportCoverage.violations(ordered,Files.readString(report)).isEmpty(),
                "Composed report differs from admitted capture identities");
        var receipt=Map.of("kind","COMPONENT_CAPTURE_REPUBLICATION","tests",210,"outcomes",Map.of("PASS",208,"FAIL",2),
                "reportSha256",hash(Files.readAllBytes(report)),"invocationCheckpointSha256",hash(Files.readAllBytes(composed)));
        write(out.resolve("execution.json"),receipt);
        for(String name:List.of("source-inputs.json","source-provenance.json","release-inputs.json"))
            Files.copy(initial.resolve(name),out.getParent().resolve(name));
        write(run.resolve("reports/docs-captures-handoff.json"),Map.of("schemaVersion",1,"status","PASS",
                "kind","CAPTURE_REPUBLICATION_AFTER_REPORT_FAILURE","publishedCheckpointSha256",initialPlan.checkpointSha256(),
                "partialCheckpointSha256",hash(Files.readAllBytes(checkpoint)),"qualifiedPrefix",retained,
                "pending",failed.values(),"republication",receipt));
        System.out.println("PASS: 54 published + 154 draft comparisons; 2 failed invitations retained for retry");
    }
    private static JsonNode read(Path file) throws Exception {return JSON.readTree(Files.readAllBytes(file));}
    private static void write(Path file,Object value) throws Exception {
        Files.write(file,JSON.writerWithDefaultPrettyPrinter().writeValueAsBytes(value),StandardOpenOption.CREATE_NEW);
    }
    private static String hash(byte[] bytes) {return ComponentCaptureJournal.sha256(bytes);}
    private static void require(boolean valid,String message) {if(!valid) throw new IllegalStateException(message);}
}