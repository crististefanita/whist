# Architecture of publication of results

## Overview

The consumer owns test selection, game semantics and publication inputs. Reporting turns captured execution records into a standalone presentation, preserving evaluated verdicts and the association between captures and their producing tests.

## Find the latest recorded results

| What you need | Evidence to open | What it establishes |
|---|---|---|
| Current Android release | [Release catalog](../../../artifacts/README.md) · [Current version](../../../artifacts/index.json) | Start with the active version's report index. The APK digest, component receipts and native Android profiles identify the qualified scope. |
| Web publication and rendering | [Web dossier](../../../artifacts/WEB/README.md) · [Report inventory](../../../artifacts/WEB/index.json) | The publication receipt identifies the deployed build. Each report identifies its own validator revision, runtime and viewport. |
| Recorded Pages packaging | [Pages action #110](https://github.com/crististefanita/whist/actions/runs/48184274016) | Build and packaging checks for that deployment. |
| APK and Web parity on one Android device | [Open comparison criteria](../../feedback/ATF_Platform.md#qualification-on-the-same-device) | Tracks acceptance on a shared Android device. |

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
- Publish execution results and receipts to the configured evidence repository.

## Configuration and responsibilities

| Mechanism | Owning contract |
|---|---|
| Selection, grouping and navigation | [Presentation policy](ATF_Presentation.md) · [Resource qualification](ATF_Presentation.md#consumer-resource-envelope) |
| Actions, comparisons and images | [Android contract](ATF_Android.md) |
| Screen layout and score history | [Display contract](ATF_Display.md) · [Score history](../../game/ATF_ScoreHistory.md) |
| Original execution and republishing | [Time measurement](ATF_PhaseTiming.md) |
| Recording and purpose-specific acceptance | [Result handoff](ATF_Handoff.md) |
| Integrity and access to content | [Publication audit](ATF_Audit.md) |

Input defects are corrected by the consumer; generic library requirements go through [feedback](../../feedback/README.md). Read binary identity from configured delivery provenance rather than copying versions or run results into this guide.

## Verification of contracts

| Question | Responsible verification |
|---|---|
| Are the failures and omissions declared? | The [unit selection policy](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java) keeps failed checkpoints across detail modes. The [capture contract](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java) checks configured selection and bounds. |
| How is Reporting coverage split between unit and component tests? | The [Reporting qualification](../execution/ATF_CollectionExecution.md#reporting-qualification) links each owner to the current measured comparison. |
| Do the published values correspond to the entry? | The [HTML audit units](../../../atf-tests/src/test/java/atf/tests/learning/LearningReportHtmlAuditUnitTest.java) verify field and ownership mutations. The [learning report component](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) checks fragment integrity and rejects a checkpoint from another invocation in a rendered report. |
| Does each capture retain its checkpoint? | The [Android PNG unit](../../../atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java) verifies the filename and exact bytes. [Observation-only replay](../../../atf-tests/src/test/java/atf/tests/contracts/LegacyUiMediaReportContractTest.java) keeps the original PNG inline with its checkpoint title and records zero business assertions. |
| Which checks refuse browser captures before publication? | The [capture admission unit tests](../../../atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java) preserve the title and exact PNG bytes and reject missing, external and invalid captures. The [browser publisher component](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) verifies ordered captures in Extent and confirms that an external capture leaves no partial HTML. |
| What happens when publication refuses a staged report? | The [unit cases](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationRefusalUnitTest.java) cover rendering failure, verifier refusal, the byte limit, changed bytes and an injected heap failure. The [publication component](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationComponentTest.java) verifies that rejection preserves the canonical report and a verified replacement is promoted. |
| How do report renderers preserve evidence? | [Presentation unit tests](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java) preserve the original optional values and totals for a single-owner FULL report. The [publication matrix](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java) checks exact comparisons and PNGs in two-owner FULL Extent and standalone AUTO and SUMMARY HTML. |
| Can it be published for another game? | [Admission of domain](../../learning/ATF_GameTransfer.md) requires a semantic adapter; a generic API does not define a new event’s domain meaning. |

[Focused verification](../../../atf-tests/README.md#focused-verification) provides the starting command. Data contracts, HTML structure and browser interaction have distinct qualifications; a static result does not certify interactive navigation.
