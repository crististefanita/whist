package atf.tests.execution.recovery;

import atf.android.evidence.component.snapshot.ComponentCaptureJournal;
import atf.tests.reporting.aggregate.ComponentReportCoverage.Invocation;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.platform.engine.UniqueId;

/** Reviewed fixture-only coverage for continuation after a narrowly scoped governance repair. */
final class SourceRepairSelection {
    private static final String JAVA = "atf-tests/src/test/java/";
    private static final String DIAGRAM = "docs/testing/execution/ATF_CollectionExecution.md";
    private static final String GOVERNANCE = "docs/feedback/ATF_Governance.md";
    private static final String SELECTOR = JAVA + "atf/tests/execution/recovery/SourceRepairSelection.java";
    private static final String DIAGRAM_ORIGINAL = "a641dbf98253b1d20e89adb4c0ca8bea44154d2448277bc58ec20779b1d530e0";
    private static final String DIAGRAM_CLOSURE = "fa7ba4475162ad753a6906cdbafedd175942d5109c12092609c08c2f2d0c0a41";
    private static final String PROSE_ORIGINAL = "83f4a7268ee94e6b1e4612e51ff2914c9c9c05458891df0628cea89b538d7b00";
    private static final String PROSE_CLOSURE = "f2c514aaac517674cac5a3a818a5cb1ac3d9da680605d1dd991c4b605781d95a";
    private static final String PROSE_BOUNDARY = "inventories. A directory selector covers additions and removals.";
    // The correction splits one prose paragraph and adds this source-repair branch.
    // These observers read the changed layout, executable declaration, controls or reader seal.
    private static final Set<String> PROSE_OBSERVERS = Set.of(
            "sourcesRespectPackagePathsImportsAndProductionBoundaries",
            "implementationCommentsAndDiagnosticsUseEnglish",
            "realDependencyClosuresSelectOnlyTheirConsumers",
            "reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports",
            "positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames",
            "syntaxInspectionCostUsesOneFrozenInventoryAndPreservesAstAcrossOptions",
            "protectedChangesRequireOneCurrentControlOnTheReviewedGitBase",
            "executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations",
            "ownerDocumentsKeepAReadableStableShape",
            "everyOwnerReadmeUsesTheRendererNeutralAtfStyle",
            "ownerReadmesKeepRapidScanProseWithinTheDocumentedLimit",
            "governedMarkdownKeepsResolvableLocalDestinationsAndFragments",
            "nonRootReadmeDiagramsKeepTheDocumentedVisualContract",
            "sourceRepairSelectsExactPassesAndRetainsDiffAndFailedCases",
            "catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters",
            "changedSourcesUnknownPopulationsAndTamperedEvidenceAreRefused");
    private static final Map<String,String> DIAGRAM_LABELS = Map.of(
            "CARRY --> EXTENT[\"Canonical Extent\"]", "CARRY -->|adds original comparisons| EXTENT[\"Canonical Extent\"]",
            "RUN --> EXTENT", "RUN -->|adds fresh outcomes| EXTENT",
            "EXTENT --> RAG[\"Verify decisions in RAG\"]", "EXTENT -->|submits decisions| RAG[\"Verify decisions in RAG\"]");
    // These owners read the product, pinned libraries or controlled fixture roots.
    // No selected owner reads the diagram, this selector or its reader seal.
    private static final Set<String> DIAGRAM_INDEPENDENT_OWNERS = Set.of(
            "atf.tests.browser.runner.BrowserRunnerComponentTest",
            "atf.tests.browser.runner.WhistBrowserChecksComponentTest",
            "atf.tests.contracts.HeuristicCatalogContractTest",
            "atf.tests.contracts.validation.SchemaBudgetComponentTest",
            "atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest",
            "atf.tests.governance.source.ai.AiSampleEvidenceComponentTest",
            "atf.tests.governance.source.android.AndroidJavaApiGovernanceTest",
            "atf.tests.governance.source.android.DebugFixturePackagingGovernanceTest",
            "atf.tests.governance.source.game.GameSessionBoundaryComponentTest",
            "atf.tests.governance.source.quality.NativeQualityReportComponentTest",
            "atf.tests.governance.source.quality.coverage.MavenCoverageProfileComponentTest",
            "atf.tests.governance.support.SigningSourceIsolationComponentTest",
            "atf.libraries.PlatformLibraryIntegrityTest");
    // The compiler proof harness stages a synthetic catalog and mocked Java
    // transport. Its fixture profile and launcher inputs are unchanged.
    private static final Set<String> INDEPENDENT_COMPILER_PROOF_METHODS = Set.of(
            "changedCatalogKeepsCompilerIdentityAndExecutesControlsWithFreshContext",
            "gradleOnlyChangesReuseCompilationWithoutReusingControlVerdicts",
            "borrowedCompilerDoesNotCacheControlExecution",
            "failedControlsCannotPromoteAProof",
            "incompleteControlsCannotPromoteAProof",
            "tamperedCompilerCannotQualifyProofGeneration",
            "staticProofResumeKeepsItsOriginalControlAndVerifiedCompilation",
            "staticProofResumeRunsMissingControlWithVerifiedCompilation",
            "staticProofResumeRejectsMalformedOriginalControlPath",
            "batchProofResumeKeepsOriginalPendingControlsAndVerifiedCompilation");
    private static final Set<String> EDITORIAL = Set.of(
            "config/atf-component-reader-seals.json", "config/documentation-editions.json", GOVERNANCE);
    private static final Set<String> FORMATTING = Set.of(
            JAVA + "atf/tests/execution/components/ComponentExecutionListener.java",
            JAVA + "atf/tests/execution/recovery/InvocationRecovery.java");
    // Each digest seals a class whose cases use controlled fixture inputs and do not read the edited paths.
    private static final Map<String,String> FIXTURES = Map.of(
            "atf.tests.browser.toolchain.BrowserToolchainComponentTest", "8740c4cb2c08cb6b3fea5e56c3edead7d39bde703b714ed71664f08531756fbe",
            "atf.tests.governance.documentation.DocumentationAnchorGovernanceTest", "10550f55419604a058d8f3f882a13afd13b483c6bcd0f9af5649f76188187778",
            "atf.tests.governance.documentation.language.DocumentationLanguageComponentTest", "1d1323eba0d29f563c12af2c38d19fd07913dd3dfc118558cf24a895f9487a9c",
            "atf.tests.governance.documentation.release.rag.scope.io.SnapshotIoComponentTest", "d0eeaa7ba024d63c891cd57535250185ac856817b565ce231259ddabdfd7e57c",
            "atf.tests.governance.documentation.release.rag.scope.metrics.DigestReadComponentTest", "cc35270406db08ae13d7f24e668c8b5f967fe557060946031d4b636b7b21f063",
            "atf.tests.governance.source.TestLayerSyntaxTest", "7f1eb49d519683430fc5d343352c8e30735820b7b8d90d4c5497098cfef15c90",
            "atf.tests.governance.source.changes.TestChangeSelectorComponentTest", "230f7af3bb73b6f695b4d4dc510b7809979c07da09015fb302e30f6ac08c9699",
            "atf.tests.governance.source.spacing.JavaMethodSpacingComponentTest", "2969963ad3c3e17a2570c668bf95ce6846cb69af0713e63b41f3e3a688e9a6c5");

