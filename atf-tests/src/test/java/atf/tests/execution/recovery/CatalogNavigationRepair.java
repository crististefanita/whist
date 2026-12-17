package atf.tests.execution.recovery;

import atf.android.evidence.component.snapshot.ComponentCaptureJournal;
import atf.tests.reporting.aggregate.ComponentReportCoverage.Invocation;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.platform.engine.UniqueId;

/** Reviewed invocation dependencies for catalog correction and published catalog rotation. */
final class CatalogNavigationRepair {
    static final String SUITE = "atf.tests.suites.components.AtfDocumentationComponentSuite";
    static final String RELEASE_TOOLS_SUITE = "atf.release.tools.ReleaseToolsComponentSuite";
    private static final String STRATEGY = "- [Shared testing strategy](../../../docs/testing/README.md)";
    static final String PROFILE_PATH = "config/atf-catalog-repair-profile.json";
    static final String READER_SEALS_PATH = "config/atf-component-reader-seals.json";
    private static final String DEPENDENCY_POLICY = "config/atf-component-dependencies.json";
    private static final String GOVERNANCE_ADOPTION = "artifacts/governance-legend-adoption/verification.json";
    private static final Set<String> DRAFT_LAYOUT_SELECTORS = Set.of(
            "atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java",
            "atf-tests/tools/catalog-repair-profile.mjs",
            "atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java",
            "docs/platform/ATF_BrowserPresentation.md",
            "docs/testing/execution/ATF_QualificationExecution.md",
            "atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java",
            "lib/README.Reporting.md",
            "docs/governance/ATF_TestChangesBaseline.md");

    record Scope(String sourceSha, String beforeSha, String afterSha, String previousInventory,
                 List<Map<String,String>> changes, Profile profile) {
        Map<String,Object> receipt(List<Invocation> original) {
            return Map.of("schemaVersion",2,"kind","COMPONENT_CATALOG_NAVIGATION_REPAIR","sourceSha256",sourceSha,
                    "previousReleaseSha256",beforeSha,"currentReleaseSha256",afterSha,"previousInventoryBase64",previousInventory,
                    "changes",changes,"profileBase64",profile.originalBase64(),
                    "decisions",original.stream().map(row -> Map.of("id",row.id(),"decision",profile.decision(row))).toList());
        }
    }

    record Profile(JsonNode rules, String originalBase64) {
        String decision(Invocation row) {
            if (!row.outcome().equals("PASS")) return "RUN_" + row.outcome();
            var segments = UniqueId.parse(row.id()).getSegments();
            int last = segments.size() - 1;
            if (segments.getLast().getType().equals("test-template-invocation")) {
                if (last == 0 || !segments.get(last - 1).getType().equals("test-template")) return "RUN_DISCOVERY";
                last--;
            } else if (!segments.getLast().getType().equals("method")) return "RUN_DISCOVERY";
            if (last == 0 || !segments.get(last - 1).getType().equals("class")) return "RUN_UNREVIEWED";
            var rule = rules.path(segments.get(last - 1).getValue());
            String signature = segments.get(last).getValue();
            int paren = signature.indexOf('(');
            if (paren <= 0) return "RUN_UNREVIEWED";
            String name = signature.substring(0,paren);
            if (contains(rule.path("affected"),name)) return "RUN_AFFECTED";
            var reuse = rule.path("reuse");
            return reuse.asText().equals("all") || contains(reuse,name) ? "REUSE_PASS" : "RUN_UNREVIEWED";
        }

        private static boolean contains(JsonNode values, String name) {
            return values.isArray() && java.util.stream.StreamSupport.stream(values.spliterator(),false)
                    .anyMatch(value -> value.asText().equals(name));
        }
    }

    record Published(Profile profile, String checkpointSha256, String reportSha256, String publishedSeal, String group) {
        Map<String,Object> receipt(List<Invocation> original) {
            var receipt = new java.util.LinkedHashMap<String,Object>();
            receipt.put("schemaVersion",1);
            receipt.put("kind",group==null ? "COMPONENT_PUBLISHED_DOCUMENTATION_REUSE" : "COMPONENT_PUBLISHED_GROUP_REUSE");
            if (group!=null) receipt.put("group",group);
            receipt.put("profileBase64",profile.originalBase64());
            receipt.put("checkpointSha256",checkpointSha256);
            receipt.put("reportSha256",reportSha256);
            receipt.put("publishedSealBase64",publishedSeal);
            receipt.put("decisions",original.stream().map(row -> Map.of("id",row.id(),"decision",profile.decision(row))).toList());
            return receipt;
        }
    }

    static String publishedGroup(Path root, String suite, ObjectMapper json) throws IOException {
        Path file = root.resolve(PROFILE_PATH);
        if (!Files.isRegularFile(file)) return null;
        ComponentCaptureJournal.direct(file);
        return publishedGroup(json.readTree(Files.readAllBytes(file)),suite);
    }

