# Contract of publication verification

## Overview

Publication must retain the assessed result and the relationship between invocation, comparison and capture. Verify typed inputs, HTML publication and interactive presentation as separate boundaries.

## Control areas

```mermaid
flowchart LR
    RECEIPT[Original records] -->|composes| INPUT[Consumer data]
    INPUT -->|publish by API| HTML[Standalone HTML]
    RECEIPT -->|define identity| DATA[Data audit]
    DATA -->|compares| HTML
    BROWSER[Interactive revision] -->|check navigation| HTML
```

<details>
<summary><strong>Legend: same content, separate checks</strong></summary>

- The data audit verifies ownership and published values.
- The interactive review checks access to those values, captures and status of the presentation; it does not execute the game again.

</details>

## Invariants

The verified contracts have explicit owners; the audit shall confront them with the data captured:

| Contract | Owning source |
|---|---|
| Invocation, action, comparison and PNG | [Android contract](ATF_Android.md). |
| Population, full values, grouping and rejection | [Presentation policy](ATF_Presentation.md). |
| Original time interval and its dimensions | [Timing contract](ATF_PhaseTiming.md). |
| Provenance, pointer and scoped acceptance | [Results handoff](ATF_Handoff.md). |

For each property, the audit oracle reads the original source and locates the owner exactly in the result. The global finding of a value or hash does not demonstrate proper association.

## Controls and mutations

| Property | Negative control |
|---|---|
| Comparison identity | The transfer of a value or verdict to another owner is denied. |
| Completeness | A missing, reordered or modified fragment does not pass the audit. |
| Capture | The change of payload or PNG reference is detected. |
| Time | The range assigned to another flow or phases is rejected. |
| Semantics of action | False assignment of the driver and confusion of the display with successful UI interaction are denied. |
| Navigation | Values and images shall be accessible after opening, closing and changing the owner. |
| Population | A JUnit invocation removed from HTML or assigned to another parameterized case is detected; equality of single totals is insufficient. |

The implementation of the verification shall be linked to the contract exercised:

- [LearningReportHtmlAudit](../../../atf-tests/src/main/java/atf/tests/learning/LearningReportHtmlAudit.java) confronts the data and purpose of HTML with selected records.
- [LearningRunReportContractTest](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) checks the publication and deliberate data mutations.
- [Android PNG conversion](../../../atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java) verifies the filename and exact bytes. [Observation-only media replay](../../../atf-tests/src/test/java/atf/tests/contracts/LegacyUiMediaReportContractTest.java) verifies inline publication and checkpoint ownership.

## Qualification of a producer

An illustrated browser E2E follows one readable viewport and a coherent game flow. Component tests own combinations of viewport, text scale, language and seat count.

| Record | Required contract |
|---|---|
| Step | Preserve the action or observation, original before/after states, individual expected/observed comparisons and evaluated verdicts; final extrema do not replace per-deposit checks. |
| Ownership | Distinguish actual driver commands from observations of AI play. |
| Geometry | Compare frames, fitted rows, private-hand reservation and deposited cards independently; a committed human removal may intentionally recenter its fan. |
| Time | Keep the original observation interval separately from the publisher's execution time. |
| Captures | Retain original pixel dimensions and producing step, including references to byte-identical PNGs interned inside the same HTML; Overview stays standard. |

The [publisher components](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) exercise ordered steps, before/after ownership, inline images, explicit assertion rows and rejection before publication. Empty or missing assertions, absent original states, duplicate IDs and contradictory step/case outcomes cannot produce an accepted HTML report. Aggregate historical inputs are labelled as summaries rather than being retroactively presented as recorded journeys.

Each producer shall qualify for API area actually used. Qualification of one publisher does not qualify another adapter or its interactive review.

1. Identify the entry, native invocation, sources, libraries and owner of each capture.
2. Inspect all original comparisons, including the last row and group continuations; full values and verdicts remain associated with the same claim.
3. Inject gaps, wrong owners, impossible intervals and altered references; publication or audit must refuse corrupt data.
4. Check separately navigation, folding sections, images and return with the context kept on the HTML identified by hash.
5. Keep executed levels and limitations in the external audit; [handing over results](ATF_Handoff.md) decides the acceptance of the purpose.

### Governed producer inventory

[Producer inventory](../../../config/report-producers.json) identifies every direct Extent or fallback renderer constructor in governed Java sources. [Inventory components](../../../atf-tests/src/test/java/atf/tests/governance/source/reporting/ReportProducerInventoryComponentTest.java) parse syntax, reconcile the exact population and verify declared qualification methods. New, duplicate, stale or unqualified emitters fail the gate; synthetic test renderers are explicitly classified as fixtures.

