# Qualification of local testing infrastructure

## Overview

The consumer owns API validation, process checks and local adoption; the [ownership register](README.md#common-test-support) routes generic Kit primitives. Module READMEs define implemented contracts; binary-library and native Android acceptance remain separate.

<a id="ops-01-live-release-identity"></a>

## OPS-01 Release identity in the live checkout

**Closed · P1 · 93/100.**

The live checkout and `origin/main` agreed at `0d1b41ec`. The README link, Android build declaration, catalog, and APK badging agreed on `0.27.0` with `versionCode 55`. The artifact preflight passed in live, and the published download matched the dossier SHA-256.

[Verified commit](https://github.com/crististefanita/whist/commit/0d1b41ec53465c6f6be2b137abf67ac942534210) · [Recurring live verification](../platform/ATF_ReleaseRetention.md#synchronisation-of-local-file-with-current-version)

## Test kit concurrency

[Shared support](README.md#common-test-support) owns generic primitives and controlled tests. The consumer retains Android-adapter acceptance; transferring code does not qualify concurrency or close that criterion.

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

**Open · P1 · 94/100 priority.**

The next run can inherit a successful continuation summary while two selected groups lack evidence eligible for reuse. Show the admission result per group at the handoff, before the next operator reads that summary as coverage of the entire selection. [Reuse implementation](../../atf-tests/tools/prepare-component-reuse.mjs) · [Execution contract](../testing/execution/ATF_ReleaseEvidence.md#re-use-of-component-evidence)

| Whist 0.28.0 observation | Consequence |
|---|---|
| The `components-editorial` plan reused 15 groups and 1,338 tests, including both card-table groups. | The reuse path already saves work for groups with matching inputs and admissible originals. |
| The `components-continuation` directory lacked the Documentation and Orchestration originals. The previous `components-repaired` reports had one and ten failures respectively. | Both groups were `INVALID` in the reuse plan. They need passing evidence from a fresh qualification. |
| The `atf-tests` decision identified five affected inputs, including the independent-score test, two recovery tests, a shared source fixture and the reader seals. | The group ran for 11 min 25 s. Attribute this execution to its recorded inputs. |
| The preceding continuation spent 25 min 39 s in its Gradle batch and 11 min 19 s validating the resume. | Measure admission separately from execution when comparing the next continuation. |

Evidence is in the external run under `components-editorial/component-reuse.json`, `components-editorial/timing.json` and `components-continuation/timing.json`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    SUITE["Orchestration suite"] -->|selects| CASE["Independent score test"]
    CASE -->|launches| GRADLE["Gradle · :ai-lab:test"]
    GRADLE -->|produces| REPORT["Original HTML and digest"]
```

<details>
<summary><strong>Legend — Cost inside a suite</strong></summary>

- The test runs one exact AI selector through the real Gradle launcher with `--offline --no-daemon`.
- Its output includes the original HTML. The parent test verifies the child process verdict and records the report identity. [Integration test](../../atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java)

</details>

| Close this item when | Required proof |
|---|---|
| A continuation carries complete group evidence | A paired run retains the original `execution.json`, `component-report.html`, provenance and declared recovery artifacts with the same hashes. The reuse plan records the admitted origin. |
| One missing original has a bounded impact | Remove one receipt in a controlled fixture. The plan reports `INVALID` for that group, names the missing path, and carries the admissible results for independent groups. Preserve earlier failures in the audit. |
| The expensive integration has an explicit scope | Exercise the AI, Gradle launcher and reporting contract through a declared selection. A documentation-only pair with admitted originals starts zero child `:ai-lab:test` invocations. A change to an owning input starts the exact integration selection and emits its original report. |

Evaluate packaging separately. For a versioned JAR/POM or AAR, retain the producer PASS evidence and digest and verify the binary consumed by Whist. Compare cold and reused runs for compilation time, evidence-admission time and the number of child launches. [Existing packaged libraries](../../lib/README.md)

## Executable product documentation

<a id="spec-01"></a>

[Capability evidence](../testing/ATF_TestingGuide.md#capability-evidence).

<a id="spec-03"></a>

### SPEC-03 Execute the published Romanian rules

The help test loads the English guide from the checkout and the Romanian text from a test fixture. A future edit to the Romanian edition can pass qualification while leaving the fixture unchanged. [Help component](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/documentation/HelpMarkdownComponentTest.java)

- Compare the published RO edition from the admitted Git revision with the same rule and app-help contract. Preserve the recorded edition and selector in the evidence.
- Change the published trump rule or the 500-point criterion in a controlled input and assert failure with the fixture unchanged. When release selection touches rule owners, record the affected independent rule or session-model case in the qualified selection.
- Declare the [scoring document](../game/README.md) as an input of the release rules task. Demonstrate that changing its scoring table invalidates a prior Gradle up-to-date result.

<a id="spec-04"></a>

### SPEC-04 Bind report verdicts to observed executions

The Web dossier verifies payload integrity. Its verifier also accepts a missing publication receipt, a missing runtime identity or a substituted publication commit. It can accept `BROWSER_QUALIFIED` with the runtime identity removed. [Dossier verifier](../../atf-tests/tools/web-release-dossier.mjs) · [Web evidence index](../../release/WEB/README.md)

The optional rules report maps skipped XML cases to individual PASS verdicts and still uses a fixed description of the series policy. [Optional rules publisher](../../atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java)

- Require the original execution receipt, source identity, environment and outcome for each qualifying role. Bind those to the report bytes and to the publication being qualified. Distinguish current source, verified publication and reused evidence in the index.
- Add component controls for a missing receipt, a substituted commit and qualification without runtime identity. Preserve the failed in-flight step, its last observed state and the original cause in the audit when an action times out.
- Preserve the original invocation verdict, including SKIP, in the optional rules report. Describe the rules profile taken from the run and prove that mixed PASS and SKIP results reconcile with the suite totals.

<details>
<summary><strong>Current capability evidence review</strong></summary>

```yaml
testChanges:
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
```

</details>
