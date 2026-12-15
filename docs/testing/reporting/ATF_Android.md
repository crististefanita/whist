# Android and component reporting contract

## Overview

Publication provides a standalone presentation of the declared scope, original inputs and evaluated outcomes. The consumer owns domain semantics and typed records; the common library renders them through its public API.

## Responsibilities

```mermaid
flowchart LR
    ACTION["Action"] -->|produces| OBS["Observation"]
    OBS -->|supplies actual value| ASSERT["Evaluated comparison"]
    ORACLE["Independent expectation"] -->|supplies expected value| ASSERT
    ACTION -->|belongs to| CHECK["Checkpoint"]
    ASSERT -->|belongs to| CHECK
    IMAGE["Original PNG"] -->|belongs to| CHECK
    CHECK -->|publishes through the API| HTML["Standalone HTML"]
```

<details>
<summary><strong>Legend: data ownership</strong></summary>

- The action, observation, comparison and capture are distinct facts associated with the same claim and status.
- The renderer presents the evaluated outcome without rerunning the oracle or inferring success from a picture.

</details>

| Owner | Contract |
|---|---|
| Consumer | Capture, state extraction, independent oracle, rules, selection and composition. |
| Library | Neutral types, tables, disclosure, timing and image viewer. |
| Acceptor | Integrity, ownership, completeness and interactive verification of the declared scope. |

## Invocations and phases

| Level | Required content |
|---|---|
| Invocation | Actual class identity, method and parameters with effective profile. |
| Setup | Evaluated inputs and preconditions; setup does not replace assertions in the test body. |
| Body | Before state, input, after state, independent expected value, actual value and verdict. |
| Teardown | Actual cleaning and secondary cause without replacement of initial error. |
| Population | Cases, games, pairs, moves and comparisons delimited as distinct units. |

- Each executed invocation must be identifiable, including parameterized invocations of the same name.
- The set, context or aggregated statistics shall not generate fictitious PASS invocations.
- PASS, FAIL, ERROR and SKIP results are kept distinct.
- The partial capture at failure shall retain the last safe context and original cause.
- A JUnit outcome without captured comparisons cannot be repaired by inventing assertions in a later narrative.

## Action, observation and result

| Record | What it preserves |
|---|---|
| Action | The operation dispatched, semantic target, wait, observation, duration and outcome. |
| Observation | State seen through the relevant interface. ADB supplies the Android capture and UI Automator supplies the hierarchy. `OBSERVE` records state without sending input. |
| Comparison | `ASSERTION`, `EXPECTED`, `ACTUAL` and `RESULT` for one evaluated assertion. An accepted command and a correct state transition have separate criteria. |
| Report audit | The browser inspects the generated HTML. Detailed comparisons stay with the original HTTP, SQL, component or UI case. |

<a id="checkpoint-transaction"></a>

### Checkpoint transaction

```mermaid
flowchart LR
    PENDING["Pending actions and comparisons"] -->|validates| ADMIT{"Checkpoint accepted?"}
    ADMIT -->|keeps previous state on rejection| RETRY["Pending actions for retry"]
    ADMIT -->|stages accepted checkpoint| STORE{"Journal replaced?"}
    STORE -->|restores pending ownership on failure| RETRY
    STORE -->|commits ownership on success| SEALED["Recorded checkpoint"]
    SEALED -->|retains original comparisons| REPORT["Standalone HTML"]
```

<details>
<summary><strong>Legend: checkpoint ownership and recovery</strong></summary>

- The coordinator validates phase and action ownership before staging the checkpoint.
- The journal handles serialization and file replacement. A write failure before replacement restores pending actions without duplicate registration.
- A timing failure after replacement preserves committed evidence and the original diagnostic.
- Replay carries the original actions, comparisons and failures into the manifest and the HTML.

</details>

- **Assertion preview.** The trace captures Reporting settings once. Admission and publication apply the same bound to expected and actual values. A rejection includes the assertion name, field, limit and measured UTF-16 length, before the journal or action ownership changes.
- **Complete diagnostics.** Keep full observations in their original bodies. Legacy replay preserves the original comparisons and uses the effective publication policy.
- **Offline coverage.** Units check format, statuses and Unicode fields without Extent. Components check refusal, interrupted writing, retry and publication without a device.

[Coordinator](../../../atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowTrace.java) · [Journal](../../../atf-test-android/src/test/java/atf/android/e2e/support/journal/AndroidUiFlowJournal.java)

### Full bodies and display budget

Preview of the assertions and the body ceiling are independent settings. [EvidenceTextParts](../../../atf-test-android/src/main/java/atf/android/evidence/text/EvidenceTextParts.java) divides the text already written into consecutive parts that respect the actual budget without separating a unicode pair.

