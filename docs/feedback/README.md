# Feedback Whist Lab

## Pe scurt

Priorități deschise și criterii de închidere. [Dosarul versiunii curente](../../artifacts/README.md)

## Registre active

| Arie | Responsabilitate și criterii |
|---|---|
| [Jucători AI](ATF_Ai.md) | Inferență, estimări, calificarea politicilor pe date noi și limitele rămase de volum/recuperare ale laboratorului. |
| [Platforme și interfață comună](platform/README.md) | Calificare nativă, browser, paritate și componente comune. |
| [Raportare](ATF_Reporting.md) | Memoria la randare și compactarea în producție cu păstrarea dovezilor de audit. |
| [Guvernanță](ATF_Governance.md) | Adoptarea LangGraph și acceptanța livrării. |
| [Realizări Whist](ATF_Achievements.md) | Calibrarea cu jucători umani. |

## ToDo-uri prioritizate

Tabelul urmărește criteriile de acceptanță rămase, în ordinea scorului.

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | Criteriu de închidere |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Califică suprafețele pereche rămase, animația intermediară și viewport-ul inițial al mâinilor dense pe iOS și Android. [Registru](platform/ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Califică perechile funcționale și de randare rămase, păstrând rolurile observațiilor și proveniența dovezilor reutilizate. [Registru](platform/ATF_iOS.md#ios-conformance-parity) |
| WEB-07 | P1 | 92 | Compară ultima carte, colectarea și istoricul cu ajustări, de la același checkpoint APK–Chrome. Verifică setările, Realizările, Joacă din nou și redeschiderea în RO/EN cu text normal și mărit. [Registru](platform/ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| AI-01 | P1 | 91 | Extinde evaluarea propunerilor Hard la mâini mai timpurii și la propuneri cu atu și stoc. Califică separat calibrarea pe poziții independente și progresul strategic. [Registru](ATF_Ai.md#lacune-și-limite-de-calificare) |
| RPT-03 | P1 | 90 | Califică reducerea scrierilor integrale în fluxurile acceptate ale bibliotecii și verifică impactul asupra memoriei pe profiluri reprezentative de producție. [Registru](ATF_Reporting.md#rpt-bounded-report-heap--finalizare-sigură-pentru-suite-mari) |
| WEB-16 | P1 | 90 | Califică dimensionarea nativă și continuitatea APK–Chrome pe același Android, cu diagnosticele vizibile ale widgeturilor. [Registru](platform/ATF_UiBrowser.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) |
| AND-03 | P1 | 89 | Califică navigarea sistemului API 37, reluarea, textul mărit și memoria pe un dispozitiv identificat. [Registru](platform/ATF_Android.md#acceptanță-nativă-android-17) |
| UI-01 | P1 | 86 | Califică anteturile, chenarele, notificările și numele Unicode rămase în APK-urile consumatoare. [Registru](platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere) |
| RAG-21 | P2 | 84 | Extinde paritatea recuperării pentru dosarele gata de revizie și blocate la alte puncte de întrerupere, pe gazde reprezentative. Verifică pragurile de adoptare. [Registru](ATF_Governance.md#pilot-langgraph-în-umbră) |
| WEB-15 | P2 | 77 | Încheie acceptanța Whist Web, inclusiv activarea explicită a chenarelor măsurate, apoi califică JAR-urile runtime/test identice și adaptoarele specifice jocului la consumatorii rămași. [Registru](platform/ATF_UiBrowser.md#adoptarea-pachetului-comun) |

## Responsabilitatea schimbării

[Regulile de feedback și închidere](../governance/ATF_Documentation.md#feedback-and-closure) definesc trierea, promovarea contractelor stabile și păstrarea dovezilor.

Consemnează propunerile de schimbare a testelor legate de surse în [registrul de guvernanță](../governance/ATF_TestChangeProposals.md).
