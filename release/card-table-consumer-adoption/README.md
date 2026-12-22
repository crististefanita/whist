# Card Table 0.3 in Hold'em

## Overview

The published Hold'em source tree pins `ro.cardtable:card-table-ui:0.3` in its Android consumer. The AAR and the production receipt are byte-identical to those retained in the signed Rentz release dossier.

```mermaid
flowchart LR
    P["Pinned Whist commit"] -->|supplies source text| M["Exact reconstruction"]
    J["Published source JARs"] -->|witness line endings| M
    M -->|reproduces 81 input hashes| R["Version 0.3 manifest"]
    R -->|matches published receipt| H["Holdem Android consumer"]
    R -->|matches published receipt| T["Rentz Android consumer"]
```

<details>
<summary><strong>Legend — source materialization and consumers</strong></summary>

- The exact export fingerprint covers 81 production inputs from Whist 5d41b45b. The published source JARs witness a single LF amid CRLF endings in each of the three previously divergent files.
- The verifier applies those line endings to the immutable Git blobs, then matches the raw bytes to both consumer receipts. It rejects all 16 negative controls.
- The package, native controls and build-cost comparison each have their own evidence.

</details>

All 13 pinned files across the three coordinates match Rentz. The 95,564-byte AAR matches the expected SHA-256, and the verifier rejected a one-byte mutation.

- [Exact source reconstruction](evidence/card-table-0.3-source-materialization.json)
- [Package receipt](evidence/holdem-card-table-0.3.json)
- [Shared library contract](../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption)
- [Remaining UIX06 criteria](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions)
