# Policy of presentation of game results

## Overview

An immutable policy controls AUTO, SUMMARY and FULL selection and the limits of presentation. The consumer prepares the data; the binary library provides the APIs, tables, folding sections and capture viewer.

## Configuration captured at first

| Configuration | Responsibility |
|---|---|
| `config/game-evidence.yml` | Consumer specific selection and limits; explicit path through `atf.evidence.policy`. |
| [`config/atf.yaml`](../../../config/atf.yaml) | Preview of comparisons and content budget; explicit path through `atf.report.config`. |
| `EvidencePolicy` and `GameReportConfiguration` | Resolve configuration once for publication. |

Each publication keeps the configuration it captured even after a later YAML edit. The adapter requires assertion previews of 240 characters and a positive body budget. [GameReportConfiguration](../../../atf-tests/src/main/java/atf/tests/reporting/GameReportConfiguration.java) · [Policy snapshot unit test](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java)

Unknown or duplicate keys, multiple documents, invalid types, numeric overflow and negative limits are rejected at loading. Default values shall be consulted in the [actual configuration](../../../config/game-evidence.yml).

```mermaid
flowchart LR
    CONFIG[Captured configuration] -->|control| SELECT[Invocation selection]
    INPUT[Original records] -->|feeds| SELECT
    SELECT -->|keep complete comparisons| GROUP[Groups and fragments]
    GROUP -->|transmit by API| HTML[Autonomous presentation]
```

<details>
<summary><strong>Legend: selection and completeness</strong></summary>

- Selection determines which invocations are presented and declares omissions.
- Grouping retains all mandatory comparisons of selected invocations with their original identities and verdicts.

</details>

## Modes of presentation

| Mode | Retained invocations | Context and presentation |
|---|---|---|
| AUTO | The full supplied population within inclusive limits; otherwise complete deterministic examples, non-PASS outcomes and mandatory checks. | Optional context in the captured budget and all selected comparisons. |
| SUMMARY | Complete passing examples, non-PASS outcomes and mandatory checks. | Omit optional context and fingerprints; declare the original inventory, retained and omitted. |
| FULL | All supplied invocations and checkpoints. | The budgets remain active; the preselected diagnostics and the optional observation required for the session have distinct behaviors defined below. |

Collections explicitly marked for full storage shall be kept in accordance with policy in every mode. The presentation mode does not extend the population provided by the producer and does not execute the game or oracle.

## Grouping and full content

