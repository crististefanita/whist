# Qualification of local testing infrastructure

## Overview

This register tracks local test infrastructure and component evidence. The [Test Kit contract](../../lib/README.TestKit.md) owns reusable test primitives.

<a id="ops-01-live-release-identity"></a>

## OPS-01 Release identity in the live checkout

Closed. Both live branches and the downloaded 0.30.3 APK agree with the catalog and signed digest. [Download evidence](../../artifacts/0.30.3/reports/distribution-verification.json) · [Recurring verification](../platform/ATF_ReleaseRetention.md)

## Test kit concurrency

[Shared support](../../lib/README.TestKit.md#purpose-and-integration) owns generic primitives and controlled tests. The consumer retains Android-adapter acceptance; transferring code does not qualify concurrency or close that criterion.

## Cost of validating API

The [validation contract](../../atf-validation/README.md#cost-and-limits) owns structural limits and the shared prevalidation/evaluation work budget. Unit tests cover exact boundaries; public-contract components retain paths, policy and evaluation isolation. Parser allocation and Java regex wall-clock limits remain explicitly outside that budget.

## Stability of process verification

### Disposable Android profile readiness

Durable ownership and recovery now belong to the [release qualification contract](../testing/execution/ATF_QualificationExecution.md#disposable-user-recovery). Controlled components qualify interruption and identity checks; native profile acceptance remains separate.

The [mocked ADB component](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidReleasePreflightComponentTest.java) separates fixture readiness from transport verdicts. A controlled production process port verifies order and original causes without sleeps; the bounded launcher probe requires observed fixture entry before attributing a timeout to ADB.

[Test kit](../../lib/README.TestKit.md#purpose-and-integration) · [Validation API](../../atf-validation/README.md) · [Governance](ATF_Governance.md)

## Launcher composition

The [Android action contract](../../atf-test-android/src/test/README.md#action-dispatch-and-ownership) separates hierarchy selection, command execution and caller-owned phases. Controlled components qualify order, durations, cancellation and original causes; native application acceptance remains with the Android register.

## RAG cost rating

| Step | Remaining criterion |
|---|---|
| Android | Measure lease waiting, profile preparation, transport and scenario execution separately. Correlate the active window to attribute interference from another game correctly. [Android acceptance](platform/ATF_Android.md) |
| Reports | Measure evidence collection and handoff separately from execution on the same invocation inventory. [Reporting register](ATF_Reporting.md) |

- **Checkpoints.** Record execution timings in the run dossier. [RAG resume contract](../testing/execution/ATF_QualificationExecution.md#resume-validated-steps)
- **Reuse.** Admit the topology and reader seals. A failed admission selects every ATF collection.
- **Fixture limits.** Source inventory and launcher 3 min · batch 5 min · proof and recovery JVMs or independent Gradle 10 min. Check exit codes, retries and original reports.

<a id="ops-02-component-evidence-continuation"></a>

## OPS-02 Preserve component evidence across continuation

**Closed.** The orchestration review binds the original checkpoint, HTML and provenance to the eight corpus methods. The qualified dossier records the decision for each invocation.

| Observation in 0.30.3 | Evidence |
|---|---|
| Published evidence | 13 collections carried from 0.30.2. The archive retains the checkpoint, report and provenance for each of the six selected collections. [Originals](../../artifacts/0.30.3/reports/component/invocation-originals.json) |
| Recovery | 405 individual results retained. 328 invocations executed, including two prior FAIL. A superseded incomplete draft separately repeated 99 PASS. [Selection](../../artifacts/0.30.3/reports/diagnostics/selection-totals.json) · [Interrupted draft](../../artifacts/0.30.3/reports/diagnostics/superseded-draft.json) |
| Residual scope | The broad orchestration reader selected the corpus fixture for recovery-tool changes. [Reviewed inputs](../../artifacts/0.30.3/reports/diagnostics/handoff-draft-review.json) |

The [corpus invocation review](../testing/execution/ATF_CollectionExecution.md#corpus-invocation-review) binds the eight named methods to executable inputs. An unrelated recovery diff preserves the eight eligible PASS results. An edit to the workload profile selects its one method.

A Reporting JAR or POM change affects every method because each uses the shared audited assertions. A change to the library guide alone leaves all eight eligible for reuse.

[Recovery rules](../testing/execution/ATF_CollectionExecution.md#reviewed-draft-correction) · [Historical investigations](https://github.com/crististefanita/whist/blob/7a9b3cbad790acd135e428d9f04ff19e274fea2e/docs/feedback/ATF_TestInfrastructure.md#ops-02-component-evidence-continuation)

## Executable product documentation

<a id="spec-01"></a>

[Capability evidence](../testing/ATF_TestingGuide.md#capability-evidence) owns the required test levels.

<a id="spec-03"></a>

### SPEC-03 Qualify the published Romanian rules

Closed. The [edition check](../../atf-tests/tools/documentation-editions.mjs) compares the reviewed Romanian guide with the qualified app-help fixture and records both hashes and differing lines.

<a id="spec-04"></a>

### SPEC-04 Bind report verdicts to observed executions

Closed for publication, original execution, timeouts and optional rules-report data. The [Web evidence contract](../testing/execution/ATF_ReleaseEvidence.md#web-verdict-evidence) owns these checks. The native [APK and Chrome comparison](platform/ATF_UiBrowser.md) remains open.

<details>
<summary><strong>Current capability evidence review</strong></summary>

```yaml
testChanges:
  - id: RELEASE-0300-VERSION-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Bind the 0.30.0 versionName and versionCode edit to the signed candidate and published baseline.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: RELEASE-0300-VERSION-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Bind the 0.30.0 versionName and versionCode edit to the signed candidate and published baseline.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: AND-NATIVE-HOME-WINDOW-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Bind signed home selection to an observed locale and preserve the original Android ANR title.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=AndroidUiDriverComponentTest$Waiting -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriver.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyDocument.java
      - atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java
  - id: AND-NATIVE-HOME-WINDOW-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Bind signed home selection to an observed locale and preserve the original Android ANR title.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=AndroidUiDriverComponentTest$Waiting -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriver.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyDocument.java
      - atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java
  - id: OPS02-ACTIVITY-AI-SCOPE-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Preserve independent AI evidence after an Android activity edit while retaining native flows.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#activityReuseAndPinnedDependencyAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - config/atf-component-reader-seals.json
  - id: OPS02-ACTIVITY-AI-SCOPE-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Preserve independent AI evidence after an Android activity edit while retaining native flows.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#activityReuseAndPinnedDependencyAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - config/atf-component-reader-seals.json
  - id: RAG21-PINNED-ADMISSION-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Resolve component dependencies from the pinned candidate during evidence admission.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#activityReuseAndPinnedDependencyAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
  - id: RAG21-PINNED-ADMISSION-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Resolve component dependencies from the pinned candidate during evidence admission.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#activityReuseAndPinnedDependencyAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
  - id: SPEC04-WEB-TIMEOUT-EN
    status: ACTIVE
    base: 78339e7791d572533f55929e64aeee0232cbaa3e
    expires: 2027-01-12
    reason: Preserve the failed browser step and original action deadline evidence.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=BrowserExtentPublicationComponentTest#orderedStepsKeepEachActionBeforeAfterAndAssertionsInTheirOriginalOwner -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-ui-browser/tests/sanity-plan.test.mjs'
    paths:
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/sanity-plan.mjs
      - atf-ui-browser/tests/sanity-plan.test.mjs
      - config/atf-component-reader-seals.json
  - id: SPEC04-WEB-TIMEOUT-RO
    status: ACTIVE
    base: 8d417e59ae46ec60b21467a6cc508f9f1e0f63bf
    expires: 2027-01-12
    reason: Preserve the failed browser step and original action deadline evidence.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=BrowserExtentPublicationComponentTest#orderedStepsKeepEachActionBeforeAfterAndAssertionsInTheirOriginalOwner -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-ui-browser/tests/sanity-plan.test.mjs'
    paths:
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/sanity-plan.mjs
      - atf-ui-browser/tests/sanity-plan.test.mjs
      - config/atf-component-reader-seals.json
  - id: SPEC04-RULE-PROFILE-EN
    status: ACTIVE
    base: 78339e7791d572533f55929e64aeee0232cbaa3e
    expires: 2027-01-12
    reason: Bind the optional rules profile to the original game configuration and measured totals.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=RuleComponentExtentReportTest#publishesTheRecordedRuleProfileAndRejectsAnUnboundTrace -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistModelTest.java
  - id: SPEC04-RULE-PROFILE-RO
    status: ACTIVE
    base: 8d417e59ae46ec60b21467a6cc508f9f1e0f63bf
    expires: 2027-01-12
    reason: Bind the optional rules profile to the original game configuration and measured totals.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=RuleComponentExtentReportTest#publishesTheRecordedRuleProfileAndRejectsAnUnboundTrace -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistModelTest.java
  - id: OPS02-COMPLETED-TEMPLATE-EN
    status: ACTIVE
    base: e8dd51a73d8dd1697e3007dac4b3ecbe65f28b10
    expires: 2027-01-12
    reason: Reuse the sealed children of completed JUnit templates after an interrupted suite.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#interruptedDiscoveryKeepsAllThreePassesFromTheCompletedTemplate -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryFixture.java
      - config/atf-component-reader-seals.json
  - id: OPS02-COMPLETED-TEMPLATE-RO
    status: ACTIVE
    base: 48a854b43c8ba868e20021a976afc01280487fbd
    expires: 2027-01-12
    reason: Reuse the sealed children of completed JUnit templates after an interrupted suite.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#interruptedDiscoveryKeepsAllThreePassesFromTheCompletedTemplate -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryFixture.java
      - config/atf-component-reader-seals.json
  - id: SPEC04-RULE-XML-OUTCOMES-EN
    status: ACTIVE
    base: e8dd51a73d8dd1697e3007dac4b3ecbe65f28b10
    expires: 2027-01-12
    reason: Preserve original JUnit outcomes and reconcile the rules report suite counters.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=RuleComponentExtentReportTest#mixedXmlPreservesSkippedCasesAndRefusesMismatchedTotals -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java
  - id: SPEC04-RULE-XML-OUTCOMES-RO
    status: ACTIVE
    base: 48a854b43c8ba868e20021a976afc01280487fbd
    expires: 2027-01-12
    reason: Preserve original JUnit outcomes and reconcile the rules report suite counters.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=RuleComponentExtentReportTest#mixedXmlPreservesSkippedCasesAndRefusesMismatchedTotals -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java
  - id: SPEC-01-CAPABILITY-EVIDENCE-EN
    status: ACTIVE
    base: d4f7925542458de5f2851417ace89b199a1294b2
    expires: 2027-01-03
    reason: Bind the capability evidence map to the Gradle sources, test levels and collection declarations.
    proof: mvn -o -B -ntp -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
  - id: SPEC-01-CAPABILITY-EVIDENCE-RO
    status: ACTIVE
    base: 32df99b441cf311578eea17a0870d2b5c6f1877d
    expires: 2027-01-03
    reason: Bind the capability evidence map to the Gradle sources, test levels and collection declarations.
    proof: mvn -o -B -ntp -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
  - id: HISTORY-SETTLEMENT-COMPONENT-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Check duplicate or invalid first-hand settlement rows and repeated Romanian history cells in a component fixture before signed-device qualification.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=RecordsFixturesComponentTest#firstHandHistoryRequiresAnUnambiguousSettlementAndOneCellAfterResume -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
  - id: HISTORY-SETTLEMENT-COMPONENT-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Check duplicate or invalid first-hand settlement rows and repeated Romanian history cells in a component fixture before signed-device qualification.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=RecordsFixturesComponentTest#firstHandHistoryRequiresAnUnambiguousSettlementAndOneCellAfterResume -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
  - id: SCOPE-LAUNCHER-CAPABILITY-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Keep the launcher capability probe in component qualification and preserve Android selection for unclassified scripts.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
  - id: SCOPE-LAUNCHER-CAPABILITY-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Keep the launcher capability probe in component qualification and preserve Android selection for unclassified scripts.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
  - id: ANDROID-028-VERSION-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Advance only the APK version literals for 0.28.0 and verify exact reconstruction of the previous Gradle input.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: ANDROID-028-VERSION-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Advance only the APK version literals for 0.28.0 and verify exact reconstruction of the previous Gradle input.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: ATF-DEPENDENCY-READERS-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Seal the observed ATF graph and reader bodies so component reuse retains exactly the admitted consumers.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: ATF-DEPENDENCY-READERS-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Seal the observed ATF graph and reader bodies so component reuse retains exactly the admitted consumers.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: ATF-FIXTURE-DEADLINES-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Bound proof recovery and launcher fixtures on Windows. The former 60-second deadline expired during nested JDK admission.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=StaticProofRecoveryComponentTest,TestChangeBatchRecoveryComponentTest,InvocationRecoveryComponentTest,LauncherSourceInventoryComponentTest,QualificationLauncherComponentTest,CorpusPublicationComponentTest#independentPlayerPreservesEquivalentScoreContextsThroughItsGradleComponent -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/TestChangeBatchRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/SourceInputFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
  - id: ATF-FIXTURE-DEADLINES-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Bound proof recovery and launcher fixtures on Windows. The former 60-second deadline expired during nested JDK admission.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=StaticProofRecoveryComponentTest,TestChangeBatchRecoveryComponentTest,InvocationRecoveryComponentTest,LauncherSourceInventoryComponentTest,QualificationLauncherComponentTest,CorpusPublicationComponentTest#independentPlayerPreservesEquivalentScoreContextsThroughItsGradleComponent -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/TestChangeBatchRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/SourceInputFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
  - id: OPS-02-HANDOFF-EN
    status: ACTIVE
    base: 713341eabb1800f564031d41923e91f29b083ada
    expires: 2027-03-10
    reason: Preserve admitted originals and qualify the exact AI selection independently of document and orchestration work.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest,ReleaseRagPlatformGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/config/release-platform-rag-policy.json
      - scripts/AtfComponentSelection.ps1
      - scripts/run-component-suites.ps1
      - whist-lab-app/ai-lab/build.gradle
      - whist-lab-app/ai-lab/score-artifact.gradle
  - id: RAG-RESUME-RELEASE-EN
    status: ACTIVE
    base: cae48f0066938c380650195c3520ee4801522fa9
    expires: 2027-03-10
    reason: Admit the previous release for absent groups while retaining candidate failures and validate the reviewed Romanian rules against app help.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot+currentDocumentationEditionsRejectUnreviewedProseAndMismatchedRecords,InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/documentation-editions.mjs
      - atf-tests/tools/documentation-editions.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/run-component-suites.ps1
      - whist-lab-app/game-core/build.gradle
  - id: WHIST-029-RULE-INPUTS-EN
    status: ACTIVE
    base: cae48f0066938c380650195c3520ee4801522fa9
    expires: 2027-03-10
    reason: Bind the 0.29.0 release and prove that the rules task diff changes declared test inputs only.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/capability/CapabilityEvidenceRules.java
      - atf-tests/tools/release-test-scope.mjs
      - whist-lab-app/app/build.gradle
  - id: WHIST-029-RULE-INPUTS-RO
    status: ACTIVE
    base: 34b222625d7343c65525736f599ecba3ed32ed30
    expires: 2027-03-10
    reason: Bind the 0.29.0 release and prove that the rules task diff changes declared test inputs only.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/capability/CapabilityEvidenceRules.java
      - atf-tests/tools/release-test-scope.mjs
      - whist-lab-app/app/build.gradle
  - id: RAG-RESUME-RELEASE-RO
    status: ACTIVE
    base: 34b222625d7343c65525736f599ecba3ed32ed30
    expires: 2027-03-10
    reason: Admit the previous release for absent groups while retaining candidate failures and validate the reviewed Romanian rules against app help.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot+currentDocumentationEditionsRejectUnreviewedProseAndMismatchedRecords,InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/documentation-editions.mjs
      - atf-tests/tools/documentation-editions.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/run-component-suites.ps1
      - whist-lab-app/game-core/build.gradle
  - id: OPS-02-HANDOFF-RO
    status: ACTIVE
    base: c04468dae934bf91ad1bd2c7ae4f7e74d12dbcb6
    expires: 2027-03-10
    reason: Preserve admitted originals and qualify the exact AI selection independently of document and orchestration work.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest,ReleaseRagPlatformGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/config/release-platform-rag-policy.json
      - scripts/AtfComponentSelection.ps1
      - scripts/run-component-suites.ps1
      - whist-lab-app/ai-lab/build.gradle
      - whist-lab-app/ai-lab/score-artifact.gradle
```

</details>
