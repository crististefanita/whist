package atf.tests.execution.recovery;

import atf.android.evidence.component.ComponentInputs;
import atf.android.process.CommandProcess;
import atf.testkit.AtfComponentTest;
import atf.tests.reporting.GameReportAudit;
import atf.tests.reporting.aggregate.ComponentReportCoverage;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.engine.TestDescriptor;
import org.junit.platform.engine.UniqueId;
import org.junit.platform.engine.support.descriptor.AbstractTestDescriptor;
import org.junit.platform.launcher.TestIdentifier;
import static atf.testkit.assertions.AuditedAssertions.*;

@AtfComponentTest @ExtendWith(GameReportAudit.class)
class InvocationRecoveryComponentTest {
    private static final ObjectMapper JSON=new ObjectMapper();
    private static Path originalFixture;
    private static CommandProcess.Output originalOutcome;
    private static String originalFixtureHash;
    @TempDir Path temporary;
    @org.junit.jupiter.api.BeforeAll static void originalPreconditions(@TempDir Path root) throws Exception {
        originalFixture=root;Path source=Files.createDirectories(root.resolve("source/config")).getParent();
        JSON.writeValue(source.resolve("config/atf-test-suites.json").toFile(),Map.of("suites",List.of(Map.of("suite",RecoveryFixture.ControlledSuite.class.getName(),"role","primary","layer","component"))));
        originalOutcome=fork(root,RecoveryFixture.ControlledSuite.class,source,"initial",null);
        if(originalOutcome.exitCode()!=1) throw new IllegalStateException("Original controlled fixture must fail: "+new String(originalOutcome.stdout(),StandardCharsets.UTF_8));
        originalFixtureHash=fixtureHash(root);
    }

    @org.junit.jupiter.api.AfterAll static void originalPreconditionsStayImmutable() throws Exception {
        if(originalFixtureHash!=null) org.junit.jupiter.api.Assertions.assertEquals(originalFixtureHash,fixtureHash(originalFixture),"Shared original observations stay immutable across all recovery controls");
    }

    @Test void concurrentDynamicRegistrationsKeepOneCompleteCheckpoint(ComponentInputs inputs) throws Exception {
        Path output=Files.createDirectory(temporary.resolve("concurrent-checkpoint"));
        var checkpoint=new InvocationCheckpoint(output,"controlled.concurrent", "{}".getBytes(StandardCharsets.UTF_8));
        var listener=new atf.tests.execution.components.ComponentExecutionListener(checkpoint::save);
        var start=new CountDownLatch(1);var executor=Executors.newFixedThreadPool(8);
        try {
            var writes=java.util.stream.IntStream.range(0,48).mapToObj(index -> executor.submit(() -> {
                start.await();listener.dynamicTestRegistered(TestIdentifier.from(new ConcurrentTestDescriptor("event-"+index)));
                return null;
            })).toList();
            start.countDown();for(var write:writes)write.get(10,TimeUnit.SECONDS);
        } finally {executor.shutdownNow();}
        var saved=JSON.readTree(output.resolve("invocation-checkpoint.json").toFile());
        var ids=new HashSet<String>();saved.path("invocations").forEach(row -> ids.add(row.path("id").asText()));
        assertEquals(48,ids.size(),"Every concurrent test registration must survive in the checkpoint");
        assertTrue(saved.path("invocations").findValuesAsText("outcome").stream().allMatch("NOT_EXECUTED"::equals));
        assertFalse(Files.exists(output.resolve("invocation-checkpoint.writing")),"A temporary replacement file cannot be left behind");
        inputs.add("Concurrent invocation population",JSON.writerWithDefaultPrettyPrinter().writeValueAsString(saved.path("invocations")));
    }

