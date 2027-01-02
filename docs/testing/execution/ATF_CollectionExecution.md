# Collection execution and compiler reuse

## Overview

The collection runner owns isolated source preparation, dependency admission, compilation reuse and invocation recovery. The collection index selects purpose and test level; this guide defines execution mechanics.

- [Entry guide](ATF_Collections.md)

## Independent ATF component owners

The [Maven suite catalog](../../../config/atf-test-suites.json) binds each primary selector to a group; the [ATF owner inventory](../../../config/atf-component-collections.json) lists its exact leaf classes. A module is a compilation unit, whereas a group owns an independent execution receipt and canonical Extent report. All selected Maven groups share one preparation and compilation.

| Group | Responsibility |
|---|---|
| `atf-tests` | Source quality, boundaries and suite ownership |
| `atf-tests-documentation` | Editorial governance, current guides and release payload integrity |
| `atf-tests-provenance` | Source attestations, immutable artifact integrity and versions |
| `atf-tests-android` | Mocked Android preflight and presentation contracts |
| `atf-tests-github` | Mocked distribution, publication and download contracts |
| `atf-tests-orchestration` | Launchers, checkpoints and portable execution |
| `atf-tests-reporting` | Captured comparisons, report publication and learning evidence |

- `run-component-suites.ps1 -Groups` accepts these group IDs independently of their shared Maven module. Each executable class has exactly one primary owner. Focused suites remain diagnostic views of declared primary parents; they never add coverage or replace a failed primary receipt.

- `component-evidence-scope.mjs` compares source inventories. With the same owner descriptor, Markdown-only changes select the documentation owner; bilingual game-rule guides also select the rules collection.
- Library-guide changes retain their source-integrity dependency. A changed release inventory invalidates the documentation owner. Shared framework code, selector changes and unknown paths conservatively invalidate their required consumers.

<a id="reporting-qualification"></a>

### Reporting qualification

| Exercised boundary | Level | Qualification evidence |
| --- | --- | --- |
| In-memory values, typed text, entities, fragment order, selection policies and captured configuration | Unit | Preserve each positive and negative JUnit case. |
| Filesystem integration, real rendering, processes, publication or Android | Component | Keep observations that let a reader audit the exercised boundary. |

- The [reporting gate](../../../atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java) runs 98 unit cases and records their JUnit identities in one component invocation. [Single-owner AUTO coverage](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java) verifies ordered assertion groups and both original operands of the failing comparison.
- The [standalone report unit cases](../../../atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportReferencesUnitTest.java) check the seal before reading a file and reject altered original values. The [Reporting component](../../../atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java) accepts the real detached report, refuses a report with an external link and checks the absent detached path.
- The [native result inventory unit cases](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsUnitTest.java) check synthetic Surefire XML, diagnostic inclusion and DOCTYPE refusal. The [combined acceptance publisher](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/CombinedAcceptanceReport.java) still reads the actual module results and publishes the aggregate.
- The [local Reporting comparison](../../../artifacts/qualification/reporting-auto-single-owner-unit-shift.json) passed 27/27 on the published 0.37.0 baseline and 26/26 after moving single-owner AUTO assertions to the unit suite. The two-owner fallback still exercises physical rendering and the exact PNG. The unit suite passed 191/191.
- The structure and shared assets match the [Reporting presentation contract](../reporting/ATF_Presentation.md).
- The compact measurements include the template, locator, index and body pool for each report packed on its own. Each report retains the timing and evidence from its execution.
- Compare canonical HTML and execution receipts using the [retention contract](../../platform/ATF_ReleaseRetention.md). Keep admitted Android captures with their scenarios and compare synthetic report mutations exactly.

| Extent output | Before (B) | After (B) | Change (B) |
|---|---:|---:|---:|
| HTML | 3 134 909 | 3 119 640 | -15 269 |
| Compact store | 2 537 614 | 2 536 102 | -1 512 |

<details>
<summary><strong>Focused Extent comparisons and earlier qualifications</strong></summary>

