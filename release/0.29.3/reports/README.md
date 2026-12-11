# Whist 0.29.3 qualification reports

## Overview

- Passing component collections 19.
- The first candidate executed 8 collections. The corrected source executed 3 collections and 514 invocations.
- Carried 11 original collections from 0.29.2 and 5 compatible collections from the first candidate.
- 510 previously passing identities were repeated in the collections affected by the formatting correction.
- The final restart revalidated all 19 collections and executed zero test invocations.
- Native flows selected 0 (NOT_RUN).

~~~mermaid
flowchart LR
    DIFF["Qualified source diff"] -->|selects| NEW["Affected components"]
    PRIOR["Published 0.29.2"] -->|reuses exact evidence| DOSSIER["Signed APK and dossier"]
    NEW -->|adds fresh receipts| DOSSIER
    DOSSIER -->|admit, evaluate, verify| RAG["LangGraph RAG"]
~~~

<details>
<summary><strong>Legend — recovery evidence</strong></summary>

- The interrupted JVM control preserves seven sealed static PASS. The retry executes the failed case, interrupted case and two newly registered cases.
- Missing attempt identity stops LangGraph resume before dispatch. The original source and selected receipts remain bound to the run.
- The source reconstruction recipe binds Git blob hashes to qualified byte hashes. A new checkout can verify those bytes without the original scratch directory.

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
- [Clean-checkout observations](diagnostics/bootstrap-reproducibility.json) · [Source reconstruction](diagnostics/source-reconstruction.json)
- [Interruption recovery](diagnostics/interruption-recovery.json) · [Formatting recovery](diagnostics/formatting-recovery.json) · [Final restart](diagnostics/final-restart.json)
- [Qualification execution](../../../docs/testing/execution/ATF_QualificationExecution.md)
- [Shared testing strategy](../../../docs/testing/README.md)