    @Test void transientCheckpointLockRetriesTheSameAtomicReplacement(ComponentInputs inputs) throws Exception {
        Path target = Files.writeString(temporary.resolve("invocation-checkpoint.json"), "admitted");
        Path replacement = Files.writeString(temporary.resolve("invocation-checkpoint.writing"), "next");
        var attempts = new java.util.concurrent.atomic.AtomicInteger();
        InvocationCheckpoint.replaceCheckpoint(replacement, target, (source, destination) -> {
            if (attempts.incrementAndGet() <= 2) throw new AccessDeniedException(destination.toString());
            assertEquals("admitted", Files.readString(destination), "The original remains available until the atomic move");
            Files.move(source, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        });
        assertEquals(3, attempts.get(), "Two locked moves retry and the third publishes the same replacement");
        assertEquals("next", Files.readString(target), "The replacement reaches the canonical path");
        assertFalse(Files.exists(replacement), "The successful atomic move consumes the temporary file");

        var permanent = new java.util.concurrent.atomic.AtomicInteger();
        Path blocked = Files.writeString(temporary.resolve("invocation-checkpoint.writing"), "blocked");
        assertThrows(AccessDeniedException.class, () -> InvocationCheckpoint.replaceCheckpoint(blocked, target,
                (source, destination) -> {
                    permanent.incrementAndGet();
                    throw new AccessDeniedException(destination.toString());
                }));
        assertEquals(5, permanent.get(), "A permanent lock exhausts the retry budget");
        assertEquals("next", Files.readString(target), "An exhausted retry leaves the canonical checkpoint unchanged");
        inputs.add("Checkpoint replacement", "Transient lock: 3 attempts. Persistent lock: 5 attempts, original retained.");
    }

    @Test void sourceRepairSelectsExactPassesAndRetainsDiffAndFailedCases(ComponentInputs inputs) {
        String owner = "atf.tests.governance.documentation.language.DocumentationLanguageComponentTest";
        String known = "[engine:junit-jupiter]/[class:" + owner + "]/[method:anchorAttributesRemainTechnicalDataInBothEditions()]";
        String unknown = "[engine:junit-jupiter]/[class:fixtures.Reader]/[method:readsRealInventory()]";
        String dynamic = "[engine:junit-jupiter]/[class:" + owner + "]/[test-template:parameterized()]/[test-template-invocation:#1]";
        var evidence = Map.of("atf-tests/src/test/java/" + owner.replace('.', '/') + ".java",
                "1d1323eba0d29f563c12af2c38d19fd07913dd3dfc118558cf24a895f9487a9c");
        var scope = new SourceRepairSelection.Scope(evidence, List.of(), "before", "after");
        assertEquals("REUSE_PASS", scope.decision(new ComponentReportCoverage.Invocation(known, "PASS")));
        assertEquals("RUN_FAIL", scope.decision(new ComponentReportCoverage.Invocation(known, "FAIL")));
        assertEquals("RUN_UNREVIEWED", scope.decision(new ComponentReportCoverage.Invocation(unknown, "PASS")));
        assertEquals("RUN_DISCOVERY", scope.decision(new ComponentReportCoverage.Invocation(dynamic, "PASS")));
        var changed = new SourceRepairSelection.Scope(Map.of(), List.of(), "before", "after");
        assertEquals("RUN_UNREVIEWED", changed.decision(new ComponentReportCoverage.Invocation(known, "PASS")));
        inputs.add("Reviewed JUnit identity and reasons", known + " / REUSE_PASS, RUN_FAIL, RUN_UNREVIEWED, RUN_DISCOVERY");
    }

    @Test void catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters(ComponentInputs inputs) throws Exception {
        String original = "# Original results\n";
        String corrected = original + "- [Shared testing strategy](../../../docs/testing/README.md)\n";
        var before = JSON.createObjectNode();
        before.putObject("release").put("versionName","0.29.4").put("apkSha256","bound apk");
        var integrity = before.putObject("integrity").put("schemaVersion",1).put("kind","OBSERVED_PAYLOAD_HASHES")
                .put("observedUtc","2026-12-10T00:00:00Z");
        integrity.putArray("files").addObject().put("path","reports/README.md").put("bytes",original.length())
                .put("sha256", atf.android.evidence.component.snapshot.ComponentCaptureJournal.sha256(original.getBytes(StandardCharsets.UTF_8)));
        var after = before.deepCopy();
        var next = (com.fasterxml.jackson.databind.node.ObjectNode) after.path("integrity");
        next.put("observedUtc","2026-12-11T00:00:00Z");
        ((com.fasterxml.jackson.databind.node.ObjectNode) next.path("files").get(0)).put("bytes",corrected.length())
                .put("sha256",atf.android.evidence.component.snapshot.ComponentCaptureJournal.sha256(corrected.getBytes(StandardCharsets.UTF_8)));
        assertDoesNotThrow(() -> CatalogNavigationRepair.verifyChange(original,corrected,before,after,"0.29.4"));
        var changed = after.deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode) changed.path("release")).put("apkSha256","foreign apk");
        assertThrows(java.io.IOException.class, () -> CatalogNavigationRepair.verifyChange(original,corrected,before,changed,"0.29.4"));
        assertThrows(java.io.IOException.class, () -> CatalogNavigationRepair.verifyChange(original,corrected + "edited evidence\n",before,after,"0.29.4"));

