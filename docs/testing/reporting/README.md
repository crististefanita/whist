# Architecture of publication of results

## Overview

The consumer owns test selection, game semantics and publication inputs. Reporting turns captured execution records into a standalone presentation, preserving evaluated verdicts and the association between captures and their producing tests.

## Find the latest recorded results

| What you need | Evidence to open | What it establishes |
|---|---|---|
| Current Android release | [Release catalog](../../../artifacts/README.md) · [Current version](../../../artifacts/index.json) | Start with the active version's report index. The APK digest, component receipts and native Android profiles identify the qualified scope. |
| Web publication and rendering | [Web dossier](../../../artifacts/WEB/README.md) · [Report inventory](../../../artifacts/WEB/index.json) | The publication receipt identifies the deployed build. Each report identifies its own validator revision, runtime and viewport. |
| Latest recorded Pages deployment | [Pages action #110](https://github.com/crististefanita/whist/actions/runs/48184274016) | Records the deployed bundle and its packaging checks on the workflow commit. Open the Web dossier for the original browser journeys. |
| APK and Web parity on one Android device | [Web dossier limits](../../../artifacts/WEB/README.md) | The open comparison is tracked separately from desktop browser emulation, portable component checks and signed APK flows. |

## Publication flow

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
TEST["Executed test"] -->|captures| RECEIPT["Execution records"]
SELECT["Selection policy"] -->|selects invocations| RECEIPT
RECEIPT -->|composes| CONSUMER["Whist publisher"]
CONSUMER -->|calls API| LIB["Reporting library"]
LIB -->|produces| HTML["Standalone HTML"]
```

<details>
<summary><strong>Legend and limits</strong></summary>

- Application selection and comparisons belong to the consumer.
- The library preserves supplied verdicts, timing and attachments; the renderer does not infer a new result from text or images.

</details>

## Stable contracts

- Selection retains complete invocations, all failures and an inventory of omissions.
- Expected value, observed value and original case remain associated with the same assertion.
- Original Android captures are embedded as Base64 PNG and belong to their producing checkpoint.
- Components, simulated games, resumption and Android actions have distinct types and scopes.
- Republishing retains original execution identity; a missing captured interval remains explicit.
- Their results and references are published in the configured external repository.

## Configuration and responsibilities

| Mechanism | Owning contract |
|---|---|
| Selection, grouping and navigation | [Presentation policy](ATF_Presentation.md) · [Resource qualification](ATF_Presentation.md#consumer-resource-envelope) |
| Actions, comparisons and images | [Android contract](ATF_Android.md) |
| Original execution and republishing | [Time measurement](ATF_PhaseTiming.md) |
| Recording and purpose-specific acceptance | [Result handoff](ATF_Handoff.md) |
| Integrity and access to content | [Publication audit](ATF_Audit.md) |

[Presentation policy](ATF_Presentation.md) defines the volume and selection of input data. [Android contract](ATF_Android.md) defines action–observation–comparison relationships, and [result handoff](ATF_Handoff.md) defines atomic publication.

Input defects are corrected by the consumer; generic library requirements go through [feedback](../../feedback/README.md). Read binary identity from configured delivery provenance rather than copying versions or run results into this guide.

## Verification of contracts

| Question | Responsible verification |
|---|---|
| Are the failures and omissions declared? | [EvidenceSelectionContractTest](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java) checks selected, bounded and configured evidence capture. |
| Do the published values correspond to the entry? | [LearningRunReportContractTest](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) checks deliberately distinct values and mutations. |
| Does each capture retain its checkpoint? | [AndroidInlineScreenshotReportContractTest](../../../atf-tests/src/test/java/atf/tests/contracts/AndroidInlineScreenshotReportContractTest.java) checks inline PNG, including observations without invented assertions. |
| Can it be published for another game? | [Admission of domain](../../learning/ATF_GameTransfer.md) requires a semantic adapter; a generic API does not define a new event’s domain meaning. |

[Focused verification](../../../atf-tests/README.md#focused-verification) provides the starting command. Data contracts, HTML structure and browser interaction have distinct qualifications; a static result does not certify interactive navigation.

- [Display contracts](ATF_Display.md)