    static String publishedGroup(JsonNode document, String suite) throws IOException {
        String selected = null;
        var groups = document.path("publishedGroups");
        if (!groups.isMissingNode() && !groups.isObject()) throw InvocationRecovery.invalid("PUBLISHED_GROUPS_SCHEMA","");
        for (var entry : groups.properties()) {
            if (!entry.getValue().path("suite").asText().equals(suite)) continue;
            String group = entry.getKey();
            boolean owned = RELEASE_TOOLS_SUITE.equals(suite) ? group.equals("release-tools")
                    : group.matches("atf-tests(?:-[a-z]+)?") && !group.equals("atf-tests-documentation");
            if (selected != null || !owned) throw InvocationRecovery.invalid("PUBLISHED_GROUP_OWNERSHIP",suite);
            selected = entry.getKey();
        }
        return selected;
    }

    static Published verifyPublished(Path root, Path inventory, JsonNode previous, JsonNode current,
                                     InvocationRecovery.Plan plan, String suite, String group, ObjectMapper json) throws IOException {
        var inputs = SourceRepairSelection.inventory(inventory,current.path("sourceFingerprint").asText(),json);
        var profile = readProfile(root,inputs,json);
        var document = json.readTree(Base64.getDecoder().decode(profile.originalBase64()));
        var review = group==null ? document.path("publishedRotation") : document.path("publishedGroups").path(group);
        if (review.path("schemaVersion").asInt()!=1
                || (group!=null && !review.path("suite").asText().equals(suite))
                || !review.path("previousSourceSha256").equals(previous.path("sourceFingerprint"))
                || !review.path("previousReleaseSha256").equals(previous.path("releaseFingerprint"))
                || !review.path("currentReleaseSha256").equals(current.path("releaseFingerprint"))
                || !review.path("currentSourceSeal").asText().equals(publishedSourceSeal(inputs))
                || !review.path("checkpointSha256").asText().equals(plan.checkpointSha256())
                || !review.path("reportSha256").asText().equals(plan.originalReportSha256())) {
            throw InvocationRecovery.invalid("PUBLISHED_DOCUMENTATION_REVIEW","");
        }
        var rules = review.path("rules");
        validateRules(rules);
        var releaseInputs = SourceRepairSelection.inventory(inventory.resolveSibling("release-inputs.json"),
                current.path("releaseFingerprint").asText(),json);
        verifyPublishedLibraries(previous,current,document,inputs,releaseInputs,review.path("baselineVersion").asText(),json);
        String catalog = SourceRepairSelection.verifiedSource(root,"artifacts/index.json",releaseInputs.get("artifacts/index.json"));
        String version = review.path("baselineVersion").asText();
        if (!version.matches("0\\.\\d+\\.\\d+") || !json.readTree(catalog).path("currentVersion").asText().equals(version)) {
            throw InvocationRecovery.invalid("PUBLISHED_DOCUMENTATION_BASELINE",version);
        }
        String originals = review.path("originals").asText("invocation-originals");
        if (!Set.of("invocation-originals","invocation-inherited").contains(originals))
            throw InvocationRecovery.invalid("PUBLISHED_ORIGINALS_KIND", originals);
        String releaseSeal = "artifacts/"+version+"/reports/component/"+originals+".json";
        String seal = SourceRepairSelection.verifiedSource(root,releaseSeal,releaseInputs.get(releaseSeal));
        var receipt = json.readTree(seal);
        String name = group==null ? "atf-tests-documentation" : group;
        var originalGroup = java.util.stream.StreamSupport.stream(receipt.path("collections").spliterator(),false)
                .filter(row -> row.path("group").asText().equals(name)).toList();
        if (!receipt.path("status").asText().equals("PASS") || receipt.path("schemaVersion").asInt()!=1
                || originalGroup.size()!=1 || originalGroup.getFirst().path("invocations").asInt()!=plan.original().size()
                || !originalGroup.getFirst().path("checkpointSha256").asText().equals(plan.checkpointSha256())
                || !originalGroup.getFirst().path("reportSha256").asText().equals(plan.originalReportSha256())
                || originalGroup.getFirst().has("sourceFingerprint") && !originalGroup.getFirst().path("sourceFingerprint").equals(previous.path("sourceFingerprint"))
                || originalGroup.getFirst().has("releaseFingerprint") && !originalGroup.getFirst().path("releaseFingerprint").equals(previous.path("releaseFingerprint"))) {
            throw InvocationRecovery.invalid("PUBLISHED_DOCUMENTATION_ORIGINALS",version);
        }
        return new Published(new Profile(rules,profile.originalBase64()),plan.checkpointSha256(),plan.originalReportSha256(),encoded(seal),group);
    }

