package atf.tests.execution.recovery;

import atf.android.evidence.component.snapshot.CapturedInvocation;
import atf.android.evidence.component.snapshot.ComponentCaptureJournal;
import atf.tests.reporting.aggregate.ComponentReportCoverage.Invocation;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.junit.platform.engine.UniqueId;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

/** Admission precedes selection; only complete, source-bound PASS observations may be carried forward. */
public final class InvocationRecovery {
    private static final ObjectMapper JSON=new ObjectMapper().enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    public record Plan(List<Invocation> original,List<CapturedInvocation> captured,List<CapturedInvocation> reused,
                       List<String> retry,String checkpointSha256,String originalReportSha256,Path previous,
                       boolean populationComplete, Set<String> discoverContainers, Set<String> completedMethodContainers,
                       boolean discoveryValidated) {
        public Plan {
            original=List.copyOf(original);captured=List.copyOf(captured);reused=List.copyOf(reused);retry=List.copyOf(retry);
            discoverContainers=Collections.unmodifiableSet(new LinkedHashSet<>(discoverContainers));
            completedMethodContainers=Set.copyOf(completedMethodContainers);
        }

        public Plan(List<Invocation> original,List<CapturedInvocation> captured,List<CapturedInvocation> reused,
                    List<String> retry,String checkpointSha256,String originalReportSha256,Path previous) {
            this(original,captured,reused,retry,checkpointSha256,originalReportSha256,previous,true,Set.of(),Set.of(),true);
        }

        public Plan validatePopulation(TestPlan current) throws IOException {
            var known=new LinkedHashMap<String,TestIdentifier>();
            for(var root:current.getRoots()) for(var node:current.getDescendants(root)) known.put(node.getUniqueId(),node);
            var expected=new HashSet<String>();original.forEach(row -> expected.add(row.id()));
            for(var node:known.values()) if(node.isTest() && !expected.contains(node.getUniqueId())) throw invalid("MISSING_IDENTITY",node.getUniqueId());
            var methodContainers=new LinkedHashSet<String>();
            for(var node:known.values()) if(node.isContainer() && node.getSource().orElse(null) instanceof MethodSource)
                methodContainers.add(node.getUniqueId());
            for(var row:original) {
                var node=known.get(row.id());
                if(node!=null ? !node.isTest() : !isBelow(row.id(),methodContainers))
                    throw invalid("FOREIGN_IDENTITY",row.id());
            }
            if(!methodContainers.containsAll(completedMethodContainers))
                throw invalid("FOREIGN_COMPLETED_METHOD",completedMethodContainers.toString());
            if(populationComplete) return this;
            if(methodContainers.isEmpty()) throw invalid("INCOMPLETE_POPULATION","Current suite has no runtime discovery owners");
            // A finished template is reusable only when every recorded child passed admission.
            // An empty, failed or open template still goes through runtime discovery.
            var sealed=new LinkedHashSet<String>();
            for(var owner:completedMethodContainers) {
                var scope=Set.of(owner);
                var children=original.stream().filter(row -> isBelow(row.id(),scope)).toList();
                if(!children.isEmpty() && children.stream().allMatch(row -> row.outcome().equals("PASS"))) sealed.add(owner);
            }
            methodContainers.removeAll(sealed);
            var retained=reused.stream().filter(row -> !isBelow(row.id(),methodContainers)
                    && (known.containsKey(row.id()) || isBelow(row.id(),sealed))).toList();
            var retainedIds=new HashSet<String>();retained.forEach(row -> retainedIds.add(row.id()));
            var pending=original.stream().map(Invocation::id).filter(id -> !retainedIds.contains(id)).toList();
            return new Plan(original,captured,retained,pending,checkpointSha256,originalReportSha256,previous,false,methodContainers,sealed,true);
        }

        public List<String> selectors() throws IOException {
            if(!populationComplete && !discoveryValidated) throw invalid("UNDISCOVERED_POPULATION","");
            var selected=new ArrayList<>(discoverContainers);
            retry.stream().filter(id -> !isBelow(id,discoverContainers)).forEach(selected::add);
            return List.copyOf(selected);
        }

        public List<Invocation> reconcile(List<Invocation> executed) throws IOException {
            var fresh=new LinkedHashMap<String,String>();
            for(var row:executed) if(fresh.put(row.id(),row.outcome())!=null) throw invalid("DUPLICATE_RETRY",row.id());
            var newlyDiscovered=new LinkedHashSet<>(fresh.keySet());newlyDiscovered.removeAll(retry);
            if(!fresh.keySet().containsAll(retry) || newlyDiscovered.stream().anyMatch(id -> !isBelow(id,discoverContainers)))
                throw invalid("RETRY_POPULATION",fresh.keySet().toString());
            var pass=new HashSet<String>(); reused.forEach(row -> pass.add(row.id()));
            var reconciled=new ArrayList<Invocation>();
            original.forEach(row -> reconciled.add(new Invocation(row.id(),pass.contains(row.id()) ? "PASS" : fresh.get(row.id()))));
            newlyDiscovered.forEach(id -> reconciled.add(new Invocation(id,fresh.get(id))));
            return List.copyOf(reconciled);
        }
    }