- Each body must retain its source owner, hash and order `part i/N`; the concatenation of the parts shall fully reconstruct the admitted source text.
- The division does not increase the ceiling or reassess the comparisons. A character that does not fit into the budget produces explicit refusal without silent truncation.
- The same mechanism publishes component inputs, whole expected/actual and Android text annexes; tests include the tail of a hierarchy larger than the ceiling.

### Republishing without Android interaction

[CapturedAndroidFlow](../../../atf-test-android/src/test/java/atf/android/e2e/support/replay/CapturedAndroidFlow.java) reads the existing manifest through the read-only publication contract. It keeps comparisons, verdicts, checkpoints and original intervals; it refuses unknown verdicts, artifacts outside the owning directory and times attributed to another stream.

The publication shall be labelled `offline-republication` and shall be made explicit. The new HTML does not become new Android execution; the original manifest remains unchanged and the browser checks the new presentation separately.
- A false assignment of the driver is refused even when the other values coincide.

## Capture and ownership

- Each published checkpoint may contain the original PNG of the entire physical screen, with orientation and edges preserved.
- The analysis of a region may derive a separate image without replacing the original capture.
- Base64 is incorporated into HTML; identical payloads can be canonical, with exact references for each checkpoint.
- The local status of the checkpoint is maintained; the final result does not retrospectively recolour all states.
- If more than one capture takes place, the window observed shall be explicitly declared.
- Components without device use status data and comparisons without manufactured Android captures.

The viewer keeps the image proportions and provides access to the original size. Returning from the viewer preserves the current owner, disclosure state, scroll position and focus; consumer checks compare the original payload with the exact reference.

### Observation adapter qualification

| Case | What the published report must preserve |
|---|---|
| An action followed by a read-only checkpoint | The dispatch belongs to the action. The observation retains its own checkpoint, expected and actual values, and original PNG. |
| Two checkpoints share PNG bytes | Each reference resolves to the image declared by its checkpoint. An intact reference at one checkpoint cannot repair a broken reference at another. |
| A declared PNG is removed before publication | The checkpoint fails before HTML is written, even when another capture with identical bytes exists. The original manifest remains available. |

The component uses the reporting JAR consumed by Whist and recorded fixture data. [Publisher component](../../../atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java)

## Autonomous content and budgets

HTML shall allow understanding of the verification without access to checkout: rule, units, comparative input, observation and limit of claim remain associated to the owner.

[Presentation policy](ATF_Presentation.md) owns selection of invocations, groups, fragments and budgets. The original capture and the values justifying the result are mandatory data; the optional diagnosis is explicitly framed.

A hash proves the identity of the bytes without replacing the oracle of the domain. An external link or summary of the reply shall not replace the comparisons necessary for the purpose published.

### Attachment capture

- [Capture text](../../../atf-test-android/src/main/java/atf/android/evidence/text/CapturedTextEvidence.java) reads the bytes once and decodes strictly UTF-8; the fingerprint identifies the original, and the published body passes through the library’s redaction.
- The publisher shall incorporate the manifest, the annexes declared by checkpoints and additional entries, deduplicating identical bodies; the non-identifiable data shall be refused prior to the session.
- The incorporation on publication is labelled as such and does not rebuild the time of the Android capture.

## Time and status

[Timing contract](ATF_PhaseTiming.md) holds the original ranges, axes and treatment of incomplete logs. [Result handoff](ATF_Handoff.md) owns acceptance of a declared scope and republication identity.

- Failure to act, compare or capture is not cancelled by subsequent successful completion.
- The functional verdict and the result of the publication are distinct facts.
- Zero invocations, missing mandatory data or an all-SKIP result cannot qualify a scope as verified.

## Execution and verification

The data captured, published and audited shall have separate contracts:

| Owner | Contract |
|---|---|
| [AndroidUiFlowTrace](../../../atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowTrace.java) | It shall maintain the order and ownership of the data prior to publication. |
| [AndroidUiFlowReportPublisher](../../../atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisher.java) | Render checkpoints through the library UI API and manage the publication session. |
| [AndroidUiFlowReportAudit](../../../atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportAudit.java) | Confronts the resulting report with the checkpoints, actions, comparisons, ranges and PNGs captured; refuses incomplete or divergent associations. |

The controls shall follow the exact owner, multiplicity, the final comparison, the order of fragments and the PNG bytes. The global search for a value or hash does not demonstrate its association with the correct scenario.

- The reader shall be checked on additional attributes, keeping the same labels, orders and images; the delimitation follows the DOM nodes, without depending on the serialisation of a tag.
- Negative control changes the image link from the selected checkpoint using the exact position of the node in the source. The rest of the document shall be kept intact so that refusal demonstrates the specific association defect.
- The preview limit shall be read from the active configuration and shall be confronted with the metadata of the published comparisons. Timing tests check the configuration effect without fixing the default value of the library.

[Presentation policy](ATF_Presentation.md) · [Original timing](ATF_PhaseTiming.md) · [Publication audit](ATF_Audit.md) · [Responsibilities](../../feedback/README.md)