    private static void verifyPublishedLibraries(JsonNode previous, JsonNode current, JsonNode profile,
            Map<String,String> inputs, Map<String,String> releaseInputs, String baseline, ObjectMapper json) throws IOException {
        var old = previous.path("libraries");
        var fresh = current.path("libraries");
        if (!old.isArray() || !fresh.isArray()) throw InvocationRecovery.invalid("SOURCE", "libraries");
        if (old.equals(fresh)) return;
        String oldReporting = "lib/atf-reporting-1.0.0-j34.jar", reporting = "lib/atf-reporting-1.0.0-j35.jar";
        var older = new ArrayList<JsonNode>(); var newer = new ArrayList<JsonNode>();
        old.forEach(library -> { if (!oldReporting.equals(library.path("path").asText())) older.add(library); });
        fresh.forEach(library -> { if (!reporting.equals(library.path("path").asText())) newer.add(library); });
        if (older.size() == old.size()-1 && newer.size() == fresh.size()-1 && older.equals(newer)) {
            var selected = java.util.stream.StreamSupport.stream(fresh.spliterator(),false)
                    .filter(library -> reporting.equals(library.path("path").asText())).findFirst().orElseThrow();
            verifyReportingAdoption(profile.path("reportingAdoption"),baseline,selected,inputs,releaseInputs,json);
            return;
        }
        var olderKit = new ArrayList<JsonNode>(); var newerKit = new ArrayList<JsonNode>();
        var olderOthers = new ArrayList<JsonNode>(); var newerOthers = new ArrayList<JsonNode>();
        old.forEach(library -> (isGovernanceKit(library) ? olderKit : olderOthers).add(library));
        fresh.forEach(library -> (isGovernanceKit(library) ? newerKit : newerOthers).add(library));
        if (olderKit.size() != 1 || newerKit.size() != 1 || !olderOthers.equals(newerOthers))
            throw InvocationRecovery.invalid("SOURCE", "libraries");
        byte[] receipt;
        try { receipt = Base64.getDecoder().decode(profile.path("governanceAdoption").asText()); }
        catch (IllegalArgumentException ex) { throw InvocationRecovery.invalid("PUBLISHED_GOVERNANCE_ADOPTION", "base64"); }
        if (!ComponentCaptureJournal.sha256(receipt).equals(releaseInputs.get(GOVERNANCE_ADOPTION)))
            throw InvocationRecovery.invalid("PUBLISHED_GOVERNANCE_ADOPTION", "receipt");
        var adoption = json.readTree(receipt);
        var kit = adoption.path("package");
        var selected = newerKit.getFirst();
        String jar = selected.path("path").asText(), pom = jar.replaceFirst("\\.jar$", ".pom");
        if (!adoption.path("schema").asText().equals("atf.governance.legend-markup.v1")
                || adoption.path("editions").path("main").path("cases").asInt() <= 0
                || adoption.path("editions").path("main_RO").path("cases").asInt() <= 0
                || !kit.path("jar").asText().equals(jar) || !kit.path("pom").asText().equals(pom)
                || !kit.path("jarSha256").equals(selected.path("sha256"))
                || !kit.path("jarSha256").asText().equals(inputs.get(jar))
                || !kit.path("pomSha256").asText().equals(inputs.get(pom)))
            throw InvocationRecovery.invalid("PUBLISHED_GOVERNANCE_ADOPTION", "package");
    }

    private static void verifyReportingAdoption(JsonNode proof, String baseline, JsonNode selected,
            Map<String,String> inputs, Map<String,String> releaseInputs, ObjectMapper json) throws IOException {
        String prefix = "artifacts/" + baseline + "/reports/diagnostics/";
        byte[] bridgeBytes, controlBytes;
        try {
            bridgeBytes = Base64.getDecoder().decode(proof.path("bridge").asText());
            controlBytes = Base64.getDecoder().decode(proof.path("control").asText());
        } catch (IllegalArgumentException ex) {
            throw InvocationRecovery.invalid("PUBLISHED_REPORTING_ADOPTION", "base64");
        }
        String controlSha = ComponentCaptureJournal.sha256(controlBytes);
        if (!ComponentCaptureJournal.sha256(bridgeBytes).equals(releaseInputs.get(prefix+"live-reconciliation.json"))
                || !controlSha.equals(releaseInputs.get(prefix+"reporting-j35/result.json")))
            throw InvocationRecovery.invalid("PUBLISHED_REPORTING_ADOPTION", "receipts");
        var bridge = json.readTree(bridgeBytes);
        var control = json.readTree(controlBytes);
        var verified = bridge.path("reporting");
        var pair = verified.path("package");
        String jar = selected.path("path").asText(), pom = jar.replaceFirst("\\.jar$", ".pom");
        if (!bridge.path("kind").asText().equals("WHIST_LIVE_RECONCILIATION")
                || !bridge.path("status").asText().equals("PASS")
                || !control.path("kind").asText().equals("WHIST_REPORTING_J35_LIVE_INTEGRATION")
                || !control.path("status").asText().equals("PASS")
                || !control.path("sourceCommit").asText().equals(bridge.path("editions").path("en").path("target").asText())
                || control.path("tests").asInt() <= 0 || control.path("tests").asDouble() != verified.path("tests").asInt()
                || control.path("reports").size() != 6 || !controlSha.equals(verified.path("proofSha256").asText())
                || !jar.equals(pair.path("jar").asText()) || !pom.equals(pair.path("pom").asText())
                || !selected.path("sha256").equals(pair.path("jarSha256"))
                || !pair.path("jarSha256").asText().equals(inputs.get(jar))
                || !pair.path("pomSha256").asText().equals(inputs.get(pom)))
            throw InvocationRecovery.invalid("PUBLISHED_REPORTING_ADOPTION", "qualification");
    }

