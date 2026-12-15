# Feedback Whist Lab

## Pe scurt

Folosește indexul pentru lucrările deschise și dovezile cerute la închidere. [Dosarul versiunii curente](../../artifacts/README.md)

## Registre active

| Arie | Responsabilitate și criterii |
|---|---|
| [Jucători AI](ATF_Ai.md) | Inferență, estimări, calificarea politicilor pe date noi și limitele rămase de volum/recuperare ale laboratorului. |
| [iOS](platform/ATF_iOS.md) | Adaptor nativ local, paritate funcțională/vizuală Android și acceptanță comună de conformitate. |
| [Android](platform/ATF_Android.md) | Istoric, persistență, geometrie și accesibilitate. |
| [Interfață comună](platform/ATF_CardUi_Extraction.md) | Limitele dintre prezentarea reutilizabilă și adaptorul Whist: meniu, profil, masă, istoric și animații. |
| [Browser](platform/ATF_UiBrowser.md) | Viewport responsiv, tipografia meniurilor și paritatea cu APK-urile pentru adaptorul comun Edge și Chrome. |
| [Raportare](ATF_Reporting.md) | Autonomie, comparații originale, alocarea rendererului și costul în afara profilurilor de intrări admise ale consumatorului. |
| [Guvernanță](ATF_Governance.md) | Adoptarea LangGraph și acceptanța livrării. |
| [Infrastructură locală](ATF_TestInfrastructure.md) | Selecția invocărilor, reutilizarea dovezilor și infrastructura locală. |
| [Realizări Whist](ATF_Achievements.md) | Calibrarea cu jucători umani. |

## ToDo-uri prioritizate

Scorurile 1–100 exprimă prioritatea. Fiecare rând trimite la registrul care deține criteriul de închidere.

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | ToDo rămas și criteriul scurt de închidere |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Califică suprafețele pereche rămase, animația intermediară și viewport-ul inițial al mâinilor dense pe iOS și Android. [Registru](platform/ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Califică perechile funcționale și de randare rămase, păstrând rolurile observațiilor și proveniența dovezilor reutilizate. [Registru](platform/ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Califică vizibilitatea actorului activ, geometria fixă și accesul la cărți în licitare, joc și AutoGame, la 3–6 jucători, în RO/EN și cu text mărit. [Registru](platform/ATF_Android.md#acceptanța-nativă-a-proporțiilor-și-ordinii) |
| WEB-07 | P1 | 92 | Califică setările, reluarea, Joacă din nou și istoricul în APK și Chrome pe același Android, în ambele limbi și cu text mărit. [Registru](platform/ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| AI-01 | P1 | 91 | Calibrează inferența Hard la 2–8 cărți pe loturi noi independente; califică separat interpretarea distribuției posterioare și progresul strategic. [Registru](ATF_Ai.md#lacune-și-limite-de-calificare) |
| RPT-03 | P1 | 90 | Califică vârfurile izolate de randare/navigare ale bibliotecii, reducerea generică a copierilor și recuperarea procesului consumator dincolo de profilul de intrare limitat. [Registru](ATF_Reporting.md#rpt-bounded-report-heap--finalizare-sigură-pentru-suite-mari) |
| WEB-16 | P1 | 90 | Califică dimensionarea calibrată nativ și continuitatea APK/browser pe același dispozitiv; istoricul scorului rămâne singura excepție cu derulare verticală. [Registru](platform/ATF_UiBrowser.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) |
| AND-03 | P1 | 89 | Califică navigarea sistemului API 37, reluarea, textul mărit și memoria pe un dispozitiv identificat. [Registru](platform/ATF_Android.md#acceptanță-nativă-android-17) |
| UI-01 | P1 | 86 | Califică anteturile, chenarele jucătorilor, notificările și numele Unicode în APK-urile consumatoare. [Registru](platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere) |
| UI-02 | P2 | 84 | Califică rolurile comune ale acțiunilor de rezultat și derularea în APK-urile consumatoare, în ambele limbi și cu text mărit. [Registru](platform/ATF_CardUi_Extraction.md#acceptanța-acțiunilor-de-rezultat) |
| RAG-21 | P2 | 84 | Extinde calificarea dincolo de pilotul de verdict pe Windows și verifică pragurile de recuperare pentru producție prin rulări pereche pe gazde reprezentative. [Registru](ATF_Governance.md#pilot-langgraph-în-umbră) |
| AI-02 | P2 | 82 | Măsoară ocaziile de țintire a zeroului, conversiile la 500, impactul în clasament și latența pe loc după încălzire, pe loturi naturale și controlate independente. [Registru](ATF_Ai.md#joc-la-0) |
| WEB-11 | P2 | 78 | Califică glifele tuturor rangurilor/culorilor și accesul la toate cele 17 cărți în Android Chrome cu text mărit. [Registru](platform/ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| WEB-15 | P2 | 77 | Încheie verificările de adoptare la consumatorii rămași, cu hash-uri identice ale JAR-urilor runtime/test și adaptoare specifice jocului. [Registru](platform/ATF_UiBrowser.md#adoptarea-pachetului-comun) |

## Progres verificat în 0.31.1

| Probă | Rezultat |
| --- | --- |
| Reluare pe invocare | 312 PASS preluate din checkpoint. [Planul publicat](../../artifacts/0.31.1/reports/diagnostics/published-invocation-plan.json) |
| Documentație | 52 rezultate preluate, 169 invocări executate. [Selecție](../../artifacts/0.31.1/reports/diagnostics/selection-totals.json) |
| După corecția editorială | 199 PASS preluate, 10 invocări afectate și 1 FAIL reluate. [Recipisa](../../artifacts/0.31.1/reports/diagnostics/continuation-invocations.json) |
| Reluare după întrerupere | 81 PASS din execuția întreruptă. 45 invocări au necesitat execuție. [Cele două origini](../../artifacts/0.31.1/reports/diagnostics/orchestration-restart-admission.json) |
| Registrul dependențelor | Proba unui reader ADB selectează trei colecții consumatoare și păstrează rapoartele celorlalte patru. [Dovada](../../artifacts/0.31.1/reports/diagnostics/topology-reader-scope-proof.json) |
| Android | APK semnat. Planul de mentenanță nu selectează fluxuri native. [Calificare](../../artifacts/0.31.1/reports/qualification-plan.json) |
| RAG-21 | 3 recipise preluate, zero comenzi de etapă la redeschidere. [Reluare](../../artifacts/0.31.1/reports/diagnostics/rag/complete-recheck.json) |

Din cele 693 PASS urmărite în 0.31.0, am preluat 210. Au fost selectate 483 pe baza intrărilor schimbate. [Auditul checkpointului](../../artifacts/0.31.1/reports/diagnostics/checkpoint-replay-audit.json)


[Dosarul calificării](../../artifacts/0.31.1/reports/README.md)


[Dovezile din ediția 0.31.0](../../artifacts/0.31.0/reports/README.md)


## Responsabilitatea schimbării

[Regulile de feedback și închidere](../governance/ATF_Documentation.md#feedback-and-closure) definesc trierea, promovarea contractelor stabile și păstrarea dovezilor.