| Boundary | Qualification and rejection contract |
|---|---|
| Shared Jupiter producer | [Real execution controls](../../../atf-test-android/src/test/java/atf/android/component/AndroidComponentReportContractTest.java) cover PASS, assertion failure, execution error, aborted execution, missing body assertions and distinct parameter invocations through Extent and fallback. Full original values and causes remain in HTML. |
| Gradle bridge | [Bridge components](../../../whist-lab-app/test-audit/src/test/java/atf/gradle/audit/GradleAuditBridgeComponentTest.java) reconcile independent JUnit identities with HTML and reject missing adapters, lost invocations, removed comparisons and duplicate receipts. |
| Game report decorator | [Publication components](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java) retain each owner's full comparisons, final failure and mandatory body under every declared detail policy and renderer. |
| Android trace publisher | [Trace components](../../../atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java) retain original actions, observations, comparisons and failure causes; required image and input omissions are refused. |
| Browser publisher | [Browser components](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) retain ordered before/after states, comparisons and image owners; malformed or contradictory input is rejected before creating HTML. |
| Legacy XML aggregate | The compatibility entry refuses qualification: counts cannot reconstruct original component comparisons. Use canonical suite HTML and captured traces. |

| Outcome or identity | Preservation rule |
|---|---|
| Execution error | Keep a failed execution with its original exception; do not convert it into a passing expected refusal. |
| Abort | Retain SKIP. |
| Controlled refusal | Pass only when the expected rejection is itself compared and captured. |
| Parameters | Keep independent invocation identities even when display values repeat. |

Qualification requires useful comparisons: a Boolean or exception type needs an invariant caption when the values alone do not explain the property. Source locations support traceability but do not replace the meaning. A component without captured body assertions is unqualified; independent JUnit/HTML reconciliation rejects an invocation omitted entirely by its adapter.

Inventory qualification does not certify browser interactivity, native pixels, large-suite heap cost or historical reports. Those acceptance boundaries remain explicit and keep their original evidence.

## Aggregation of components on live source

[Component launcher](../../../scripts/run-component-suites.ps1) runs primary component selections from the [Maven catalog](../../../config/atf-test-suites.json), the declared Gradle collections of the application and the distinct selection of the common UI library. Maven compilation and its isolated cache belong to external staging; each Gradle module and selection produces its own HTML Extent with distinct invocations, assessed comparisons and source provenance. Gradle reports are not concatenated into a synthetic report.

```mermaid
flowchart LR
    SOURCE[Frozen sources] -->|compile| SUITE[Primary suite]
    SUITE -->|execute| JUNIT[JUnit inventory]
    SUITE -->|capture| AUDIT[Input and Comparison]
    AUDIT -->|publishes| HTML[Aggregated HTML]
    JUNIT -->|reconciles identities and results with| HTML
```

<details>
<summary><strong>Legend: New execution and original capture</strong></summary>

- JUnit receipt is independent of the receipt published in HTML.
- [Comparison](../../../atf-tests/src/main/java/atf/tests/reporting/aggregate/ComponentReportCoverage.java) refuses missing, additional or duplicate identities and different verdicts; equal totals are not sufficient.
- Each primary component owner has canonical HTML, its own receipt and the shared source inventory.
- The source-component receipt declares separately `apkQualification`; association with APK requires candidate qualification.
- [Active version index](../../../artifacts/README.md) keeps the reports and the identities concrete.

</details>

| Boundary | Contract |
|---|---|
| Capture | Audited assertions retain JUnit's evaluated outcome, original phases and failure causes. A component without audited comparisons in its body fails explicitly. |
| Adaptor | Explicit records by method, class or external class `@Nested` shall be given priority. The launcher complements the lack of adaptor, and independent JUnit launches retain their context and population. |
| Publication | A common owner per suite; the controlled name combines method and invocation ordinal, and the original JUnit display name remains a full textual input. Receipts keep parameterized invocation IDs, outcomes and comparison counts; long bodies are reconstructed from ordered parts. |
| HTML qualification | The expected profile comes from the capture, independent of the published file. Visible labels are compared using HTML whitespace normalization; published labels, original values and bodies remain preserved. |
| Provenance | HTML retains the source fingerprint, configuration and inventory size; the manifest hash identifies the source snapshot. Original comparisons and inputs remain inside HTML rather than external XML copies. |
| Body part size | `InputPartCharacters` sets the aggregate's complete body-part size while preserving assertion previews and evaluated values. Larger parts reduce repeated markup; they cannot remove text or change the tested component's semantic budget. |
| Scope | The execution qualifies the source and suite of Maven and Gradle as declared. Do not qualify an APK and do not execute Android interactions; E2E remains separate selection. |

From the project root, with JDK, Android SDK 36 and the Maven/Gradle caches prepared:

```powershell
.\scripts\run-component-suites.ps1 -JavaHome '<cale-JDK>' -MavenCache '<cache-Maven>'
```