    private static boolean isGovernanceKit(JsonNode library) {
        return library.path("path").asText().matches("lib/atf-governance-kit-1\\.0\\.0-g\\d+\\.jar");
    }

    static String publishedSourceSeal(Map<String,String> inputs) {
        var seal = new StringBuilder();
        inputs.forEach((name,sha) -> {
            // These two inventories refer to this review or the commits containing it.
            if (!Set.of(PROFILE_PATH,"config/documentation-editions.json").contains(name)) {
                seal.append(name).append('\t').append(sha).append('\n');
            }
        });
        return ComponentCaptureJournal.sha256(seal.toString().getBytes(StandardCharsets.UTF_8));
    }

    record Draft(Profile profile, String previousSha, String currentSha, String previousInventory, List<Map<String,String>> changes, String group) {
        Map<String,Object> receipt(List<Invocation> original) {
            return Map.of("schemaVersion",1,"kind","COMPONENT_DRAFT_DOCUMENTATION_REUSE","group",group==null ? "" : group,"previousSourceSha256",previousSha,
                    "currentSourceSha256",currentSha,"changes",changes,"profileBase64",profile.originalBase64(),
                    "previousInventoryBase64",previousInventory,
                    "decisions",original.stream().map(row -> Map.of("id",row.id(),"decision",profile.decision(row))).toList());
        }
    }

    static boolean hasDraft(Path root, ObjectMapper json) throws IOException {
        Path file = root.resolve(PROFILE_PATH);
        if (!Files.isRegularFile(file)) return false;
        ComponentCaptureJournal.direct(file);
        return json.readTree(Files.readAllBytes(file)).has("draftCorrection");
    }

    static Draft verifyDraft(Path oldRoot, Path newRoot, Path oldRun, Path currentInventory, JsonNode previous,
                             JsonNode current, InvocationRecovery.Plan plan, ObjectMapper json) throws IOException {
        return verifyDraft(oldRoot,newRoot,oldRun,currentInventory,previous,current,plan,json,null,null);
    }