    private static final Set<String> REVIEWED_CLOSURES = Set.of("c5f6c85999e082c4d8153a3a34b1e7545d74a920835aff34cf90964f56767ea8", "9f497a85212d947aa308354604c6410258922f3bad94d1ec19dd8a61cc7e9501", "678f68ae9e307bbed58ace828cb025b602220ebfc046b355c9aa2dcfa5c3b349", "bc45ee17f0f373948edaca53dd253fe96d8d70937a810de2590508029915718c");

    record Scope(Map<String,String> inputs, List<Map<String,String>> changes, String previousSha, String currentSha) {
        String decision(Invocation row) {
            if (!row.outcome().equals("PASS")) return "RUN_" + row.outcome();
            var parts = UniqueId.parse(row.id()).getSegments();
            if (PROSE_ORIGINAL.equals(previousSha) && changes.stream().anyMatch(change -> DIAGRAM.equals(change.get("path"))))
                return proseDecision(parts);
            if (DIAGRAM_ORIGINAL.equals(previousSha) && changes.stream().anyMatch(change -> DIAGRAM.equals(change.get("path")))) {
                String diagram = diagramDecision(parts);
                if (diagram != null) return diagram;
            }
            if (parts.size() < 2 || !parts.getLast().getType().equals("method")) return "RUN_DISCOVERY";
            if (parts.getLast().getValue().startsWith("syntaxInspectionCostUsesOneFrozenInventoryAndPreservesAstAcrossOptions("))
                return "RUN_UNREVIEWED";
            var owner = parts.get(parts.size() - 2);
            if (!owner.getType().equals("class")) return "RUN_UNREVIEWED";
            String type = owner.getValue(), reviewed = FIXTURES.get(type);
            return reviewed != null && reviewed.equals(inputs.get(JAVA + type.replace('.', '/') + ".java"))
                    ? "REUSE_PASS" : "RUN_UNREVIEWED";
        }

