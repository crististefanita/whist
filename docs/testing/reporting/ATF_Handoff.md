# Handoff and acceptance of Android results

## Overview

The handoff keeps the original execution, its offline republication and the acceptance decision identifiable in the external archive.

## Publication flow

```mermaid
flowchart LR
    INPUT["Explicit descriptor and original evidence"] -->|supplies| CHECK["Verify identities, integrity and effective scope"]
    CHECK -->|evidence or reason for omission| RECORD["Immutable run record"]
    RECORD -->|newer completed attempt| ATTEMPT["Latest attempt"]
    RECORD -->|newer and accepted for the scope| ACCEPTED["Latest accepted result"]
    ATTEMPT -->|feeds| INDEX["Navigation index"]
    ACCEPTED -->|feeds| INDEX
```

<details>
<summary><strong>Legend: publication and acceptance</strong></summary>

- The descriptor binds the native JUnit invocation, application and original HTML. An attempt without HTML records its reason and the evidence available for that outcome.
- The archive orders pointers by completion time and uses the run ID to break ties. An older republication preserves the original completion time.
- A failed or refused attempt can move the attempt pointer. The accepted pointer requires a complete scope, passing checks and a recorded visual review.
- The index provides links to the archived decisions and the latest audited execution.

</details>

## The contract of the descriptor

| Group | Responsibility |
|---|---|
| Identity | Run ID, original source run ID, package, scenario and requested/effective scope. |
| Execution | Original verdict, known start and end, timing basis and limits. |
| Application and sources | Installed APK identity, source snapshot and libraries identified on the classpath. |
| Content | HTML hash, manifest, checkpoints and ownership of actions, observations and comparisons. |
| Review | Scope-specific checks and the audit receipt bound to the exact HTML hash. |

## Identity and time of measurement

| Moment | What the record can attest |
|---|---|
| Original execution | JUnit verdict and duration, observed application identity and captured checkpoints. Mark missing observations explicitly. |
| Report publication | The Android publisher computes a hash and obtains the associated text from the same read. |
| Offline review | A classpath JAR hash obtained now belongs to `sha256AtOfflineReview`. The execution field remains unset when the original capture has no hash. |
| Offline republication | The record preserves the source run and identifies the publication as `OFFLINE_REPUBLICATION`. |

[Offline handoff implementation](../../../atf-test-android/tools/whist_ui_handoff.py)

## External name spaces

| Location | Role |
|---|---|
| `whist-lab/runs/<runId>` | Archived evidence and `metadata.json` for one run record. |
| `whist-lab/scopes/<scope>/latest-attempt.json` | Most recent completed attempt for that scope, including a failed or refused attempt. |
| `whist-lab/scopes/<scope>/latest-accepted.json` | Most recent accepted result for that scope. |
| `public-trace.json` | Optional replay export with player observations and separate post-game oracle data. |
| `indexes` | Generated navigation for the latest audited execution. |

## Operational invariants

- Give the archive root explicitly. Keep staging and generated indexes outside the checkout.
- Import the same run ID again only with identical evidence and metadata. The archive checks both when a record already exists.
- Publish under one lock and replace each pointer file atomically. Keep the requested scope, effective scope and package visible.
- Keep post-game oracle data out of the player API. Keep generated indexes separate from editorial READMEs.

## Compact handoff and exceptions

```mermaid
flowchart LR
    ORIGINAL["Captured evidence and checkpoint owners"] -->|populates| INLINE["Standalone HTML with full values and PNGs"]
    INLINE -->|undergoes| REVIEW["Detached HTML and integrity checks"]
    REVIEW -->|identical embedded copy| REMOVE["Eligible to remove duplicate"]
    REVIEW -->|unique evidence or separate purpose| KEEP["Retain with reason and identity"]
```

<details>
<summary><strong>Legend: what the report must carry</strong></summary>

- Include full verdict inputs, comparisons, observations and available captures under their owning checkpoint.
- Verify identical bytes and offline access from the detached HTML before removing an embedded duplicate.
- Preserve unique annexes from historical runs and diagnostic material with a stated purpose. Keep any outstanding dependency explicit in feedback.
- Use the index and integrity manifest to locate and verify evidence. Keep the required evidence itself in the report.