    static Draft verifyDraft(Path oldRoot, Path newRoot, Path oldRun, Path currentInventory, JsonNode previous,
                             JsonNode current, InvocationRecovery.Plan plan, ObjectMapper json, String suite,
                             String group) throws IOException {
        String oldSha = previous.path("sourceFingerprint").asText(), newSha = current.path("sourceFingerprint").asText();
        Path oldInventory = oldRun.resolve("source-inputs.json");
        var before = SourceRepairSelection.inventory(oldInventory,oldSha,json);
        var after = SourceRepairSelection.inventory(currentInventory,newSha,json);
        var profile = readProfile(newRoot,after,json);
        var review = json.readTree(Base64.getDecoder().decode(profile.originalBase64())).path("draftCorrection");
        var binding = group==null ? review : review.path("groups").path(group);
        int schema = review.path("schemaVersion").asInt();
        if (!Set.of(1,2).contains(schema) || group!=null && !binding.path("suite").asText().equals(suite) || oldSha.equals(newSha) || !before.keySet().equals(after.keySet())
                || !review.path("previousSourceSha256").asText().equals(oldSha)
                || !review.path("currentSourceSeal").asText().equals(publishedSourceSeal(after))
                || !binding.path("checkpointSha256").asText().equals(plan.checkpointSha256())
                || !binding.path("reportSha256").asText().equals(plan.originalReportSha256()))
            throw InvocationRecovery.invalid("DRAFT_CORRECTION_BINDING","");

        String owner = review.path("owner").asText(), method = review.path("method").asText();
        var rules = binding.path("rules");
        validateRules(rules);
        if (schema==2) {
            var changes = layoutChanges(oldRoot,newRoot,before,after,review);
            byte[] raw = Files.readAllBytes(oldInventory);
            if (!ComponentCaptureJournal.sha256(raw).equals(oldSha)) throw InvocationRecovery.invalid("DRAFT_CORRECTION_BINDING","");
            return new Draft(new Profile(rules,profile.originalBase64()),oldSha,newSha,
                    Base64.getEncoder().encodeToString(raw),changes,group);
        }
        if (!owner.matches("atf\\.tests\\.governance\\.documentation(?:\\.[\\w$]+)+") || !method.matches("[\\w$]+")
                || !Profile.contains(review.path("rules").path(owner).path("affected"),method)
                || group==null && plan.original().stream().noneMatch(row -> row.id().endsWith("/[class:"+owner+"]/[method:"+method+"()]")))
            throw InvocationRecovery.invalid("DRAFT_CORRECTION_OWNER",owner+"#"+method);
        String declaration = "atf-tests/src/test/java/"+owner.replace('.','/')+".java";
        if (!before.containsKey(declaration) || before.get(declaration).equals(after.get(declaration)))
            throw InvocationRecovery.invalid("DRAFT_CORRECTION_DECLARATION",declaration);

        String oldCode = SourceRepairSelection.verifiedSource(oldRoot,declaration,before.get(declaration));
        String newCode = SourceRepairSelection.verifiedSource(newRoot,declaration,after.get(declaration));
        String readerSeals = READER_SEALS_PATH;
        var allowed = new java.util.HashSet<>(Set.of(declaration,PROFILE_PATH,readerSeals,"config/documentation-editions.json"));
        String controls = "docs/feedback/ATF_Governance.md";
        if (review.path("addControlPath").asBoolean()) {
            String oldControls = SourceRepairSelection.verifiedSource(oldRoot,controls,before.get(controls));
            String newControls = SourceRepairSelection.verifiedSource(newRoot,controls,after.get(controls));
            int first = oldControls.indexOf("  - id: WHIST-0303-DRAFT-RECOVERY-EN");
            int end = oldControls.indexOf("\n```",first);
            if (first < 0 || end <= first) throw InvocationRecovery.invalid("DRAFT_CORRECTION_CONTROL",controls);
            String reviewed = oldControls.substring(first,end);
            String insertion = "      - "+declaration+"\r\n";
            String expected = oldControls.substring(0,first)
                    + reviewed.replace("    paths:\r\n","    paths:\r\n"+insertion) + oldControls.substring(end);
            if (!newControls.equals(expected) || reviewed.contains(insertion) || !reviewed.contains("    paths:\r\n"))
                throw InvocationRecovery.invalid("DRAFT_CORRECTION_CONTROL",controls);
            allowed.add(controls);
        }
        // The first deployed Windows proof predates controlled admission edits.
        boolean firstWindowsReview = oldSha.equals("1e235fcf6f70066636555134312788c7718558127f9aa053e858b0ba9876a291");
        String selector = "atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java";
        String validator = "atf-tests/tools/catalog-repair-profile" + ".mjs";
        var upgradedSelectors = Set.of(selector,validator,
                "atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java",
                "atf-tests/tools/component-recovery-artifacts" + ".mjs");
        if (firstWindowsReview && review.path("addControlPath").asBoolean()) allowed.addAll(upgradedSelectors);
        var changes = new ArrayList<Map<String,String>>();
        for (var entry : before.entrySet()) {
            String name = entry.getKey(), old = entry.getValue(), fresh = after.get(name);
            if (old.equals(fresh)) continue;
            if (!allowed.contains(name)) throw InvocationRecovery.invalid("DRAFT_CORRECTION_DIFF",name);
            changes.add(Map.of("path",name,"previousSha256",old,"currentSha256",fresh,"scope","REVIEWED_GOVERNANCE_INPUT"));
        }
        if (before.containsKey(readerSeals) && !before.get(readerSeals).equals(after.get(readerSeals))) {
            var oldSeals = json.readTree(SourceRepairSelection.verifiedSource(oldRoot,readerSeals,before.get(readerSeals)));
            var newSeals = json.readTree(SourceRepairSelection.verifiedSource(newRoot,readerSeals,after.get(readerSeals)));
            if (!(oldSeals.path("readerSeals") instanceof ObjectNode known) || !known.has(declaration))
                throw InvocationRecovery.invalid("DRAFT_CORRECTION_READERS",declaration);
            if (firstWindowsReview) {
                for (String upgraded : upgradedSelectors) {
                    if (before.get(upgraded).equals(after.get(upgraded))) continue;
                    String previousText = SourceRepairSelection.verifiedSource(oldRoot,upgraded,before.get(upgraded));
                    String currentText = SourceRepairSelection.verifiedSource(newRoot,upgraded,after.get(upgraded));
                    if (!known.has(upgraded) && !newSeals.path("readerSeals").has(upgraded)) continue;
                    String previousHash = ComponentCaptureJournal.sha256(previousText.replace("\r\n","\n").getBytes(StandardCharsets.UTF_8));
                    if (!known.path(upgraded).asText().equals(previousHash))
                        throw InvocationRecovery.invalid("DRAFT_CORRECTION_READERS",upgraded);
                    known.put(upgraded,ComponentCaptureJournal.sha256(currentText.replace("\r\n","\n").getBytes(StandardCharsets.UTF_8)));
                }
            }
            String previousReaderHash = ComponentCaptureJournal.sha256(oldCode.replace("\r\n","\n").getBytes(StandardCharsets.UTF_8));
            String currentReaderHash = ComponentCaptureJournal.sha256(newCode.replace("\r\n","\n").getBytes(StandardCharsets.UTF_8));
            if (!known.path(declaration).asText().equals(previousReaderHash))
                throw InvocationRecovery.invalid("DRAFT_CORRECTION_READERS",declaration);
            known.put(declaration,currentReaderHash);
            if (!oldSeals.equals(newSeals)) throw InvocationRecovery.invalid("DRAFT_CORRECTION_READERS",declaration);
        }
        if (!outsideTestBody(oldCode,owner,method).equals(outsideTestBody(newCode,owner,method)))
            throw InvocationRecovery.invalid("DRAFT_CORRECTION_BODY",declaration);
        byte[] raw = Files.readAllBytes(oldInventory);
        if (!ComponentCaptureJournal.sha256(raw).equals(oldSha)) throw InvocationRecovery.invalid("DRAFT_CORRECTION_BINDING","");
        return new Draft(new Profile(rules,profile.originalBase64()),oldSha,newSha,Base64.getEncoder().encodeToString(raw),List.copyOf(changes),group);
    }

