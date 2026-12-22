# Card Table 0.3 in Hold'em

## Overview

The published Hold'em source tree pins `ro.cardtable:card-table-ui:0.3` in its Android consumer. The AAR and the production receipt are byte-identical to those retained in the signed Rentz release dossier.

```mermaid
flowchart LR
    P["Declared Whist source"] -->|identifies inputs for comparison| R["Version 0.3 manifest"]
    R -->|verifies published bytes| H["Hold'em Android consumer"]
    R -->|matches pinned package| T["Rentz Android consumer"]
```

<details>
<summary><strong>Legend — producer and consumers</strong></summary>

- The declared Whist commit matches 78 of 81 production inputs under the checked line-ending conversions. The three remaining files match the export hashes in the published source JARs, and their LF-normalized text matches the commit. Exact reconstruction from the declared revision stays open.
- Hold'em resolves the coordinate from its checked-in Maven repository. The audit checks the Gradle declaration and the files at a fixed public commit.
- The previous Rentz receipt identifies the same AAR. Native controls and build-cost comparisons have separate acceptance criteria.

</details>

All 13 pinned files across the three coordinates match Rentz. The 95,564-byte AAR matches the expected SHA-256, and the verifier rejected a one-byte mutation.

- [Package receipt](evidence/holdem-card-table-0.3.json)
- [Shared library contract](../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption)
- [Remaining UIX06 criteria](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions)
