package atf.tests.governance.documentation.release;

import atf.testkit.AtfComponentTest;
import atf.tests.documentation.policy.DocumentationContentPolicy;
import atf.tests.governance.support.GovernanceProject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static atf.testkit.assertions.AuditedAssertions.*;

/** Contract tests for platform-separated, read-only release evidence consumed by a future RAG adapter. */
@AtfComponentTest
class ReleaseRagPlatformGovernanceTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test void policyKeepsAndroidAndIosArtifactsAndNativeGatesDistinct() throws Exception {
        JsonNode policy = policy();
        assertEquals(List.of("apk"), strings(policy.path("platforms").path("android").path("artifactKinds")));
        assertEquals(List.of("ipa", "xcarchive"), strings(policy.path("platforms").path("ios").path("artifactKinds")));
        assertEquals("PARKED", policy.path("platforms").path("ios").path("status").asText());
        assertFalse(policy.path("platforms").path("ios").path("activeReleaseGate").asBoolean());
        assertEquals(List.of("reviewed policy change", "qualified native delivery gates"),
                strings(policy.path("platforms").path("ios").path("reactivationRequires")));
        String iosGuide = Files.readString(GovernanceProject.locateProjectRoot().resolve("docs/platform/ATF_iOSDelivery.md"));
        assertTrue(iosGuide.contains("platforms.ios.status = PARKED") && iosGuide.contains("activeReleaseGate = false"));
        assertTrue(strings(policy.path("platforms").path("android").path("requiredGates")).contains("apkBuild"));
        assertTrue(strings(policy.path("platforms").path("ios").path("requiredGates")).containsAll(
                List.of("xcodeSimulator", "iosArtifactIdentity", "iosDistribution")));
        assertFalse(policy.path("rules").path("androidEvidenceSatisfiesIos").asBoolean());
    }

    @Test void bothQualificationLaunchersPrepareOnlyExternalEvidenceRoots() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        boolean romanian = DocumentationContentPolicy.documentationLanguage(root).equals("ro");
        String helper = Files.readString(root.resolve("scripts/AtfLocalPaths.ps1"));
        assertTrue(helper.contains("function Ensure-AtfEvidenceRoot"));
        for (String runner : List.of("scripts/run-atf-governance.ps1", "scripts/run-component-suites.ps1"))
            assertTrue(Files.readString(root.resolve(runner)).contains("Ensure-AtfEvidenceRoot $sourceRoot"), runner);
        String qualification = Files.readString(root.resolve("docs/testing/execution/ATF_QualificationExecution.md"));
        assertDocumentText(qualification, romanian,
                "Both qualification launchers prepare the configured `WHIST_EVIDENCE_ROOT`",
                "Ambele lansatoare de calificare pregătesc rădăcina configurată `WHIST_EVIDENCE_ROOT`");
    }

    @Test void candidateLifecycleKeepsBuildAndPublicationOutsideRagAndRequiresAnExactMainSnapshot() throws Exception {
        JsonNode lifecycle = policy().path("candidateLifecycle");
        assertEquals(List.of("TEMP_SOURCE_PINNED", "TEMP_QUALIFIED", "READY_FOR_HUMAN_REVIEW", "PROMOTED_TO_MAIN", "PUBLISHED"),
                strings(lifecycle.path("states")));
        assertTrue(lifecycle.path("candidateArtifactsOutsideCheckoutUntilPromotion").asBoolean());
        assertTrue(strings(lifecycle.path("promotionRequires")).containsAll(List.of(
                "aggregateStatus=READY_FOR_HUMAN_REVIEW", "mainTreeSha256EqualsQualifiedSnapshotSha256")));
        assertTrue(strings(lifecycle.path("publicationRequires")).containsAll(List.of(
                "promotedCommitMatchesQualifiedSnapshot", "publishedApkSha256EqualsQualifiedApkSha256",
                "downloadReceiptMatchesDeclaredAccessModeAndApkSha256")));
        assertFalse(lifecycle.path("ragMayAdvanceLifecycle").asBoolean());
        assertTrue(lifecycle.path("ragOutputOutsideCheckout").asBoolean());
        var local = policy().path("localReleaseProjection");
        assertEquals("AFTER_PUBLICATION_VERIFICATION", local.path("phase").asText());
        assertEquals("--local-release", local.path("requiredOption").asText());
        assertEquals("artifacts", local.path("directory").asText());
        assertTrue(local.path("onlyCurrentPublishedVersion").asBoolean());
        assertTrue(local.path("cleanupRequiresVerifiedProjection").asBoolean());
    }

    @Test void componentAndE2eReportsUseAtfExtentAndKeepJUnitOnlyAsATemporaryOracle() throws Exception {
        JsonNode reporting = policy().path("reportingContract");
        assertEquals("atf-reporting", reporting.path("owner").asText());
        assertEquals("Extent", reporting.path("renderer").asText());
        assertTrue(reporting.path("oneCanonicalHtmlPerExecutedSuiteSelection").asBoolean());
        assertEquals("reports/component/{group}/component-report.html", reporting.path("componentReportPathPattern").asText());
        assertEquals("reports/e2e/{suite}/report.html", reporting.path("e2eReportPathPattern").asText());
        assertTrue(reporting.path("eachSuiteOwnsUniqueReportPath").asBoolean());
        assertTrue(reporting.path("everyExecutedSuiteRequiresInlinePngEvidence").asBoolean());
        assertTrue(reporting.path("componentAndE2eScopesRemainDistinct").asBoolean());
        assertTrue(reporting.path("exactJUnitIdentityAndOutcomeParity").asBoolean());
        assertEquals("temporary-independent-oracle", reporting.path("junitXmlRole").asText());
        assertFalse(reporting.path("duplicateJUnitXmlInFinalRelease").asBoolean());
        assertTrue(reporting.path("capturedImagesMustBeInlineBase64").asBoolean());
        assertTrue(reporting.path("reportBindsQualifiedSourceSnapshot").asBoolean());
        var schema = reporting.path("schemaAdmission");
        assertEquals("qualification.schemaVersion", schema.path("qualificationSchemaField").asText());
        assertEquals("qualification.reportSchema", schema.path("declarationField").asText());
        assertEquals(3, schema.path("requiredQualificationSchemaVersion").asInt());
        assertEquals("ATF_EXTENT_HTML_INLINE_BASE64_V1", schema.path("canonicalValue").asText());
        assertEquals("JUNIT_XML_ONLY", schema.path("legacyXmlValue").asText());
        var allowedVersions = new ArrayList<Integer>();
        schema.path("allowedUndeclaredQualificationSchemaVersions").forEach(value -> allowedVersions.add(value.asInt()));
        assertEquals(List.of(1, 2), allowedVersions);
        assertTrue(schema.path("allDeclaredReportsMustBeHtml").asBoolean());
        assertFalse(schema.path("legacyXmlMayQualify").asBoolean());
    }

    @Test void apkSigningGateDistinguishesTestDistributionFromProduction() throws Exception {
        JsonNode signing = policy().path("signingChannels");
        assertTrue(signing.path("channelMustBeDeclared").asBoolean());
        assertTrue(signing.path("testDistributionMayUseDebugCertificate").asBoolean());
        assertTrue(signing.path("productionDistributionRequiresManagedKey").asBoolean());
        assertTrue(signing.path("allChannelsRequireCertificateFingerprintAndUpgradeCompatibility").asBoolean());
    }

    @Test void githubPublicationRequiresBoundQualificationAndASeparateReadOnlyRotationPreflight() throws Exception {
        var root = GovernanceProject.locateProjectRoot();
        var publication = policy().path("githubPublication");
        String entrypoint = publication.path("entrypoint").asText();
        assertEquals("atf-tests/tools/publish-github-release.mjs", entrypoint);
        assertTrue(Files.isRegularFile(root.resolve(entrypoint)));
        assertEquals("github-publication.json", publication.path("journal").asText());
        assertEquals("verify-rotation", publication.path("rotationPreflight").asText());
        assertTrue(publication.path("qualificationMustBindCommitManifestAndAssets").asBoolean());
        assertTrue(publication.path("resumeUsesReleaseIdAndVerifiedAssetBytes").asBoolean());
        assertTrue(publication.path("requiresRemoteMainReadmeAndRetainedDownloads").asBoolean());
        assertTrue(publication.path("rotationExecutesNoDeletion").asBoolean());
        String retention = Files.readString(root.resolve("docs/platform/ATF_ReleaseRetention.md"));
        assertTrue(retention.contains("READY_FOR_ROTATION"));
        assertTrue(retention.contains("verify-rotation"));
    }

    @Test void executableRagIsReadOnlyCitedAndKeepsUnchangedApplicationE2eFrozen() throws Exception {
        JsonNode evaluator = policy().path("ragEvaluator");
        assertEquals("atf-tests/tools/evaluate-release-rag.mjs", evaluator.path("entrypoint").asText());
        assertEquals("ATF_RELEASE_RAG_VERDICT", evaluator.path("outputSchema").asText());
        JsonNode retention = evaluator.path("githubRetention");
        assertEquals("atf-tests/tools/collect-github-release-retention.mjs", retention.path("collector").asText());
        assertEquals("artifacts/index.json", retention.path("catalog").asText());
        assertEquals(2, retention.path("retainedReleaseCount").asInt());
        assertTrue(retention.path("requiredAfterGithubPublication").asBoolean());
        JsonNode selection = evaluator.path("testScope");
        assertEquals("atf-tests/tools/plan-release-tests.mjs", selection.path("selectionEntrypoint").asText());
        assertEquals("artifacts/index.json", selection.path("baseline").asText());
        assertEquals("sha256-path-inventory", selection.path("sourceDiff").asText());
        assertTrue(selection.path("recomputedAtEvaluation").asBoolean());
        assertTrue(selection.path("changedFlowRequiresSelectedE2e").asBoolean());
        assertTrue(evaluator.path("outputMustBeOutsideInputs").asBoolean());
        assertEquals("README.md", evaluator.path("publicReadmeSurface").path("path").asText());
        assertTrue(evaluator.path("publicReadmeSurface").path("forbidRawSha256Digest").asBoolean());
        JsonNode snapshot = evaluator.path("preMavenSnapshot");
        assertEquals("scripts/AtfQualificationSnapshot.ps1", snapshot.path("launcherHelper").asText());
        assertEquals("atf-tests/tools/check-release-artifacts.mjs", snapshot.path("artifactPreflight").asText());
        assertEquals("release-inputs.json", snapshot.path("releaseInventory").asText());
        assertTrue(snapshot.path("governanceRequiresReleaseInventoryForNewCandidates").asBoolean());
        assertEquals("atf-tests", evaluator.path("requiredComponentGroup").asText());
        assertEquals(List.of("atf-validation", "atf-test-android", "atf-tests",
                "whist-lab-app-bidding", "whist-lab-app-commands", "whist-lab-app-display", "whist-lab-app-history"),
                strings(evaluator.path("requiredComponentGroupsByPlatform").path("android")));
        assertFalse(strings(evaluator.path("requiredComponentGroupsByPlatform").path("android")).contains("release-tools"),
                "A module introduced in 0.26.0 must not be imposed on historical releases");
        boolean releaseToolsVersionIsDeclared = false;
        for (JsonNode rule : evaluator.path("introducedComponentGroupsByPlatform").path("android")) {
            if (!rule.path("group").asText().equals("release-tools")) continue;
            assertEquals("0.26.0", rule.path("sinceReleaseVersion").asText());
            releaseToolsVersionIsDeclared = true;
        }
        assertTrue(releaseToolsVersionIsDeclared,
                "The new Maven release gate starts with its first release; existing manifests remain historically valid");
        assertEquals(List.of("androidComponents", "apkBuild", "apkIdentity", "signing"),
                strings(evaluator.path("platformGates").path("androidBeforeHumanReview")));
        assertEquals(List.of("distributionDownload"), strings(evaluator.path("platformGates").path("androidAfterPublication")));
        assertTrue(evaluator.path("platformGates").path("gateReceiptMustBeHashBound").asBoolean());
        assertEquals("reports/component/source-inputs.json", evaluator.path("componentSourceBinding").path("inputManifest").asText());
        assertEquals("reports/component/source-provenance.json", evaluator.path("componentSourceBinding").path("provenanceReceipt").asText());
        assertEquals("reports/component/{group}/execution.json", evaluator.path("componentSourceBinding").path("executionReceiptPattern").asText());
        assertTrue(evaluator.path("componentSourceBinding").path("historicalReuseRequiresUnchangedSuiteInputs").asBoolean());
        assertTrue(evaluator.path("componentSourceBinding").path("eachReceiptMustBindItsOriginalSourceFingerprint").asBoolean());
        assertTrue(evaluator.path("componentSourceBinding").path("eachExtentMustMatchExecutionReceipt").asBoolean());
        assertTrue(strings(evaluator.path("citationsRequire")).containsAll(List.of("path", "sha256", "jsonPointerAndLineForJson")));
        assertTrue(evaluator.path("doesNotInspectGitIndexOrExecuteGit").asBoolean());
        assertTrue(evaluator.path("doesNotPerformPromotionOrPublication").asBoolean());
        assertTrue(strings(policy().path("rules").path("distributionAccessModes")).containsAll(
                List.of("AUTHENTICATED", "ANONYMOUS")));
        assertTrue(policy().path("rules").path("authenticatedDownloadReceiptMustOmitCredentials").asBoolean());
        JsonNode channels = policy().path("rules").path("authenticatedDownloadChannels");
        assertEquals("HTTP_200", channels.path("GitHub API authenticated").asText());
        assertEquals("COMPLETED_DOWNLOAD", channels.path("Browser MCP authenticated").asText());
        assertTrue(evaluator.path("e2e").path("notRunNeverMeansPass").asBoolean());
        assertTrue(evaluator.path("e2e").path("changedUserFlowRequiresPass").asBoolean());
        assertEquals("reports/e2e/{suite}/execution.json", evaluator.path("e2e").path("executionReceiptPattern").asText());
        assertTrue(evaluator.path("e2e").path("receiptMustMatchManifestReleaseAndSource").asBoolean());
        assertTrue(evaluator.path("e2e").path("receiptMustMatchExtentHashAndOutcomes").asBoolean());
        assertTrue(evaluator.path("e2e").path("inlinePngCountMustMatchExtent").asBoolean());
        assertTrue(evaluator.path("e2e").path("inlinePngsMustDecode").asBoolean());
        assertEquals("0.21.5", evaluator.path("e2e").path("signedFlowExecutionProfileSince").asText());
        assertTrue(evaluator.path("e2e").path("reportPathsUniqueAcrossScopes").asBoolean());
        assertTrue(policy().path("suiteQualification").path("currentApplicationE2eMayBeFrozenWhenNoUserFlowChanges").asBoolean());
        Path root = GovernanceProject.locateProjectRoot();
        String cli = Files.readString(root.resolve(evaluator.path("entrypoint").asText()));
        assertFalse(cli.contains("node:child_process"));
        assertFalse(cli.contains("execSync("));
        assertFalse(cli.contains("spawn("));
    }

    @Test void releaseToolsKeepAssessmentSigningPublicationAndSinglePolicyOwnershipSeparate() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        JsonNode module = policy().path("releaseTools");
        assertEquals("release-tools", module.path("mavenModule").asText());
        assertEquals("atf.release.tools.ReleaseProjectRoot", module.path("rootResolver").asText());
        JsonNode rag = module.path("advisoryRag");
        assertEquals("release-tools/scripts/Invoke-ReleaseRag.ps1", rag.path("entrypoint").asText());
        assertEquals("atf-tests/tools/evaluate-release-rag.mjs", rag.path("engine").asText());
        assertEquals("atf.release.tools.RagAdvisoryGate", rag.path("admissionGate").asText());
        assertTrue(rag.path("requiresHumanReview").asBoolean());
        for (String action : List.of("maySign", "mayPromote", "mayPublish")) assertFalse(rag.path(action).asBoolean(), action);
        assertEquals("release-tools/scripts/Build-SignedReleaseApk.ps1", module.path("scripts").path("apkBuildAndIdentity").asText());
        assertEquals("release-tools/scripts/Invoke-ReleaseToolsJavaGate.ps1", module.path("scripts").path("javaGateExecutor").asText());
        assertEquals("release-tools/scripts/Publish-GithubRelease.ps1", module.path("scripts").path("githubPublication").asText());
        assertEquals("release-tools/scripts/Verify-GithubReleaseDownload.ps1", module.path("scripts").path("githubDownloadVerification").asText());
        assertEquals("release-tools/scripts/Sync-LocalRelease.ps1", module.path("scripts").path("localReleaseSynchronization").asText());
        assertEquals("release-tools/.atf-signing", module.path("signing").path("directory").asText());
        assertTrue(module.path("signing").path("privateKeyIsLocalOnly").asBoolean());
        assertFalse(module.path("signing").path("privateKeyInSourceInventory").asBoolean());
        assertTrue(module.path("signing").path("certificateContinuityMustBeVerified").asBoolean());
        JsonNode configuration = module.path("configuration");
        assertEquals("release-tools/config/release-platform-rag-policy.json", configuration.path("policy").asText());
        assertTrue(configuration.path("ownedByModule").asBoolean());
        assertFalse(configuration.path("duplicatedAtProjectRoot").asBoolean());
        assertEquals(List.of("scripts/AtfAndroidPreflight.ps1", "atf-tests/tools/evaluate-release-rag.mjs"),
                JSON.convertValue(configuration.path("consumersReadSingleCopy"),
                        JSON.getTypeFactory().constructCollectionType(List.class, String.class)));
        for (String relative : List.of("release-tools/pom.xml", "release-tools/README.md",
                "release-tools/scripts/Invoke-ReleaseToolsJavaGate.ps1",
                "release-tools/scripts/Invoke-ReleaseRag.ps1", "release-tools/scripts/Build-SignedReleaseApk.ps1",
                "release-tools/scripts/Publish-GithubRelease.ps1", "release-tools/scripts/Verify-GithubReleaseDownload.ps1",
                "release-tools/scripts/Sync-LocalRelease.ps1", "release-tools/.atf-signing/README.md",
                "release-tools/.atf-signing/whist-android-test.pem", "release-tools/.atf-signing/whist-android-test.fingerprint")) {
            assertTrue(Files.isRegularFile(root.resolve(relative)), relative);
        }
        String policy = Files.readString(root.resolve("release-tools/config/release-platform-rag-policy.json"));
        assertTrue(policy.contains("releaseTools"));
        assertFalse(Files.exists(root.resolve(".atf-signing")), "The signing identity has one module-owned home.");
    }

    @Test void everyDeclaredApplicationAndSharedUiCollectionIsIncludedInReleaseExtentAndRag() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        var packageOwners = new java.util.Properties();
        try (var reader = Files.newBufferedReader(root.resolve("config/gradle-app-collections.properties"))) {
            packageOwners.load(reader);
        }
        var expectedGroups = packageOwners.values().stream().map(Object::toString).distinct().sorted()
                .map(value -> "whist-lab-app-" + value).toList();
        var allExpectedGroups = new java.util.TreeSet<>(expectedGroups);
        allExpectedGroups.add("whist-lab-app-atf-card-table-ui");
        allExpectedGroups.add("whist-lab-app-rules");
        allExpectedGroups.add("whist-lab-app-ai");
        allExpectedGroups.add("whist-lab-app-card-table-core");
        JsonNode rag = policy().path("ragEvaluator");
        var declaredGroups = new java.util.TreeSet<String>();
        strings(rag.path("requiredComponentGroupsByPlatform").path("android")).stream()
                .filter(value -> value.startsWith("whist-lab-app-")).forEach(declaredGroups::add);
        rag.path("introducedComponentGroupsByPlatform").path("android").forEach(rule -> {
            String group = rule.path("group").asText();
            if (group.startsWith("whist-lab-app-")) declaredGroups.add(group);
        });
        assertEquals(allExpectedGroups, declaredGroups,
                "Every declared Gradle component collection needs its own release Extent gate");

        boolean achievementVersionIsDeclared = false;
        for (JsonNode rule : rag.path("introducedComponentGroupsByPlatform").path("android")) {
            if (!rule.path("group").asText().equals("whist-lab-app-achievements")) continue;
            assertEquals("0.18.0", rule.path("sinceReleaseVersion").asText());
            achievementVersionIsDeclared = true;
        }
        assertTrue(achievementVersionIsDeclared,
                "A new release collection starts at its first qualified version without rewriting historical manifests");

        boolean sharedUiVersionIsDeclared = false;
        for (JsonNode rule : rag.path("introducedComponentGroupsByPlatform").path("android")) {
            if (!rule.path("group").asText().equals("whist-lab-app-atf-card-table-ui")) continue;
            assertEquals("0.20.2", rule.path("sinceReleaseVersion").asText());
            sharedUiVersionIsDeclared = true;
        }
        assertTrue(sharedUiVersionIsDeclared,
                "The shared UI component suite must become mandatory with the release that first reports it");

        String selection = Files.readString(root.resolve("scripts/AtfComponentSelection.ps1"));
        assertTrue(selection.contains("gradle-app-collections.properties"),
                "Release Extent selections must be discovered from the application collection catalog");
        assertTrue(selection.contains("ToTitleCase($_)"),
                "Each catalog collection must resolve to its matching Gradle component task");
        assertTrue(selection.contains(":card-table-android:testDebugUnitTest"),
                "The shared UI module must execute as a separate Extent selection");
        assertTrue(selection.contains(":card-table-core:test"),
                "The portable core must execute as a separate component selection");
        assertTrue(java.util.stream.StreamSupport.stream(
                rag.path("introducedComponentGroupsByPlatform").path("android").spliterator(), false)
                .anyMatch(rule -> rule.path("group").asText().equals("whist-lab-app-card-table-core")
                        && rule.path("sinceReleaseVersion").asText().equals("0.23.3")),
                "Portable core qualification starts at its declared source extraction boundary");
        assertTrue(Files.readString(root.resolve("docs/testing/components/ATF_GradleComponents.md"))
                .contains("testDebugAchievementsComponents"),
                "The achievements suite must be documented as a primary collection");
        assertTrue(Files.readString(root.resolve("docs/testing/components/ATF_GradleComponents.md"))
                .contains(":card-table-android:testDebugUnitTest"),
                "The shared UI suite must be documented as its own primary selection");
    }

    @Test void changeRiskSelectsCoverageInsteadOfTheVersionLabel() throws Exception {
        JsonNode scope = policy().path("suiteQualification");
        assertTrue(scope.path("scopeComesFromChangedContractsAndRisk").asBoolean());
        assertFalse(scope.path("versionLabelMayReduceRequiredCoverage").asBoolean());
        assertTrue(scope.path("e2eNotSelectedRequiresRiskRationale").asBoolean());
        assertTrue(strings(scope.path("profiles").path("maintenanceOrRefactor")).containsAll(
                List.of("affectedUnitOrComponent", "documentationAndGovernance")));
        assertTrue(strings(scope.path("profiles").path("behaviorChange")).contains("targetedE2eWhenUserFlowChanges"));
        assertTrue(strings(scope.path("profiles").path("structuralOrReleaseChange")).containsAll(
                List.of("broadUnitAndComponent", "riskSelectedE2e", "releaseArtifactAndDownload")));
    }

    @Test void ragPlanSnapshotAndComponentDiagnosticsArePortable() throws Exception {
        JsonNode planSnapshot = policy().path("ragEvaluator").path("planSnapshot");
        assertEquals("qualification-plan.json", planSnapshot.path("fileName").asText());
        assertEquals("qualificationPlan.contentBase64", planSnapshot.path("embeddedField").asText());
        assertEquals("base64-utf8", planSnapshot.path("encoding").asText());
        assertTrue(planSnapshot.path("preservesOriginalHash").asBoolean());
        assertEquals("$report.qualificationPlan.contentBase64", planSnapshot.path("citationPath").asText());

        Path root = GovernanceProject.locateProjectRoot();
        String runner = Files.readString(root.resolve("scripts/run-component-suites.ps1"));
        String snapshotHelper = Files.readString(root.resolve("scripts/AtfQualificationSnapshot.ps1"));
        assertFalse(runner.contains("sourceRoot=$sourceRoot;"), "Provenance must bind by source hash, not machine path");
        assertFalse(runner.contains("stage=$stage;inputCount="), "Receipts must not persist a temporary absolute path");
        assertTrue(runner.contains("ConvertTo-AtfPortableDiagnostic"));
        assertTrue(snapshotHelper.contains("<SOURCE>"));
        assertTrue(snapshotHelper.contains("<STAGE>"));
        assertTrue(snapshotHelper.contains("<WORK>"));
        assertTrue(snapshotHelper.contains("<EVIDENCE>"));
    }

    @Test void releaseGuideExplainsTempQualificationBeforePromotionAndCanonicalReporting() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        boolean romanian = DocumentationContentPolicy.documentationLanguage(root).equals("ro");
        String feedback = Files.readString(root.resolve("docs/feedback/README.md"));
        String qualificationGuide = Files.readString(root.resolve("docs/testing/ATF_ReleaseQualification.md"));
        String evidenceGuide = Files.readString(root.resolve("docs/testing/execution/ATF_ReleaseEvidence.md"));
        String executionGuide = Files.readString(root.resolve("docs/testing/execution/ATF_QualificationExecution.md"));
        String deliveryGuide = Files.readString(root.resolve("docs/platform/ATF_AndroidDelivery.md"));
        String evaluator = Files.readString(root.resolve("atf-tests/tools/evaluate-release-rag.mjs"));
        assertTrue(evaluator.contains("MAIN_README_SURFACE"));
        assertDocumentText(qualificationGuide, romanian,
                "## Candidate lifecycle",
                "## Ciclul candidatului");
        assertTrue(qualificationGuide.contains("READY_FOR_HUMAN_REVIEW"));
        assertDocumentText(qualificationGuide, romanian,
                "Each Gradle selection has its own Extent HTML report",
                "Fiecare selecție Gradle are HTML Extent și receipt proprii");
        assertDocumentText(qualificationGuide, romanian,
                "The evaluator does not inspect the Git index",
                "Evaluatorul nu inspectează indexul Git");
        assertDocumentText(qualificationGuide, romanian,
                "### Evaluator regression tests",
                "### Regresiile evaluatorului");
        assertTrue(qualificationGuide.contains("ReleaseRagProvenanceComponentTest.java"));
        assertTrue(qualificationGuide.contains("ReleaseRagAndroidComponentTest.java"));
        assertTrue(qualificationGuide.contains("ReleaseRagGithubComponentTest.java"));
        assertDocumentText(qualificationGuide, romanian,
                "Temporary JUnit results",
                "JUnit-ul temporar se confruntă cu HTML-ul");
        assertDocumentText(qualificationGuide, romanian,
                "Each executed primary component or E2E selection owns a canonical Extent report and an execution receipt",
                "Fiecare selecție primară de componentă sau E2E executată deține un raport Extent canonic și o recipisă de execuție");
        assertTrue(qualificationGuide.contains("executionReceipt"));
        assertDocumentText(qualificationGuide, romanian,
                "source fingerprint",
                "amprenta sursei");
        assertDocumentText(qualificationGuide, romanian,
                "inline PNG image count",
                "numărul imaginilor PNG inline");
        assertTrue(qualificationGuide.contains("-PlanFile $QualificationPlan"));
        assertTrue(evidenceGuide.contains("`NOT_RUN`"));
        assertDocumentText(evidenceGuide, romanian,
                "never counts as a passing result",
                "`NOT_RUN` nu devine rezultat pozitiv");
        assertTrue(qualificationGuide.contains("`whist-lab-app-bidding`"));
        assertDocumentText(qualificationGuide, romanian,
                "### Promotion, push and public download link",
                "### Promovarea, push-ul și linkul public");
        assertDocumentText(qualificationGuide, romanian,
                "Commit the sources and push the commit",
                "Comite sursele, împinge commit-ul pe `main`");
        assertDocumentText(qualificationGuide, romanian,
                "read the README from the repository",
                "citește README-ul din repository");
        assertDocumentText(qualificationGuide, romanian,
                "For `AUTHENTICATED`",
                "Pentru `AUTHENTICATED`");
        assertDocumentText(qualificationGuide, romanian,
                "Do not retain the token or headers",
                "tokenul și antetele nu se salvează");
        assertDocumentText(qualificationGuide, romanian,
                "read the README again and download from that exact link",
                "repetă citirea README-ului și descărcarea folosind exact acel link");
        assertDocumentText(qualificationGuide, romanian,
                "a GitHub account with access",
                "contul GitHub care are acces");
        assertDocumentText(deliveryGuide, romanian,
                "## Source and evidence commits",
                "## Commit-ul surselor și commit-ul dovezilor");
        assertDocumentText(deliveryGuide, romanian,
                "read the README on GitHub again",
                "recitiți README-ul din GitHub");
        assertDocumentText(deliveryGuide, romanian,
                "download from that exact link again",
                "repetați descărcarea folosind exact acel link");
        assertDocumentText(executionGuide, romanian,
                "## Snapshot and preflight before Maven",
                "## Snapshot și preflight înainte de Maven");
        assertTrue(executionGuide.contains("check-release-artifacts.mjs"));
        assertTrue(evidenceGuide.contains("-PinnedSourceInputs"));
        assertTrue(evidenceGuide.contains("release-inputs.json"));
        assertTrue(executionGuide.contains("## Preflight Android"));
        assertTrue(executionGuide.contains("check-android-release-device.ps1"));
        String nativeRunner = Files.readString(root.resolve("scripts/run-whist-responsive-sanity.ps1")).replace("\r\n", "\n");
        int lease = nativeRunner.indexOf("        $leaseId = New-AtfDeviceLease");
        int preflightCall = nativeRunner.indexOf("check-android-release-device.ps1");
        int staging = nativeRunner.indexOf("    Initialize-SanityStage\n");
        assertTrue(lease >= 0 && lease < preflightCall && preflightCall < staging,
                "Responsive diagnostics must preflight the reserved device before preparing Maven");
        String signedRunner = Files.readString(root.resolve("scripts/run-whist-signed-e2e.ps1"));
        int decide = signedRunner.indexOf("& node $tool plan");
        int compile = signedRunner.indexOf("Invoke-PrivateMaven 'compile.log'");
        int reserve = signedRunner.indexOf("New-AtfDeviceLease $LeasePath");
        int execute = signedRunner.indexOf("'surefire:test'");
        assertTrue(decide >= 0 && decide < compile && compile < reserve && reserve < execute,
                "Signed acceptance must decide reuse and compile before accessing the device");
        assertTrue(executionGuide.contains("android-preflight.json"));
        assertTrue(evidenceGuide.contains("plan-release-tests.mjs"));
        assertTrue(evidenceGuide.contains("requiredE2eGroups"));
        assertTrue(qualificationGuide.contains("--github-retention-file"));
        assertTrue(evaluator.contains("GITHUB_RETENTION"));
        assertTrue(evidenceGuide.contains("schemaVersion: 2"));
        assertTrue(evaluator.contains("DIFF_SCOPE"));
        assertTrue(executionGuide.contains("assemble-release-timeline.mjs"));
        var freshness = policy().path("ragEvaluator").path("evidenceFreshness");
        assertEquals(300, freshness.path("androidPreflightMaxAgeSeconds").asInt());
        assertEquals(900, freshness.path("githubRetentionMaxAgeSeconds").asInt());
        assertEquals(300, freshness.path("githubRotationMaxAgeSeconds").asInt());
        assertDocumentText(evidenceGuide, romanian,
                "## Evidence freshness",
                "## Valabilitatea dovezilor");
        assertTrue(executionGuide.contains("android-preflight-execution.json"));
        int executionPreflight = nativeRunner.indexOf("    Assert-AtfAndroidPreflight");
        assertTrue(executionPreflight > staging && executionPreflight < nativeRunner.indexOf("shell pm path"));
        assertFalse(feedback.contains("RAG-03"));
        assertFalse(feedback.contains("0.14.0"), "Active feedback does not retain findings from a historical release");
        assertTrue(evaluator.contains("READY_FOR_HUMAN_REVIEW"));
    }

    @Test void releaseTimingAndCleanupProofStayWithTheReleaseOwners() throws Exception {
        Path root = GovernanceProject.locateProjectRoot();
        var policy = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(root.resolve("release-tools/config/release-platform-rag-policy.json").toFile()).required("ragEvaluator");
        var timing = policy.required("stageTiming");
        var proof = policy.required("cleanupSourceProof");
        assertEquals(1, timing.required("schemaVersion").asInt());
        assertTrue(timing.required("overlapCountedOnce").asBoolean());
        assertTrue(proof.required("requiresPostpublicationVerdict").asBoolean());
        assertTrue(proof.required("requiresPublishedGitPayload").asBoolean());

        String guide = Files.readString(root.resolve("docs/testing/execution/ATF_QualificationExecution.md"));
        String retention = Files.readString(root.resolve("docs/platform/ATF_ReleaseRetention.md"));
        assertTrue(guide.contains(timing.required("entrypoint").asText()));
        assertTrue(retention.contains(proof.required("entrypoint").asText()));
        assertTrue(retention.contains("cleanupEligible"));
        var rules = policy.path("introducedComponentGroupsByPlatform").path("android");
        assertTrue(java.util.stream.StreamSupport.stream(rules.spliterator(), false)
                .anyMatch(row -> row.path("group").asText().equals("whist-lab-app-rules")
                        && row.path("sinceReleaseVersion").asText().equals("0.21.5")));
    }

    @Test void androidPassCannotSatisfyAnExplicitIosClaim() throws Exception {
        JsonNode policy = policy();
        JsonNode candidate = candidate(List.of("android", "ios"), true, "apk", true, "PASS");
        assertEquals("PASS", platformStatus(candidate, policy, "android"));
        assertEquals("BLOCKED", platformStatus(candidate, policy, "ios"));
        assertEquals("BLOCKED", aggregateStatus(candidate, policy));
    }

    @Test void missingIosReceiptRemainsNotRunAndAbsentIosTargetRemainsNotImplemented() throws Exception {
        JsonNode policy = policy();
        JsonNode missingReceipt = candidate(List.of("ios"), true, "ipa", false, "PASS");
        JsonNode absentTarget = candidate(List.of("ios"), false, "ipa", false, "PASS");
        assertEquals("NOT_RUN", platformStatus(missingReceipt, policy, "ios"));
        assertEquals("NOT_IMPLEMENTED", platformStatus(absentTarget, policy, "ios"));
    }

    @Test void onlyAllDeclaredPlatformsCanReachHumanReviewAndNeverPublished() throws Exception {
        JsonNode policy = policy();
        JsonNode candidate = candidate(List.of("android", "ios"), true, "ipa", true, "PASS");
        assertEquals("READY_FOR_HUMAN_REVIEW", aggregateStatus(candidate, policy));
        assertTrue(strings(policy.path("rules").path("allowedAggregateStatuses")).contains("BLOCKED"));
        assertFalse(strings(policy.path("rules").path("allowedAggregateStatuses")).contains("PUBLISHED"));
        assertFalse(policy.path("rules").path("ragMayExecuteCommands").asBoolean());
        assertFalse(policy.path("rules").path("ragMayBuildOrSign").asBoolean());
        assertFalse(policy.path("rules").path("ragMayPublish").asBoolean());
        assertFalse(policy.path("rules").path("ragMayInferPassFromDocumentation").asBoolean());
    }

    @Test void legacyApkManifestDoesNotClaimIosSupport() throws Exception {
        JsonNode policy = policy();
        var legacy = (com.fasterxml.jackson.databind.node.ObjectNode)
                candidate(List.of("android"), true, "apk", true, "PASS");
        var release = (com.fasterxml.jackson.databind.node.ObjectNode) legacy.path("release");
        release.remove("platforms");
        release.put("artifactKind", "apk");
        assertEquals(List.of("android"), strings(policy.path("rules").path("legacyApkManifestPlatforms")));
        assertEquals("NOT_APPLICABLE", platformStatus(legacy, policy, "ios"));
    }

    @Test void anUnscopedCandidateCannotReachHumanReview() throws Exception {
        JsonNode policy = policy();
        JsonNode candidate = JSON.createObjectNode().set("release", JSON.createObjectNode());
        assertEquals("BLOCKED", aggregateStatus(candidate, policy));
    }

    @Test void catalogManifestAndPublicVersionConflictBlocksHumanReview() throws Exception {
        JsonNode policy = policy();
        var candidate = (com.fasterxml.jackson.databind.node.ObjectNode)
                candidate(List.of("android"), true, "apk", true, "PASS");
        ((com.fasterxml.jackson.databind.node.ObjectNode) candidate.path("release")).put("catalogConsistent", false);
        assertTrue(policy.path("rules").path("catalogMustMatchManifestAndPublicLinks").asBoolean());
        assertEquals("BLOCKED", aggregateStatus(candidate, policy));
    }

    private static JsonNode policy() throws Exception {
        Path file = GovernanceProject.locateProjectRoot().resolve("release-tools/config/release-platform-rag-policy.json");
        return JSON.readTree(Files.readString(file));
    }

    private static List<String> strings(JsonNode node) {
        var result = new ArrayList<String>();
        node.forEach(value -> result.add(value.asText()));
        return List.copyOf(result);
    }

    private static JsonNode candidate(List<String> declared, boolean implemented, String artifactKind,
                                      boolean receiptsPresent, String receiptStatus) {
        var gates = JSON.createObjectNode();
        for (String gate : List.of("iosBridgeComponents", "xcodeSimulator", "iosArtifactIdentity", "signing", "iosDistribution"))
            if (receiptsPresent || gate.equals("iosBridgeComponents")) gates.put(gate, receiptStatus);
        var ios = JSON.createObjectNode().put("implemented", implemented).put("artifactKind", artifactKind);
        ios.set("gates", gates);
        var androidGates = JSON.createObjectNode();
        for (String gate : List.of("androidComponents", "apkBuild", "apkIdentity", "signing", "distributionDownload"))
            androidGates.put(gate, "PASS");
        var android = JSON.createObjectNode().put("implemented", true).put("artifactKind", "apk");
        android.set("gates", androidGates);
        var platformReceipts = JSON.createObjectNode();
        platformReceipts.set("android", android);
        platformReceipts.set("ios", ios);
        var qualification = JSON.createObjectNode();
        qualification.set("platforms", platformReceipts);
        var release = JSON.createObjectNode().put("catalogConsistent", true);
        if (!declared.isEmpty()) {
            var platformList = JSON.createArrayNode();
            declared.forEach(platformList::add);
            release.set("platforms", platformList);
        }
        var candidate = JSON.createObjectNode();
        candidate.set("release", release);
        candidate.set("qualification", qualification);
        var shared = JSON.createObjectNode().put("sourceSnapshot", "PASS").put("gameCoreComponents", "PASS");
        qualification.set("sharedGates", shared);
        return candidate;
    }

    private static List<String> declaredPlatforms(JsonNode candidate, JsonNode policy) {
        JsonNode declared = candidate.path("release").path("platforms");
        if (declared.isArray()) return strings(declared);
        if (strings(policy.path("rules").path("legacyApkManifestPlatforms"))
                .contains(candidate.path("release").path("artifactKind").asText()))
            return strings(policy.path("rules").path("legacyApkManifestPlatforms"));
        return List.of();
    }

    private static String platformStatus(JsonNode candidate, JsonNode policy, String platform) {
        if (!declaredPlatforms(candidate, policy).contains(platform)) return "NOT_APPLICABLE";
        JsonNode contract = policy.path("platforms").path(platform);
        JsonNode receipt = candidate.path("qualification").path("platforms").path(platform);
        if (contract.isMissingNode() || !receipt.path("implemented").asBoolean(false)) return "NOT_IMPLEMENTED";
        if (!strings(contract.path("artifactKinds")).contains(receipt.path("artifactKind").asText())) return "BLOCKED";
        JsonNode shared = candidate.path("qualification").path("sharedGates");
        for (String gate : strings(policy.path("sharedGates"))) {
            String status = shared.path(gate).asText("NOT_RUN");
            if (!strings(policy.path("evidenceStatuses")).contains(status)) return "BLOCKED";
            if (!status.equals("PASS")) return status;
        }
        JsonNode gates = receipt.path("gates");
        for (String gate : strings(contract.path("requiredGates"))) {
            String status = gates.path(gate).asText("NOT_RUN");
            if (!strings(policy.path("evidenceStatuses")).contains(status)) return "BLOCKED";
            if (!status.equals("PASS")) return status;
        }
        return "PASS";
    }

    private static String aggregateStatus(JsonNode candidate, JsonNode policy) {
        if (!candidate.path("release").path("catalogConsistent").asBoolean(false)) return "BLOCKED";
        List<String> platforms = declaredPlatforms(candidate, policy);
        if (platforms.isEmpty()) return "BLOCKED";
        for (String platform : platforms)
            if (!platformStatus(candidate, policy, platform).equals("PASS")) return "BLOCKED";
        return "READY_FOR_HUMAN_REVIEW";
    }

    private static void assertDocumentText(String document, boolean romanian, String english, String translated) {
        String expected = romanian ? translated : english;
        assertTrue(document.contains(expected), "Missing documented contract: " + expected);
    }

}
