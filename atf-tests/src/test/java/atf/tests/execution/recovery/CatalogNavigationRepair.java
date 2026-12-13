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
    private static final String STRATEGY = "- [Shared testing strategy](../../../docs/testing/README.md)";
    static final String PROFILE_PATH = "config/atf-catalog-repair-profile.json";
    static final String READER_SEALS_PATH = "config/atf-component-reader-seals.json";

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
            if (selected!=null || !entry.getKey().matches("atf-tests(?:-[a-z]+)?") || entry.getKey().equals("atf-tests-documentation"))
                throw InvocationRecovery.invalid("PUBLISHED_GROUP_OWNERSHIP",suite);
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
        String catalog = SourceRepairSelection.verifiedSource(root,"release/index.json",releaseInputs.get("release/index.json"));
        String version = review.path("baselineVersion").asText();
        if (!version.matches("0\\.\\d+\\.\\d+") || !json.readTree(catalog).path("currentVersion").asText().equals(version)) {
            throw InvocationRecovery.invalid("PUBLISHED_DOCUMENTATION_BASELINE",version);
        }
        String releaseSeal = "release/"+version+"/reports/component/invocation-originals.json";
        String seal = SourceRepairSelection.verifiedSource(root,releaseSeal,releaseInputs.get(releaseSeal));
        var receipt = json.readTree(seal);
        String name = group==null ? "atf-tests-documentation" : group;
        var originalGroup = java.util.stream.StreamSupport.stream(receipt.path("collections").spliterator(),false)
                .filter(row -> row.path("group").asText().equals(name)).toList();
        if (!receipt.path("status").asText().equals("PASS") || receipt.path("schemaVersion").asInt()!=1
                || originalGroup.size()!=1 || originalGroup.getFirst().path("invocations").asInt()!=plan.original().size()
                || !originalGroup.getFirst().path("checkpointSha256").asText().equals(plan.checkpointSha256())
                || !originalGroup.getFirst().path("reportSha256").asText().equals(plan.originalReportSha256())) {
            throw InvocationRecovery.invalid("PUBLISHED_DOCUMENTATION_ORIGINALS",version);
        }
        return new Published(new Profile(rules,profile.originalBase64()),plan.checkpointSha256(),plan.originalReportSha256(),encoded(seal),group);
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

    record Draft(Profile profile, String previousSha, String currentSha, String previousInventory, List<Map<String,String>> changes) {
        Map<String,Object> receipt(List<Invocation> original) {
            return Map.of("schemaVersion",1,"kind","COMPONENT_DRAFT_DOCUMENTATION_REUSE","previousSourceSha256",previousSha,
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
        String oldSha = previous.path("sourceFingerprint").asText(), newSha = current.path("sourceFingerprint").asText();
        Path oldInventory = oldRun.resolve("source-inputs.json");
        var before = SourceRepairSelection.inventory(oldInventory,oldSha,json);
        var after = SourceRepairSelection.inventory(currentInventory,newSha,json);
        var profile = readProfile(newRoot,after,json);
        var review = json.readTree(Base64.getDecoder().decode(profile.originalBase64())).path("draftCorrection");
        if (review.path("schemaVersion").asInt()!=1 || oldSha.equals(newSha) || !before.keySet().equals(after.keySet())
                || !review.path("previousSourceSha256").asText().equals(oldSha)
                || !review.path("currentSourceSeal").asText().equals(publishedSourceSeal(after))
                || !review.path("checkpointSha256").asText().equals(plan.checkpointSha256())
                || !review.path("reportSha256").asText().equals(plan.originalReportSha256()))
            throw InvocationRecovery.invalid("DRAFT_CORRECTION_BINDING","");

        String owner = review.path("owner").asText(), method = review.path("method").asText();
        var rules = review.path("rules");
        validateRules(rules);
        if (!owner.matches("atf\\.tests\\.governance\\.documentation(?:\\.[\\w$]+)+") || !method.matches("[\\w$]+")
                || !Profile.contains(rules.path(owner).path("affected"),method)
                || plan.original().stream().noneMatch(row -> row.id().endsWith("/[class:"+owner+"]/[method:"+method+"()]")))
            throw InvocationRecovery.invalid("DRAFT_CORRECTION_OWNER",owner+"#"+method);
        String declaration = "atf-tests/src/test/java/"+owner.replace('.','/')+".java";
        if (!before.containsKey(declaration) || before.get(declaration).equals(after.get(declaration)))
            throw InvocationRecovery.invalid("DRAFT_CORRECTION_DECLARATION",declaration);

        String oldCode = SourceRepairSelection.verifiedSource(oldRoot,declaration,before.get(declaration));
        String newCode = SourceRepairSelection.verifiedSource(newRoot,declaration,after.get(declaration));
        String readerSeals = READER_SEALS_PATH;
        var allowed = Set.of(declaration,PROFILE_PATH,readerSeals,"config/documentation-editions.json");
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
        return new Draft(new Profile(rules,profile.originalBase64()),oldSha,newSha,Base64.getEncoder().encodeToString(raw),List.copyOf(changes));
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
        if (changed.size()!=2 || !changed.getFirst().matches("release/0\\.[0-9]+(?:\\.[0-9]+)?/release-validation\\.json"))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_SCOPE",changed.toString());
        String manifest = changed.getFirst(), index = changed.getLast();
        if (!index.equals(manifest.replace("release-validation.json","reports/README.md")))
            throw InvocationRecovery.invalid("CATALOG_REPAIR_SCOPE",changed.toString());
        String catalog = SourceRepairSelection.verifiedSource(newRoot,"release/index.json",after.get("release/index.json"));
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
