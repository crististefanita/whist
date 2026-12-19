# Feedback Whist Lab

## Pe scurt

Priorități deschise și criterii de închidere. [Dosarul versiunii curente](../../artifacts/README.md)

## Progres verificat

**0.34.0** · [18 din 58 de reluări evitate](../../artifacts/0.34.0/reports/diagnostics/prior-58-carry-forward.json).

| ID | Rezultat | Dovadă |
|---|---|---|
| AND-02 | Pe profilul compact, la cinci locuri, fața cărții este complet vizibilă (142×261 px) la prima tură manuală și după un gest de derulare verticală, în EN/RO cu text la 130%. Un scenariu separat, la trei locuri, verifică accesul la toate cele 17 cărți pe ambele profiluri portret. | [Recipisa profilului compact](../../artifacts/0.34.0/reports/diagnostics/and-02/receipt.json) · [Scenariul cu 17 cărți](../../artifacts/0.34.0/reports/e2e/responsive-ui-sanity/execution.json) |
| RAG-21 | Reluarea după admiterea dovezilor și după evaluarea verdictului a păstrat recipisele originale, cu zero etape lansate. | [Recipisă](../../artifacts/0.34.0/reports/diagnostics/rag/pause-replay.json) |

Pe candidatul Android TEST la cinci locuri, EN și text 100%, locurile au rămas fixe între licitare și joc. Diagnosticul de licitare și ierarhia din jocul normal au confirmat blocarea comenzilor manuale în AutoGame. Captura vizuală pereche rămâne deschisă. [Dovezi native](../../release/and-02/README.md#poziția-locurilor-și-comenzile-autogame)

[Android Display](platform/ATF_Android.md#display-launcher-staging) s-a închis după ce lansatorul standard a compilat `PlayerNames` și a trecut matricea de componente JVM în ambele ediții.

## Registre active

| Arie | Responsabilitate și criterii |
|---|---|
| [Jucători AI](ATF_Ai.md) | Inferență, estimări, calificarea politicilor pe date noi și limitele rămase de volum/recuperare ale laboratorului. |
| [Platforme și interfață comună](platform/README.md) | Calificare nativă, browser, paritate și componente comune. |
| [Raportare](ATF_Reporting.md) | Autonomie, comparații originale, alocarea rendererului și costul în afara profilurilor de intrări admise ale consumatorului. |
| [Guvernanță](ATF_Governance.md) | Adoptarea LangGraph și acceptanța livrării. |
| [Realizări Whist](ATF_Achievements.md) | Calibrarea cu jucători umani. |

## ToDo-uri prioritizate

Tabelul arată criteriile rămase, în ordinea scorului. Progresul ediției curente se verifică în dosarul indicat mai sus.

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | Criteriu de închidere |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Califică suprafețele pereche rămase, animația intermediară și viewport-ul inițial al mâinilor dense pe iOS și Android. [Registru](platform/ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Califică perechile funcționale și de randare rămase, păstrând rolurile observațiilor și proveniența dovezilor reutilizate. [Registru](platform/ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Completează probele de actor pe profilul înalt și califică matricea AutoGame pe profilul compact, inclusiv poziția locurilor între licitare și joc. [Registru](platform/ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii) |
| WEB-07 | P1 | 92 | Compară colectarea, istoricul, setările și Joacă din nou pe același Android, în RO/EN cu text normal și mărit. [Registru](platform/ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| AI-01 | P1 | 91 | Calibrează inferența Hard la 2–8 cărți pe loturi noi independente; califică separat interpretarea distribuției posterioare și progresul strategic. [Registru](ATF_Ai.md#lacune-și-limite-de-calificare) |
| RPT-03 | P1 | 90 | Califică vârfurile izolate de randare/navigare ale bibliotecii, reducerea generică a copierilor și recuperarea procesului consumator dincolo de profilul de intrare limitat. [Registru](ATF_Reporting.md#rpt-bounded-report-heap--finalizare-sigură-pentru-suite-mari) |
| WEB-16 | P1 | 90 | Califică dimensionarea nativă și continuitatea APK–Chrome pe același Android, cu diagnosticele vizibile ale widgeturilor. [Registru](platform/ATF_UiBrowser.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) |
| AND-03 | P1 | 89 | Califică navigarea sistemului API 37, reluarea, textul mărit și memoria pe un dispozitiv identificat. [Registru](platform/ATF_Android.md#acceptanță-nativă-android-17) |
| UI-01 | P1 | 86 | Califică anteturile, chenarele, notificările și numele Unicode rămase în APK-urile consumatoare. [Registru](platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere) |
| RAG-21 | P2 | 84 | Compară reluarea cu LangGraph și reluarea deterministă pentru dosare gata de revizie și dosare blocate, pe gazde reprezentative. Verifică pragurile de adoptare. [Registru](ATF_Governance.md#pilot-langgraph-în-umbră) |
| WEB-15 | P2 | 77 | Încheie verificările de adoptare la consumatorii rămași, cu hash-uri identice ale JAR-urilor runtime/test și adaptoare specifice jocului. [Registru](platform/ATF_UiBrowser.md#adoptarea-pachetului-comun) |

## Responsabilitatea schimbării

[Regulile de feedback și închidere](../governance/ATF_Documentation.md#feedback-and-closure) definesc trierea, promovarea contractelor stabile și păstrarea dovezilor.

Consemnează propunerile de schimbare a testelor legate de surse în [registrul de guvernanță](../governance/ATF_TestChangeProposals.md).