    private static boolean isBelow(String identity, Set<String> containers) {
        if(containers.isEmpty()) return false;
        var id=UniqueId.parse(identity);
        while(id.getSegments().size()>1) {
            id=id.removeLastSegment();
            if(containers.contains(id.toString())) return true;
        }
        return false;
    }

    public static Plan admit(Path previous,String suite,byte[] currentProvenance) throws IOException {
        return admit(previous,suite,currentProvenance,previous.getParent().resolve("source-provenance.json"),List.of());
    }

    public static Plan admit(Path previous,String suite,byte[] currentProvenance,Path provenance,
                             List<String> additionalIdentityFields) throws IOException {
        return admit(previous,suite,currentProvenance,provenance,additionalIdentityFields,false,RepairMode.NONE);
    }

    public static Plan admitSuite(Path previous,String suite,byte[] currentProvenance) throws IOException {
        return admit(previous,suite,currentProvenance,previous.getParent().resolve("source-provenance.json"),List.of(),true,RepairMode.NONE);
    }

    private enum RepairMode { NONE, SOURCE, CATALOG, PUBLISHED_DOCUMENTATION }

    public record Repair(Plan plan, Map<String,Object> selection) { }

    private static boolean admitsPublishedGroup(String suite, JsonNode provenance) {
        return !CatalogNavigationRepair.RELEASE_TOOLS_SUITE.equals(suite) || provenance.path("includeReleasePayload").asBoolean();
    }

    public static boolean requiresPublishedDocumentationRepair(String suite, Path root, JsonNode provenance) throws IOException {
        var profile = root.resolve(CatalogNavigationRepair.PROFILE_PATH);
        if (!Files.isRegularFile(profile)) return false;
        ComponentCaptureJournal.direct(profile);
        var document = JSON.readTree(Files.readAllBytes(profile));
        if (!suite.equals(CatalogNavigationRepair.SUITE)) {
            return admitsPublishedGroup(suite, provenance) && CatalogNavigationRepair.publishedGroup(document,suite)!=null;
        }
        if (document.has("draftCorrection")) return true;
        var review = document.path("publishedRotation");
        var releaseFingerprint = review.path("currentReleaseSha256");
        return releaseFingerprint.isTextual() && releaseFingerprint.equals(provenance.path("releaseFingerprint"));
    }