| Surface | Contract |
|---|---|
| Comparison | Native tables with at most `rowsPerGroup` rows; continuations identify the original range. |
| Fragment verdict | Derived from retained rows; the terminal fragment also retains the result of the explicitly provided group. |
| Long values | Native preview of 240 characters and access to complete values associated with the original group. |
| Remarks | Not more than `fieldsPerGroup` rows; long values keep the content complete. |
| TEXT | Ordered parts, preferably at line boundaries and preserving CR/LF, Unicode and literal entities. |
| JSON | Full documents at object or array boundaries; an indivisible element over budget is denied. |
| Android captures | The original whole PNG associated with the control point; the selection does not replace or cut the image. |
| Observation without comparison | The explicit API for attached materials without invented domain assertions. |
| Compact companion | The optional export shares byte-identical observation bodies through internal references. [Compact export](ATF_Handoff.md#compact-handoff-and-exceptions) |

Every JSON fragment is a complete document. The original numerical forms shall be maintained by formatting and fragmentation; a missing or reordered fragment invalidates completeness.

## Optional data and refusal of publication

The caller declares whether data is optional. The file name or label shall not convert the comparative inputs, causes and captures into optional data.

| Step | Implemented behaviour |
|---|---|
| [EvidenceSelection](../../../atf-tests/src/main/java/atf/tests/learning/EvidenceSelection.java) | Deduplicates diagnostic fingerprints, keeps entire records in the budget and declares omissions including in FULL; SUMMARY omits them. |
| [GameReportPresentation](../../../atf-tests/src/main/java/atf/tests/reporting/GameReportPresentation.java) | For optional observations requested by the session: AUTO omits those that do not fit, SUMMARY omits the context and FULL refuses to exceed the budget. |
| [GameReportSession](../../../atf-tests/src/main/java/atf/tests/reporting/GameReportSession.java) | Reserve the selected context before the scenarios and check the cumulative limit; reservation does not recompute the selection. |
| [GameReportPhase](../../../atf-tests/src/main/java/atf/tests/reporting/GameReportPhase.java) | Preserve INCOMPLETE, including when the caller intercepts the error before closing. |

External diagnostic references are inventoried and omitted from HTML; mandatory information remains incorporated. The content is measured in UTF-16 units and HTML markup adds volume: the text budget is not a total file or memory limit.

[EvidenceSelectionContractTest](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java) checks selection before the session. [GameReportPublicationContractTest](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java) checks its publication and refusal; the two contracts are not confused.

## Bounded selection and composition

Selection reads one defensive snapshot of each invocation and validates it before deriving a private descriptor. Sorting uses captured IDs and families rather than repeatedly copying the receipt; selected inputs keep their original objects and byte hashes in supplied order.

| Stage | Responsibility and limit |
|---|---|
| Population projection | Validate every receipt, reject duplicate IDs, count complete comparisons and context, and add captured durations with checked arithmetic. |
| Whole-invocation selection | Keep every non-PASS result, configured complete collection and gate; choose passing examples by the first IDs per family without consuming example slots for mandatory entries. |
| Optional diagnostics | Serialize fingerprints only for selected entries, deduplicate identical records in first-seen order and apply item/character budgets to whole records. Mandatory comparison values, failure causes and context remain independent. |
| Composition | Recheck captured file hashes on load; the real renderer and HTML oracle preserve original owners, values, outcomes, timing and the complete omission inventory. |

The [resource profile](../../../config/report-selection-profile.json) declares selector populations, mixtures, child heap and timeout. [Auditable components](../../../atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java) compare independent literal populations and inspect a small real composition, including changed-source and changed-context refusals; no screenshots are required.

[Unit matrices](../../../atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionUnitTest.java) cover combinations and exact boundaries without Extent. The snapshot counter measures defensive receipt copies, not bytes allocated; isolated selector measurements do not establish renderer memory peaks, browser navigation cost or performance beyond the declared profile.

## Execution and verification

The composition of the data is in the main sources of [integration module](../../../atf-tests/README.md). Maintenance of the generic rendering component shall be directed by [joint responsibilities](../../feedback/README.md).

[The audit](ATF_Audit.md) verifies identity, values, order and content access. [Android contracts](ATF_Android.md) distinguish republishing a recorded journal from a new interaction with the device.

## Navigation and cost of large reports

The consumer controls the population and context, and the library has the preparation and rendering of HTML. This guide sets out the observable consumer contract without promising an internal library optimization algorithm.

```mermaid
flowchart LR
    SELECT[Declared selection] -->|publishes| HTML[Declared scope content]
    HTML -->|display by navigation| VISIBLE[Values and captures]
    VISIBLE -->|allows| AUDIT[Interactive revision]
```

<details>
<summary><strong>Legend: Input and rendering have different owners</strong></summary>

- The selection shall retain complete invocations and explicit omissions.
- The change of owner displayed, the opening of a group or capture shall keep access to the full content; generic implementation and optimization remain owned and qualified by the library producer.

</details>

### Mechanisms

- Limit the optional diagnosis by the policy captured and keep mandatory comparisons of selected invocations.
- Measure separately the generation, opening and navigation operations on an identified input.
- Confront values, order and owner of captures after interaction.
- Check the return from the viewer without losing the reader's context.

<a id="consumer-resource-envelope"></a>

### Measuring the declared consumer profiles

| Measurement | Boundary |
|---|---|
| Composition | Declaring comparisons, full bodies and inline images on the publication thread. |
| Session close | Finalization on the publication thread, including library rendering and navigation generation. |
| Artifact verification | Independent verification of selected failures, complete values and inline evidence in the produced HTML. |

- The isolated profiles vary comparison count, body size, failure density and image count independently before the combined case.
- The receipt measures bytes allocated by the publication thread and records the existing elapsed stages.
- Cumulative heap peaks describe the isolated JVM. Browser navigation and the library's individual memory peaks require their own measurements. [Profile matrix](../../../config/report-heap-profile.json) · [Resource component](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java)
- Two Gradle component profiles compare periodic flushing with publication at close. The dossier records JVM render and Chromium navigation peaks. [Production report qualification](../../../artifacts/qualification/report-production-peaks/README.md)

A fixed workload for the pinned Extent renderer measures the final render in a fresh JVM and opens the generated HTML in a separate offline Chromium process tree. The control adds three eager full-document staging writes before the same terminal publication. [Isolated resource measurements](../../../artifacts/qualification/report-isolated-peaks/README.md)

The sampled-report control retains the original failure and confirms the omission inventory in HTML. Its negative case removes only the omitted ID while keeping the original comparisons intact. [Sampling and omission component](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java)

### Performance governance

[Publication audit](ATF_Audit.md) owns data checks and interactive review. A successful structural audit does not certify time or legibility in the browser; the generic rendering problem is directed by [feedback](../../feedback/README.md).
