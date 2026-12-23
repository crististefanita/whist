# Windows recovery at RAG run identity publication

## Overview

The LangGraph coordinator exercised the retained Whist 0.34.0 ready and blocked dossiers on Windows. The probe stopped the owning process immediately before and immediately after atomic publication of `run.json`. The coordinator and Java verifier sources match both Whist editions.

## Evidence

| Boundary | Observed result in both dossiers |
| --- | --- |
| Before publication | The staged identity existed and the final identity was absent. Resume refused the attempt before any stage ran. |
| After publication | The published bytes matched the staged identity. Concurrent resume and reinitialization were refused. |
| First restart | The published identity stayed the same. Admission, evaluation and verification each ran once and preserved the original verdict. |
| Completed replay | The same three receipts and verdict were reused with zero stage executions. |

Java checked 208 indexed files per dossier. The original Extent and JUnit evidence retained its recorded identity. The two verdicts matched the retained LangGraph and deterministic controls and had no effect on the release lifecycle.

- [Qualification receipt](evidence/qualification.json)
- [LangGraph recovery pilot](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