</details>

| Producer | What goes into the handoff |
|---|---|
| [Android publisher](../../../atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisher.java) | Inline PNGs, manifest and supported captured text, owned by the relevant checkpoint or run. |
| [Migrated component suites](../components/ATF_DisplayComponents.md#families-using-the-same-audit) | Captured inputs and comparisons. Selections without an adapter retain their separate audit scope. |
| [Web publisher](../../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) | Original browser observations and their inline images. An Android comparison requires paired input from the device. |

[Detached audit contract](ATF_Audit.md)

An offline rehearsal evaluated internal references for repeated byte-identical report bodies against their original owners and values. [Detached report reference evidence](../../../artifacts/qualification/report-body-references/README.md)

The detached report probe verifies complete bodies, comparison verdicts and each original PNG opened from its checkpoint. [Checkpoint and detached report evidence](../../../artifacts/qualification/compact-checkpoint/README.md)

To export the optional Extent companion, pass `-Datf.game.report.presentation=compact` to the process running `GameReportSession`. The session keeps the canonical report and writes one standalone HTML at `compact/<canonical SHA-256>/<report filename>` relative to its directory. The Overview lists sizes by category, and each observation retains its complete body. [Production compact qualification](../../../artifacts/qualification/component-compact-report/README.md)

For sealed candidate storage, the compact handoff shares one text body per SHA-256 across the Extent reports in the dossier. RAG restores the canonical HTML before admission. [Compact candidate handoff](../../../release-tools/scripts/README.md#compact-candidate-handoff)

<a id="component-release-recovery"></a>

## Component release recovery

```mermaid
flowchart LR
    ATTEMPTS["Original run and retry in staging"] -->|select accepted invocations| MERGE["Final component report"]
    ATTEMPTS -->|seal checkpoint and digests| RECEIPT["Recovery receipt"]
    MERGE -->|verify exact result| RAG["Release dossier"]
    RECEIPT -->|bind source and decisions| RAG
```

<details>
<summary><strong>Legend — recovery evidence and diagnostics</strong></summary>

- The accepted Extent report and execution receipt identify the complete final result.
- The recovery checkpoint and any source-repair receipt bind the decision for each invocation. The execution receipt records the hashes of any original and retry HTML kept in staging.
- Publish the files declared by the recovery receipt. Keep the working <code>attempts/</code> directory in external staging. [Release retention](../../platform/ATF_ReleaseRetention.md#compact-published-evidence)

</details>

## Reading the recorded results

| Archive | Verified scope | Where to check |
|---|---|---|
| Signed APK | Android receipts identify the build, selected flow, device profile and checkpoint captures. | [Release audit](../../../artifacts/README.md#reading-the-audit) |
| Web table sanity | The browser receipt identifies the renderer, viewport, page scale and captured transitions. | [Web E2E index](../../../artifacts/WEB/e2e/README.md) |
| Optional rules report | The profile comes from the original match configuration and observed totals. The report names the trace and exposes its SHA-256. | [Rules publisher](../../../atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java) |
| Same-device APK and Chrome | The archived Web dossier keeps paired native acceptance open. | [Comparison criteria](../../feedback/ATF_Platform.md#web-adapter-qualification) |

## Execution and limits

| Implementation | Contract and limit |
|---|---|
| [whist_ui_handoff.py](../../../atf-test-android/tools/whist_ui_handoff.py) | Republishes existing evidence offline from an explicit descriptor and archive root. |
| [WhistExtentFeedback](../../../atf-test-android/src/main/java/atf/android/whist/evidence/WhistExtentFeedback.java) | Updates the external navigation index after audit. Acceptance comes from the scope record and its pointer. |
| [Handoff components](../../../atf-test-android/tools/test_whist_ui_handoff.py) | Check immutable imports and the accepted pointer after a later failure or an older republication. |

[Publication architecture](README.md) · [Android contract](ATF_Android.md) · [Report resource qualification](ATF_Presentation.md#consumer-resource-envelope)
