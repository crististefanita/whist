# Feedback Whist Lab

## Pe scurt

Priorități deschise și criterii de închidere. [Dosarul versiunii curente](../../artifacts/README.md)

## Următoarele ToDo-uri

| ToDo | Proba următoare |
|---|---|
| [RPT-03](ATF_Reporting.md#rpt-bounded-report-heap--finalizare-sigură-pentru-suite-mari) | Provoacă un eșec al rendererului Extent într-un JVM izolat. Verifică hash-urile JUnit și HTML-ului canonic, apoi refă și promovează raportul complet într-un proces nou, din aceleași capturi. |
| [Regresia motorului Whist](ATF_Ai.md#evoluția-motorului) | Rulează testele pe sursa de bază și pe trei mutații temporare independente. Fiecare aserțiune trebuie să detecteze modificarea regulii de atu obligatoriu, de câștigare a levatei sau de rupere a seriei. |

## Registre active

| Arie | Responsabilitate și criterii |
|---|---|
| [Jucători AI](ATF_Ai.md) | Inferență, estimări, calificarea politicilor pe date noi și limitele rămase de volum/recuperare ale laboratorului. |
| [Platforme și interfață comună](platform/README.md) | Calificare nativă, browser, paritate și componente comune. |
| [Raportare](ATF_Reporting.md) | Autonomie, comparații originale, alocarea rendererului și costul în afara profilurilor de intrări admise ale consumatorului. |
| [Guvernanță](ATF_Governance.md) | Adoptarea LangGraph și acceptanța livrării. |
| [Realizări Whist](ATF_Achievements.md) | Calibrarea cu jucători umani. |

## ToDo-uri prioritizate

Tabelul urmărește criteriile de acceptanță rămase, în ordinea scorului.

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | Criteriu de închidere |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Califică suprafețele pereche rămase, animația intermediară și viewport-ul inițial al mâinilor dense pe iOS și Android. [Registru](platform/ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Califică perechile funcționale și de randare rămase, păstrând rolurile observațiilor și proveniența dovezilor reutilizate. [Registru](platform/ATF_iOS.md#ios-conformance-parity) |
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
