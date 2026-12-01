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

### Ultimele subcriterii de componentă verificate — 2026-11-29

- **AI-02:** rezultatul partidelor pereche înregistrează acum nanosecundele de căutare AI per loc, separat pentru control și Joc la 0, cu ordinea execuției alternată după paritatea seed-ului. Un lot natural nou de 16 partide a trecut pentru ambele programe, 3–6 locuri și seriile pornite/oprite; a observat 0 conversii din scor exact zero în 72 de rezultate de jucător. Contractul de măsurare/ordine este verificat, nu și frecvența conversiilor, efectul asupra clasamentului sau latența reprezentativă; încălzirea și loturile mai mari rămân deschise.
- **WEB-11:** componenta comună pentru fața cărții verifică text-presentation pentru toate cele 52 de perechi rang/simbol, în forma din mână și în cea compactă de pe masă. Verificarea redării în Chrome Android pentru mâna de 17 cărți rămâne deschisă.

Acestea sunt progrese verificate în două priorități existente, nu priorități închise. Păstrați scorurile și numărul pragurilor deschise până la trecerea criteriilor de acceptanță înregistrate.

- Selectați ID-uri explicite înaintea unei iterații și numiți-le în auditul și răspunsul final.
- Un subcriteriu calificat nu închide pragul părinte; eliminați doar criteriile finalizate și precizați limita rămasă.
- Indexul prioritizează lucrări din registrele tematice; numărul rândurilor sale nu numără iterațiile finalizate.
- Această ediție are trei pachete de lucru offline și șaisprezece praguri agregate de acceptanță sau cercetare.

### Pachete de lucru offline

