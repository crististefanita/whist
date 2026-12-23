# Windows recovery at the RAG admission receipt

## Overview

The Windows LangGraph pilot replayed the retained 0.34.0 dossier with two matched inputs. One produced a ready verdict and the other a blocked verdict.

## Evidence

| Interruption point | Result in both cases |
| --- | --- |
| Before atomic publication of receipt 01 | Java completed admission and the receipt was staged. The accepted path was absent at interruption. Recovery ran admission once and published receipt 01. |
| After atomic publication of receipt 01 | The accepted path contained the staged bytes. Recovery reused those bytes and ran only evaluation and verdict verification. |
| Completed replay | All three receipts were reused with zero stages launched. The advisory verdict matched the retained control for each input. |

- Java verified all 208 indexed files for both inputs.
- The canonical and native Extent reports and the native JUnit evidence kept their original identities.

- [Qualification receipt](evidence/qualification.json)
- [LangGraph recovery pilot](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
