# Dosarul curent al testelor Web

## Pe scurt

Componente legate de sursă, un parcurs primar la masă și probe focalizate offline/Safari. Dosarul rămâne `OPEN` pentru comparația APK/Chrome pe același dispozitiv Android.

## Parcurs de lectură

Componentele dețin combinațiile; E2E-ul primar verifică două mâini reale și păstrează patru capturi inline. HTML-ul reutilizat își păstrează sursa, verdictul și octeții originali.

- [Manifestul dosarului](index.json) înregistrează snapshotul publicării, rolurile rapoartelor și rezultatele originale. Folosește [recipisa fișierelor publice](e2e/offline/public-assets.json) pentru publicarea înregistrată și [recipisa testului mesei](e2e/table-sanity/execution.json) pentru execuția observată în browser.
- Proba de livrare offline folosește o mână pentru a verifica păstrarea profilului/checkpoint-ului local după recuperarea cache-ului și înlocuirea documentului fără rețea.
- Proba Safari folosește o mână și repornirea completă a Safari pe un simulator iPhone. Niciuna nu califică ciclul de viață al aplicației instalate pe ecranul principal sau paritatea completă a pixelilor Android/iOS.

```mermaid
flowchart LR
    GAME["Adaptorul jocului"] -->|proiectează prin| CORE["Componentele nucleului portabil"]
    CORE -->|partajează contracte cu| ADAPTERS["Adaptoarele Android și Web"]
    ADAPTERS -->|conectează prin| SANITY["Sanity în browser de două mâini"]
    SANITY -->|indexează în| AUDIT["Dosar de suite cu legături relative"]
    ADAPTERS -->|verifică ciclul de viață prin| DELIVERY["Probe scurte de livrare"]
    DELIVERY -->|indexează în| AUDIT
```

<details>
<summary>Legendă: limitele dovezilor</summary>

- Componentele dețin combinațiile și cazurile negative deliberate, fără poze.
- Unitățile prealabile nu au Extent.
- E2E-ul scurt ilustrează acțiuni și observații reale; planurile logice egale nu dovedesc fonturile desenate nativ.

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
| [IOS-SAFARI-JOURNEY](e2e/safari/extent.html) | `SUPPLEMENTAL` | `PASS` |

## Categorii

- [Componente](component/README.md)
- [E2E](e2e/README.md)
- [Guvernanță](governance/README.md)
- [Diagnostice](diagnostics/README.md)

## Limite

Raportul matricelor focalizate completează controalele părinte; nu număra de două ori metodele suprapuse. Calificarea APK curentă are propriul [index de release](../README.md).
