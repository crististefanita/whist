# Whist 0.29.4 qualification reports

## Overview

| Route | Collections | Invocations |
| --- | ---: | ---: |
| Carried from 0.29.3 | 11 | 1040 |
| Carried from the first candidate attempt | 7 | 606 |
| Executed after the catalog link correction | 1 | 210 |
| Qualified total | 19 | 1856 |

The maintenance diff selected zero native flows. The original documentation attempt exposed a missing strategy link in the retained version. The corrected catalog required a fresh documentation collection and retained all passing component originals.

~~~mermaid
flowchart LR
    DIFF["Pinned source diff"] -->|selects| NEW["Affected components"]
    PRIOR["Published 0.29.3"] -->|carries exact evidence| DOSSIER["Signed APK and dossier"]
    NEW -->|adds fresh receipts| DOSSIER
    DOSSIER -->|admit, evaluate, verify| RAG["LangGraph RAG"]
~~~

<details>
<summary><strong>Legend — recovery evidence</strong></summary>

- The historical comparison identifies 39 reusable static PASS against the 0.29.3 repair. It uses recorded identities and inventories.
- The controlled repair executes the pending identity and preserves the original passing comparisons.
- The first bound component checkpoint exists before suite dispatch. LangGraph resumes its verdict from the first stage without a receipt.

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
- [APK inputs](apk-inputs.json) · [APK identity](diagnostics/apk-identity.json) · [Signing compatibility](diagnostics/signing-compatibility.json) · [Runtime comparison](diagnostics/runtime-comparison.json)
- [Source reconstruction](diagnostics/source-reconstruction.json) · [Historical selection](diagnostics/historical-invocation-selection.json) · [Controlled repair](diagnostics/controlled-repair.json) · [Control dossier](diagnostics/source-repair-control/README.md) · [Early checkpoint replay](diagnostics/early-checkpoint-replay.json)
- [Catalog navigation correction](diagnostics/baseline-navigation-correction.json) · [Original documentation attempt](diagnostics/rejected-documentation-attempt/component-report.html) · [Transient retry](diagnostics/transient-invocation-retry.json)
- [Qualification execution](../../../docs/testing/execution/ATF_QualificationExecution.md) · [Shared testing strategy](../../../docs/testing/README.md)