        private String proseDecision(List<UniqueId.Segment> parts) {
            int methodIndex = parts.size() - 1;
            if (parts.getLast().getType().equals("test-template-invocation")) methodIndex--;
            if (methodIndex < 1 || !parts.get(methodIndex - 1).getType().equals("class")) return "RUN_DISCOVERY";
            var method = parts.get(methodIndex);
            int paren = method.getValue().indexOf('(');
            if (paren < 1 || !Set.of("method", "test-template").contains(method.getType())) return "RUN_DISCOVERY";
            return PROSE_OBSERVERS.contains(method.getValue().substring(0, paren)) ? "RUN_UNREVIEWED" : "REUSE_PASS";
        }

        private String diagramDecision(List<UniqueId.Segment> parts) {
            var test = parts.getLast();
            if (!Set.of("method","test-template-invocation").contains(test.getType())) return "RUN_DISCOVERY";
            if (parts.stream().anyMatch(part -> part.getType().equals("suite")
                    && part.getValue().equals("atf.tests.suites.components.AtfDocumentationComponentSuite"))) {
                return test.getValue().startsWith("protectedChangesRequireOneCurrentControl")
                        || test.getValue().startsWith("executableMavenClassesHaveOneLayer") ? "RUN_UNREVIEWED" : "REUSE_PASS";
            }
            if (parts.stream().anyMatch(part -> part.getType().equals("suite")
                    && part.getValue().equals("atf.tests.suites.components.AtfAndroidComponentSuite"))) return "REUSE_PASS";
            if (test.getType().equals("method") && parts.stream().anyMatch(part -> part.getType().equals("class")
                    && part.getValue().equals("atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest"))
                    && INDEPENDENT_COMPILER_PROOF_METHODS.stream().anyMatch(method -> test.getValue().startsWith(method+"(")))
                return "REUSE_PASS";
            return parts.stream().anyMatch(part -> part.getType().equals("class")
                    && DIAGRAM_INDEPENDENT_OWNERS.contains(part.getValue())) ? "REUSE_PASS" : null;
        }

        Map<String,Object> receipt(List<Invocation> original) {
            return Map.of("schemaVersion", 1, "kind", "COMPONENT_SOURCE_REPAIR",
                    "previousSourceSha256", previousSha, "currentSourceSha256", currentSha, "changes", changes,
                    "decisions", original.stream().map(row -> Map.of("id", row.id(), "decision", decision(row))).toList());
        }
    }