    private static List<Map<String,String>> layoutChanges(Path oldRoot, Path newRoot, Map<String,String> before,
                                                            Map<String,String> after, JsonNode review) throws IOException {
        var documents = review.path("layoutEdits");
        var updates = review.path("selectorUpdates");
        var topology = review.path("topologyUpdate");
        if (!documents.isObject() || documents.isEmpty() && !topology.isObject() || !updates.isObject())
            throw InvocationRecovery.invalid("DRAFT_LAYOUT_SCOPE","");
        var changed = new java.util.HashSet<String>();
        var changes = new ArrayList<Map<String,String>>();
        for (var entry : before.entrySet()) {
            String name = entry.getKey(), old = entry.getValue(), fresh = after.get(name);
            if (old.equals(fresh)) continue;
            changed.add(name);
            var change = new java.util.LinkedHashMap<>(Map.of("path",name,"previousSha256",old,
                    "currentSha256",fresh,"scope","REVIEWED_GOVERNANCE_INPUT"));
            if (documents.has(name) && name.matches("(?:docs|lib)/[\\w./-]+\\.md")) {
                String source = SourceRepairSelection.verifiedSource(oldRoot,name,old);
                String target = SourceRepairSelection.verifiedSource(newRoot,name,fresh);
                if (!reflow(source,documents.path(name)).equals(target))
                    throw InvocationRecovery.invalid("DRAFT_LAYOUT_CONTENT",name);
                change.put("beforeBase64",Base64.getEncoder().encodeToString(source.getBytes(StandardCharsets.UTF_8)));
            } else if (name.equals(DEPENDENCY_POLICY) && topology.isObject()) {
                String source = SourceRepairSelection.verifiedSource(oldRoot,name,old);
                String target = SourceRepairSelection.verifiedSource(newRoot,name,fresh);
                String previous = topology.path("previous").asText(), current = topology.path("current").asText();
                if (!previous.matches("[a-f0-9]{64}") || !current.matches("[a-f0-9]{64}")
                        || previous.equals(current) || !source.contains("\"topologySha256\": \""+previous+"\"")
                        || !source.replace("\"topologySha256\": \""+previous+"\"","\"topologySha256\": \""+current+"\"").equals(target))
                    throw InvocationRecovery.invalid("DRAFT_DEPENDENCY_TOPOLOGY",name);
                change.put("beforeBase64",Base64.getEncoder().encodeToString(source.getBytes(StandardCharsets.UTF_8)));
            } else if (DRAFT_LAYOUT_SELECTORS.contains(name)) {
                var update = updates.path(name);
                if (!update.path("previousSha256").asText().equals(old) || !update.path("currentSha256").asText().equals(fresh))
                    throw InvocationRecovery.invalid("DRAFT_LAYOUT_SELECTOR",name);
            } else if (!Set.of(PROFILE_PATH,READER_SEALS_PATH,"config/documentation-editions.json").contains(name)) {
                throw InvocationRecovery.invalid("DRAFT_LAYOUT_SCOPE",name);
            }
            changes.add(Map.copyOf(change));
        }
        for (var declarations : List.of(documents,updates))
            for (var names = declarations.fieldNames(); names.hasNext();) {
                String name = names.next();
                if (!changed.contains(name)) throw InvocationRecovery.invalid("DRAFT_LAYOUT_SCOPE",name);
            }
        if (topology.isObject()!=changed.contains(DEPENDENCY_POLICY))
            throw InvocationRecovery.invalid("DRAFT_DEPENDENCY_TOPOLOGY",DEPENDENCY_POLICY);
        return List.copyOf(changes);
    }