    public static Repair admitRepairSuite(Path previous, String suite, byte[] currentProvenance, Path oldRoot,
                                         Path currentRoot, Path currentInventory) throws IOException {
        // A published archive can combine selections from several attempts on the same inputs.
        Path selectionProvenance = previous.resolve("source-provenance.json");
        Path previousProvenance = Files.exists(selectionProvenance,LinkOption.NOFOLLOW_LINKS)
                ? selectionProvenance : previous.getParent().resolve("source-provenance.json");
        ComponentCaptureJournal.direct(previousProvenance);
        var before = JSON.readTree(Files.readAllBytes(previousProvenance));
        var after = JSON.readTree(currentProvenance);
        boolean catalog = before.path("sourceFingerprint").equals(after.path("sourceFingerprint"))
                && !before.path("releaseFingerprint").equals(after.path("releaseFingerprint"));
        if (catalog && !CatalogNavigationRepair.SUITE.equals(suite)) throw invalid("CATALOG_REPAIR_SUITE",suite);
        boolean published = !catalog && CatalogNavigationRepair.SUITE.equals(suite)
                && !before.path("releaseFingerprint").equals(after.path("releaseFingerprint"));
        String group = !catalog && !published && admitsPublishedGroup(suite, after)
                && !before.path("releaseFingerprint").equals(after.path("releaseFingerprint"))
                ? CatalogNavigationRepair.publishedGroup(currentRoot,suite,JSON) : null;
        var mode = catalog ? RepairMode.CATALOG : published || group!=null ? RepairMode.PUBLISHED_DOCUMENTATION : RepairMode.SOURCE;
        var plan = admit(previous, suite, currentProvenance, previousProvenance, List.of(), false,
                mode);
        if (plan.originalReportSha256().isBlank()) throw invalid("REPAIR_ORIGINAL_REPORT", "");
        Map<String,Object> receipt;
        java.util.function.Function<Invocation,String> decision;
        if (catalog) {
            var scope = CatalogNavigationRepair.verify(oldRoot,currentRoot,previous.getParent(),currentInventory,before,after,JSON);
            receipt = scope.receipt(plan.original());
            decision = scope.profile()::decision;
        } else if (published || group!=null) {
            var scope = CatalogNavigationRepair.verifyPublished(currentRoot,currentInventory,before,after,plan,suite,group,JSON);
            receipt = scope.receipt(plan.original());
            decision = scope.profile()::decision;
        } else if (CatalogNavigationRepair.hasDraft(currentRoot, JSON)) {
            String draftGroup = CatalogNavigationRepair.SUITE.equals(suite) || !admitsPublishedGroup(suite, after) ? null
                    : CatalogNavigationRepair.publishedGroup(currentRoot,suite,JSON);
            if (draftGroup==null && !CatalogNavigationRepair.SUITE.equals(suite))
                throw invalid("DRAFT_CORRECTION_SUITE",suite);
            var scope = CatalogNavigationRepair.verifyDraft(oldRoot,currentRoot,previous.getParent(),currentInventory,before,after,plan,JSON,suite,draftGroup);
            receipt = scope.receipt(plan.original());
            decision = scope.profile()::decision;
        } else {
            var scope = SourceRepairSelection.verify(oldRoot,currentRoot,previous.getParent().resolve("source-inputs.json"),
                    currentInventory,before,after,JSON);
            receipt = scope.receipt(plan.original());
            decision = scope::decision;
        }
        var inherited = plan.original().stream().filter(row -> decision.apply(row).equals("REUSE_PASS"))
                .map(Invocation::id).collect(java.util.stream.Collectors.toSet());
        var selected = new Plan(plan.original(), plan.captured(),
                plan.reused().stream().filter(row -> inherited.contains(row.id())).toList(),
                plan.original().stream().map(Invocation::id).filter(id -> !inherited.contains(id)).toList(),
                plan.checkpointSha256(), plan.originalReportSha256(), previous);
        return new Repair(selected, receipt);
    }

