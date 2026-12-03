# Current Web test dossier

## Overview

Source-bound components, one primary table journey and focused offline/Safari probes. The dossier is `OPEN` for the APK/Chrome comparison on the same Android device.

## Reading path

Components own the combinations; the primary E2E verifies two real hands and keeps four inline captures. Reused HTML retains its original source, verdict and bytes.

- The [dossier manifest](index.json) records the publication snapshot, report roles and original outcomes. Use the [public asset receipt](e2e/offline/public-assets.json) for the recorded publication and the [table sanity receipt](e2e/table-sanity/execution.json) for the observed browser run.
- The offline delivery probe uses one hand to verify local profile/checkpoint retention after cache recovery and document replacement without network.
- The Safari probe uses one hand and a full Safari restart on an iPhone simulator. Neither probe qualifies installed Home Screen lifecycle or complete Android/iOS pixel parity.

```mermaid
flowchart LR
    GAME["Game adapter"] -->|projects through| CORE["Portable core components"]
    CORE -->|shares contracts with| ADAPTERS["Android and Web adapters"]
    ADAPTERS -->|wires through| SANITY["Two-hand browser sanity"]
    SANITY -->|indexes in| AUDIT["Relative suite dossier"]
    ADAPTERS -->|checks lifecycle through| DELIVERY["Short delivery probes"]
    DELIVERY -->|indexes in| AUDIT
```

<details>
<summary>Legend: evidence boundaries</summary>

- Components own combinations and deliberate negative cases without photos.
- Unit prerequisites have no Extent.
- The short E2E illustrates real actions and observations; equal policy plans do not prove native painted fonts.

</details>

## Reports and provenance

| Report | Role | Original outcome |
|---|---|---|
| [WEB-TABLE-SANITY](e2e/table-sanity/extent.html) | `PRIMARY` | `PASS` |
| [shared-adapter-contracts](component/adapters/component-report.html) | `PRIMARY` | `PASS` |
| [portable-core-components](component/core/component-report.html) | `PRIMARY` | `PASS` |
| [matrix-audit-inputs](component/matrix/component-report.html) | `SUPPLEMENTAL` | `PASS` |
| [mobile-geometry-admission](governance/current/component-report.html) | `PRIMARY` | `PASS` |
| [offline-delivery-components](component/offline/extent.html) | `PRIMARY` | `PASS` |
| [PWA-PUBLIC-OFFLINE-JOURNEY](e2e/offline/extent.html) | `SUPPLEMENTAL` | `PASS` |
| [IOS-SAFARI-JOURNEY](e2e/safari/extent.html) | `SUPPLEMENTAL` | `PASS` |

## Categories

- [Components](component/README.md)
- [E2E](e2e/README.md)
- [Governance](governance/README.md)
- [Diagnostics](diagnostics/README.md)

## Limits

The focused matrix report supplements its parent controls; do not count overlapping methods twice. Current APK qualification has its own [release index](../README.md).