    static Scope verify(Path previousSource, Path currentSource, Path previousInventory, Path currentInventory,
                        JsonNode previous, JsonNode current, ObjectMapper json) throws IOException {
        String previousSha = previous.path("sourceFingerprint").asText();
        String currentSha = current.path("sourceFingerprint").asText();
        var before = inventory(previousInventory, previousSha, json);
        var after = inventory(currentInventory, currentSha, json);
        if (!before.keySet().equals(after.keySet())) throw InvocationRecovery.invalid("REPAIR_POPULATION_INPUTS", "");
        boolean diagramRepair = DIAGRAM_ORIGINAL.equals(previousSha) && !before.get(DIAGRAM).equals(after.get(DIAGRAM));
        boolean proseRepair = PROSE_ORIGINAL.equals(previousSha) && !before.get(DIAGRAM).equals(after.get(DIAGRAM));
        if (diagramRepair) {
            verifyDiagram(previousSource,currentSource,before.get(DIAGRAM),after.get(DIAGRAM));
            if (!before.get(GOVERNANCE).equals(after.get(GOVERNANCE)))
                verifyControlPaths(previousSource,currentSource,before.get(GOVERNANCE),after.get(GOVERNANCE));
        }
        if (proseRepair) {
            verifyProse(previousSource,currentSource,before.get(DIAGRAM),after.get(DIAGRAM));
            verifyProseControls(previousSource,currentSource,before.get(GOVERNANCE),after.get(GOVERNANCE));
        }
        var changes = new ArrayList<Map<String,String>>();
        for (var entry : before.entrySet()) {
            String name = entry.getKey(), old = entry.getValue(), fresh = after.get(name);
            if (old.equals(fresh)) continue;
            String scope;
            if ((diagramRepair || proseRepair) && Set.of(DIAGRAM,SELECTOR).contains(name)) scope = "REVIEWED_GOVERNANCE_INPUT";
            else if (EDITORIAL.contains(name)) scope = "REVIEWED_GOVERNANCE_INPUT";
            else if (FORMATTING.contains(name)
                    && layout(verifiedSource(previousSource, name, old)).equals(layout(verifiedSource(currentSource, name, fresh)))) {
                scope = "JAVA_BLANK_LINES";
            } else throw InvocationRecovery.invalid("REPAIR_UNREVIEWED_DIFF", name);
            changes.add(Map.of("path", name, "previousSha256", old, "currentSha256", fresh, "scope", scope));
        }
        if (changes.isEmpty()) throw InvocationRecovery.invalid("REPAIR_EMPTY_DIFF", "");
        var closure = new StringBuilder();
        after.forEach((name,sha) -> {
            if (!name.endsWith(".md") && !EDITORIAL.contains(name) && (!FORMATTING.contains(name) || diagramRepair || proseRepair)
                    && !Set.of("SourceRepairSelection.java","CatalogNavigationRepair.java").contains(Path.of(name).getFileName().toString()))
                closure.append(name).append('\t').append(sha).append('\n');
        });
        String closureSha = ComponentCaptureJournal.sha256(closure.toString().getBytes(StandardCharsets.UTF_8));
        boolean reviewed = diagramRepair ? DIAGRAM_CLOSURE.equals(closureSha)
                : proseRepair ? PROSE_CLOSURE.equals(closureSha) : REVIEWED_CLOSURES.contains(closureSha);
        if (!reviewed)
            throw InvocationRecovery.invalid("REPAIR_CLOSURE_NOT_REVIEWED", closureSha);
        return new Scope(Map.copyOf(after), List.copyOf(changes), previousSha, currentSha);
    }

    private static void verifyProse(Path previous, Path current, String oldHash, String newHash) throws IOException {
        String old = verifiedSource(previous,DIAGRAM,oldHash);
        String newline = old.contains("\r\n") ? "\r\n" : "\n";
        int at = old.indexOf(PROSE_BOUNDARY);
        String split = "inventories." + newline + newline + "A directory selector covers additions and removals.";
        if (at < 0 || old.indexOf(PROSE_BOUNDARY,at + 1) >= 0
                || !old.replace(PROSE_BOUNDARY,split).equals(verifiedSource(current,DIAGRAM,newHash)))
            throw InvocationRecovery.invalid("REPAIR_UNREVIEWED_PROSE", DIAGRAM);
    }

    private static void verifyProseControls(Path previous, Path current, String oldHash, String newHash) throws IOException {
        String old = verifiedSource(previous,GOVERNANCE,oldHash);
        int start = old.indexOf("  - id: WHIST-OWNERSHIP-METHOD-REVIEW-EN");
        int end = old.indexOf("  - id: WHIST-PUBLISHED-DOCS-RECOVERY-EN",start);
        if (start < 0 || end <= start) throw InvocationRecovery.invalid("REPAIR_PROSE_CONTROLS", GOVERNANCE);
        String region = old.substring(start,end);
        String newline = region.contains("\r\n") ? "\r\n" : "\n";
        String header = "    paths:" + newline;
        String expected = old.substring(0,start)
                + region.replace(header,header + "      - " + SELECTOR + newline) + old.substring(end);
        if (region.indexOf(header) < 0 || region.indexOf(header) == region.lastIndexOf(header)
                || !expected.equals(verifiedSource(current,GOVERNANCE,newHash)))
            throw InvocationRecovery.invalid("REPAIR_PROSE_CONTROLS", GOVERNANCE);
    }

