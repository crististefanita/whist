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
- [LangGraph recovery pilot](../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