        String fixture = "[engine:junit-jupiter]/[class:atf.tests.governance.documentation.language.DocumentationTerminologyComponentTest]"
                + "/[test-template:rejectsKnownArtifactsInVisibleEnglish(java.lang.String)]/[test-template-invocation:#1]";
        String observer = "[engine:junit-jupiter]/[class:atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest]"
                + "/[method:registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes()]";
        var profile = new CatalogNavigationRepair.Profile(JSON.readTree("""
                {
                  "atf.tests.governance.documentation.language.DocumentationTerminologyComponentTest": {
                    "reuse": "all", "affected": []
                  },
                  "atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest": {
                    "reuse": "all", "affected": ["registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes"]
                  }
                }
                """), "");
        assertEquals("REUSE_PASS",profile.decision(new ComponentReportCoverage.Invocation(fixture,"PASS")));
        assertEquals("RUN_FAIL",profile.decision(new ComponentReportCoverage.Invocation(fixture,"FAIL")));
        assertEquals("RUN_AFFECTED",profile.decision(new ComponentReportCoverage.Invocation(observer,"PASS")));
        inputs.add("Catalog continuation guards", "Fixture parameter is reusable and a catalog observer executes. APK or report changes block admission.");
        verifyDraftCorrection(inputs);
    }

    private void verifyDraftCorrection(ComponentInputs inputs) throws Exception {
        String owner = "atf.tests.governance.documentation.FixtureReviewTest";
        String declaration = "atf-tests/src/test/java/"+owner.replace('.','/')+".java";
        String old = """
                package atf.tests.governance.documentation;
                import org.junit.jupiter.api.Test;
                class FixtureReviewTest {
                    @Test void catalogIndex() { String index = "reports/component/README.md"; }
                    @Test void compiledRule() { int score = 1; }
                    @Test void fixtureComparison() { int evidence = 2; }
                }
                """;
        String fixed = old.replace("reports/component/README.md","reports/README.md");
        String rootId = "[engine:junit-platform-suite]/[suite:"+CatalogNavigationRepair.SUITE+"]"
                +"/[engine:junit-jupiter]/[class:"+owner+"]/[method:";
        var changed = new ComponentReportCoverage.Invocation(rootId+"catalogIndex()]","PASS");
        var failure = new ComponentReportCoverage.Invocation(rootId+"compiledRule()]","FAIL");
        var unaffected = new ComponentReportCoverage.Invocation(rootId+"fixtureComparison()]","PASS");
        var trial = List.of(changed,failure,unaffected);
        var admitted = draftFixture(owner,declaration,old.replace("\n","\r\n"),fixed.replace("\n","\r\n"),trial);
        assertEquals("RUN_AFFECTED",admitted.profile().decision(changed));
        assertEquals("RUN_FAIL",admitted.profile().decision(failure));
        assertEquals("REUSE_PASS",admitted.profile().decision(unaffected));
        assertEquals("COMPONENT_DRAFT_DOCUMENTATION_REUSE",admitted.receipt(trial).get("kind"));
        assertThrows(java.io.IOException.class,()->draftFixture(owner,declaration,old,fixed.replace("int evidence = 2","int evidence = 3"),trial));
        inputs.add("Draft source correction", "A corrected test and a prior failure execute. The unaffected PASS is admitted. An edited sibling is refused.");
    }

    private CatalogNavigationRepair.Draft draftFixture(String owner, String declaration, String old, String fixed,
                                                        List<ComponentReportCoverage.Invocation> original) throws Exception {
        var fixture = Files.createTempDirectory(temporary,"draft-");
        var before = fixture.resolve("before");
        var after = fixture.resolve("after");
        var run = Files.createDirectory(fixture.resolve("previous"));
        writeSource(before,declaration,old);
        writeSource(after,declaration,fixed);
        String first = checksum(old), next = checksum(fixed);
        String readers = CatalogNavigationRepair.READER_SEALS_PATH;
        String priorReaders = JSON.writeValueAsString(Map.of("schemaVersion",1,
                "readerSeals",Map.of(declaration,checksum(old.replace("\r\n","\n")))));
        String nextReaders = JSON.writeValueAsString(Map.of("schemaVersion",1,
                "readerSeals",Map.of(declaration,checksum(fixed.replace("\r\n","\n")))));
        writeSource(before,readers,priorReaders);
        writeSource(after,readers,nextReaders);
        String oldInputs = JSON.writeValueAsString(List.of(Map.of("path",declaration,"sha256",first),
                Map.of("path",readers,"sha256",checksum(priorReaders)),Map.of("path",CatalogNavigationRepair.PROFILE_PATH,"sha256","a".repeat(64))));
        Files.writeString(run.resolve("source-inputs.json"),oldInputs);
        var origin = JSON.createObjectNode().put("sourceFingerprint",checksum(oldInputs));
        var rules = Map.of(owner,Map.of("reuse","all","affected",List.of("catalogIndex")));
        var profile = Map.of("schemaVersion",1,"suite",CatalogNavigationRepair.SUITE,"rules",rules,
                "closureSha256",checksum(declaration+"\t"+next+"\n"),"draftCorrection",Map.of("schemaVersion",1,
                        "previousSourceSha256",checksum(oldInputs),"currentSourceSeal",checksum(declaration+"\t"+next+"\n"+readers+"\t"+checksum(nextReaders)+"\n"),
                        "checkpointSha256","b".repeat(64),"reportSha256","c".repeat(64),"owner",owner,"method","catalogIndex","rules",rules));
        String bytes = JSON.writeValueAsString(profile);
        writeSource(after,CatalogNavigationRepair.PROFILE_PATH,bytes);
        String currentInputs = JSON.writeValueAsString(List.of(Map.of("path",declaration,"sha256",next),
                Map.of("path",readers,"sha256",checksum(nextReaders)),Map.of("path",CatalogNavigationRepair.PROFILE_PATH,"sha256",checksum(bytes))));
        Path inventory = Files.writeString(fixture.resolve("source-inputs.json"),currentInputs);
        var current = JSON.createObjectNode().put("sourceFingerprint",checksum(currentInputs));
        var plan = new InvocationRecovery.Plan(original,List.of(),List.of(),List.of(),"b".repeat(64),"c".repeat(64),run);
        return CatalogNavigationRepair.verifyDraft(before,after,run,inventory,origin,current,plan,JSON);
    }

    private static void writeSource(Path root,String path,String text) throws Exception {
        Path file = root.resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file,text);
    }

    private static String readHash(Path file) throws Exception {
        return atf.android.evidence.component.snapshot.ComponentCaptureJournal.sha256(Files.readAllBytes(file));
    }

    private static String checksum(String value) {
        return atf.android.evidence.component.snapshot.ComponentCaptureJournal.sha256(value.getBytes(StandardCharsets.UTF_8));
    }
    private static final class ConcurrentTestDescriptor extends AbstractTestDescriptor {
        ConcurrentTestDescriptor(String name) { super(UniqueId.forEngine("fixture").append("test",name),name); }

        @Override public TestDescriptor.Type getType() { return TestDescriptor.Type.TEST; }
    }

    private static String fixtureHash(Path root) throws Exception {
        var value=new StringBuilder();
        try(var paths=Files.walk(root)) {
            for(var file:paths.filter(Files::isRegularFile).sorted().toList()) value.append(root.relativize(file)).append('\t')
                    .append(atf.android.evidence.component.snapshot.ComponentCaptureJournal.sha256(Files.readAllBytes(file))).append('\n');
        }
        return atf.android.evidence.component.snapshot.ComponentCaptureJournal.sha256(value.toString().getBytes(StandardCharsets.UTF_8));
    }

    @Test void retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons(ComponentInputs inputs) throws Exception {
        var fixture=prepare(RecoveryFixture.ControlledSuite.class);
        var first=execute(fixture,"initial",null);assertNotEquals(0,first.exitCode(),"The original controlled suite must actually fail");
        Path initial=temporary.resolve("initial/group");byte[] original=Files.readAllBytes(initial.resolve("component-report.html"));
        Files.writeString(temporary.resolve("allow-pass"),"enabled");
        var next=execute(fixture,"retry",initial);inputs.add("Original and retry child outcomes",first.exitCode()+" -> "+next.exitCode());
        inputs.add("Original child output",new String(first.stdout(),StandardCharsets.UTF_8)+first.stderr());
        inputs.add("Retry child output",new String(next.stdout(),StandardCharsets.UTF_8)+next.stderr());
        assertEquals(0,next.exitCode(),"Only failed/aborted invocations rerun and final coverage reconciles");
        var result=JSON.readTree(Files.readAllBytes(temporary.resolve("retry/group/execution.json")));
        assertEquals(6,result.path("tests").asInt(),"The population is the original six identities, not the retry count");
        assertEquals(3,result.at("/recovery/reusedInvocationIds").size(),"Three successful bodies are inherited");
        assertEquals(3,result.at("/recovery/executedInvocationIds").size(),"Two failed bodies and one abort rerun");
        for(String id:List.of("pass","nested","parameter-0")) assertEquals(1,Files.readAllLines(temporary.resolve(id+".count")).size(),"Already passing body never runs twice: "+id);
        for(String id:List.of("failure","abort","parameter-1")) assertEquals(2,Files.readAllLines(temporary.resolve(id+".count")).size(),"Only unresolved body runs again: "+id);
        assertEquals(new String(original,StandardCharsets.UTF_8),Files.readString(initial.resolve("component-report.html")),"The rejected original report is immutable");
        String html=Files.readString(temporary.resolve("retry/group/component-report.html"));
        var rows=JSON.convertValue(result.path("invocations"),new com.fasterxml.jackson.core.type.TypeReference<List<ComponentReportCoverage.Invocation>>(){});
        assertEquals(List.of(),ComponentReportCoverage.violations(rows,html),"All original identities have one final receipt and original comparisons");
        assertTrue(new atf.tests.reporting.GameReportTextAudit(html).contains("retained value"),"The original evaluated comparison value remains visible");
        var origins=capturedBodies(html,"Component input: Original invocation recovery");
        assertEquals(3,origins.size(),"Every inherited invocation retains one original recovery receipt");
        var inheritedIds=new java.util.HashSet<String>();
        for(String origin:origins) {
            var recorded=JSON.readTree(origin);
            assertEquals("REUSED_ORIGINAL_COMPARISONS",recorded.path("mode").asText());
            assertEquals(result.at("/recovery/originalCheckpointSha256").asText(),recorded.path("originalCheckpointSha256").asText());
            assertEquals(atf.android.evidence.component.snapshot.ComponentCaptureJournal.sha256(original),recorded.path("originalReportSha256").asText());
            assertTrue(inheritedIds.add(recorded.path("originalInvocationId").asText()),"Original inherited identities are distinct");
        }
        assertEquals(new java.util.HashSet<>(JSON.convertValue(result.at("/recovery/reusedInvocationIds"),new com.fasterxml.jackson.core.type.TypeReference<List<String>>(){})),inheritedIds);
        var lineage=JSON.readTree(capturedBodies(html,"Recovery report lineage").getFirst());
        assertEquals(java.util.Set.of("Original attempt (immutable)","Retry execution (immutable)"),
                new java.util.HashSet<>(lineage.findValuesAsText("label")),"Both immutable attempts survive ordered text fragmentation");
        Path run = temporary.resolve("retry/group");
        var recovery = result.required("recovery");
        assertEquals(2, recovery.required("schemaVersion").asInt());
        assertEquals(Set.of("README.md", "recovery/original-checkpoint.json"),
                new HashSet<>(recovery.required("artifacts").findValuesAsText("path")),
                "Only the recovery index and admitted checkpoint accompany the final report and execution");
        for (var artifact : recovery.required("artifacts")) {
            assertEquals(artifact.required("sha256").asText(),
                    readHash(run.resolve(artifact.required("path").asText())));
        }
        assertEquals(readHash(initial.resolve("invocation-checkpoint.json")), readHash(run.resolve("recovery/original-checkpoint.json")));
        assertEquals(readHash(initial.resolve("component-report.html")), recovery.at("/attempts/originalReportSha256").asText());
        assertEquals(recovery.at("/attempts/originalReportSha256").asText(), readHash(run.resolve("attempts/original-report.html")));
        assertEquals(recovery.at("/attempts/retryReportSha256").asText(), readHash(run.resolve("attempts/retry-report.html")));
        assertEquals(readHash(run.resolve("component-report.html")), result.required("reportSha256").asText());
        String index = Files.readString(run.resolve("README.md"));
        assertTrue(index.contains("](recovery/original-checkpoint.json)"));
        assertFalse(index.contains("](attempts/"), "Published navigation has no links to temporary attempt files");
        inputs.add("Reconciled invocation outcomes and lineage",JSON.writerWithDefaultPrettyPrinter().writeValueAsString(result));
    }

    @Test void interruptedStaticPopulationResumesTheMissingBodiesFromDurableCaptures(ComponentInputs inputs) throws Exception {
        var source=prepare(RecoveryFixture.InterruptedSuite.class);
        Path allow=Files.writeString(temporary.resolve("allow-pass"),"enabled");
        assertEquals(0,execute(source,"published",null).exitCode());
        Files.delete(allow);
        Path baseline=temporary.resolve("published/group");
        byte[] provenance=Files.readAllBytes(baseline.getParent().resolve("source-provenance.json"));
        var original=InvocationRecovery.admitSuite(baseline,selected.getName(),provenance);
        var carried=original.reused().stream().filter(row->row.identity().method().equals("pending")).toList();
        var selectedIds=original.original().stream().map(ComponentReportCoverage.Invocation::id)
                .filter(id->!id.equals(carried.getFirst().id())).toList();
        var repair=new InvocationRecovery.Plan(original.original(),original.captured(),carried,selectedIds,
                original.checkpointSha256(),original.originalReportSha256(),baseline);
        Path selectedRoot=Files.createDirectory(temporary.resolve("selected"));
        Files.copy(baseline.getParent().resolve("source-provenance.json"),selectedRoot.resolve("source-provenance.json"));
        Path selectedSuite=Files.createDirectory(selectedRoot.resolve("group"));
        new InvocationCheckpoint(selectedSuite,selected.getName(),provenance).seed(repair,
                Map.of("kind","CONTROLLED_PUBLISHED_SELECTION"));

        assertEquals(23,execute(source,"interrupted",selectedSuite).exitCode());
        Path interrupted=temporary.resolve("interrupted/group");
        var stored=JSON.readTree(interrupted.resolve("invocation-checkpoint.json").toFile());
        assertEquals(original.checkpointSha256(),stored.at("/recoveryAdmission/publishedRepair/checkpointSha256").asText());
        assertEquals(2,stored.path("invocations").findValuesAsText("outcome").stream().filter("PASS"::equals).count());
        String pending=stored.path("invocations").findValuesAsText("id").stream().filter(id->id.contains("interrupted()")).findFirst().orElseThrow();
        String file=atf.android.evidence.component.snapshot.ComponentCaptureJournal.name(pending);
        Files.copy(baseline.resolve("captures").resolve(file),interrupted.resolve("captures").resolve(file));
        Files.writeString(interrupted.resolve("component-report.html"),"unfinished report");
        Files.writeString(allow,"enabled");
        var resumed=execute(source,"resumed",interrupted);
        inputs.add("Resumption process output",new String(resumed.stdout(),StandardCharsets.UTF_8)+resumed.stderr());
        assertEquals(0,resumed.exitCode());
        var receipt=JSON.readTree(temporary.resolve("resumed/group/execution.json").toFile());
        assertEquals(JSON.createArrayNode().add(pending),receipt.at("/recovery/executedInvocationIds"));
        assertEquals(1,bodyRuns("pending"),"Published PASS runs only in the baseline");
        assertEquals(2,bodyRuns("completed"),"Current PASS survives the interrupted repair");
        assertEquals(3,bodyRuns("interrupted"),"Missing invocation runs in the baseline, interrupted attempt and retry");
        String report=Files.readString(temporary.resolve("resumed/group/component-report.html"));
        var lineage=JSON.readTree(capturedBodies(report,"Recovery report lineage").getFirst());
        assertTrue(lineage.findValuesAsText("label").contains("Original captured prefix (republication)"),"A draft report cannot be admitted as an original");
        inputs.add("Published, interrupted and resumed selection",receipt.path("recovery").toPrettyString());
    }

    @Test void aFailedRetryStaysFailedUntilOnlyItsRemainingIdentitiesPass(ComponentInputs inputs) throws Exception {
        var source=prepare(RecoveryFixture.ControlledSuite.class);
        execute(source,"initial",null);
        Path initial=temporary.resolve("initial/group");
        var failed=execute(source,"retry-fail",initial);assertNotEquals(0,failed.exitCode(),"Inherited PASS bodies never hide another failed attempt");
        Files.writeString(temporary.resolve("allow-pass"),"enabled");
        var passed=execute(source,"retry-pass",temporary.resolve("retry-fail/group"));
        inputs.add("Final attempt output",new String(passed.stdout(),StandardCharsets.UTF_8)+passed.stderr());
        assertEquals(0,passed.exitCode(),"A later attempt reconciles its own checkpoint without rerunning successful siblings");
        assertEquals(1,Files.readAllLines(temporary.resolve("pass.count")).size(),"An original successful body stays single across three attempts");
        assertEquals(3,Files.readAllLines(temporary.resolve("failure.count")).size(),"Only the unresolved body executes in each attempt");
    }

    @Test void partialDiscoveryKeepsSevenPassingBodiesAndRunsOnlyUnresolvedCases(ComponentInputs inputs) throws Exception {
        var source=prepare(RecoveryFixture.PartiallyDiscoveredSuite.class);
        var first=execute(source,"initial",null);
        assertEquals(23,first.exitCode(),"The original JVM halts before the parameterized body is discovered");
        Path initial=temporary.resolve("initial/group");
        byte[] original=Files.readAllBytes(initial.resolve("invocation-checkpoint.json"));
        var checkpoint=JSON.readTree(original);
        assertFalse(checkpoint.required("populationComplete").asBoolean());
        assertEquals(7L,checkpoint.required("invocations").findValuesAsText("outcome").stream().filter("PASS"::equals).count());
        assertFalse(checkpoint.required("invocations").findValuesAsText("id").stream().anyMatch(id -> id.contains("test-template-invocation")));

        Files.writeString(temporary.resolve("allow-pass"),"enabled");
        var next=execute(source,"retry",initial);
        inputs.add("Partial discovery retry output",new String(next.stdout(),StandardCharsets.UTF_8)+next.stderr());
        assertEquals(0,next.exitCode(),"The selected template must register both missing identities and publish full coverage. " + next.stderr());

        var result=JSON.readTree(temporary.resolve("retry/group/execution.json").toFile());
        assertEquals(11,result.required("tests").asInt());
        assertEquals(11,result.at("/outcomes/PASS").asInt());
        assertEquals(7,result.at("/recovery/reusedInvocationIds").size());
        assertEquals(4,result.at("/recovery/executedInvocationIds").size());
        assertFalse(result.at("/recovery/originalPopulationComplete").asBoolean(true));
        assertEquals(1,result.at("/recovery/rediscoveredContainers").size());
        assertTrue(Arrays.equals(original,Files.readAllBytes(initial.resolve("invocation-checkpoint.json"))));
        for(int index=1;index<=7;index++) assertEquals(1,bodyRuns("partial-pass-"+index));
        assertEquals(2,bodyRuns("partial-fail"));
        assertEquals(2,bodyRuns("partial-interrupted"));
        assertEquals(1,bodyRuns("partial-parameter-0"));
        assertEquals(1,bodyRuns("partial-parameter-1"));
        inputs.add("Partial discovery receipt",JSON.writerWithDefaultPrettyPrinter().writeValueAsString(result));
    }

    private int bodyRuns(String id) throws Exception {
        return Files.readAllLines(temporary.resolve(id+".count")).size();
    }

    @Test void interruptedDiscoveryKeepsAllThreePassesFromTheCompletedTemplate(ComponentInputs inputs) throws Exception {
        var source=prepare(RecoveryFixture.CompletedTemplateSuite.class);
        assertEquals(23,execute(source,"initial",null).exitCode());
        Path initial=temporary.resolve("initial/group");
        Path checkpointFile=initial.resolve("invocation-checkpoint.json");
        byte[] before=Files.readAllBytes(checkpointFile);
        var checkpoint=JSON.readTree(before);
        assertFalse(checkpoint.required("populationComplete").asBoolean());
        var completed=checkpoint.required("completedMethodContainers");
        assertEquals(1,completed.size());
        assertTrue(completed.get(0).asText().contains("[test-template:completed(int)]"));
        byte[] provenance=Files.readAllBytes(initial.getParent().resolve("source-provenance.json"));
        var unverified=InvocationRecovery.admitSuite(initial,RecoveryFixture.CompletedTemplateSuite.class.getName(),provenance);
        assertThrows(java.io.IOException.class,unverified::selectors);

        Files.writeString(temporary.resolve("allow-pass"),"enabled");
        var next=execute(source,"retry",initial);
        assertEquals(0,next.exitCode(),next.stderr());
        var result=JSON.readTree(temporary.resolve("retry/group/execution.json").toFile());
        var recovery=result.required("recovery");
        assertEquals(6,result.at("/outcomes/PASS").asInt());
        assertEquals(3,recovery.required("reusedInvocationIds").size());
        assertEquals(3,recovery.required("executedInvocationIds").size());
        var reopened=recovery.required("rediscoveredContainers");
        assertEquals(1,reopened.size());
        assertTrue(reopened.get(0).asText().contains("[test-template:undiscovered(int)]"));
        for(int index=0;index<3;index++) assertEquals(1,bodyRuns("closed-template-"+index));
        assertEquals(2,bodyRuns("between-templates"));
        for(int index=0;index<2;index++) assertEquals(1,bodyRuns("open-template-"+index));
        assertTrue(Arrays.equals(before,Files.readAllBytes(checkpointFile)));
        inputs.add("Completed and rediscovered templates",recovery.toString());
    }

    @Test void changedSourcesUnknownPopulationsAndTamperedEvidenceAreRefused(ComponentInputs inputs) throws Exception {
        var source=prepare(RecoveryFixture.ControlledSuite.class);execute(source,"initial",null);
        Path initial=temporary.resolve("initial/group"),checkpoint=initial.resolve("invocation-checkpoint.json");
        byte[] original=Files.readAllBytes(checkpoint),provenance=Files.readAllBytes(initial.getParent().resolve("source-provenance.json"));
        var observations=new ArrayList<String>();
        for(String change:List.of("schema","suite","provenance","source","release","context","budget","unfinished","owner-failure","duplicate","unknown-outcome","missing-capture","completed-methods")) {
            var edited=(com.fasterxml.jackson.databind.node.ObjectNode)JSON.readTree(original);
            switch(change) {
                case "schema" -> edited.put("schemaVersion",99);
                case "suite" -> edited.put("suite","foreign.Suite");
                case "provenance" -> edited.put("provenanceSha256","0".repeat(64));
                case "source" -> ((com.fasterxml.jackson.databind.node.ObjectNode)edited.get("sourceContext")).put("sourceFingerprint","c".repeat(64));
                case "release" -> ((com.fasterxml.jackson.databind.node.ObjectNode)edited.get("sourceContext")).put("releaseFingerprint","c".repeat(64));
                case "context" -> ((com.fasterxml.jackson.databind.node.ObjectNode)edited.get("sourceContext")).putObject("qualificationContext").put("foreign",true);
                case "budget" -> ((com.fasterxml.jackson.databind.node.ObjectNode)edited.get("sourceContext")).put("inputPartCharacters",2);
                case "unfinished" -> edited.put("populationComplete",false);
                case "owner-failure" -> edited.putArray("containerFailures").add("Original publication failure");
                case "duplicate" -> ((com.fasterxml.jackson.databind.node.ArrayNode)edited.get("invocations")).add(edited.get("invocations").get(0).deepCopy());
                case "unknown-outcome" -> ((com.fasterxml.jackson.databind.node.ObjectNode)edited.get("invocations").get(0)).put("outcome","UNKNOWN");
                case "missing-capture" -> {for(var row:edited.get("invocations")) if(row.path("outcome").asText().equals("PASS")) ((com.fasterxml.jackson.databind.node.ObjectNode)row).remove("captureSha256");}
                case "completed-methods" -> edited.putArray("completedMethodContainers").add("foreign-not-a-junit-id");
                default -> throw new AssertionError(change);
            }
            JSON.writeValue(checkpoint.toFile(),edited);
            assertThrows(java.io.IOException.class,() -> InvocationRecovery.admit(initial,RecoveryFixture.ControlledSuite.class.getName(),provenance));
            observations.add(change+": REFUSED");Files.write(checkpoint,original);
        }
        var plan=InvocationRecovery.admit(initial,RecoveryFixture.ControlledSuite.class.getName(),provenance);
        assertThrows(java.io.IOException.class,() -> plan.reconcile(List.of()));
        assertThrows(java.io.IOException.class,() -> plan.reconcile(List.of(new ComponentReportCoverage.Invocation("foreign","PASS"))));
        assertThrows(java.io.IOException.class,() -> plan.reconcile(List.of(new ComponentReportCoverage.Invocation(plan.retry().getFirst(),"PASS"),new ComponentReportCoverage.Invocation(plan.retry().getFirst(),"PASS"))));
        Path capture=initial.resolve("captures").resolve(atf.android.evidence.component.snapshot.ComponentCaptureJournal.name(plan.reused().getFirst().id()));
        byte[] saved=Files.readAllBytes(capture);Files.writeString(capture,"{}");
        assertThrows(java.io.IOException.class,() -> InvocationRecovery.admit(initial,RecoveryFixture.ControlledSuite.class.getName(),provenance));Files.write(capture,saved);
        Path report=initial.resolve("component-report.html");byte[] html=Files.readAllBytes(report);Files.writeString(report,"<html>changed</html>");
        assertThrows(java.io.IOException.class,() -> InvocationRecovery.admit(initial,RecoveryFixture.ControlledSuite.class.getName(),provenance));Files.write(report,html);
        inputs.add("Independent rejection observations",String.join("\n",observations)+"\nmissing/foreign/duplicate retry, altered capture, altered HTML: REFUSED");
    }
    private Class<?> selected;
    private static List<String> capturedBodies(String html,String title) {
        var values=new ArrayList<String>();
        for(var detail:org.jsoup.Jsoup.parse(html).select("details")) {
            if(detail.children().stream().noneMatch(node -> node.tagName().equals("summary") && node.text().equals(title))) continue;
            var parts=detail.select("pre");var text=new StringBuilder();
            for(int i=0;i<parts.size();i++) {
                var owner=parts.get(i).closest("details");
                String expected="Full captured input — part "+(i+1)+"/"+parts.size();
                if(owner==null || owner.children().stream().noneMatch(node -> node.tagName().equals("summary") && node.text().equals(expected)))
                    throw new AssertionError("Missing, duplicated or reordered original body part: "+title+" / "+expected);
                text.append(parts.get(i).wholeText());
            }
            values.add(text.toString());
        }
        return values;
    }

    @Test void successfulOwnerReusePreservesItsOriginalSealedAttemptArtifacts(ComponentInputs inputs) throws Exception {
        Path root=atf.tests.governance.support.GovernanceProject.locateProjectRoot();
        String result=atf.tests.governance.documentation.release.rag.scope.NodeReleaseContracts.runNode(List.of("node","--test","--test-name-pattern","recovery preserves",
                root.resolve("atf-tests/tools/prepare-component-reuse.test.mjs").toString()),root,value -> inputs.add("Original reuse and rejection observations",value));
        assertTrue(result.contains("Recovery artifact observations:"),"The real reuse copier verifies every retained attempt artifact");
    }

    @Test void currentSuiteDiscoveryRefusesMissingAndForeignOriginalIdentities(ComponentInputs inputs) throws Exception {
        var source=prepare(RecoveryFixture.ControlledSuite.class);execute(source,"initial",null);
        Path previous=temporary.resolve("initial/group");
        var plan=InvocationRecovery.admit(previous,selected.getName(),Files.readAllBytes(previous.getParent().resolve("source-provenance.json")));
        try(var session=org.junit.platform.launcher.core.LauncherFactory.openSession()) {
            var population=session.getLauncher().discover(org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder.request()
                    .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(selected))
                    .filters(org.junit.platform.launcher.EngineFilter.includeEngines("junit-platform-suite")).build());
            plan.validatePopulation(population);
            var missing=plan.original().stream().filter(row -> !row.id().contains("alwaysPass()")).toList();
            assertThrows(java.io.IOException.class,()->new InvocationRecovery.Plan(missing,plan.captured(),plan.reused(),plan.retry(),
                    plan.checkpointSha256(),plan.originalReportSha256(),previous).validatePopulation(population));
            var foreign=new ArrayList<>(plan.original());
            foreign.add(new ComponentReportCoverage.Invocation("[engine:junit-platform-suite]/[suite:"+selected.getName()+"]/"
                    +"[engine:junit-jupiter]/[class:foreign.Case]/[method:unknown()]","NOT_EXECUTED"));
            assertThrows(java.io.IOException.class,()->new InvocationRecovery.Plan(foreign,plan.captured(),plan.reused(),plan.retry(),
                    plan.checkpointSha256(),plan.originalReportSha256(),previous).validatePopulation(population));
        }
        inputs.add("Discovery admission","The actual current suite admits the six original unique IDs; dropping a static case or adding an unrelated class is refused before dispatch.");
    }

    private Path prepare(Class<?> suite) throws Exception {
        selected=suite;
        Path source=temporary.resolve("source");Files.createDirectories(source.resolve("config"));
        JSON.writeValue(source.resolve("config/atf-test-suites.json").toFile(),Map.of("suites",List.of(Map.of("suite",suite.getName(),"role","primary","layer","component"))));
        return source;
    }

    private CommandProcess.Output execute(Path source,String attempt,Path previous) throws Exception {
        if(attempt.equals("initial") && selected==RecoveryFixture.ControlledSuite.class) {
            try(var paths=Files.walk(originalFixture)) {
                for(var from:paths.sorted().toList()) {
                    Path to=temporary.resolve(originalFixture.relativize(from));
                    if(Files.isDirectory(from)) Files.createDirectories(to);
                    else if(!Files.exists(to)) Files.copy(from,to);
                    else if(Files.mismatch(from,to)!=-1) throw new IllegalStateException("Fixture copy conflicts with owned preconditions: "+to);
                }
            }
            return originalOutcome;
        }
        return fork(temporary,selected,source,attempt,previous);
    }

    private static CommandProcess.Output fork(Path temporary,Class<?> selected,Path source,String attempt,Path previous) throws Exception {
        Path run=temporary.resolve(attempt);Files.createDirectory(run);
        var provenance=Map.of("kind","live-source-components","apkQualification",false,"sourceFingerprint","a".repeat(64),"releaseFingerprint","b".repeat(64),
                "qualificationContext",Map.of("sourceSha256","a".repeat(64),"releaseSha256","b".repeat(64)),"inputPartCharacters",16384,"observedUtc",attempt);
        Path file=run.resolve("source-provenance.json");JSON.writeValue(file.toFile(),provenance);
        var command=new ArrayList<>(List.of(Path.of(System.getProperty("java.home"),"bin/java.exe").toString(),"-Xmx384m","-XX:ActiveProcessorCount=2",
                "-Datf.recovery.fixture="+temporary,"-Djava.io.tmpdir="+temporary,"-cp",System.getProperty("java.class.path"),
                "atf.tests.execution.components.ComponentSuiteExecution",selected.getName(),run.resolve("group").toString(),file.toString(),source.toString()));
        if(previous!=null) command.add(previous.toString());
        return CommandProcess.execute(command,temporary,Map.of(),Duration.ofMinutes(10),true);
    }
}
