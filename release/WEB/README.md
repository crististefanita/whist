# Dosarul curent al testelor Web

## Pe scurt

Componente legate de sursă și un singur flux public scurt în browser. Verificarea cu emulare mobilă trece; comparația fizică APK/Chrome pe același Android rămâne deschisă.

## Parcurs de lectură

Componentele dețin combinațiile; E2E verifică două mâini reale și păstrează patru capturi inline. HTML-ul reutilizat își păstrează sursa, verdictul și octeții originali.

Parcursul suplimentar de livrare folosește încă o mână pentru a verifica profilul local și checkpoint-ul cu scor după recuperarea cache-ului și înlocuirea documentului jocului, cu rețeaua oprită. Nu repetă matricea de geometrie și nu califică instalarea iPhone de sine stătătoare; acceptanța Safari are identitate proprie.

```mermaid
flowchart LR
    GAME["Adaptorul jocului"] -->|proiectează prin| CORE["Componentele nucleului portabil"]
    CORE -->|partajează contracte cu| ADAPTERS["Adaptoarele Android și Web"]
    ADAPTERS -->|conectează prin| SANITY["Sanity în browser de două mâini"]
    SANITY -->|indexează în| AUDIT["Dosar de suite cu legături relative"]
```

<details>
<summary>Legendă: limitele dovezilor</summary>

Componentele dețin combinațiile și cazurile negative deliberate, fără poze. Unitățile prealabile nu au Extent. E2E-ul scurt ilustrează acțiuni și observații reale; planurile logice egale nu dovedesc fonturile desenate nativ.

</details>

## Rapoarte și proveniență

| Raport | Rol | Verdict original |
|---|---|---|
| [WEB-TABLE-SANITY](e2e/table-sanity/extent.html) | `PRIMARY` | `PASS` |
| [shared-adapter-contracts](component/adapters/component-report.html) | `PRIMARY` | `PASS` |
| [portable-core-components](component/core/component-report.html) | `PRIMARY` | `PASS` |
| [matrix-audit-inputs](component/matrix/component-report.html) | `SUPPLEMENTAL` | `PASS` |
| [mobile-geometry-admission](governance/current/component-report.html) | `PRIMARY` | `PASS` |
| [offline-delivery-components](component/offline/extent.html) | `PRIMARY` | `PASS` |
| [PWA-PUBLIC-OFFLINE-JOURNEY](e2e/offline/extent.html) | `SUPPLEMENTAL` | `PASS` |

## Categorii

- [Componente](component/README.md)
- [E2E](e2e/README.md)
- [Guvernanță](governance/README.md)
- [Diagnostice](diagnostics/README.md)

## Limite

Raportul matricelor focalizate completează controalele părinte; nu număra de două ori metodele suprapuse. Calificarea APK curentă are propriul [index de release](../README.md).