    private static String reflow(String source, JsonNode edits) throws IOException {
        if (!edits.isArray() || edits.isEmpty()) throw InvocationRecovery.invalid("DRAFT_LAYOUT_EDITS","");
        String newline = source.contains("\r\n") ? "\r\n" : "\n";
        var lines = new ArrayList<>(List.of(source.split(java.util.regex.Pattern.quote(newline),-1)));
        for (var edit : edits) {
            var previous = edit.path("line");
            var items = edit.path("items");
            var points = new ArrayList<String>();
            if (!previous.isTextual() || !items.isArray() || items.size()<2)
                throw InvocationRecovery.invalid("DRAFT_LAYOUT_EDITS","");
            for (var item : items) {
                if (!item.isTextual() || !item.asText().matches("\\S(?:[^\\r\\n]*\\S)?"))
                    throw InvocationRecovery.invalid("DRAFT_LAYOUT_EDITS","");
                points.add(item.asText());
            }
            String line = previous.asText();
            int position = lines.indexOf(line);
            if (position<0 || position!=lines.lastIndexOf(line) || !line.equals(String.join(" ",points))
                    || line.matches("^[#>|-].*") || line.contains("`"))
                throw InvocationRecovery.invalid("DRAFT_LAYOUT_EDITS","");
            lines.set(position,String.join(newline,points.stream().map(point -> "- "+point).toList()));
        }
        return String.join(newline,lines);
    }

    private static List<String> outsideTestBody(String source, String owner, String method) throws IOException {
        try (var parser = new atf.governance.jvm.JavaSourceParser()) {
            var unit = parser.parse(source);
            if (unit.getTypeDecls().size()!=1 || !(unit.getTypeDecls().getFirst() instanceof com.sun.source.tree.ClassTree type)
                    || !(unit.getPackageName()+"."+type.getSimpleName()).equals(owner))
                throw InvocationRecovery.invalid("DRAFT_CORRECTION_CLASS",owner);
            var candidates = type.getMembers().stream().filter(com.sun.source.tree.MethodTree.class::isInstance)
                    .map(com.sun.source.tree.MethodTree.class::cast).filter(row -> row.getName().contentEquals(method)).toList();
            if (candidates.size()!=1) throw InvocationRecovery.invalid("DRAFT_CORRECTION_METHOD",method);
            var test = candidates.getFirst();
            if (test.getBody()==null || !test.getParameters().isEmpty() || test.getReturnType()==null
                    || !test.getReturnType().toString().equals("void") || test.getModifiers().getAnnotations().stream()
                            .noneMatch(annotation -> Set.of("Test","org.junit.jupiter.api.Test").contains(annotation.getAnnotationType().toString())))
                throw InvocationRecovery.invalid("DRAFT_CORRECTION_METHOD",method);
            var positions = parser.positions();
            long first = positions.getStartPosition(unit,test.getBody()), last = positions.getEndPosition(unit,test.getBody());
            if (first<0 || last<=first || last>source.length()) throw InvocationRecovery.invalid("DRAFT_CORRECTION_POSITIONS",method);
            return List.of(source.substring(0,(int)first),source.substring((int)last));
        }
    }

    static Profile readProfile(Path root, Map<String,String> inputs, ObjectMapper json) throws IOException {
        String expected = inputs.get(PROFILE_PATH);
        if (expected == null) throw InvocationRecovery.invalid("CATALOG_REPAIR_PROFILE_MISSING","");
        String contents = SourceRepairSelection.verifiedSource(root,PROFILE_PATH,expected);
        var document = json.readTree(contents);
        var rules = document.path("rules");
        String closureSha = closure(inputs);
        if (document.path("schemaVersion").asInt()!=1 || !document.path("suite").asText().equals(SUITE)
                || !document.path("closureSha256").asText().equals(closureSha))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_CLOSURE",closureSha);
        validateRules(rules);
        return new Profile(rules,encoded(contents));
    }

    private static void validateRules(JsonNode rules) throws IOException {
        if (!rules.isObject() || rules.isEmpty()) throw InvocationRecovery.invalid("CATALOG_REPAIR_PROFILE_RULE","");
        for (var entry : rules.properties()) {
            var rule = entry.getValue();
            var reuse = rule.path("reuse");
            if (!entry.getKey().matches("(?:[\\w$]+\\.)+[\\w$]+") || !methodNames(rule.path("affected"))
                    || (!reuse.asText().equals("all") && !methodNames(reuse)))
                throw InvocationRecovery.invalid("CATALOG_REPAIR_PROFILE_RULE",entry.getKey());
        }
    }

    private static boolean methodNames(JsonNode rows) {
        if (!rows.isArray()) return false;
        var seen = new java.util.HashSet<String>();
        for (var row : rows)
            if (!row.isTextual() || !row.asText().matches("[\\w$]+") || !seen.add(row.asText())) return false;
        return true;
    }