- Component replay retains the exact inline PNG under its checkpoint title. [Conversion qualification](../../../artifacts/qualification/README.md#reporting-png-conversion)
- The [Earlier native result inventory comparison](../../../artifacts/qualification/reporting-native-results-unit-shift.json) passed 29/29 at the published 0.36.1 baseline and 28/28 after moving one case. The primary unit suite passed 190/190. Both Extent originals restored offline byte for byte.

| Extent output | Before (B) | After (B) | Change (B) |
|---|---:|---:|---:|
| HTML | 3 165 741 | 3 149 986 | -15 755 |
| Compact template | 21 117 | 21 410 | +293 |
| Compact store | 2 540 061 | 2 539 061 | -1 000 |

- The [standalone seal comparison](../../../artifacts/qualification/reporting-standalone-seal-unit-shift.json) passed 29/29 on both sides. Controlled replay replaced the standalone component and unit-gate captures. Both HTML reports were restored offline byte for byte.

| Extent output | Before (B) | After (B) | Change (B) |
|---|---:|---:|---:|
| HTML | 3 163 101 | 3 165 276 | +2 175 |
| Compact template | 21 606 | 21 206 | -400 |
| Compact store | 2 539 583 | 2 539 613 | +30 |

- The [selection unit cases](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java) pin the workload profile and reject duplicate invocations at different source paths. The [Reporting component](../../../atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java) still runs all six child JVM profiles, verifies oracle results and checks real HTML publication and refusal.
- The [Selection profile comparison](../../../artifacts/qualification/reporting-selection-profile-unit-shift.json) passed 29/29 on both sides. Controlled replay replaced the two selection captures and the unit-gate capture. Both HTML reports were restored offline byte for byte.

| Extent output | Before (B) | After (B) |
|---|---:|---:|
| HTML | 3 173 621 | 3 163 273 |
| Compact template | 22 617 | 21 291 |
| Compact store | 2 542 447 | 2 539 274 |

- Unit tests own the [capture budget and step ownership](../../../atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserFlowBudgetUnitTest.java) and [verdict consistency](../../../atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java). The [Reporting component](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) puts two scenarios in one real report. Each keeps its own original PNGs, action order and assertions. The publisher also verifies that an external capture leaves no partial HTML.
- The [Browser scenario ownership comparison](../../../artifacts/qualification/reporting-browser-evidence-owner-shift.json) passed 30/30 before and 29/29 after. The rerun of the heap case used the same inputs and kept the original timeout evidence. Controlled replay kept the common captures and used the joint report capture. Both HTML reports were restored offline byte for byte.

| Extent output | Before (B) | After (B) |
|---|---:|---:|
| HTML | 3 195 780 | 3 173 751 |
| Compact template | 22 193 | 21 779 |
| Compact store | 2 545 140 | 2 541 604 |

- The [Android timing codec unit tests](../../../atf-test-android/src/test/java/atf/android/evidence/timing/AndroidPhaseTimingCodecTest.java) reject missing fields in a declared timing record and mismatched flow, phase or ordinal. The [Reporting component](../../../atf-tests/src/test/java/atf/tests/contracts/AndroidPhaseTraceReplayContractTest.java) replays the original intervals in Extent and fallback HTML. The Extent case also refuses timing assigned to another phase.
- The [Android phase replay comparison](../../../artifacts/qualification/reporting-android-phase-replay-witness.json) passed 31/31 before and 30/30 after. Controlled replay retired the separate refusal invocation and used the updated Extent replay capture. Both HTML reports were restored offline byte for byte.

| Extent output | Before (B) | After (B) |
|---|---:|---:|
| HTML | 3 209 117 | 3 195 975 |
| Compact template | 22 647 | 22 001 |
| Compact store | 2 547 077 | 2 544 950 |

- The [presentation unit tests](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java) check optional context budgets across owners in AUTO, SUMMARY and FULL. The [publication matrix](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java) exercises both HTML renderers in every mode and verifies all comparisons and original PNG bytes.
- The [Game report publication comparison](../../../artifacts/qualification/reporting-game-publication-matrix-shift.json) passed 34/34 before and 31/31 after. The controlled replay removed three renderer combinations and used the four updated publication captures and the new unit-gate evidence. Both HTML reports were restored offline byte for byte.

| Extent output | Before (B) | After (B) |
|---|---:|---:|
| HTML | 3 257 325 | 3 209 305 |
| Compact template | 22 866 | 22 312 |
| Compact store | 2 551 536 | 2 546 740 |

- The [capture admission unit tests](../../../atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java) preserve the title and exact PNG bytes and reject missing, external and invalid captures. The [browser publisher component](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) verifies ordered captures in Extent and confirms that an external capture leaves no partial HTML.
- The [Browser capture preflight comparison](../../../artifacts/qualification/reporting-browser-capture-preflight-shift.json) passed 35/35 before and 34/34 after. The controlled replay kept the unchanged captures and replaced two publication-refusal invocations with one combined preflight. Both HTML reports were restored offline byte for byte.

| Extent output | Before (B) | After (B) |
|---|---:|---:|
| HTML | 3 272 876 | 3 257 422 |
| Compact template | 22 964 | 22 760 |
| Compact store | 2 553 246 | 2 551 372 |

- The [HTML audit unit cases](../../../atf-tests/src/test/java/atf/tests/learning/LearningReportHtmlAuditUnitTest.java) verify a valid report and reject six distinct mutations to comparisons, ownership, context, verdict and timing. The [Reporting component](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) still rejects a checkpoint moved between invocations in a real FULL report.
- The [Learning HTML audit comparison](../../../artifacts/qualification/reporting-learning-html-audit-unit-shift.json) passed 36/36 before and 35/35 after. The controlled replay retired the six-mutation component case and substituted the updated FULL witness and unit gate. Both HTML reports were restored offline byte for byte.

| Extent output | Before (B) | After (B) |
|---|---:|---:|
| HTML | 3 287 749 | 3 273 091 |
| Compact template | 23 368 | 22 245 |
| Compact store | 2 553 999 | 2 552 539 |

- The [unit policy](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java) checks complete failed checkpoint selection in AUTO, SUMMARY and FULL. The [Reporting component](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) verifies the chunked checkpoint, its complete mismatch and refusal after a fragment is removed.
- The [Learning checkpoint comparison](../../../artifacts/qualification/reporting-learning-checkpoint-unit-shift.json) passed 38/38 before and 36/36 after. The controlled replay kept the unchanged captures, used one AUTO report in place of three invocations and updated the unit-gate evidence. Both HTML reports were restored offline byte for byte.

| Extent output | Before (B) | After (B) |
|---|---:|---:|
| HTML | 3 319 357 | 3 287 887 |
| Compact template | 23 282 | 22 914 |
| Compact store | 2 556 774 | 2 553 536 |

- The [PNG conversion unit cases](../../../atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java) check names, exact Base64 and refusal of non-PNG payloads. [Reporting components](../reporting/README.md) keep the Android checkpoint render and observation-only media checks.
- The [PNG conversion comparison](../../../artifacts/qualification/reporting-screenshot-evidence-unit-shift.json) passed 39/39 before and 38/38 after. The controlled replay kept the common captures, omitted the duplicate invocation and used the updated observation-only capture. Extent measured 3 334 189 → 3 320 759 bytes and 2 560 157 → 2 557 941 compact-store bytes. Both stores restored the original HTML byte for byte.

- The [presentation unit tests](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java) check the shared FULL budget across owners. The component matrix still covers both renderers, every detail mode and original PNG bytes.
- The [FULL presentation comparison](../../../artifacts/qualification/reporting-full-presentation-matrix-shift.json) passed 40/40 before and 39/39 after. Replaying the same unaffected captures with the updated unit-gate evidence measured 3 350 763 → 3 334 182 Extent bytes and 2 560 015 → 2 558 521 compact-store bytes. Both stores restored the original HTML byte for byte.

- The five [Web table continuity unit cases](../components/ATF_TableContinuity.md#phase-observation) compare controlled traces. The Web adapter component keeps the before-and-after deposit observations.
- The [Web continuity comparison](../../../artifacts/qualification/reporting-web-continuity-unit-owner.json) passed 41/41 on the reference and 40/40 after the move. With the same captures and only the duplicate invocation omitted, Extent measured 3 379 451 → 3 350 759 bytes and the compact store 2 567 578 → 2 560 473 bytes. Each store restored its original HTML byte for byte.

- The [Web flow budget](../../../artifacts/qualification/reporting-browser-budget-unit-shift.json) has seven unit cases. The publisher component checks the report with four PNG captures and rejects an understated budget before writing HTML.
- The [Web evidence shape comparison](../../../artifacts/qualification/reporting-browser-evidence-shape-unit-shift.json) retained four unit cases. In that run, the component also rejected external or invalid PNGs and a malformed inventory before writing HTML. The historical reference passed 47/47.
- [Web step evidence](../../../artifacts/qualification/reporting-browser-step-unit-shift.json) moves eight input checks to unit tests. The publisher component still verifies ordered states, original PNGs and refusal before writing HTML. The full reporting comparison ran 43 then 42 cases. Extent measured 3 425 749 → 3 408 555 bytes and the compact one-report store 2 583 996 → 2 582 645 bytes. Both stores restore their originals byte for byte.
- [Android phase replay](../../../artifacts/qualification/reporting-phase-replay-unit-shift.json) tests the codec against missing timing fields and mismatched flow, phase or ordinal. Extent and fallback replay the original intervals. Extent also exercises refusal of timing assigned to another phase. Across the full 42→41 reporting comparison, Extent measured 3 392 909 → 3 380 118 bytes.
- The [Comparison values qualification](../../../artifacts/qualification/reporting-comparison-values-unit-shift.json) passed 49/49 on the reference and 48/48 after the move. Unit tests check type classification and lossless decoding. Component tests retain the published comparison for inline JSON, bounded typed JSON and complete long text.

| Focused comparison | Extent reduction | Compact reduction |
| --- | ---: | ---: |
| [Detached review admission](../../../artifacts/qualification/reporting-detached-review-unit-shift.json) | 20,037 B | 516 B |
| [Web table continuity refusals](../../../artifacts/qualification/reporting-table-continuity-unit-shift.json) | 24,693 B | 22,851 B |
| Evidence selection | 62,180 B | 64,743 B |
| Report presentation and value interning | 35,811 B | 34,681 B |
| Receipt admission and heap profiles | 21,341 B | 22,411 B |
| [YAML policy and native totals](../../../artifacts/qualification/reporting-input-unit-shift.json) | 13,725 B | 14,366 B |
| [Strict YAML and selection snapshots](../../../artifacts/qualification/reporting-selection-unit-shift.json) | 30,811 B | 32,785 B |
| [Android timing codec and replay](../../../artifacts/qualification/reporting-timing-unit-shift.json) | 53,315 B | 55,892 B |
| [Required report field groups](../../../artifacts/qualification/reporting-field-groups-unit-shift.json) | 13,564 B | 14,200 B |
| [Standalone report references](../../../artifacts/qualification/reporting-standalone-references-unit-shift.json) | 33,070 B | 35,418 B |
| [Native Surefire XML intake](../../../artifacts/qualification/reporting-native-xml-unit-shift.json) | 12,637 B | 13,276 B |
| [Learning report admission](../../../artifacts/qualification/reporting-learning-admission-unit-shift.json) | 15,072 B | 15,715 B |
| [FULL evidence selection](../../../artifacts/qualification/reporting-full-selection-unit-shift.json) | 24,266 B | 24,197 B |
| [Captured manifest counts](../../../artifacts/qualification/reporting-manifest-denominator-unit-shift.json) | 15,762 B | 17,163 B |
| [Required evidence body budget](../../../artifacts/qualification/reporting-body-budget-unit-shift.json) | 14,734 B | 15,376 B |
| [Shared optional budget](../../../artifacts/qualification/reporting-optional-budget-unit-shift.json) | 13,000 B | 13,641 B |
| [Standalone report intake](../../../artifacts/qualification/reporting-standalone-admission-unit-shift.json) | 15,807 B | 16,666 B |
| [Required values and FULL overflow](../../../artifacts/qualification/reporting-full-overflow-unit-shift.json) | 13,069 B | 12,950 B |
| [Inline and bounded comparison values](../../../artifacts/qualification/reporting-comparison-values-unit-shift.json) | 14,648 B | 15,290 B |
| [Capture fingerprint](../../../artifacts/qualification/reporting-capture-integrity-unit-shift.json) | 13,156 B | 12,822 B |
| [Captured YAML policy](../../../artifacts/qualification/reporting-policy-unit-shift.json) | 14,629 B | 14,343 B |

Each comparison restored its canonical HTML byte for byte. [Report values](../../../artifacts/qualification/reporting-unit-shift.json) · [Receipt admission and heap profiles](../../../artifacts/qualification/reporting-admission-unit-shift.json)

The [heap qualification](../../../artifacts/qualification/reporting-heap-qualification.json) passed 64/64. After moving Android timing checks to the codec, the [primary suite and next unit move](../../../artifacts/qualification/reporting-field-groups-unit-shift.json) passed 60/60 and 59/59 respectively.

The [native XML qualification](../../../artifacts/qualification/reporting-native-xml-unit-shift.json) passed 58/58 on the reference and 57/57 after the move. Unit tests check XML parsing and document-type refusal. The component reads real Surefire files and checks totals and diagnostics.

The [learning report admission qualification](../../../artifacts/qualification/reporting-learning-admission-unit-shift.json) passed 57/57 on the reference and 56/56 after the move. Unit tests check how captured outcomes are combined and reject empty or all-skipped selections. The HTML component preserves SKIP and ERROR evidence, typed values and timing.

The [FULL selection qualification](../../../artifacts/qualification/reporting-full-selection-unit-shift.json) passed 56/56 on the reference and 55/55 after the move. A unit test checks that FULL keeps the ordered receipt list beyond the adaptive thresholds. The HTML component checks the original evidence values and rejects a modified selection scope.

The [captured manifest qualification](../../../artifacts/qualification/reporting-manifest-denominator-unit-shift.json) passed 55/55 on the reference and 54/54 after the move. Unit tests check invocation counts in current and legacy manifests. The component reads real receipts, verifies a complete report and refuses a missing or changed receipt.

The [required evidence body qualification](../../../artifacts/qualification/reporting-body-budget-unit-shift.json) passed 54/54 on the reference and 53/53 after the move. A unit test checks the exact budget boundary. The component verifies HTML from real receipts and refuses to publish when required evidence exceeds the limit.

The [capture integrity qualification](../../../artifacts/qualification/reporting-capture-integrity-unit-shift.json) passed 53/53 on the reference and 52/52 after the move. The unit test verifies that the published source matches the admitted fingerprint. The component composes eight real receipts and rejects a changed receipt during loading and publication.

The [shared optional budget qualification](../../../artifacts/qualification/reporting-optional-budget-unit-shift.json) passed 52/52 on the reference and 51/51 after the move. Unit tests check reservation, refusal, and accounting for captured selection. The Extent component retains the published inventory, omission of an over-budget note, required field order, and the complete final value.

The [standalone report intake qualification](../../../artifacts/qualification/reporting-standalone-admission-unit-shift.json) passed 51/51 on the reference and 50/50 after the move. Unit tests check the original digest and reject changed bytes or external references. The component still admits the real detached file and exercises its refusal paths.

The [FULL overflow qualification](../../../artifacts/qualification/reporting-full-overflow-unit-shift.json) passed 50/50 on the reference and 49/49 after the move. Unit tests check the exact required-value boundary after optional overflow. The component retains incomplete HTML and the original failed comparison.

</details>

#### Browser capture admission

The [capture admission comparison](../../../artifacts/qualification/reporting-browser-capture-admission-shift.json) records 26/26 component cases in the published reference and 25/25 after moving the capture rules into unit tests. Both Extent HTML reports were restored offline byte for byte.

| Reporting owner | Before (B) | After (B) |
|---|---:|---:|
| Extent HTML | 3 119 665 | 3 104 842 |
| Compact store for this owner | 2 535 237 | 2 535 648 |

#### Report publication refusals

The [publication refusal comparison](../../../artifacts/qualification/reporting-publication-refusal-unit-shift.json) records 25/25 component cases before and 24/24 after five deterministic refusals moved to unit tests. The component still checks refusal, preservation of the accepted report and promotion of a verified replacement.

| Reporting owner | Before (B) | After (B) |
|---|---:|---:|
| Extent HTML | 3 104 842 | 3 096 363 |
| Compact store for this owner | 2 535 648 | 2 535 429 |

Both Extent HTML reports were restored offline byte for byte.

#### Single-owner FULL presentation

The [reporting comparison](../../../artifacts/qualification/reporting-full-single-owner-unit-shift.json) records 24/24 component cases before and 23/23 after the move. The unit gate passed 98 cases. The suite retains two-owner FULL in Extent and AUTO and SUMMARY in standalone HTML.

| Reporting owner | Before (B) | After (B) |
|---|---:|---:|
| Extent HTML | 3 070 063 | 3 054 819 |
| Compact store | 2 528 399 | 2 527 074 |

Both reports were restored offline byte for byte.

### Executable dependency selection

The candidate graph selects owners to run and identifies original evidence that can be admitted for reuse.

- The [dependency policy](../../../config/atf-component-dependencies.json) pins providers, executable edges, observer scopes and reader roles.
- The [graph builder](../../../atf-tests/tools/atf-component-dependencies.mjs) follows Java types and imports, Node imports and process inputs, and PowerShell modules and functions. Cycles retain every reachable consumer.
- Declared observer scopes account for repository-wide checks. Generated imports name their producer inputs, and executable reads distinguish live sources from injected fixtures.

```mermaid
flowchart LR
    INPUT[Changed source] -->|queries| GRAPH[Pinned candidate graph]
    GRAPH -->|reachable leaf or observer scope| RUN[Execute affected owners]
    GRAPH -->|no affected dependency| ADMIT[Verify original evidence]
    ADMIT -->|admits verified bytes| REUSE[Reuse unchanged report and receipt]
    GRAPH -->|unknown or unreviewed input| FULL[Execute all ATF owners]
```

<details>
<summary><strong>Legend — dependency decisions</strong></summary>

- A reachable leaf or observer selects its owner. Class and module scope can include more consumers than one execution exercises.
- The planner and admission command use the same pinned candidate graph. Admission identifies it with `--source-root`.
- Missing roots, undeclared providers, unreviewed sources and historical evidence use the conservative path.

</details>

- The [reader-seal inventory](../../../config/atf-component-reader-seals.json) pins reviewed bodies separately from executable topology. Selection follows the changed bodies and their consumers.
- Body seals normalize line endings. Source manifests and original evidence keep exact byte hashes.

| Change or admission boundary | Selection |
|---|---|
| Reviewed body and matching seal, with the same admitted topology | Consumers of changed reader bodies only; metadata observers do not broaden the selection. |
| Several reviewed readers | Union of consumers for every changed reader. |
| Changed topology policy, roots, edges, provider population or reader role | Complete ATF qualification. |
| Missing, stale or foreign seal; unknown consumer; unexplained inventory change | Complete ATF qualification. |
| Historical origin without the separate seal inventory | Conservative admission; never relabel old reports. |

A topology refresh establishes a new admission baseline. Evidence from a different policy remains conservative. Selective reuse resumes for reviewed reader-body changes once both source snapshots share the admitted topology policy.

Dependency fixtures reuse the verified source manifest when it belongs to the staged execution. Standalone runs capture the source inputs directly.

The read-only proposal command captures a fresh source inventory and writes two new files outside the checkout.

```powershell
.\scripts\Get-AtfSourceInputs.ps1 -SourceRoot (Get-Location).Path -AsJson > '<scratch-root>/source-inputs.json'
node .\atf-tests\tools\atf-dependency-cli.mjs '<scratch-root>/source-inputs.json' '<scratch-root>/reader-policy-proposal.json'
```

- Review the declared reader scopes and generated providers before adopting the topology proposal and its sibling `atf-component-reader-seals.json`. Changes to readers or selection need reviewed positive and negative controls.
- The proposal creates candidate policy files for review. Qualification admits the reviewed inputs and original evidence separately.
- The reuse plan records the topology and seal hashes, the changed readers and the dependency chain or observer scope for each selection. Admission requires original receipts, JUnit identities and Extent hashes.
- The [concurrent Maven proof](../../../artifacts/qualification/deka-reader-fixture-repair/README.md#concurrent-reader-selection) links the selection controls to the two complete ownership class runs.

- `prepare-component-reuse.mjs` verifies the original source, release snapshot, root run, JUnit identities and report hashes before copying unchanged bytes. The evaluator requires every new ATF owner whenever the candidate source contains the new descriptor, independently of the claimed release version. Historical sources without that descriptor retain the monolithic contract; their reports cannot be relabeled as partition evidence.

```mermaid
flowchart LR
    DIFF[Source and release diff] -->|classify changes| OWNER[Qualified owner map]
    OWNER -->|Markdown or dossier| DOC[Documentation collection]
    OWNER -->|shared or unknown code| CONSUMERS[Required consumer collections]
    OWNER -->|unchanged inputs| VERIFY[Verify original receipts and hashes]
    VERIFY -->|verified bytes| REUSE[Reuse original Extent bytes]
    DOC -->|new execution| AUDIT[One canonical Extent per owner]
    CONSUMERS -->|new execution| AUDIT
    REUSE -->|original evidence| AUDIT
```

<details>
<summary><strong>Legend: compilation, execution and reuse remain separate</strong></summary>

- One Maven compilation can serve several primary collections.
- A reused receipt retains its original invocation IDs and provenance; it is not a new execution.
- After partitioning, the suite-container prefix changes while the Jupiter leaf IDs and outcomes remain comparable.
- Measure preparation and collection execution separately, and disclose missing or newly added identities when checking parity.

</details>

Governance fixtures resolve the active release through `artifacts/index.json` and use the same publication validator as delivery. A removed historical version or a new owner configuration must not silently change which precondition a negative control proves.


### Exact script inputs

The dependency policy lists both Zero Match scripts under the provenance proof. Other AI tools retain their collection scopes. An absent declared script blocks reuse.

### Reseal the catalog profile

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    PROFILE["Resealed profile"] -->|checks| SEAL["Hash and inventory"]
    SEAL -->|admits| DOC["Documentation"]
    DOC -->|compares| BASE["Published checkpoint"]
    BASE -->|selects| RUN["Affected or FAIL"]
```

<details>
<summary><strong>Legend: selection on reseal</strong></summary>

- An admitted profile binds the hash, schema and current source seal. Its change sends only atf-tests-documentation to invocation selection.
- Unaffected PASS invocations retain their JUnit identity and original capture. An invalid profile or changed policy calls for conservative selection.
- Approved Maven roots allow the same compiler key when the profile lies outside them. The execution inventory retains the complete profile.

</details>

## Maven compiler reuse

Compilation and execution have separate identities. The [compiler inventory](../../../atf-tests/tools/component-compiler-inputs.mjs) omits editorial Markdown, the bilingual review record and admitted test-only Java outside Maven roots. The execution inventory remains complete.

| Boundary | Admission and outcome |
|---|---|
| Compiler key | Non-editorial source inventory, JDK binaries, Maven installation, user settings and supported environment options must match. Unknown external argument overrides disable reuse. |
| Maven scope | [Recipe admission](../../../scripts/AtfCompilerIdentity.ps1) binds the policy and POM bytes, including literal source roots, build-helper additions and profile resources. Only Java inside a declared extra test root, outside every Maven compilation/resource root, may leave the compiler key. |
| Conservative boundary | Shared providers, resources, POMs, binaries, launchers and unknown files remain included. Unsupported plugins, extensions, nested reactors or unresolved roots retain the complete non-editorial key; unbound or indirect recipe files reject admission. |
| Compiled output | [Output admission](../../../scripts/AtfComponentMaven.ps1) verifies classes, resources, dependency JAR/POM bytes, frozen input inventory and classpath destinations. Missing or altered data selects fresh preparation. |
| Workspace pointer | [The shared contract](../../../scripts/AtfComponentWorkspace.ps1) binds schema 2 to the original source/release manifests and catalog context. Legacy schema-1 pointers remain explicit and cannot acquire a modern context or qualify reused test results. |
| Another run | [Borrowing](../../../scripts/AtfComponentMavenReuse.ps1) resolves the original compiler workspace inside the configured external temp root and holds its exclusive lease throughout execution. No repository or class tree is copied. |
| Proof generation | `-CompilerReuseFrom <compiler-run>` may borrow admitted compilation in single-control or batch generation. Fresh generation executes every selected control. A focused `-TestChangeControl` may resume its own admitted `-ResumeFrom` checkpoint on the identical review and compilation; unresolved invocations execute again and original passing comparisons remain sealed. Failed or incomplete execution never promotes a proof. `-ReuseFrom` remains forbidden for proof generation. |
| Execution snapshot | The current source and release snapshots remain mandatory. Reusing compilation does not credit a test; owner selection and original report validation remain independent. |
| Lifetime | References work only while the verified compiler workspace survives. Busy, missing, indirect or foreign workspaces and unsealed compiler receipts trigger fresh compilation; retained reports can still be reused independently. |

- Documentation and admitted Gradle-only test edits can preserve the Maven compiler while the affected owner still executes against its current snapshot. Byte seals and workspace leases remain mandatory; after workspace cleanup, preparation starts again from source.

The runner records compiler identity, cache admission and output sealing as named timing stages. Rejected borrowing records its refusal reason before fresh preparation; a borrowed build retains its original receipt and a hash-bound reference. Current source/catalog context and fresh control execution remain independent of that original compiler context.

<a id="invocation-recovery"></a>

### Recovery within a Maven selection

The [component runner](../../../scripts/run-component-suites.ps1) admits the same source/release snapshot through `-ResumeFrom` before reading invocation checkpoints. Whole passing owners retain their original reports. Within a failed Maven owner, the [recovery contract](../../../atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java) admits exact JUnit IDs, neutral observations and original byte seals before retaining passing invocations.

```mermaid
flowchart LR
    CHECKPOINT[Original JUnit checkpoint] -->|binds| ADMIT[Source and evidence admission]
    ADMIT -->|retains| PASS[Original passing comparisons]
    ADMIT -->|selects known IDs| RETRY[Failed or incomplete IDs]
    ADMIT -->|runtime population open| DISCOVER[Method containers to rediscover]
    DISCOVER -->|registers children| JUNIT[Fresh JUnit outcomes]
    RETRY -->|executes| JUNIT
    PASS -->|supplies| REPORT[Reconciled Extent]
    JUNIT -->|supplies| REPORT
```

<details>
<summary><strong>Legend: execution and republication remain distinct</strong></summary>

- Completed invocations store neutral inputs, evaluated comparisons, original phase timing and diagnostics in immutable capture files.
- An independent JUnit checkpoint seals those bytes after registration and outcome events.
- With a complete checkpoint, only unresolved unique IDs execute. Discovery validates static and nested cases and checks the owners of parameterized identities.
- With an incomplete checkpoint, current discovery admits static PASS captures by exact ID. It also retains a successfully finished method container with at least one recorded child and admitted PASS captures for every child.
- Other method containers rediscover their children. This includes checkpoints without completion markers. The final receipt requires every selected container to finish, all pending IDs to appear and all new IDs to belong to those containers.
- Missing captures, changed source, foreign identities and container failures block admission.
- The [publisher](../../../atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java) republishes admitted original values through Reporting alongside fresh retry outcomes.
- A failed retry remains FAIL; the original report is never edited.
- Canonical Extent remains standalone with complete values and lineage hashes.
- Its companion index describes the accepted result and lists the digests of the original and retry HTML in external staging. A prefix rebuilt after process interruption is labeled as republication.
- Reuse of a recovered passing collection verifies its sealed recovery evidence.
- Compiler, whole-owner and invocation reuse have separate admission rules; fresh testChanges proof generation executes every declared control; focused proof recovery follows the same neutral-capture contract with additional Git, selector and compiler identities.

</details>

[Controlled components](../../../atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java) use child JVMs, independent body counters, actual process interruption and corrupted files. They qualify recovery without Android interaction or pictures.

Historical runs without invocation checkpoints retain whole-selection recovery. Gradle retains its task-level checkpoint protocol; this contract applies to Maven/Jupiter invocations.

### Snapshot and compiler I/O

[Filesystem support](../../../scripts/AtfFileDigest.ps1) reads fresh SHA-256 bytes and uses native directory enumeration; timestamps and file sizes never authorize reuse.

| Boundary | Contract |
|---|---|
| Copy admission | Validate the complete manifest, public-signing boundary and direct paths before creating directories or copying files; reject duplicate destinations. |
| Bounded batch | At most four copy workers recheck each source/destination path at use and independently hash written bytes. Windows uses buffered streams while preserving modification times and attributes; other platforms retain native copy semantics. |
| Fresh validation | Re-inventory staged and live source/release trees after copying and after compilation; additions, deletions, same-metadata changes and indirect paths remain refusals. |
| Selection and release copy | [`AtfComponentSelection.ps1`](../../../scripts/AtfComponentSelection.ps1) validates the requested groups and hashes the suite, Gradle and ownership catalogs before the run directory or source stage is created. Default/all and legacy `atf-tests` selections remain conservative. A group with `releaseSnapshot: true` receives the full release tree; other explicit groups omit its payload copy but keep the complete `release-inputs.json` inventory and source/catalog context. |
| Omitted release payload | The source stage must contain no `artifacts/` directory. The runner still hashes the full live release inventory before and after the run and invokes artifact preflight against it. A selector/catalog hash mismatch, release drift or an omitted-payload stage resumed for a release-owning group is rejected. Older workspace receipts without the selection flag retain the full-copy interpretation. |
| Compiler seal | Sort the same class, resource and dependency records ordinally and hash their exact content; no metadata cache substitutes for a read. |
| Observability | Record selector admission and `snapshot.inventory`, `snapshot.copy`, `snapshot.verify`, `snapshot.artifact-preflight` and `components.post-compile-snapshot` separately. Snapshot child stages overlap their parent duration and must not be added twice. |
| Measurement | Compare identical manifests and compiler seals, disclose first-pass versus warm observations and OS-cache limits, and retain raw timings. A local I/O improvement is distinct from an end-to-end release speed claim. |

Inventory and sealing do not initialize the copy compiler. Batch initialization belongs to the measured copy phase; a copy or preflight failure retains its original cause and blocks qualification.

The [selection component](../../../atf-tests/tools/component-selection.test.mjs) rejects unknown, duplicate and changed selectors before staging. The [snapshot component](../../../atf-tests/tools/snapshot-io.test.mjs) verifies that an unrelated release tree is omitted while its complete live hash inventory and drift refusal remain active. The documentation collection alone declares release-payload ownership; generic RAG controls do not inherit that large copy.

```mermaid
flowchart LR
    SOURCE[Current source snapshot] -->|admit Maven scope| FILTER[Retain compiler dependencies]
    FILTER -->|remove only admitted inputs| KEY[Compiler and tool key]
    KEY -->|verify bytes and acquire lease| CACHE[Original compiled workspace]
    KEY -->|missing or incompatible| BUILD[Fresh Maven preparation]
    CACHE -->|provide verified classes| RUN[Selected test owner]
    BUILD -->|seal output| RUN
    SOURCE -->|supply current execution data| RUN
    RUN -->|capture new assertions| REPORT[Current source-bound Extent]
```

<details>
<summary><strong>Legend: compiler reuse preserves independent execution evidence</strong></summary>

- ReuseFrom can reuse compilation across different execution snapshots.
- ResumeFrom still requires the same complete snapshot and its retained workspace.
- Unsupported environment overrides never borrow cached output; interrupted classpath generation can resume locally from admitted compilation.
- Preparation timing and test execution timing are reported separately.

</details>

### Recovery after scratch cleanup

| Retained input | Recovery boundary |
|---|---|
| Original report and execution receipt | Test evidence may be reused only for unchanged owner inputs and verified original bytes. A missing compiler workspace does not invalidate those reports. |
| Verified compiler workspace | A complete admitted classpath may be borrowed under its lease. An absent classpath preserves compilation only for its owning workspace; a borrower cannot use partial preparation. |
| Dependency cache | Speeds up fresh preparation but cannot supply a test verdict or qualify compiled output. Keep it separate from disposable snapshots. |
| No temporary workspace | Start a new run from the checkout and its explicit release inputs. Missing paths select cold preparation; a stale workspace pointer never authorizes reuse. |

The CLI and component adapter share the [temporary-root policy](../../../atf-tests/tools/qualification-temp-root.mjs). An explicit scratch root still validates every configured OS temporary directory and physical checkout boundary. Local settings, signing identity and learning data are durable inputs, not build output.



<a id="select-invocations-after-a-reviewed-source-repair"></a>

## Select invocations after a reviewed source repair

- Pass `-RepairFrom <attempt> -RepairSourceRoot <previous-pinned-source>` to the component runner. Keep the original suite checkpoint, captures and Extent report.
- The regular whole-collection reuse decision comes first. With `-ResumeFrom`, an existing checkpoint for the same current snapshot takes precedence.

```mermaid
flowchart LR
    OLD["Original capture and manifests"] -->|binds| DIFF["Verify approved diff"]
    DIFF -->|reviewed static PASS| KEEP["Preserve comparison"]
    DIFF -->|failed, dynamic or unreviewed| RUN["Run JUnit identity"]
    DIFF -->|foreign diff or missing seal| SUITE["Run complete selected suite"]
    KEEP -->|publishes| EXTENT["Canonical Extent"]
    RUN -->|adds| EXTENT
    SUITE -->|produces| EXTENT
```

<details>
<summary><strong>Legend — test-level selection</strong></summary>

- The checkpoint and captures establish the original observation.
- The current JUnit discovery verifies the identities used for selection.

</details>

| Decision | Evidence |
| --- | --- |
| `REUSE_PASS` | Same catalog, release inventory and report profile. Exact static test ID, sealed fixture and original passing comparison. |
| `RUN_*` | Failed, aborted or undiscovered case, dynamic identity, or an input dependency outside the reviewed profile. |
| `RUN_ALL` | Missing originals, changed executable source, unknown diff, changed population or unreviewed fixture dependencies. |

The initial profile covers ledger and review metadata plus empty-line-only corrections to the two reviewed launcher files. Live source scans and dynamic cases rerun. RAG checks the sealed `recovery/source-repair.json` against the source, original checkpoint and reconciled invocation IDs.

<a id="reuse-published-documentation-observations"></a>

## Reuse published documentation observations

Published component evidence includes the original checkpoint, captures, execution receipt and Extent report. Restore the original and inherited trees to a fresh external workspace before reviewing their invocations.

```mermaid
flowchart LR
    ORIGINAL["Published invocation evidence"] -->|verify and restore| REVIEW["Reviewed source and catalog"]
    REVIEW -->|unchanged dependencies| CARRY["Carry original PASS"]
    REVIEW -->|affected or failed| RUN["Execute selected JUnit IDs"]
    CARRY -->|adds original comparisons| EXTENT["Canonical Extent"]
    RUN -->|adds fresh outcomes| EXTENT
    EXTENT -->|submits decisions| RAG["Verify decisions in RAG"]
```

<details>
<summary><strong>Legend — Published observations</strong></summary>

- The reviewed profile binds both catalogs, the original checkpoint and report, and the complete candidate source inventory. The profile and bilingual seal are excluded from the source digest to avoid self-reference. Their own hashes remain in the source inventory.
- The profile lists the reviewed fixture owners and methods. A changed observer, a failed invocation or a method outside the review requires execution.
- Supply the restored collection through `-RepairFrom` and the qualified baseline through `-RepairSourceRoot`. For the reviewed catalog, an invalid documentation checkpoint or review stops the repair before JUnit executes.
- The receipt binds the original outcome and any retry to the accepted report. RAG recomputes the decision for each JUnit ID from the sealed review.

</details>

For a compact publication, [restore the published dossier](../../../atf-tests/tools/README.md#published-report-store) to `$CanonicalDossier`, then restore its invocation evidence to `$RepairOrigins`.

```powershell
node atf-tests/tools/invocation-body-store.mjs restore --candidate $CanonicalDossier --output $RepairOrigins
```

The [invocation restorer](../../../atf-tests/tools/invocation-body-store.mjs) verifies hashes and scope before exposing the sealed trees under `originals/` and `inherited/`. For a legacy edition, verify the archive hashes against the published manifest before extracting the same trees.

<a id="review-the-unresolved-methods-before-junit"></a>

### Review the unresolved methods before JUnit

| Input comparison | Route |
| --- | --- |
| Prior PASS, same test declaration and reviewed inputs | Carry the original comparison and capture. |
| A reviewed input was added, removed or changed | Execute the affected method. |
| Prior FAIL or unresolved dependency | Execute the original JUnit ID. |

The [review profile](../../../config/atf-catalog-repair-profile.json) names the method inputs. The comparison includes both the source and release inventories.

A directory selector covers additions and removals. The dossier records the affected paths beside each decision, so the review can finish before JUnit starts.

- Run the [published invocation planner](../../../atf-tests/tools/plan-published-repair.mjs) with current source and catalog inventories, the two restored trees and an external output directory.
- Review each invocation decision before adopting the proposed profile.

- A carried collection keeps its original fingerprints.
- The profile identifies the published tree that owns its checkpoint.
- A Governance Kit transition requires both edition receipts and exact JAR and POM hashes.
- Other library changes block this repair.

<a id="select-invocations-after-a-catalog-navigation-repair"></a>

## Select invocations after a catalog navigation repair

Use the original attempt and its pinned source with the same `-RepairFrom` and `-RepairSourceRoot` options. The launcher compares release inventories when source hashes match. The reviewed scope accepts a missing strategy link added to the active report index and the matching update to its inventory entry.

~~~mermaid
flowchart LR
    OLD["Original checkpoint and catalog"] -->|binds| DIFF["Verify two changed files"]
    DIFF -->|admit fixture PASS| KEEP["Preserved comparisons"]
    DIFF -->|select FAIL and observers| RUN["Fresh JUnit outcomes"]
    DIFF -->|reject unknown changes| FULL["Full documentation suite"]
    KEEP -->|publish| EXTENT["Canonical Extent"]
    RUN -->|publish| EXTENT
    FULL -->|publish| EXTENT
~~~

<details>
<summary><strong>Legend — catalog repair</strong></summary>

- The release index, source, APK identity and remaining payload must match.
- Reviewed fixture parameters keep their exact JUnit IDs. Catalog observers and unresolved cases execute.
- The dossier binds both inventory hashes, the file diff and every JUnit decision.

</details>

| Decision | Review boundary |
| --- | --- |
| `REUSE_PASS` | Reviewed unchanged inputs and a passing capture for that JUnit ID. |
| `RUN_AFFECTED` | The test reads the corrected catalog bytes or navigation. |
| `RUN_UNREVIEWED` | The dependency remains unresolved, such as a live Git review. |
| `RUN_FAIL` | The original outcome failed and its ID executes. |

The [profile](../../../config/atf-catalog-repair-profile.json) records the reviewed source closure and each invocation rule. The receipt carries the exact profile bytes. RAG recomputes the JUnit decisions from the source-bound profile and original outcomes.

A missing capture, foreign file diff or unreviewed source profile selects the full suite. The [qualification flow](ATF_QualificationExecution.md#rag-verdict-recovery) consumes the reconciled receipt.



<a id="corpus-invocation-review"></a>

### Corpus invocation review

| Input diff | Dispatch |
|---|---|
| Independent recovery reader or library guide | Retain eligible corpus PASS results and their original captures. |
| Workload profile | Select the workload method. |
| Shared fixture, launcher, Java declaration or Reporting package | Select the methods that read those inputs. |
| Prior FAIL or missing original | Execute the affected invocation under the existing recovery rules. |

Run the standalone review when the baseline's `originals` seal lists `atf-tests-orchestration`. The published invocation planner also reviews the inherited tree.

```powershell
node atf-tests/tools/corpus-invocation-scope.mjs --published $BaselineVersion `
  (Join-Path $RepairOrigins 'originals') $CandidateSourceInputs $CandidateCatalogInputs
```

Merge `review.rules` into `publishedGroups.atf-tests-orchestration.rules` only when both reviews bind the same candidate and original. Keep `decisions` in the qualification evidence. The [review command](../../../atf-tests/tools/corpus-invocation-scope.mjs) checks the published invocation seal, checkpoint, HTML, provenance and exact JUnit method IDs.

<a id="reviewed-draft-correction"></a>

## Resume after a reviewed test correction

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    PRIOR["Checkpoint + Extent"] -->|binds| SEAL["Inventories and provenance"]
    SEAL -->|checks| DIFF["Method body"]
    DIFF -->|carries| PASS["PASS with unchanged inputs"]
    DIFF -->|executes| RUN["Affected or FAIL"]
```

<details>
<summary><strong>Legend · Correction and recovery</strong></summary>

- The reviewed scope is the body of one parameterless JUnit documentation test. The catalog, libraries and the rest of the declaration stay identical.
- The review names the method, affected readers, inventory seals, checkpoint and original report. PASS captures still have to pass admission. Reader seals use LF for both LF and CRLF files.
- The collection receipt takes priority for published originals. A mismatched digest or an out-of-scope diff stops a declared correction.

</details>

## Readmission after concurrent documentation edits

A final snapshot check can reject an aggregate even when its isolated collections passed. Readmission retains that original `FAIL`; it admits each passing owner separately against the delivered inputs. It never rewrites the aggregate, invocation identities, execution receipts or Extent bytes.

| Boundary | Required evidence and decision |
|---|---|
| Capture | On drift, the runner writes `source-snapshot-check.json` and four observed inventories: staged/live source and staged/live release. The rejected aggregate binds the check by SHA-256; the check binds every observation and both expected inventories. Stable runs do not create these extra files. |
| Original execution | Staged source and both release observations must match the original inventories exactly. Observed differences must be recognized editorial Markdown and must equal the original diagnostics. Resource Markdown, code, unknown paths, inventory errors and incomplete or altered evidence reject readmission. |
| Owner selection | The existing dependency classifier compares the delivered source with the original execution. Changed owners run again; unaffected owners may reuse only passing, hash-verified reports with matching JUnit identities. A failed sibling cannot borrow another owner's result. Game-rule guides and library guides retain their additional consumers. |
| Transport | The reuse plan carries the original rejected aggregate and all bound observations under its original provenance identity. Release payloads declare these files; the RAG evaluator verifies the same contract and exposes `readmission` separately from the original verdict. Missing historical observations cannot be reconstructed from log messages. |

Owner selection always uses the complete delivered diff, including edits made after the original source check.

```mermaid
flowchart LR
    REJECT[Rejected aggregate] -->|verify captured inventories| CHECK[Documentation-only live drift]
    CHECK -->|compare delivered inputs| OWNER[Existing owner selection]
    OWNER -->|changed or failed owner| RUN[Fresh component execution]
    OWNER -->|unchanged passing owner| KEEP[Original Extent and receipt]
    RUN -->|bind current snapshot| FINAL[Final source check]
    KEEP -->|retain original identity| FINAL
```

<details>
<summary><strong>Legend: readmission preserves the rejected execution</strong></summary>

- The observation capture proves what changed at the original boundary.
- Owner selection then determines what the delivered source still needs.
- A new run must pass its own final snapshot check; readmission cannot hide another concurrent edit or qualify a failed collection.

</details>

Use `run-component-suites.ps1 -ReuseFrom <rejected-run> -RunRoot <new-external-run>` with the required `-Groups`, explicit Git review base and configured local tool/cache paths. `-ResumeFrom` remains restricted to identical complete snapshots; documentation edits require a new snapshot. Compiler reuse remains an independent byte-verified decision.

The ownership component test runs the complete documentation selection, including independent receipt reuse and refusal cases. The Maven qualification records the elapsed time and the execution budget for each edition. [Maven documentation reuse qualification](../../../artifacts/qualification/deka-reader-fixture-repair/evidence/maven-documentation-reuse.json)

<a id="launcher-fixtures"></a>

## Launcher fixture cost and diagnostics

The [resource profile](../../../config/launcher-fixture-profile.json) declares the suite heap, serial child execution, stream bounds and suite JVM options. Its default `timeoutMs: 0` lets normal fixture commands run to completion. The timeout control gives its target an explicit deadline.

- [The collection runner](../../../scripts/run-component-suites.ps1) requires the configured API 36 SDK before Maven only for the `atf-tests-android` fixture group. Other Maven groups do not inherit that fixture requirement; application Gradle selections keep their own SDK gate, and the runner restores environment values when the scope ends.

- A multi-attempt launcher fixture prepares its immutable compiler once, then runs each attempt in a separate child. Preparation and attempt timings remain separate, with failure receipts outside the disposable fixture root.
- [Process support](../../../atf-tests/tools/fixture-process.mjs) writes a uniquely named diagnostic receipt before fixture cleanup. The receipt retains the original failure identity, bounded stdout/stderr tails and measured elapsed time.

- A failed child also emits those bounded observations to its parent so an audit does not depend on a temporary path. Configure `WHIST_FIXTURE_DIAGNOSTICS`, `WHIST_EVIDENCE_ROOT` or `WHIST_QUALIFICATION_TEMP_ROOT` outside the checkout; no output may enter source directories.

- For [direct fixture execution](../../../atf-tests/tools/fixture-process.mjs), choose an absolute path outside the checkout and create it before setting `WHIST_FIXTURE_DIAGNOSTICS`. The collection runner prepares its own diagnostics directory.

  ```powershell
  New-Item -ItemType Directory -Force -Path $diagnosticsRoot | Out-Null
  $env:WHIST_FIXTURE_DIAGNOSTICS = $diagnosticsRoot
  ```

- The [real timeout witness](../../../atf-tests/tools/fixture-process.test.mjs) confirms the child wrote both prefixes before interruption and reads the saved streams after the fixture is removed.

- The Java launcher copies bounded combined output into its timeout assertion before fixture cleanup; a missing log adds a capture failure without replacing the timeout identity.

| Level | Responsibility |
|---|---|
| Unit | Pure compiler-input matrices, stream-size boundaries and mocked timeout/exit causes. They have no Extent report. |
| Component | Real process lifecycle, interrupted output retention and actual compiler/proof admission, including every original rejection contract. Comparisons remain in Extent without screenshots. |
| Measurement | Record fresh preparation, reused-compiler and resumed-selection observations separately. A process-start measurement is not a cold Maven compilation benchmark. |

- Launcher-ordering components dispatch the prepared canonical CLI classes through an explicitly controlled compiler port. They retain real entry points, validator requests, exit codes and diagnostics; source-proof, editorial and payload-integrity neighbours are qualified separately.

- The copied tool host includes its pinned runtime configuration. This fixture boundary never changes production preflight or qualifies standalone compilation.

The compiler-input matrix has one unit owner. Real compiler admission has one component owner; removing a duplicate launcher call does not cache a verdict or remove its rejection cases. Compare actual child counts and phase durations under the declared profile; keep results in the external audit rather than historical timing claims in this guide.


<a id="compiler-cost-partitions"></a>

## Compiler cost partitions

Fresh Maven preparation emits diagnostic measurements alongside its existing byte seal. These observations never authorize reuse: current source, toolchain, original receipts, complete output hashes and classpath admission remain mandatory. The measured and ordinary seal have the same identity.

| Observation | Meaning and boundary |
|---|---|
| `compiler-output-cost.json` | Disjoint monotonic ticks for enumeration/metadata, fresh byte hashing, sorting/identity formation and remaining coordination. Their sum equals the measured total. |
| File population | Exact hashed-file count, visited directories and file lengths observed before hashing. Observed lengths are not physical disk-read or allocation measurements. |
| `compiler-receipt-initial-cost.json` | Separate serialization and atomic publication intervals for the initial Maven receipt. |
| `compiler-receipt-classpath-cost.json` | The same partition for a freshly resolved classpath receipt. A reused classpath has no new write observation. |
| Cold/warm admission fixture | `component-maven-reuse.test.mjs` records a fresh complete output seal and a separate warm receipt admission over the same four-file fixture. Equal fingerprints and tamper/missing-class refusals qualify identity; the fixture does not invoke Maven or claim compile-time savings. |
| Admission | Every measurement declares `qualified: false`. A failed measured operation clears its output observation; the cost file cannot replace a source or compiler receipt. |

Only fresh output sealing enables detailed traversal clocks. Reuse still hashes current bytes without collecting per-file measurements. The profile does not narrow compiler inputs, discard outputs, alter report selection or assert a speedup.

```mermaid
flowchart LR
    Outputs[Compiler outputs] -->|enter| Walk[Enumerate and inspect]
    Walk -->|feeds| Hash[Hash fresh bytes]
    Hash -->|feeds| Seal[Sort and form identity]
    Seal -->|records| Receipt[Serialize receipt]
    Receipt -->|commits| Publish[Atomic publication]
    Seal -->|is checked by| Admission[Existing admission rules]
```

<details>
<summary><strong>Legend: measurements and authority</strong></summary>

- Clock intervals explain observed cost; source-bound byte receipts authorize reuse.
- Remaining coordination includes root admission and measurement overhead.
- Component probes reconcile counts and partitions against independent hashes; they do not qualify machine-independent performance or renderer allocation.

</details>


<a id="source-bound-native-digest"></a>

## Source-bound native digest

The seal can reuse the full-stream SHA-256 implementation already initialized for checked copying. It removes repeated PowerShell dispatch and reflection at the per-file boundary; it does not cache file hashes or change the byte-verification algorithm.

| State | Reader and authority |
|---|---|
| Copy initialized by the current source | The initializer publishes a process-local static delegate with the exact C# definition hash. The seal checks the current definition, expected method and single invocation before selecting it. |
| Missing, foreign or stale capability | Keep the original fresh PowerShell SHA-256 path. Hash-only callers never compile native support merely to prepare a seal. |
| File verification | Every selected file is opened and read completely on every seal. Size, timestamp, reader availability and previous measurements never authorize a digest. |
| Paths and errors | Existing direct-path checks, full file population, missing-file and read-error rejection remain active. Both implementations release their streams. |
| Measurement | `hashReader` identifies the selected path in diagnostic cost data; the fingerprint contains only the original sorted relative paths and full digests. |

The process-local descriptor contains code identity and a delegate, not file content or per-file results. It is not a disk cache or a defense against an operator able to replace executing code. Performance comparisons retain warm/cold context, order, every sample and source identity; host-specific timing does not establish a universal release speedup.
