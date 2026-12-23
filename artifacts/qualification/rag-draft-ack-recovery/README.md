# RAG-21 · Recover a draft after acknowledgement is lost

## Overview

The simulated transport accepts a draft and loses its response. A fresh process resumes the publication from the journal, with the original sealed 0.34.0 ready and blocked dossiers in both editions.

## Recover the original draft

The fresh process matches the draft by tag, target and candidate marker before it uploads assets.

```mermaid
flowchart LR
    ACCEPTED["Draft accepted"] -->|loses reply| PENDING["Create pending in journal"]
    PENDING -->|reopens| LIST["Authenticated release inventory"]
    LIST -->|matches on page 2| DRAFT["Original draft ID"]
    DRAFT -->|uploads and promotes| RESULT["Verified release and assets"]
```

<details>
<summary><strong>Legend — lost draft acknowledgement</strong></summary>

- The cut leaves one unpromoted draft. The local journal still has `createPending: true` and an empty release ID.
- A new process records the matching draft ID before starting the pending uploads.
- A completed replay verifies the resulting identities with reads only.

</details>

## Evidence

| Check | Observed result |
| --- | --- |
| Blocked dossier | Refused before any request to the simulated transport. |
| Interrupted publication | One draft with no assets. The local draft ID and pending upload are empty. |
| Recovery | Authenticated inventory page 2 returned the matching draft. The original ID received one APK upload, one checksum sidecar upload and one promotion. |
| Completed replay | Eight reads and zero writes. Both asset bytes match the original inputs. |
| Original evidence | The 208 original proof files and previous receipts kept their hashes. |

- [Qualification receipt](evidence/qualification.json)
- [Delivery recovery and adoption thresholds](../../../docs/testing/execution/ATF_QualificationExecution.md#delivery-interruption-evidence)
