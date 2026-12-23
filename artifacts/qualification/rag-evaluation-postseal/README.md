# Windows recovery after publishing the RAG evaluation receipt

## Overview

On Windows, the LangGraph pilot ran the retained 0.34.0 dossier with the matched ready and blocked inputs. The fault harness stopped the owning process immediately after the real atomic publication of `02-evaluate.json`.

## Evidence

| Step | Result in both trials |
| --- | --- |
| Controlled stop after publication | The staged and published receipt had identical bytes. Admission and the evaluator verdict were present, with no verification receipt or stage log. |
| First restart | The pilot reused receipts 01 and 02 and the same verdict bytes. Java verification was the only stage executed. |
| Reopen the completed journal | All three receipts were reused. The pilot launched zero stages. |

The ready and blocked verdicts matched the retained controls. Fresh admission verified all 208 indexed files, and the original Extent reports and JUnit evidence kept their recorded identities.

- [Qualification receipt](evidence/qualification.json)
- [LangGraph recovery pilot](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
