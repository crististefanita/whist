# RAG-21 · Assisted recovery after delivery is stopped with the journal locked

## Overview

The Windows probe used the publication command from both Whist editions in separate processes with a persistent simulated transport. It used the original sealed 0.34.0 ready and blocked dossiers.

## Evidence

| Check | Observed result |
| --- | --- |
| Blocked dossier | Qualification refused it before any transport request. |
| Interrupted delivery | The child was stopped after the simulated transport accepted promotion, before acknowledgement. Its lock remained byte-identical. |
| Exclusive lock | Another process was rejected before transport access. The operator verified that the lock belonged to the terminated child and removed the stale fixture lock. |
| Resumption and replay | Two new processes recovered the same release ID and the original APK and checksum sidecar bytes, with zero duplicate writes. |
| Original evidence | The 208 original proof files and existing receipts retained their checksums. |

Other delivery interruptions, recovery on additional representative hosts and adoption thresholds remain open.

- [Qualification receipt](evidence/qualification.json)
- [Qualification and recovery](../../../docs/testing/execution/ATF_QualificationExecution.md)
