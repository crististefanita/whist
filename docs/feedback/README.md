# Feedback Whist Lab

## Pe scurt

Acest registru grupează lacunele, limitele de cercetare și calificările încă necesare.
Contractele stabile aparțin ghidurilor tematice; fiecare criteriu rămâne deschis până la verificarea nivelului cerut.

## Registre active

[Dosarul activ](../../release/README.md) reunește APK-ul și dovezile versiunii calificate. Candidații intermediari rămân în staging extern; [calificarea livrării](../testing/ATF_ReleaseQualification.md) condiționează înlocuirea dosarului activ.

| Arie | Responsabilitate și criterii |
|---|---|
| [Jucători AI](ATF_Ai.md) | Inferență, estimări, calificarea politicilor pe date noi și limitele rămase de volum/recuperare ale laboratorului. |
| [iOS](platform/ATF_iOS.md) | Adaptor nativ local, paritate funcțională/vizuală Android și acceptanță comună de conformitate. |
| [Android](platform/ATF_Android.md) | Istoric complet, persistență, geometrie, localizare și accesibilitate. |
| [Interfață comună](platform/ATF_CardUi_Extraction.md) | Limitele dintre prezentarea reutilizabilă și adaptorul Whist: meniu, profil, masă, istoric și animații. |
| [Browser](platform/ATF_UiBrowser.md) | Viewport responsiv, tipografia meniurilor și paritatea cu APK-urile pentru adaptorul comun Edge și Chrome. |
| [Raportare](ATF_Reporting.md) | Autonomie, comparații originale, alocarea rendererului și costul în afara profilurilor de intrări admise ale consumatorului. |
| [Guvernanță](ATF_Governance.md) | API reutilizabil, perimetru explicit și coeziunea codului. |
| [Infrastructură locală](ATF_TestInfrastructure.md) | Concurența Kitului, costul validării API și documentația executabilă a produsului. |
| [Realizări Whist](ATF_Achievements.md) | Restaurarea stării ecranului Android și calibrarea cu jucători umani. |

## ToDo-uri prioritizate