    private static void verifyDiagram(Path previous, Path current, String oldHash, String newHash) throws IOException {
        String old = verifiedSource(previous,DIAGRAM,oldHash);
        String expected = old;
        for (var edge : DIAGRAM_LABELS.entrySet()) {
            int position = expected.indexOf(edge.getKey());
            if (position < 0 || expected.indexOf(edge.getKey(),position+1)>=0)
                throw InvocationRecovery.invalid("REPAIR_DIAGRAM_EDGE",edge.getKey());
            expected = expected.replace(edge.getKey(),edge.getValue());
        }
        if (!expected.equals(verifiedSource(current,DIAGRAM,newHash)))
            throw InvocationRecovery.invalid("REPAIR_UNREVIEWED_DIFF",DIAGRAM);
    }

    private static void verifyControlPaths(Path previous,Path current,String oldHash,String newHash) throws IOException {
        String old = verifiedSource(previous,GOVERNANCE,oldHash);
        int start = old.indexOf("  - id: WHIST-PUBLISHED-DOCS-RECOVERY-EN");
        int end = old.indexOf("  - id: WHIST-RAG-RESTORE-WEB-EN",start);
        if (start<0 || end<=start) throw InvocationRecovery.invalid("REPAIR_DIAGRAM_CONTROLS",GOVERNANCE);
        String region = old.substring(start,end);
        String entry = "      - "+JAVA+"atf/tests/execution/recovery/InvocationRecovery.java";
        if (region.indexOf(entry)<0 || region.indexOf(entry)==region.lastIndexOf(entry)
                || region.contains("      - "+SELECTOR)) throw InvocationRecovery.invalid("REPAIR_DIAGRAM_CONTROLS",GOVERNANCE);
        String newline = region.contains("\r\n") ? "\r\n" : "\n";
        String allowed = old.substring(0,start)+region.replace(entry,entry+newline+"      - "+SELECTOR)+old.substring(end);
        if (!allowed.equals(verifiedSource(current,GOVERNANCE,newHash)))
            throw InvocationRecovery.invalid("REPAIR_UNREVIEWED_DIFF",GOVERNANCE);
    }

    static Map<String,String> inventory(Path file, String expected, ObjectMapper json) throws IOException {
        ComponentCaptureJournal.direct(file);
        byte[] bytes = Files.readAllBytes(file);
        if (!ComponentCaptureJournal.sha256(bytes).equals(expected)) throw InvocationRecovery.invalid("REPAIR_INVENTORY_HASH", "");
        var rows = json.readTree(bytes);
        if (!rows.isArray()) throw InvocationRecovery.invalid("REPAIR_INVENTORY", "");
        var result = new TreeMap<String,String>();
        for (var row : rows) {
            String name = row.path("path").asText(), sha = row.path("sha256").asText();
            if (name.isBlank() || !sha.matches("[0-9a-f]{64}") || result.putIfAbsent(name, sha) != null)
                throw InvocationRecovery.invalid("REPAIR_INVENTORY", name);
        }
        return result;
    }

    static String verifiedSource(Path root, String file, String sha) throws IOException {
        Path source = root.resolve(file);
        ComponentCaptureJournal.direct(source);
        byte[] bytes = Files.readAllBytes(source);
        if (!sha.equals(ComponentCaptureJournal.sha256(bytes))) throw InvocationRecovery.invalid("REPAIR_FILE_HASH", file);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static List<String> layout(String body) throws IOException {
        if (body.contains("\"\"\"") || body.contains("\\u"))
            throw InvocationRecovery.invalid("REPAIR_JAVA_LAYOUT", "Text block or Unicode escape");
        return body.lines().filter(line -> !line.isEmpty()).toList();
    }

    private SourceRepairSelection() { }
}
