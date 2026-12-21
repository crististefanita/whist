# RAG-21 · Recovery after a lost promotion acknowledgement

## Overview

The publication logic from both Whist editions ran in separate Node processes on Windows with a persistent simulated transport. The ready and blocked dossiers came from the original sealed 0.34.0 evidence.

## Evidence

| Check | Observed result |
| --- | --- |
| Blocked dossier | Qualification refused it before any transport request. |
| Interrupted ready dossier | The transport accepted one promotion before the response was lost. The local journal had yet to record the acknowledgement. |
| Two fresh-process resumptions | Both reconciled the same release ID and the original APK and checksum sidecar bytes. They issued only GET requests, with zero duplicate writes. |
| Original evidence | The 208 original proof files and the existing receipts retained their original checksums. |

Other delivery interruptions, forced termination while the journal lock is held, and recovery and adoption thresholds on representative hosts remain open.

- [Qualification receipt](evidence/qualification.json)
- [Qualification and recovery](../../docs/testing/execution/ATF_QualificationExecution.md)
