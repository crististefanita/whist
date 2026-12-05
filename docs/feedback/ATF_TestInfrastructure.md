# Qualification of local testing infrastructure

## Overview

The consumer owns API validation, process checks and local adoption; the [ownership register](README.md#common-test-support) routes generic Kit primitives. Module READMEs define implemented contracts; binary-library and native Android acceptance remain separate.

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

The [RAG resume contract](../testing/execution/ATF_QualificationExecution.md#resume-validated-steps) defines checkpoints and snapshot reuse. Concrete execution timelines belong to the external run dossier.

## Executable product documentation

<a id="spec-01"></a>

### SPEC-01 Product capability traceability

The testing guide maps coverage by module. A reader starting with a product capability still has to find the qualifying case and its evidence across several suites. [Testing guide](../testing/ATF_TestingGuide.md)

- Use one short product route in the README that follows public information, a legal card and the visible trick result. Use it to lead into the capability map, then the [information boundary](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/information/BlindPolicyObservationTest.java) and the [game-rule boundary](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/GameRulesBoundaryTest.java). Link to the owning guide for release qualification and detailed dependency maps.
- Add one capability map to the testing guide. Cover setup and variants, bids, play and AutoGame, scoring and history, resume, achievements and final standings. Link each criterion to the lowest test level that can prove it, a stable selector and its evidence index.
- Guard the EN and RO matrix against drift from the Gradle task and collection catalog. Fail when a named selector has no owner or a declared test level is missing from the matrix.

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