| ID | Prioritate | Scor | ToDo rămas și criteriul scurt de închidere |
|---|---:|---:|---|
| GOV-07 | P1 | 94 | Reconciliați edițiile executabile, inclusiv inventarul modulelor Maven, păstrând identitățile explicite de limbă; rulați controalele afectate în ambele ediții. Paritatea prozei localizate nu califică un cod diferit. [Registru](ATF_Governance.md#gov-edition-code-parity--keep-language-editions-on-the-same-executable-contract) |
| RAG-36 | P2 | 84 | Admiterea lotului compară acum ID-ul, baza, commit-ul și digestul diff-ului protejat din fiecare recipisă cu planul exact revizuit, apoi reverifică planul complet înainte de promovare. Cazurile negative resping schimbarea identității chiar dacă ID-urile controalelor rămân neschimbate. Reutilizarea mixtă a pachetelor de probe per control rămâne deschisă până când se admit independent închiderile de producție, test, runtime și dependențe comune. [Registru](ATF_Governance.md#calificarea-afirmațiilor-și-lansatoarelor) |
| LAB-02 | P2 | 82 | Calificările curatorului de producție pentru scalarea arhivei generate și recuperarea după oprire rămân active. O componentă nouă întrerupe writer-ul real al compozitorului de perechi în timpul copierii invocărilor în staging, refuză concurența, verifică revendicarea originală și hash-urile tuturor celor 4 invocări/8 jocuri, apoi recuperează cele 4 perechi. Calificarea pe o arhivă istorică externă păstrată rămâne deschisă; fixture-urile sunt generate temporar. [Registru](ATF_Ai.md#verificarea-autonomă-a-laboratorului) |

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | ToDo rămas și criteriul scurt de închidere |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Calificați interfața comună inclusă pe iOS: geometria mesei/cărților, actor/colectare, meniuri, profil, realizări, clasamente și marcaje în istoric. Implementarea reutilizează rendererul complet; acceptanța nativă pereche vizuală și a ciclului de viață rămâne deschisă. [Registru](ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Rulați comparațiile comune checkpoint/acțiuni în Workerul WebKit real și păstrați rezultatele native, apoi calificați o probă pereche Android/iPhone pentru randare și reluare locală. Reușita pe gazdă nu înlocuiește execuția nativă sau acoperirea egală a suitelor. [Registru](ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Califică pe APK actorul, geometria stabilă și mâna vizibilă în licitație/joc/AutoGame pentru 3–6 locuri, RO/EN și text mărit. [Registru](ATF_Android.md) |
| AI-01 | P1 | 91 | Calibrați inferența Hard la 2–8 cărți pe loturi noi; admiterea atomică a eșantioanelor și oracolele frecvențelor din modele finite nu stabilesc calibrarea posteriorului sau câștiguri de forță de joc. [Registru](ATF_Ai.md) |
| UI-04 | P1 | 90 | Calificați legăturile Whist montate, vizibilitatea fonturilor native și redesenarea unui proprietar vechi pe un renderer identificat; componentele controlate de legare rămân separate de acceptanța glifelor. [Registru](ATF_CardUi_Extraction.md#ui-three-module-plan) |
| ACH-01 | P1 | 90 | Componentele comune acoperă acum limitele snapshot-ului, selecția după cheie stabilă în rânduri RO/EN reconstruite, eliminarea cheilor expirate și transferul Bundle al proprietarului activității. Rămân recrearea/derularea nativă pe APK și reluarea notificărilor înainte și după confirmare. [Registru](ATF_Achievements.md) |
| RPT-03 | P1 | 90 | Componenta consumatorului califică acum volume independente pentru comparații, corpuri, eșecuri și capturi inline, plus un profil combinat, sub același heap și aceeași limită de artefact. Păstrează fiecare eșec deliberat, corpul complet și capturile declarate. Vârfurile independente de randare/navigare ale bibliotecii, reducerea copiilor integrale și recuperarea procesului consumatorului rămân deschise. [Registru](ATF_Reporting.md#rpt-bounded-report-heap--finalizare-sigură-pentru-suite-mari) |
| WEB-16 | P1 | 90 | Componenta de continuitate fără capturi verifică mâini consecutive de 8, 5 și 1 carte pentru 3–6 locuri, ancore stabile și deplasări de un pixel; respinge și depunerea unei cărți de către AI ca autorizație de recentrare a mâinii jucătorului. Calibrarea nativă și acceptanța APK/browser pe același dispozitiv rămân deschise; istoricul scorului este singura zonă cu derulare verticală. [Registru](ATF_UiBrowser.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) |
| AND-03 | P1 | 89 | Califică API 37, navigarea sistemului, reluarea, fonturile mărite și memoria pe un dispozitiv identificat. [Registru](ATF_Android.md) |
| UI-01 | P1 | 86 | Califică antetul, chenarele și notificările pe APK-urile consumatorilor și verifică nativ intrarea Unicode a numelui. [Registru](ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere) |
| UI-02 | P2 | 84 | Calificați rolurile comune ale comenzilor și acțiunilor secundare și derularea pe APK-urile consumatorilor în RO/EN cu text mărit. [Registru](ATF_CardUi_Extraction.md#acceptanța-acțiunilor-de-rezultat) |
| RAG-21 | P2 | 84 | Componentele existente dovedesc reluarea legată de sursă, populația exactă a invocărilor și paritatea raport/JUnit pentru lansatorul determinist. Nu există un coordonator LangGraph executabil sau o comparație măsurată; paritatea grafului și pragurile de recuperare/supraîncărcare rămân deschise. [Registru](ATF_Governance.md#pilot-langgraph-în-umbră) |
| AI-02 | P2 | 82 | Componenta de partide pereche raportează acum latența căutării AI per loc, separat pentru ambele brațe și ambele programe, cu ordinea alternată după paritatea seed-ului. Încă trebuie măsurate ocaziile, conversiile la 500, efectul asupra clasamentului și latența reprezentativă după încălzire, pe loturi noi suficient de mari; jocul natural rămâne separat de prefixul controlat. [Registru](ATF_Ai.md#joc-la-0) |
| WEB-07 | P2 | 79 | Califică setările, reluarea, Joacă din nou și istoricul în APK și Chrome pe același Android, în RO/EN și cu text mărit. [Registru](ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| WEB-11 | P2 | 78 | Componenta comună verifică text-presentation pentru toate perechile rang/simbol în formele din mână și compactă de pe masă. Mai trebuie calificată redarea glifelor și accesul la toate cele 17 cărți, la text mărit în Chrome Android. [Registru](ATF_UiBrowser.md#calificarea-pe-același-dispozitiv) |
| WEB-15 | P2 | 77 | Finalizează calificarea adoptării în consumatorii rămași, păstrând hash-urile JAR-urilor de execuție/teste și adaptoarele specifice jocului. [Registru](ATF_UiBrowser.md#adoptarea-pachetului-comun) |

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

Un criteriu numește comportamentul, sursa și nivelul de verificare necesar. Regula stabilă se documentează la responsabil, iar rezultatele concrete și materialele de investigație rămân externe.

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