    private static Plan admit(Path previous,String suite,byte[] currentProvenance,Path provenance,
                              List<String> additionalIdentityFields,boolean permitRuntimeDiscovery,RepairMode repair) throws IOException {
        Path checkpoint=previous.resolve("invocation-checkpoint.json"); ComponentCaptureJournal.direct(checkpoint);
        byte[] checkpointBytes=Files.readAllBytes(checkpoint);
        JsonNode prior=JSON.readTree(checkpointBytes),current=JSON.readTree(currentProvenance);
        if(prior.path("schemaVersion").asInt()!=1 || !prior.path("kind").asText().equals("COMPONENT_INVOCATION_CHECKPOINT")) throw invalid("SCHEMA","");
        if(!prior.path("invocations").isArray() || !prior.path("containerFailures").isArray() || !prior.path("populationComplete").isBoolean()) throw invalid("SCHEMA","");
        if(!prior.path("suite").asText().equals(suite)) throw invalid("SUITE",suite);
        JsonNode source=prior.required("sourceContext");
        Path originalProvenance=provenance;ComponentCaptureJournal.direct(originalProvenance);
        byte[] oldProvenance=Files.readAllBytes(originalProvenance);
        if(!prior.required("provenanceSha256").asText().equals(ComponentCaptureJournal.sha256(oldProvenance))
                || !source.equals(JSON.readTree(oldProvenance))) throw invalid("PROVENANCE","");
        var exactFields = switch (repair) {
            case NONE -> List.of("sourceFingerprint","releaseFingerprint","qualificationContext","inputPartCharacters");
            case SOURCE -> List.of("releaseFingerprint","inputPartCharacters","libraries","includeReleasePayload");
            case CATALOG -> List.of("sourceFingerprint","inputPartCharacters","libraries","includeReleasePayload");
            case PUBLISHED_DOCUMENTATION -> List.of("inputPartCharacters","includeReleasePayload");
        };
        if ((repair == RepairMode.CATALOG || repair == RepairMode.PUBLISHED_DOCUMENTATION)
                && !source.path("includeReleasePayload").asBoolean())
            throw invalid("CATALOG_REPAIR_PAYLOAD","");
        if (repair == RepairMode.SOURCE || repair == RepairMode.CATALOG) {
            var oldCatalog = source.path("qualificationContext").path("catalogSha256");
            if (!oldCatalog.isTextual() || !oldCatalog.equals(current.path("qualificationContext").path("catalogSha256")))
                throw invalid("REPAIR_CATALOG", "");
        }
        for(String field:exactFields)
            if(!source.hasNonNull(field) || !source.get(field).equals(current.get(field))) throw invalid("SOURCE",field);
        for(String field:additionalIdentityFields)
            if(!source.hasNonNull(field) || !source.get(field).equals(current.get(field))) throw invalid("SOURCE",field);
        boolean populationComplete=prior.path("populationComplete").asBoolean();
        if((!populationComplete && !permitRuntimeDiscovery) || !prior.required("containerFailures").isEmpty()) throw invalid("INCOMPLETE_POPULATION","");
        var original=new ArrayList<Invocation>();var captured=new ArrayList<CapturedInvocation>();var reused=new ArrayList<CapturedInvocation>();var retry=new ArrayList<String>();
        var ids=new LinkedHashSet<String>();
        for(var row:prior.required("invocations")) {
            String id=row.required("id").asText(),outcome=row.required("outcome").asText();
            if(!row.required("id").isTextual() || !row.required("outcome").isTextual() || id.isBlank() || !ids.add(id) || !Set.of("PASS","FAIL","ABORTED","NOT_EXECUTED").contains(outcome)) throw invalid("IDENTITY",id);
            try { UniqueId.parse(id); } catch(RuntimeException failure) {throw invalid("IDENTITY",id);}
            original.add(new Invocation(id,outcome));
            CapturedInvocation value=null;
            if(row.hasNonNull("captureSha256")) {
                value=ComponentCaptureJournal.read(previous.resolve("captures"),id,row.get("captureSha256").asText());
                if(!value.outcome().name().equals(outcome)) throw invalid("OUTCOME",id);
                captured.add(value);
            }
            if(outcome.equals("PASS")) {
                if(value==null || value.phases().stream().noneMatch(p -> p.phase()==atf.testkit.assertions.ComponentAssertionAudit.Phase.TEST_BODY && !p.checks().isEmpty())
                        || value.phases().stream().anyMatch(p -> p.outcome()!=atf.testkit.assertions.ComponentAssertionAudit.Outcome.PASS || p.checks().stream().anyMatch(c -> !c.passed())))
                    throw invalid("PASS_WITHOUT_COMPARISONS",id);
                reused.add(value);
            } else retry.add(id);
        }
        if(ids.isEmpty()) throw invalid("EMPTY_POPULATION","");
        var execution=previous.resolve("execution.json");
        boolean interrupted=!Files.exists(execution,LinkOption.NOFOLLOW_LINKS) && permitRuntimeDiscovery;
        var admission=prior.get("recoveryAdmission");
        if (admission!=null) {
            var passed=new HashSet<String>();reused.forEach(row->passed.add(row.id()));
            checkAdmission(admission,passed,"carriedIds");
            if (admission.has("publishedRepair")) checkAdmission(admission.get("publishedRepair"),passed,"reusedIds");
        }
        ComponentCaptureJournal.direct(previous.resolve("captures"));
        if(Files.exists(previous.resolve("captures"))) try(var files=Files.list(previous.resolve("captures"))) {
            Set<String> expected=new HashSet<>(); captured.forEach(row -> expected.add(ComponentCaptureJournal.name(row.id())));
            Set<String> pending=new HashSet<>();
            if (interrupted) original.stream().filter(row->row.outcome().equals("NOT_EXECUTED"))
                    .forEach(row->pending.add(ComponentCaptureJournal.name(row.id())));
            Set<String> actual=new HashSet<>();
            for (var file : files.toList()) {
                ComponentCaptureJournal.direct(file);
                String name=file.getFileName().toString();
                if (interrupted && !expected.contains(name) && Files.isRegularFile(file)
                        && (pending.contains(name)||name.matches("capture-[0-9]+\\.writing"))) continue;
                actual.add(name);
            }
            if(!expected.equals(actual)) throw invalid("FOREIGN_CAPTURE",actual.toString());
        }
        String reportHash="";
        Path report=previous.resolve("component-report.html");
        if(Files.exists(report) && !interrupted) {
            ComponentCaptureJournal.direct(report); byte[] reportBytes=Files.readAllBytes(report);reportHash=ComponentCaptureJournal.sha256(reportBytes);
            var errors=atf.tests.reporting.aggregate.ComponentReportCoverage.violations(captured.stream().map(row -> new Invocation(row.id(),row.outcome().name())).toList(),new String(reportBytes,java.nio.charset.StandardCharsets.UTF_8));
            if(!errors.isEmpty()) throw invalid("ORIGINAL_REPORT",errors.toString());
            ComponentCaptureJournal.direct(execution);
            var receipt=JSON.readTree(Files.readAllBytes(execution));
            if(!receipt.required("reportSha256").asText().equals(reportHash)
                    || !receipt.required("invocationCheckpointSha256").asText().equals(ComponentCaptureJournal.sha256(checkpointBytes))) throw invalid("ORIGINAL_SEAL","");
        }
        return new Plan(original,captured,reused,retry,ComponentCaptureJournal.sha256(checkpointBytes),reportHash,previous,
                populationComplete,Set.of(),readCompletedMethods(prior),false);
    }

