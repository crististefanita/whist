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

/** A sealed catalog repair affects one results index and its own inventory entry. */
final class CatalogNavigationRepair {
    static final String SUITE = "atf.tests.suites.components.AtfDocumentationComponentSuite";
    private static final String STRATEGY = "- [Shared testing strategy](../../../docs/testing/README.md)";
    private static final String ROOT_DOC = "atf.tests.governance.documentation.";
    private static final Set<String> REVIEWED_CLOSURES = Set.of("a4fce5d26ed0bd1029db232990e3bcd52daa8c71c4724daf4729736493ccc5d1", "0d3f90d7a954f75f30d18a9648e9d08d6308bcd3db6ab49b0a9ccd726bdd45f0");

    // Each entry was reviewed against the sealed suite and its shared helpers. Excluded methods read live or unreviewed inputs.
    private static final Map<String,Set<String>> CATALOG_READERS = Map.ofEntries(
            Map.entry(ROOT_DOC + "DocumentationAnchorGovernanceTest", Set.of()),
            Map.entry(ROOT_DOC + "language.DocumentationLanguageComponentTest", Set.of()),
            Map.entry(ROOT_DOC + "language.DocumentationTerminologyComponentTest", Set.of()),
            Map.entry(ROOT_DOC + "ownership.DocumentationOwnershipComponentTest", Set.of("projectMechanismsHaveOneOwnerAndDirectReturnRoutes")),
            Map.entry(ROOT_DOC + "DocumentationReadmeStructureGovernanceTest", Set.of("ownerDocumentsKeepAReadableStableShape", "mainGameSectionUsesTheSharedBrowserActionLabel")),
            Map.entry(ROOT_DOC + "DocumentationDiagramGovernanceTest", Set.of("nonRootReadmeDiagramsKeepTheDocumentedVisualContract")),
            Map.entry(ROOT_DOC + "feedback.FeedbackIndexGovernanceTest", Set.of("projectFeedbackIndexHasUniqueOrderedScoresAndExistingOwnerLinks")),
            Map.entry(ROOT_DOC + "strategy.TestingStrategyGovernanceTest", Set.of("oneStrategyOwnerServesAllReleasesAndGenericTestingGuides", "everyDeclaredTestRootHasAnExplanationLinkedToTheSameStrategy")),
            Map.entry(ROOT_DOC + "release.ReleaseArtifactLayoutGovernanceTest", Set.of("registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes",
                    "theGameSectionHasOnlyTheDirectApkAndTheOnlineGame", "theMainReadmeOmitsRawApkDigestWhileTheVersionManifestRetainsIt",
                    "theMainReadmeAlwaysTargetsTheCurrentVersionLocallyThenOnGitHub", "theTestingStrategyLinksTheCatalogWithoutFixingAReleaseOrItsResults")),
            Map.entry(ROOT_DOC + "release.ReleaseEvidenceRetentionGovernanceTest", Set.of("activeReleasesDoNotRetainExactCopiesOfImagesAlreadyEmbeddedInTheirHtml", "releasePayloadDisablesGitTextConversionForEveryRegisteredFile")),
            Map.entry(ROOT_DOC + "release.ReleasePresentationGovernanceTest", Set.of("everyHandoffKeepsSchematicNotesBoundToItsActualStateAndAsset", "currentPublisherNotesUseTheCanonicalValidatorAndRetainTheAuditLink")),
            Map.entry("atf.tests.governance.source.workspace.PrimaryBranchGovernanceTest", Set.of("iosWorkflowRunsOnTheOfficialMainBranch", "releaseGuidanceAndRepositoryDocumentsUseMainWithoutStaleBranchTargets")),
            Map.entry("atf.tests.governance.configuration.ConfigurationLocationComponentTest", Set.of()));

    record Scope(String sourceSha, String beforeSha, String afterSha, String previousInventory,
                 List<Map<String,String>> changes) {
        Map<String,Object> receipt(List<Invocation> original) {
            return Map.of("schemaVersion",1,"kind","COMPONENT_CATALOG_NAVIGATION_REPAIR","sourceSha256",sourceSha,
                    "previousReleaseSha256",beforeSha,"currentReleaseSha256",afterSha,"previousInventoryBase64",previousInventory,
                    "changes",changes,"decisions",original.stream().map(row -> Map.of("id",row.id(),"decision",decision(row))).toList());
        }
    }

    static String decision(Invocation row) {
        if (!row.outcome().equals("PASS")) return "RUN_" + row.outcome();
        var segments = UniqueId.parse(row.id()).getSegments();
        int last = segments.size() - 1;
        if (segments.getLast().getType().equals("test-template-invocation")) {
            if (last == 0 || !segments.get(last - 1).getType().equals("test-template")) return "RUN_DISCOVERY";
            last--;
        } else if (!segments.getLast().getType().equals("method")) return "RUN_DISCOVERY";
        if (last == 0 || !segments.get(last - 1).getType().equals("class")) return "RUN_UNREVIEWED";
        var excluded = CATALOG_READERS.get(segments.get(last - 1).getValue());
        String signature = segments.get(last).getValue();
        int paren = signature.indexOf('(');
        return excluded != null && paren > 0 && !excluded.contains(signature.substring(0,paren))
                ? "REUSE_PASS" : "RUN_UNREVIEWED";
    }

    static Scope verify(Path oldRoot, Path newRoot, Path oldRun, Path currentSourceInputs,
                        JsonNode previous, JsonNode current, ObjectMapper json) throws IOException {
        String source = current.path("sourceFingerprint").asText();
        var inputs = SourceRepairSelection.inventory(currentSourceInputs,source,json);
        String closure = closure(inputs);
        if (!REVIEWED_CLOSURES.contains(closure)) throw InvocationRecovery.invalid("CATALOG_REPAIR_CLOSURE",closure);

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
        return new Scope(source,beforeSha,afterSha,Base64.getEncoder().encodeToString(raw),List.copyOf(changes));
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

    private static String closure(Map<String,String> inputs) {
        var builder = new StringBuilder();
        inputs.forEach((name,sha) -> {
            if (!name.endsWith(".md") && !Set.of("config/documentation-editions.json","config/atf-component-reader-seals.json").contains(name)
                    && !Set.of("SourceRepairSelection.java","CatalogNavigationRepair.java").contains(Path.of(name).getFileName().toString()))
                builder.append(name).append('\t').append(sha).append('\n');
        });
        return ComponentCaptureJournal.sha256(builder.toString().getBytes(StandardCharsets.UTF_8));
    }

    private CatalogNavigationRepair() { }
}
