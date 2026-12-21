# RAG-21 · Recover an accepted checksum sidecar

## Overview

- The simulated transport accepted the checksum sidecar and lost its reply before draft promotion.
- The publication process reconciles the journal and remote assets before advancing the draft. [Delivery interruption decisions](../../docs/testing/execution/ATF_QualificationExecution.md#delivery-interruption-evidence)
- Both editions used the original sealed 0.34.0 ready and blocked dossiers.

## Evidence

| Check | Observed result |
| --- | --- |
| Blocked dossier | Refused before any transport request. |
| Interrupted journal | Retained the pending checksum upload, the draft identity and both accepted assets. |
| First recovery | Verified both original asset bytes before a single promotion. Asset and release IDs stayed the same. |
| Completed replay | Issued eight reads and zero writes. |
| Original evidence | The 208 proof files and previous receipts retained their original hashes. |

Separate-process qualification of lost draft-creation acknowledgement and adoption on representative hosts remains open.

- [Qualification receipt](evidence/qualification.json)
