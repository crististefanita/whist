# RAG completion handoff recovery on Windows

## Overview

The LangGraph coordinator processed the retained Whist 0.34.0 ready and blocked dossiers on Windows. The probe stopped the owning process immediately after the atomic link of the local completion receipt and before it returned an acknowledgment.

## Evidence

| Check | Result in both dossiers |
| --- | --- |
| Sealed verdict | Java admitted 208 indexed files per dossier. The verdict and receipts 01–03 were already sealed. |
| Interruption | The completion receipt was present on disk with the staged bytes. The process tree drained before retry. |
| Retry | The same receipt retained its SHA-256 and file identity. The coordinator reused the three stage receipts and issued zero stage commands or additional publication links. |

The probe qualifies the local completion handoff for both advisory verdicts. The retained inputs and original reports keep their identities.

- [Qualification receipt](evidence/qualification.json)
- [LangGraph recovery pilot](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)

<a id="rag-paired-prefix-and-completion"></a>

## Paired resume and local completion

The deterministic and LangGraph coordinators resumed the same sealed Whist 0.34.0 READY and BLOCKED dossiers from both accepted prefixes. Each run also exercised interruption before the atomic publication of its local completion receipt.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    ADMIT["Receipt 01"] -->|resumes| CHAIN["Sealed chain"]
    CHAIN -->|interrupts| ABSENT["Receipt absent"]
    CHAIN -->|publishes| DONE["One completion"]
    ABSENT -->|retries| DONE
```

<details>
<summary><strong>Legend — accepted work and publication</strong></summary>

- Reopening the admitted stop verified receipt 01 and dispatched no work. Continuing after each accepted prefix ran only the next missing stage.
- Final Java verification passed 19 checks per case. The four results matched the retained verdicts and preserved the original Extent and JUnit identities.
- At the real interruption point the completion file was absent. The retry published the staged bytes once. Repeating the replay preserved those bytes and ran zero stages.

</details>

| Boundary | Observed in all four cases |
| --- | --- |
| Admission | Java admitted 208 indexed files. A separate process reopened the accepted receipt byte for byte. |
| Evaluation and verification | One evaluation and one final Java verification ran. Accepted receipts and verdict bytes stayed intact. |
| Local completion | The stop preceded the atomic link. Normal resume created one completion receipt with the staged bytes and issued zero stage commands. |

[Paired resume and completion receipt](evidence/paired-prefix-and-completion.json)
