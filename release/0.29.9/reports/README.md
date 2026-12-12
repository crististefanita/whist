# Whist 0.29.9 qualification reports

## Overview

| Route | Collections | Invocations |
| --- | ---: | ---: |
| Whole collections carried from past qualified executions | 16 | 1341 |
| Observations carried within selected collections | 3 | 500 |
| Executed after dependency admission | 3 | 16 |
| Qualified total | 19 | 1857 |

The maintenance diff selected zero native flows. The first pass, including any interrupted selections resumed from checkpoints, recorded 647 component invocations. The verified prose repair executed 16 selected invocations.

~~~mermaid
flowchart LR
    DIFF["Pinned source diff"] -->|selects| NEW["Affected components"]
    PRIOR["Published evidence"] -->|carries exact evidence| DOSSIER["Signed APK and dossier"]
    NEW -->|adds fresh receipts| DOSSIER
    DOSSIER -->|admits evidence| RAG["LangGraph evaluation"]
    RAG -->|verifies verdict| READY["Publication gate"]
~~~

<details>
<summary><strong>Legend — qualification and reuse</strong></summary>

- The review classified 36 previously unresolved methods. It carried 22 observations and selected 14 whose inputs changed.
- The original checkpoint and Extent report supply the carried PASS observations. The retry report identifies each fresh execution.
- RAG verifies the candidate source seal, the original checkpoint, the catalog seal and every recorded decision.

</details>

## Component collections

- [atf-validation](component/atf-validation/component-report.html) · [Execution receipt](component/atf-validation/execution.json)
- [atf-test-android](component/atf-test-android/component-report.html) · [Execution receipt](component/atf-test-android/execution.json)
- [atf-tests](component/atf-tests/component-report.html) · [Execution receipt](component/atf-tests/execution.json)
- [whist-lab-app-bidding](component/whist-lab-app-bidding/component-report.html) · [Execution receipt](component/whist-lab-app-bidding/execution.json)
- [whist-lab-app-commands](component/whist-lab-app-commands/component-report.html) · [Execution receipt](component/whist-lab-app-commands/execution.json)
- [whist-lab-app-display](component/whist-lab-app-display/component-report.html) · [Execution receipt](component/whist-lab-app-display/execution.json)
- [whist-lab-app-history](component/whist-lab-app-history/component-report.html) · [Execution receipt](component/whist-lab-app-history/execution.json)
- [whist-lab-app-achievements](component/whist-lab-app-achievements/component-report.html) · [Execution receipt](component/whist-lab-app-achievements/execution.json)
- [whist-lab-app-atf-card-table-ui](component/whist-lab-app-atf-card-table-ui/component-report.html) · [Execution receipt](component/whist-lab-app-atf-card-table-ui/execution.json)
- [whist-lab-app-ai](component/whist-lab-app-ai/component-report.html) · [Execution receipt](component/whist-lab-app-ai/execution.json)
- [whist-lab-app-rules](component/whist-lab-app-rules/component-report.html) · [Execution receipt](component/whist-lab-app-rules/execution.json)
- [whist-lab-app-card-table-core](component/whist-lab-app-card-table-core/component-report.html) · [Execution receipt](component/whist-lab-app-card-table-core/execution.json)
- [release-tools](component/release-tools/component-report.html) · [Execution receipt](component/release-tools/execution.json)
- [atf-tests-documentation](component/atf-tests-documentation/component-report.html) · [Execution receipt](component/atf-tests-documentation/execution.json)
- [atf-tests-provenance](component/atf-tests-provenance/component-report.html) · [Execution receipt](component/atf-tests-provenance/execution.json)
- [atf-tests-android](component/atf-tests-android/component-report.html) · [Execution receipt](component/atf-tests-android/execution.json)
- [atf-tests-github](component/atf-tests-github/component-report.html) · [Execution receipt](component/atf-tests-github/execution.json)
- [atf-tests-orchestration](component/atf-tests-orchestration/component-report.html) · [Execution receipt](component/atf-tests-orchestration/execution.json)
- [atf-tests-reporting](component/atf-tests-reporting/component-report.html) · [Execution receipt](component/atf-tests-reporting/execution.json)

## Evidence

- [Worklist](component/qualification-worklist.json) · [Diff selection](selection.json) · [RAG plan](qualification-plan.json)
- [Collection counts](diagnostics/collection-selection.json) · [Nested orchestration launchers](diagnostics/orchestration-nested-launchers.json) · [Interrupted reporting selection](diagnostics/interrupted-reporting-continuation.json) · [Reviewed documentation decisions](diagnostics/reviewed-documentation-plan.json) · [Read-only method replay](diagnostics/replay-documentation-methods.mjs) · [Checkpoint continuation](diagnostics/documentation-continuation.json) · [Original and retry documentation reports](component/atf-tests-documentation/README.md)
- [APK inputs](apk-inputs.json) · [APK identity](diagnostics/apk-identity.json) · [Signing compatibility](diagnostics/signing-compatibility.json) · [Archive comparison](diagnostics/runtime-comparison.json)
- [Source reconstruction](diagnostics/source-reconstruction.json) · [Qualification execution](../../../docs/testing/execution/ATF_QualificationExecution.md)
- [Previous archive verification](diagnostics/previous-archive.json)
- [Shared testing strategy](../../../docs/testing/README.md)
