# Feedback Whist Lab

## Pe scurt

Acest registru grupează lacunele, limitele de cercetare și calificările încă necesare.
Contractele stabile aparțin ghidurilor tematice; fiecare criteriu rămâne deschis până la verificarea nivelului cerut.

## Registre active

[Dosarul activ](../../release/README.md) reunește APK-ul și dovezile versiunii calificate. Candidații intermediari rămân în staging extern; [calificarea livrării](../testing/ATF_ReleaseQualification.md) condiționează înlocuirea dosarului activ.

| Arie | Responsabilitate și criterii |
|---|---|
| [Jucători AI](ATF_Ai.md) | Inferență, estimări, calificarea politicilor pe date noi și limitele rămase de volum/recuperare ale laboratorului. |
| [iOS](ATF_iOS.md) | Adaptor nativ local, paritate funcțională/vizuală Android și acceptanță comună de conformitate. |
| [Android](ATF_Android.md) | Istoric complet, persistență, geometrie, localizare și accesibilitate. |
| [Interfață comună](ATF_CardUi_Extraction.md) | Limitele dintre prezentarea reutilizabilă și adaptorul Whist: meniu, profil, masă, istoric și animații. |
| [Browser](ATF_UiBrowser.md) | Viewport responsiv, tipografia meniurilor și paritatea cu APK-urile pentru adaptorul comun Edge și Chrome. |
| [Raportare](ATF_Reporting.md) | Autonomie, comparații originale, alocarea rendererului și costul în afara profilurilor de intrări admise ale consumatorului. |
| [Guvernanță](ATF_Governance.md) | API reutilizabil, perimetru explicit și coeziunea codului. |
| [Infrastructură locală](ATF_TestInfrastructure.md) | Concurența Kitului, izolarea configurației și costul validării API. |
| [Realizări Whist](ATF_Achievements.md) | Restaurarea stării ecranului Android și calibrarea cu jucători umani. |

## ToDo-uri prioritizate

- Scorul 1–100 exprimă prioritatea în fiecare categorie, nu calitatea ori procentul de finalizare.
- Pachetele offline au criterii delimitate de componentă/guvernanță; pragurile de acceptanță și cercetare păstrează cerințele de dispozitiv, consumator, bibliotecă ori date noi.
- Fiecare ID este unic între categorii și indică registrul proprietar.

- Selectați ID-uri explicite înaintea unei iterații și numiți-le în auditul și răspunsul final.
- Un subcriteriu calificat nu închide pragul părinte; eliminați doar criteriile finalizate și precizați limita rămasă.
- Indexul prioritizează lucrări din registrele tematice; numărul rândurilor sale nu numără iterațiile finalizate.
- Tabelele definesc inventarul activ; un control structural trecut nu închide un prag de acceptanță pe dispozitiv sau de cercetare.

### Pachete de lucru offline

| ID | Prioritate | Scor | ToDo rămas și criteriul scurt de închidere |
|---|---:|---:|---|
| RAG-36 | P2 | 84 | Admite independent pachetele mixte de probe per control, după închiderea dependențelor de producție, test, runtime și comune. [Registru](ATF_Governance.md#calificarea-afirmațiilor-și-lansatoarelor) |
| LAB-02 | P2 | 82 | Califică validarea completă, copierea, publicarea și recuperarea corpusului pe o arhivă aleasă independent, la dimensiunea și bugetul de resurse declarate. [Registru](ATF_Ai.md#verificarea-autonomă-a-laboratorului) |

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | ToDo rămas și criteriul scurt de închidere |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Califică suprafețele pereche rămase, animația intermediară și viewport-ul inițial al mâinilor dense pe iOS și Android. [Registru](ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Califică perechile funcționale și de randare rămase, păstrând rolurile observațiilor și proveniența dovezilor reutilizate. [Registru](ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Califică vizibilitatea actorului activ, geometria fixă și mâinile accesibile la licitare, joc și AutoGame pentru 3–6 jucători, ambele limbi și text mărit. [Registru](ATF_Android.md) |
| AI-01 | P1 | 91 | Calibrează inferența Hard la 2–8 cărți pe loturi noi independente; califică separat interpretarea distribuției posterioare și progresul strategic. [Registru](ATF_Ai.md) |
| UI-04 | P1 | 90 | Califică legăturile Whist montate, vizibilitatea fonturilor native și redesenarea de la un proprietar întârziat pe un renderer identificat. [Registru](ATF_CardUi_Extraction.md#ui-three-module-plan) |
| ACH-01 | P1 | 90 | Califică recrearea APK-ului, restaurarea poziției de derulare și reluarea notificărilor înainte și după confirmare. [Registru](ATF_Achievements.md) |
| RPT-03 | P1 | 90 | Califică vârfurile izolate de randare/navigare ale bibliotecii, reducerea generică a copierilor și recuperarea procesului consumator dincolo de profilul de intrare limitat. [Registru](ATF_Reporting.md#rpt-bounded-report-heap--finalizare-sigură-pentru-suite-mari) |
| WEB-16 | P1 | 90 | Califică dimensionarea calibrată nativ și continuitatea APK/browser pe același dispozitiv; istoricul scorului rămâne singura excepție cu derulare verticală. [Registru](ATF_UiBrowser.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) |
| AND-03 | P1 | 89 | Califică navigarea sistemului API 37, reluarea, textul mărit și memoria pe un dispozitiv identificat. [Registru](ATF_Android.md) |
| UI-01 | P1 | 86 | Califică anteturile, chenarele jucătorilor, notificările și numele Unicode în APK-urile consumatoare. [Registru](ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere) |
| UI-02 | P2 | 84 | Califică rolurile comune ale acțiunilor de rezultat și derularea în APK-urile consumatoare, în ambele limbi și cu text mărit. [Registru](ATF_CardUi_Extraction.md#acceptanța-acțiunilor-de-rezultat) |
| RAG-21 | P2 | 84 | Implementează un pilot opțional LangGraph în umbră și compară paritatea grafului, recuperarea idempotentă și costul coordonării cu runnerul determinist. [Registru](ATF_Governance.md#pilot-langgraph-în-umbră) |
| AI-02 | P2 | 82 | Măsoară ocaziile de țintire a zeroului, conversiile la 500, impactul în clasament și latența pe loc după încălzire, pe loturi naturale și controlate independente. [Registru](ATF_Ai.md#joc-la-0) |
| WEB-07 | P2 | 79 | Califică setările, reluarea, Joacă din nou și istoricul în APK și Chrome pe același Android, în ambele limbi și cu text mărit. [Registru](ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| WEB-11 | P2 | 78 | Califică glifele tuturor rangurilor/culorilor și accesul la toate cele 17 cărți în Android Chrome cu text mărit. [Registru](ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| WEB-15 | P2 | 77 | Încheie verificările de adoptare la consumatorii rămași, cu hash-uri identice ale JAR-urilor runtime/test și adaptoare specifice jocului. [Registru](ATF_UiBrowser.md#adoptarea-pachetului-comun) |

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
<summary>Legendă: închiderea unui criteriu</summary>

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