The results remain external. Selective copying in the delivery dossier explicitly retains the source scope, distinct from the APK qualification; the final verification confronts the detached HTML prior to the removal of any original evidence.

### Inventory integrity

[Shared inventory](../../../scripts/Get-AtfSourceInputs.ps1) feeds component launchers and governance. The generated directories shall be excluded at project boundaries and the modules declared; the delivery dossier shall be excluded only at the root of the project. The name of a package does not justify the omission of the source: segments such as `release`, `target` and `build` remain inventoried in source trees, including the configured and additional roots of the Maven policy.

The manifest also includes files without extension, such as extension records. Uninventoried indirect paths are denied. [Inventory controls](../../../atf-tests/src/test/java/atf/tests/governance/support/LauncherSourceInventoryComponentTest.java) confronts the declared Java population and detect additions, deletions and changes.

Correcting the inventory produces a new identity; it does not rewrite the fingerprint of a historical execution.

[Staging copy](../../../scripts/Copy-AtfSourceInputs.ps1) uses the captured manifest itself without a second list of exclusions after the directory name. The hash of each copy must coincide with the entry; a change before compilation shall be refused.

## Reading a report

[Bridge Gradle](../components/ATF_GradleComponents.md) applies the same contracts to JUnit 4, with the original parameterized invocation identity and context captured prior to comparison. The publication intent is metadata from execution and is checked separately from HTML; a profile without HTTP does not invent transport. The XMLs remain only temporary oracle for migrated selections.

The dossier's README shall first indicate the canonical report, the purpose and the identity verified. HTML maintains the data required for the verdict; the README guides the reader and explains the selection, overlaps and supporting evidence justified.

| Order | What to inspect |
|---|---|
| Context | Type of verification, sources and libraries, profile and, for Android, actual APK/device. The timing of the publication is distinguished from the execution. |
| Invocation | The chosen class, method and parameters; the setup or restoration occurs only if they have occurred and are delimited by the body. |
| Component | Full input and `Component assertions` from the evaluation phase: invariant name, independent expected value, actual value and verdict. |
| Android | The dispatched action, fresh observation, comparison and PNG of the same state. ADB command acceptance and successful application transition have separate evidence. |
| Failed | The primary cause, past comparisons and secondary cleaning errors; FAIL retains access to the original owner. |
| Closure | The population executed / published, the cases omitted and the limits of the revision; the duration of the scenarios is not confused with the total time of the suite. |

- **Meaning:** when a Boolean, number or exception type does not explain the property, the comparison needs a caption naming the object and invariant. Source locations support traceability without replacing that explanation.
- **Expected refusal:** `assertThrows` passes only when the operation rejects the specified input. A deliberately failing invocation remains FAIL even when the publisher's acceptance test expects that failure.
- **Environment:** the instrument inspecting HTML is the report auditor. Using Playwright for this revision does not transform Android interaction into Playwright automation.

## Minimum interactive revision

1. Record the final HTML hash and copy only that file into an empty directory; block external resources and identify the browser.
2. Start from the initial status of the report and choose a representative owner; for a large tree, open the required branch.
3. Check the opening and closure of the group of assertions, access to the last comparison and the independence of the neighbor; add Enter/Space and focus when the change affects these controls.
4. Open the full input, including values over preview and text that looks like HTML; it remains safe text, under the correct invocation.
5. When a capture is present, open the full PNG and return to the same branch. Preserve its aspect ratio, original dimensions and owning context.
6. Record the owners and checked controls, verdict and limits. Qualify Extent and fallback separately when the change affects both surfaces.

The review shall cover the branches declared. The reduction to a representative sample requires the same presentation implementation; a new branch, failure or access problem receives its own sample.

## Detached handoff admission

[StandaloneReportContract](../../../atf-tests/src/main/java/atf/tests/reporting/autonomy/StandaloneReportContract.java) verifies the detached file against the original qualified SHA-256 and rejects external audit resources, XML attachments and unresolved inline captures. Recomputing the hash of a modified report cannot authorize an external dependency. Altered values or reassigned owners invalidate the original seal.

[The offline reader](../../../atf-ui-browser/tests/review-detached-reports.mjs) consumes a manifest covering every primary producer in [the inventory](../../../config/report-producers.json). It copies only HTML, blocks network access and checks the standard `Overview`, original owner, last comparison, full final body, inline image and return to the same owner. The reader records its own review outcome without changing the producer's PASS, FAIL, error or abort.

[The detached review unit](../../../atf-tests/src/test/java/atf/tests/reporting/autonomy/DetachedReviewUnitTest.java) verifies the primary producer inventory, report identity and mandatory observations with three Node cases.