- Scorurile 1–100 exprimă prioritatea, nu calitatea sau procentul de finalizare.
- Pachetele de lucru offline și pragurile de acceptanță/cercetare își păstrează responsabilul, nivelul de verificare și criteriul de închidere.
- Selectează ID-uri înainte de lucru; elimină numai criteriile demonstrate la nivelul cerut, păstrând dovezile originale.
- ID-urile sunt unice între categorii. Registrele legate păstrează lacunele; tabelele le prioritizează, fără să numere iterațiile.

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | ToDo rămas și criteriul scurt de închidere |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Califică suprafețele pereche rămase, animația intermediară și viewport-ul inițial al mâinilor dense pe iOS și Android. [Registru](platform/ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Califică perechile funcționale și de randare rămase, păstrând rolurile observațiilor și proveniența dovezilor reutilizate. [Registru](platform/ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Califică vizibilitatea actorului activ, geometria fixă și mâinile accesibile la licitare, joc și AutoGame pentru 3–6 jucători, ambele limbi și text mărit. [Registru](platform/ATF_Android.md) |
| WEB-07 | P1 | 92 | Califică setările, reluarea, Joacă din nou și istoricul în APK și Chrome pe același Android, în ambele limbi și cu text mărit. [Registru](platform/ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| AI-01 | P1 | 91 | Calibrează inferența Hard la 2–8 cărți pe loturi noi independente; califică separat interpretarea distribuției posterioare și progresul strategic. [Registru](ATF_Ai.md) |
| RPT-03 | P1 | 90 | Califică vârfurile izolate de randare/navigare ale bibliotecii, reducerea generică a copierilor și recuperarea procesului consumator dincolo de profilul de intrare limitat. [Registru](ATF_Reporting.md#rpt-bounded-report-heap--finalizare-sigură-pentru-suite-mari) |
| WEB-16 | P1 | 90 | Califică dimensionarea calibrată nativ și continuitatea APK/browser pe același dispozitiv; istoricul scorului rămâne singura excepție cu derulare verticală. [Registru](platform/ATF_UiBrowser.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) |
| AND-03 | P1 | 89 | Califică navigarea sistemului API 37, reluarea, textul mărit și memoria pe un dispozitiv identificat. [Registru](platform/ATF_Android.md) |
| UI-01 | P1 | 86 | Califică anteturile, chenarele jucătorilor, notificările și numele Unicode în APK-urile consumatoare. [Registru](platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere) |
| UI-02 | P2 | 84 | Califică rolurile comune ale acțiunilor de rezultat și derularea în APK-urile consumatoare, în ambele limbi și cu text mărit. [Registru](platform/ATF_CardUi_Extraction.md#acceptanța-acțiunilor-de-rezultat) |
| RAG-21 | P2 | 84 | Extinde calificarea dincolo de pilotul de verdict pe Windows și verifică pragurile de recuperare pentru producție prin rulări pereche pe gazde reprezentative. [Registru](ATF_Governance.md#pilot-langgraph-în-umbră) |
| AI-02 | P2 | 82 | Măsoară ocaziile de țintire a zeroului, conversiile la 500, impactul în clasament și latența pe loc după încălzire, pe loturi naturale și controlate independente. [Registru](ATF_Ai.md#joc-la-0) |
| WEB-11 | P2 | 78 | Califică glifele tuturor rangurilor/culorilor și accesul la toate cele 17 cărți în Android Chrome cu text mărit. [Registru](platform/ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| WEB-15 | P2 | 77 | Încheie verificările de adoptare la consumatorii rămași, cu hash-uri identice ale JAR-urilor runtime/test și adaptoare specifice jocului. [Registru](platform/ATF_UiBrowser.md#adoptarea-pachetului-comun) |

## Progres verificat în 0.30.3

| Criteriu | Progres |
|---|---|
| RAG-21 | Revizia unei corecții leagă checkpointul, raportul original și inventarul corectat. Se selectează metoda corectată, cititorii afectați și rezultatele diferite de PASS. [Regula de reluare](../testing/execution/ATF_CollectionExecution.md#reviewed-draft-correction) |
| OPS-02 | Arhiva 0.30.2 leagă proveniența de fiecare colecție. Reluarea verifică recipisa grupei față de checkpoint. [Infrastructură](ATF_TestInfrastructure.md#ops-02-păstrează-dovezile-componentelor-între-continuări) |

Din 0.30.2, documentația a preluat 174 și a executat 36 invocări. După corecție a păstrat 194 rezultate și a executat 16. Au fost preluate integral 13 colecții din 0.30.2. [Dovezi](../../release/0.30.3/reports/README.md)

Corecția CRLF a oprit o încercare incompletă. 99 invocări PASS din acea încercare au fost executate din nou. [Comparația încercărilor](../../release/0.30.3/reports/diagnostics/superseded-draft.json)

OPS-02 rămâne deschis pentru cititorii cu arie largă. În orchestrare, verificarea corpusului a fost selectată pentru schimbările din recuperare. Intrările fixture-ului pot fi declarate direct. [Aria observată](../../release/0.30.3/reports/diagnostics/handoff-draft-review.json)

## Responsabilitatea schimbării

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    ISSUE["Lacună identificată"] -->|atribuie| OWNER["Responsabil"]
    OWNER -->|definește| CRITERION["Criteriu și nivel"]
    CRITERION -->|verifică| CHECK["Rezultat<br/>reproductibil"]
    CHECK -->|promovează regula în| CONTRACT["Documentul<br/>responsabil"]
```

<details>
<summary><strong>Legendă: închiderea unui criteriu</strong></summary>

- Un criteriu numește comportamentul, sursa și nivelul de verificare necesar.
- Regula stabilă se documentează la responsabil, iar rezultatele concrete și materialele de investigație rămân externe.

</details>

Core, Reporting, Console și Mock sunt consumate ca perechi binare versionate JAR/POM. Acest proiect deține verificarea contractelor pe care le folosește, proveniența perechii, integrarea locală și documentarea oricărei limitări observate; hash-ul și coordonatele sunt sursa de identitate.
[Ghidul editorial Whist](../governance/ATF_Documentation.md) deține regulile documentare și verificarea lor în checkout.

## Închiderea și promovarea

- Păstrați distincte defectul demonstrat, calificarea lipsă și ipoteza de cercetare.
- Verificați cazul nominal, refuzul relevant și identitatea surselor înainte de închidere.
- Promovați regula stabilă în ghidul său și eliminați numai criteriul demonstrat.
- Fiecare lucrare deschisă are un singur registru responsabil; README-urile explică mecanismul și trimit la acel criteriu.
- Păstrați controalele tehnice active până la reconcilierea lor explicită.
- Actualizați toate referințele la consolidare; o schimbare de director nu dovedește rezolvarea comportamentului.

## Contractul comun de autonomie

Rapoartele trebuie să se deschidă și să poată fi auditate fără runner, JAR adițional sau fișiere auxiliare. HTML-ul păstrează contextul, comparațiile și capturile inline; consumatorul verifică acest contract în [feedback-ul raportării](ATF_Reporting.md).

## Suportul comun al testelor

Kitul este consumat după perechea JAR/POM fixată. Testele locale verifică integrarea, lifecycle-ul, concurența folosită și propagarea cauzelor; rezultatele unei biblioteci nu înlocuiesc calificarea adaptorului Android sau a suitei de produs.