    private static void checkAdmission(JsonNode value,Set<String> passed,String ids) throws IOException {
        if (!value.path("checkpointSha256").asText().matches("[0-9a-f]{64}")
                || !value.path("reportSha256").isTextual() || !value.get("reportSha256").asText().matches("(?:[0-9a-f]{64})?")
                || !value.path(ids).isArray()) throw invalid("RECOVERY_ADMISSION",ids);
        var seen=new HashSet<String>();
        for (var row : value.get(ids)) if (!row.isTextual() || !passed.contains(row.asText()) || !seen.add(row.asText()))
            throw invalid("RECOVERY_ADMISSION",row.asText());
    }

    private static Set<String> readCompletedMethods(JsonNode checkpoint) throws IOException {
        if(!checkpoint.has("completedMethodContainers")) return Set.of();
        var rows=checkpoint.get("completedMethodContainers");
        if(!rows.isArray()) throw invalid("COMPLETED_METHODS","Expected an array");
        var completed=new LinkedHashSet<String>();
        for(var row:rows) {
            if(!row.isTextual() || !completed.add(row.asText())) throw invalid("COMPLETED_METHODS",row.toString());
            try { UniqueId.parse(row.asText()); }
            catch(RuntimeException malformed) { throw invalid("COMPLETED_METHODS",row.asText()); }
        }
        return completed;
    }

    public static IOException invalid(String code,String detail) {return new IOException("COMPONENT_INVOCATION_RECOVERY_"+code+": "+detail);}

    private InvocationRecovery() { }
}