- **Execution:** a new external directory, explicit browser, Java executable and qualified classpath; UTF-8 at the Java/Node boundary.
- **Separate evidence:** supporting logs or signature receipts require a declared purpose and cannot substitute values required for the HTML audit.
- **History:** immutable reports retain unique material not yet qualified for removal.

## Limits

Passing structural checks alone does not prove readability or interactive navigation. Publication verification does not certify a new Android execution or an AI policy's playing strength.

[Presentation policy](ATF_Presentation.md) · [Android contract](ATF_Android.md) · [Reporting architecture](README.md)

## Report interface and evidence ownership

### Verified component publication

`ComponentReportPublication` owns the consumer transaction. Rendering and Reporting finalization write a private candidate; the authored scenario profile and mandatory values are verified before atomic promotion. A failed render, inspection, size guard or changed candidate preserves the previous canonical HTML.

Process failure has a separate acceptance boundary. [Consumer recovery evidence with the pinned Extent renderer](../../../artifacts/qualification/report-consumer-recovery/README.md#consumer-recovery)

| Boundary | Component obligation |
|---|---|
| Resource limit | Isolated JVMs use a declared small heap, actual allocation exhaustion and abrupt VM termination in rendering and verification. |
| Durable stage | Persist the last started phase before work; absent cleanup leaves an incomplete receipt rather than success. |
| Original outcomes | Keep prior canonical bytes and original JUnit authoritative after failure. |
| Recovery | A fresh process completes inspection and promotion before its candidate becomes canonical. |
| Qualification limit | Controlled render operations qualify the transaction protocol, not generic-renderer allocation or operating-system crash recovery. |

```mermaid
flowchart LR
    CAPTURE["Original invocation captures"] -->|render| PRIVATE["Private HTML"]
    PRIVATE -->|inspect original intent| VERIFY["Profile and byte seal"]
    VERIFY -->|accept| FINAL["Canonical HTML"]
    PRIVATE -->|reject| DIAG["Stage receipt and available candidate"]
```

<details>
<summary><strong>Legend: test outcome and publication outcome</strong></summary>

- Publication never rewrites JUnit results or converts a failed comparison into PASS.
- The capture journal and original JUnit receipt remain independent of HTML promotion.
- A retained candidate is diagnostic evidence, not a qualified canonical report.

</details>

| Receipt stage | Meaning |
|---|---|
| `RENDER_AND_FINALIZE` | The pinned Reporting session renders and injects navigation internally; the consumer cannot measure these two operations independently. |
| `VERIFY` | Check artifact size, authored inventory and unchanged bytes. Consumer seals stream the file; they do not materialize another full HTML string. |
| `PROMOTE` | Use the shared atomic publication coordinator after verification. |

- The [heap profile](../../../config/report-heap-profile.json) declares a baseline and independent comparison-volume, body-volume, failure-density and capture-volume variants under the same child heap, timeout and artifact guard. Isolated children verify every failed comparison, complete values across body parts and repeated inline PNG payloads. These fixtures do not count as additional JUnit invocations or product screenshots.
- The verifier reads decoded PRE text in a stream, including values split between disclosures. The child heap ceiling and deadline apply to all six rendering profiles. [Qualification receipt](../../../artifacts/qualification/reporting-heap-qualification.json)

- The producer splits required text using the same body limit passed to the renderer. Fragment labels alone cannot prove complete values: an independent streaming oracle checks every original owner and suffix across fragments, and rejects preview truncation even when the inventory still matches.

- Receipts retain elapsed time, heap usage before/after each stage and cumulative memory-pool peak upper bounds. A cumulative upper bound is not an isolated phase peak. Failure diagnostics retain the original exception type and stage; a hard process failure leaves the last started stage for the owning runner.

- The default artifact guard is 64 MiB and `atf.component.report-max-bytes` configures it. A byte limit is not a universal heap guarantee: DOM shape, body volume and captures remain separate input dimensions. Separate rendering/navigation peaks and generic library copy reduction require the Reporting owner; increasing heap alone does not qualify them.

- The Extent `Overview` keeps the standard `Reporting` dashboard. Consumer publishers must not inject screenshot galleries, game controls or custom sections into that view.

- Attach captured PNGs inline to their original scenario and phase through the public UI evidence API. Observation-only frames do not manufacture assertions or a new game result.

- Comparison previews keep the standard 240-character limit; original input bodies remain complete inside the case disclosures, with body-display truncation disabled for this publisher.

- Report narration is English: suite names, phases, evidence labels and diagnostic explanations. Original application text, localized RO/EN captures and measured values remain unchanged. Each capture retains its title and case owner; all selected comparisons and the original outcome remain available in the standalone HTML.

- Publisher components check the standard `Overview`, English narration, the first and final case, multiple frames, complete long values and failed outcomes. Missing, external or invalid images must be rejected before a report is created. Existing sealed release evidence remains immutable; republication records the original evidence identity and the publisher revision separately.