    static Scope verify(Path oldRoot, Path newRoot, Path oldRun, Path currentSourceInputs,
                        JsonNode previous, JsonNode current, ObjectMapper json) throws IOException {
        String source = current.path("sourceFingerprint").asText();
        var inputs = SourceRepairSelection.inventory(currentSourceInputs,source,json);
        var profile = readProfile(newRoot,inputs,json);

        String beforeSha = previous.path("releaseFingerprint").asText(), afterSha = current.path("releaseFingerprint").asText();
        Path oldInventory = oldRun.resolve("release-inputs.json");
        var before = SourceRepairSelection.inventory(oldInventory,beforeSha,json);
        var after = SourceRepairSelection.inventory(currentSourceInputs.resolveSibling("release-inputs.json"),afterSha,json);
        if (!before.keySet().equals(after.keySet())) throw InvocationRecovery.invalid("CATALOG_REPAIR_POPULATION","");
        var changed = before.keySet().stream().filter(file -> !before.get(file).equals(after.get(file))).toList();
        if (changed.size()!=2 || !changed.getFirst().matches("artifacts/0\\.[0-9]+(?:\\.[0-9]+)?/release-validation\\.json"))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_SCOPE",changed.toString());
        String manifest = changed.getFirst(), index = changed.getLast();
        if (!index.equals(manifest.replace("release-validation.json","reports/README.md")))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_SCOPE",changed.toString());
        String catalog = SourceRepairSelection.verifiedSource(newRoot,"artifacts/index.json",after.get("artifacts/index.json"));
        String version = manifest.split("/")[1];
        if (!json.readTree(catalog).path("currentVersion").asText().equals(version))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_ACTIVE_VERSION",version);

        String original = SourceRepairSelection.verifiedSource(oldRoot,index,before.get(index));
        String corrected = SourceRepairSelection.verifiedSource(newRoot,index,after.get(index));
        var from = json.readTree(SourceRepairSelection.verifiedSource(oldRoot,manifest,before.get(manifest)));
        var to = json.readTree(SourceRepairSelection.verifiedSource(newRoot,manifest,after.get(manifest)));
        verifyChange(original,corrected,from,to,version);

        var changes = new ArrayList<Map<String,String>>();
        for (String file : changed) {
            String old = SourceRepairSelection.verifiedSource(oldRoot,file,before.get(file));
            String fresh = SourceRepairSelection.verifiedSource(newRoot,file,after.get(file));
            changes.add(Map.of("path",file,"previousSha256",before.get(file),"currentSha256",after.get(file),
                    "beforeBase64",encoded(old),"afterBase64",encoded(fresh)));
        }
        byte[] raw = Files.readAllBytes(oldInventory);
        if (!ComponentCaptureJournal.sha256(raw).equals(beforeSha)) throw InvocationRecovery.invalid("CATALOG_REPAIR_INVENTORY","");
        return new Scope(source,beforeSha,afterSha,Base64.getEncoder().encodeToString(raw),List.copyOf(changes),profile);
    }

    static void verifyChange(String original, String corrected, JsonNode before, JsonNode after, String version) throws IOException {
        String prefix = original.replaceFirst("[\\r\\n]+\\z","");
        if (original.contains("(../../../docs/testing/README.md)") || !corrected.equals(prefix + "\n" + STRATEGY + "\n"))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_NAVIGATION",version);
        if (!(before instanceof ObjectNode old) || !(after instanceof ObjectNode next)
                || !version.equals(old.path("release").path("versionName").asText()))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_MANIFEST",version);
        ObjectNode expected = old.deepCopy();
        if (!(expected.path("integrity") instanceof ObjectNode inventory) || !inventory.path("files").isArray()
                || inventory.path("schemaVersion").asInt()!=1 || !inventory.path("kind").asText().equals("OBSERVED_PAYLOAD_HASHES"))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_MANIFEST",version);
        var rows = new ArrayList<ObjectNode>();
        for (var row : inventory.path("files"))
            if (row instanceof ObjectNode entry && entry.path("path").asText().equals("reports/README.md")) rows.add(entry);
        byte[] beforeBytes = original.getBytes(StandardCharsets.UTF_8), afterBytes = corrected.getBytes(StandardCharsets.UTF_8);
        if (rows.size()!=1 || rows.getFirst().path("bytes").asLong()!=beforeBytes.length
                || !rows.getFirst().path("sha256").asText().equals(ComponentCaptureJournal.sha256(beforeBytes)))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_INDEX_SEAL",version);
        String observedUtc = next.path("integrity").path("observedUtc").asText();
        try {
            Instant.parse(observedUtc);
        } catch (DateTimeParseException malformed) {
            throw InvocationRecovery.invalid("CATALOG_REPAIR_OBSERVATION",version);
        }
        inventory.put("observedUtc",observedUtc);
        rows.getFirst().put("bytes",afterBytes.length).put("sha256",ComponentCaptureJournal.sha256(afterBytes));
        if (!expected.equals(next)) throw InvocationRecovery.invalid("CATALOG_REPAIR_MANIFEST_DIFF",version);
    }

    private static String encoded(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    static String closure(Map<String,String> inputs) {
        var builder = new StringBuilder();
        inputs.forEach((name,sha) -> {
            if (!name.endsWith(".md") && !name.equals(PROFILE_PATH) && !Set.of("config/documentation-editions.json","config/atf-component-reader-seals.json").contains(name)
                    && !Set.of("SourceRepairSelection.java","CatalogNavigationRepair.java").contains(Path.of(name).getFileName().toString()))
                builder.append(name).append('\t').append(sha).append('\n');
        });
        return ComponentCaptureJournal.sha256(builder.toString().getBytes(StandardCharsets.UTF_8));
    }

    private CatalogNavigationRepair() { }
}
