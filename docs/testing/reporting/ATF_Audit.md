# Contractul verificării publicării

## Pe scurt

Publicarea trebuie să păstreze rezultatul evaluat și relația dintre invocare, comparație și captură. Verificarea urmărește separat inputul tipizat, transformarea către HTML și comportamentul interactiv al prezentării.

## Suprafețe de control

```mermaid
flowchart LR
    RECEIPT[Înregistrări originale] -->|compune| INPUT[Datele consumatorului]
    INPUT -->|publică prin API| HTML[HTML autonom]
    RECEIPT -->|definește identitatea| DATA[Audit de date]
    DATA -->|confruntă| HTML
    BROWSER[Revizie interactivă] -->|verifică navigarea| HTML
```

<details>
<summary><strong>Legendă: același conținut, verificări distincte</strong></summary>

- Auditul datelor verifică proprietatea și valorile publicate.
- Revizia interactivă verifică accesul la acele valori, capturi și stări ale prezentării; ea nu execută din nou jocul.

</details>

## Invariante

Contractele verificate au proprietari expliciți; auditul le confruntă cu datele capturate:

| Contract | Sursă responsabilă |
|---|---|
| Invocare, acțiune, comparație și PNG | [Contractul Android](ATF_Android.md). |
| Populație, valori integrale, grupare și refuz | [Politica prezentării](ATF_Presentation.md). |
| Interval original și axele sale | [Contractul temporal](ATF_PhaseTiming.md). |
| Proveniență, pointer și acceptanță pe scop | [Predarea rezultatelor](ATF_Handoff.md). |

Pentru fiecare proprietate, oracolul auditului citește sursa originală și localizează proprietarul exact în rezultat. Găsirea globală a unei valori sau a unui hash nu demonstrează asocierea corectă.

## Controale și mutații

| Proprietate | Control negativ |
|---|---|
| Identitatea comparației | Mutarea unei valori sau a unui verdict către alt proprietar este refuzată. |
| Completitudine | Un fragment lipsă, reordonat sau modificat nu trece auditul. |
| Captură | Schimbarea payload-ului ori a referinței PNG este detectată. |
| Timp | Intervalul atribuit altui flow sau faze este respins. |
| Semantica acțiunii | Atribuirea falsă a driverului și confundarea dispatch-ului cu succesul UI sunt refuzate. |
| Navigare | Valorile și imaginile rămân accesibile după deschidere, închidere și schimbarea proprietarului. |
| Populație | O invocare JUnit eliminată din HTML ori reasociată altei parametrizări este detectată; egalitatea totalurilor singure este insuficientă. |

Implementarea verificării este legată de contractul exercitat:

- [LearningReportHtmlAudit](../../../atf-tests/src/main/java/atf/tests/learning/LearningReportHtmlAudit.java) confruntă datele și scopul HTML-ului cu înregistrările selectate.
- [LearningRunReportContractTest](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) verifică publicarea și mutațiile deliberate ale datelor.
- [Conversia PNG pe Android](../../../atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java) verifică numele și octeții originali. [Reluarea observației](../../../atf-tests/src/test/java/atf/tests/contracts/LegacyUiMediaReportContractTest.java) verifică încorporarea în raport și asocierea cu punctul de control.

## Calificarea unui producător

Un E2E ilustrat în navigator urmărește un singur viewport lizibil și un flux coerent de joc. Testele de componentă dețin combinațiile de viewport, scară a textului, limbă și număr de locuri.

| Înregistrare | Contract obligatoriu |
|---|---|
| Pas | Păstrează acțiunea sau observația, stările originale înainte/după, comparațiile individuale așteptat/observat și verdictele evaluate; extremele finale nu înlocuiesc verificările fiecărei depuneri. |
| Responsabilitate | Distinge comenzile reale ale driverului de observațiile jocului AI. |
| Geometrie | Compară independent chenarele, rândurile ajustate, rezerva mâinii private și cărțile depuse; o eliminare umană confirmată poate recentra intenționat evantaiul. |
| Timp | Păstrează intervalul original observat separat de timpul execuției publicării. |
| Capturi | Păstrează dimensiunile originale în pixeli și pasul producător, inclusiv referințele la PNG-uri identice stocate o singură dată în același HTML; `Overview` rămâne standard. |

[Componentele publicării](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) exercită pașii ordonați, proprietatea stărilor înainte/după, imaginile inline, rândurile explicite de aserțiuni și refuzul anterior publicării. Aserțiunile goale sau lipsă, stările originale absente, ID-urile duplicate și rezultatele contradictorii ale pasului/cazului nu pot produce un raport HTML acceptat. Intrările istorice agregate sunt etichetate drept rezumate în locul prezentării retroactive ca parcursuri înregistrate.

Fiecare producător se califică pe suprafața API efectiv folosită. Trecerea unui publicator nu califică implicit alt adaptor sau revizia sa interactivă.

1. Identificați intrarea, invocările native, sursele, bibliotecile și proprietarul fiecărei capturi.
2. Confruntați toate comparațiile originale, inclusiv ultimul rând și continuările grupurilor; valorile integrale și verdictele rămân asociate aceleiași invocări.
3. Injectați lipsuri, proprietari greșiți, intervale imposibile și referințe alterate; publicarea ori auditul trebuie să refuze datele corupte.
4. Verificați separat navigarea, secțiunile pliabile, imaginile și revenirea cu contextul păstrat pe HTML-ul identificat prin hash.
5. Păstrați nivelurile executate și limitele în înregistrarea externă; [predarea rezultatelor](ATF_Handoff.md) decide acceptanța scopului.

### Inventarul guvernat al producătorilor

[Inventarul producătorilor](../../../config/report-producers.json) identifică fiecare constructor direct al rendererului Extent sau de rezervă din sursele Java guvernate. [Componentele inventarului](../../../atf-tests/src/test/java/atf/tests/governance/source/reporting/ReportProducerInventoryComponentTest.java) parsează sintaxa, reconciliază populația exactă și verifică metodele de calificare declarate. Emitenții noi, duplicați, expirați sau necalificați opresc controlul; rendererii sintetici ai testelor sunt clasificați explicit drept fixture-uri.

| Graniță | Contract de calificare și refuz |
|---|---|
| Producătorul comun Jupiter | [Controalele de execuție reală](../../../atf-test-android/src/test/java/atf/android/component/AndroidComponentReportContractTest.java) acoperă PASS, aserțiune eșuată, eroare de execuție, execuție abandonată, lipsa aserțiunilor din corp și invocări parametrice distincte prin Extent și rendererul de rezervă. Valorile și cauzele originale integrale rămân în HTML. |
| Puntea Gradle | [Componentele punții](../../../whist-lab-app/test-audit/src/test/java/atf/gradle/audit/GradleAuditBridgeComponentTest.java) reconciliază identitățile JUnit independente cu HTML și refuză adaptoarele lipsă, invocările pierdute, comparațiile șterse și chitanțele duplicate. |
| Decoratorul raportului de joc | [Componentele publicării](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java) păstrează comparațiile integrale ale fiecărui proprietar, eșecul final și corpul obligatoriu pentru fiecare politică de detaliu și renderer declarate. |
| Publicatorul traseului Android | [Componentele traseului](../../../atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java) păstrează acțiunile, observațiile, comparațiile și cauzele de eșec originale; imaginile și intrările obligatorii lipsă sunt refuzate. |
| Publicatorul browserului | [Componentele browserului](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) păstrează stările înainte/după ordonate, comparațiile și proprietarii imaginilor; intrările incorecte sau contradictorii sunt refuzate înainte de crearea HTML. |
| Agregatul XML vechi | Intrarea de compatibilitate refuză calificarea: totalurile nu pot reconstitui comparațiile originale ale componentelor. Folosiți HTML-ul canonic al suitelor și traseele capturate. |

| Rezultat sau identitate | Regula de păstrare |
|---|---|
| Eroare de execuție | Păstrează execuția eșuată cu excepția originală; nu o transforma în refuz așteptat trecut. |
| Abandonare | Păstrează SKIP. |
| Refuz controlat | Trece numai când refuzul așteptat este comparat și capturat. |
| Parametri | Păstrează identități independente ale invocărilor chiar dacă valorile afișate se repetă. |

Calificarea cere comparații utile: o valoare Boolean sau un tip de excepție au nevoie de o descriere a invariantului când valorile singure nu explică proprietatea. Locațiile din sursă ajută trasabilitatea fără să înlocuiască sensul. O componentă fără aserțiuni capturate în corp este necalificată; reconcilierea independentă JUnit/HTML refuză o invocare omisă integral de adaptor.

Calificarea inventarului nu certifică interactivitatea browserului, pixelii nativi, costul memoriei pentru suite mari sau rapoartele istorice. Aceste granițe de acceptanță rămân explicite și își păstrează dovezile originale.

## Agregarea componentelor pe sursa live

[Lansatorul componentelor](../../../scripts/run-component-suites.ps1) execută intrările primare de componentă din [catalogul Maven](../../../config/atf-test-suites.json), colecțiile Gradle declarate ale aplicației și selecția distinctă a bibliotecii UI comune. Compilarea și cache-ul Maven aparțin unei copii TMP; fiecare modul și selecție Gradle produce propriul HTML Extent cu invocări distincte, comparațiile evaluate și proveniența surselor. Rapoartele Gradle nu se concatenează într-un raport sintetic.

```mermaid
flowchart LR
    SOURCE[Surse înghețate] -->|compilează| SUITE[Suită primară]
    SUITE -->|execută| JUNIT[Inventar JUnit]
    SUITE -->|capturează| AUDIT[Input și comparații]
    AUDIT -->|publică| HTML[HTML agregat]
    JUNIT -->|confruntă identități și rezultate| HTML
```

<details>
<summary><strong>Legendă: execuție nouă și captură originală</strong></summary>

- Receipt-ul JUnit este independent de receipt-ul publicat în HTML.
- [Confruntarea](../../../atf-tests/src/main/java/atf/tests/reporting/aggregate/ComponentReportCoverage.java) refuză identități lipsă, suplimentare ori duplicate și verdicte diferite; totalurile egale nu sunt suficiente.
- Fiecare responsabil primar de componente are un HTML canonic, propriul receipt și inventarul comun al surselor.
- Receipt-ul de componente pe sursă declară separat `apkQualification`; asocierea cu APK-ul cere calificarea candidatului.
- [Indexul versiunii active](../../../artifacts/README.md) păstrează rapoartele și identitățile concrete.

</details>

| Frontieră | Contract |
|---|---|
| Captură | Aserțiunile auditate păstrează evaluarea JUnit; fazele și cauzele aparțin invocării originale. O componentă fără comparații auditate în corp eșuează explicit. |
| Adaptor | Înregistrările explicite pe metodă, clasă sau clasă exterioară `@Nested` au prioritate. Lansatorul completează lipsa adaptorului, iar lansările JUnit independente își păstrează contextul și populația. |
| Publicare | Un owner comun per suită; numele controlat combină metoda și ordinalul, iar display name-ul JUnit original rămâne input textual integral. Receipt-urile păstrează ID-ul parametrizării, rezultatul și numărul comparațiilor; corpurile lungi se reconstruiesc din părți ordonate. |
| Calificare HTML | Profilul așteptat provine din captură, independent de fișierul publicat. Etichetele vizibile se confruntă cu spațiile normalizate conform HTML; etichetele publicate, valorile și corpurile originale rămân păstrate. |
| Proveniență | HTML-ul indică amprenta surselor, configurația și cardinalitatea inventarului; manifestul unic de hash-uri este metadată tehnică a distribuției. Comparațiile și inputurile testului rămân în HTML, fără copii XML. |
| Dimensiunea părților | `InputPartCharacters` configurează corpurile integrale ale agregatului, păstrând preview-ul aserțiunilor și valorile evaluate. Părțile mai mari evită multiplicarea marcajelor HTML; nu elimină text și nu schimbă bugetul semantic al componentei testate. |
| Domeniu | Execuția califică sursa și suitele Maven și Gradle declarate. Nu califică un APK și nu execută interacțiuni Android; E2E rămâne selecție separată. |

Din rădăcina proiectului, cu JDK, Android SDK 36 și cache-urile Maven/Gradle pregătite:

```powershell
.\scripts\run-component-suites.ps1 -JavaHome '<cale-JDK>' -MavenCache '<cache-Maven>'
```

Rezultatele rămân externe. Copierea selectivă în dosarul unei livrări păstrează explicit domeniul sursă, distinct de calificarea APK-ului; verificarea finală confruntă HTML-ul detașat înaintea eliminării oricărei dovezi originale.

### Integritatea inventarului

[Inventarul comun](../../../scripts/Get-AtfSourceInputs.ps1) alimentează lansatoarele de componente și guvernanță. Directoarele generate se exclud la granițele proiectului și modulelor declarate; dosarul de livrare se exclude numai la rădăcina proiectului. Numele unui pachet nu justifică omiterea sursei: segmente precum `release`, `target` și `build` rămân inventariate în arborii sursă, inclusiv rădăcinile Maven configurate și cele suplimentare din politică.

Manifestul include și fișierele fără extensie, precum înregistrările extensiilor. Căile indirecte neinventariate sunt refuzate. [Controalele inventarului](../../../atf-tests/src/test/java/atf/tests/governance/support/LauncherSourceInventoryComponentTest.java) confruntă populația Java declarată și detectează adăugări, ștergeri și modificări.

O corecție ulterioară a inventarului produce o identitate nouă; nu rescrie amprenta unei execuții istorice.

[Copierea în staging](../../../scripts/Copy-AtfSourceInputs.ps1) folosește chiar manifestul capturat, fără o a doua listă de excluderi după numele directorului. Hash-ul fiecărei copii trebuie să coincidă cu intrarea; o modificare intervenită înaintea compilării este refuzată.

## Citirea unui raport

[Puntea Gradle](../components/ATF_GradleComponents.md) aplică aceleași contracte pentru JUnit 4, cu identitatea originală a parametrizării și context capturat înaintea comparației. Intenția publicării este metadată provenită din execuție și se verifică separat de HTML; un profil fără HTTP nu inventează transport. XML-ul rămâne numai oracol temporar pentru selecțiile migrate.

README-ul dosarului indică întâi raportul canonic, scopul și identitatea verificată. HTML-ul păstrează datele necesare verdictului; README-ul orientează cititorul și explică selecția, suprapunerile și dovezile auxiliare justificate.

| Ordine | Ce confruntăm |
|---|---|
| Context | Tipul verificării, sursele și bibliotecile, profilul și, pentru Android, APK-ul/dispozitivul efectiv. Momentul publicării se distinge de execuție. |
| Invocare | Clasa, metoda și parametrii aleși; setup-ul ori restaurarea apar numai dacă au avut loc și sunt delimitate de corp. |
| Componentă | Inputul integral și `Component assertions` din faza evaluării: numele invariantului, expected independent, actual și verdict. |
| Android | Acțiunea expediată, observația proaspătă, comparația și PNG-ul aceleiași stări. Acceptarea ADB și succesul tranziției au dovezi separate. |
| Eșec | Cauza primară, comparațiile trecute anterior și erorile secundare de curățare; Fails păstrează accesul la proprietarul original. |
| Închidere | Populația executată/publicată, cazurile omise și limitele reviziei; durata scenariilor nu se confundă cu timpul total al suitei. |

- **Sens:** când `true/false`, un număr ori o clasă de excepție nu explică proprietatea, comparația are mesaj declarativ despre obiect și invariant. Referința la linia sursei ajută trasabilitatea, fără a înlocui explicația.
- **Refuz așteptat:** `assertThrows` poate trece când operația refuză exact intrarea cerută; raportul arată așteptarea evaluată. Un eșec injectat intenționat al invocării rămâne FAIL, chiar dacă acceptanța publicatorului așteaptă acel eșec.
- **Mediu:** instrumentul care inspectează HTML-ul este auditorul raportului. Folosirea Playwright pentru această revizie nu transformă interacțiunea Android în automatizare Playwright.

## Revizia interactivă minimă

1. Identificați hash-ul HTML-ului final și copiați-l singur într-un director gol; blocați resursele externe și declarați browserul folosit.
2. Porniți din starea inițială a raportului și alegeți un proprietar reprezentativ; pentru un arbore mare, deschideți ramura necesară.
3. Verificați deschiderea și închiderea grupului de aserții, accesul la ultima comparație și independența vecinului; adăugați Enter/Space și focus când schimbarea afectează aceste controale.
4. Deschideți inputul integral, inclusiv valori peste preview și text care arată ca HTML; el rămâne text sigur, la invocarea corectă.
5. Când există captură, deschideți PNG-ul integral și reveniți la aceeași ramură. Proba păstrează proporțiile, rezoluția originală și contextul.
6. Înregistrați proprietarii și controalele verificate, verdictul și limitele. Calificați separat Extent și fallback când schimbarea afectează ambele suprafețe.

Revizia acoperă ramurile declarate. Reducerea la o probă reprezentativă cere aceeași implementare de prezentare; o ramură nouă, un eșec sau o problemă de acces primește propria probă.

## Admiterea livrabilului detașat

[StandaloneReportContract](../../../atf-tests/src/main/java/atf/tests/reporting/autonomy/StandaloneReportContract.java) verifică fișierul detașat față de SHA-256 original calificat și refuză resurse de audit externe, anexe XML și capturi încorporate fără destinație. Recalcularea hash-ului unui raport modificat nu autorizează o dependență externă. Valorile modificate sau proprietarii reasociați invalidează sigiliul original.

[Cititorul offline](../../../atf-ui-browser/tests/review-detached-reports.mjs) consumă un manifest care acoperă fiecare producător primar din [inventar](../../../config/report-producers.json). Copiază numai HTML, blochează rețeaua și verifică fila `Overview` standard, proprietarul original, ultima comparație, ultimul corp integral, imaginea încorporată și revenirea la același proprietar. Cititorul înregistrează propriul verdict al reviziei fără să schimbe PASS, FAIL, eroarea sau abandonul producătorului.

[Testul unitar al revizuirii offline](../../../atf-tests/src/test/java/atf/tests/reporting/autonomy/DetachedReviewUnitTest.java) verifică inventarul producătorilor principali, identitatea raportului și observațiile obligatorii prin trei cazuri Node.

- **Execuție:** director extern nou, browser explicit, executabil Java și classpath calificat; UTF-8 la granița Java/Node.
- **Dovezi separate:** jurnalele auxiliare ori recipisele semnăturii cer scop declarat și nu substituie valori necesare auditului HTML.
- **Istoric:** rapoartele imuabile păstrează materialul unic încă necalificat pentru eliminare.

## Limite

Trecerea auditului structural nu demonstrează singură lizibilitatea sau navigarea interactivă. Verificarea publicării nu certifică o nouă execuție Android sau puterea politicii jocului.

[Politica de prezentare](ATF_Presentation.md) · [Contractul Android](ATF_Android.md) · [Arhitectura raportării](README.md)

## Interfața raportului și proprietatea dovezilor

### Publicarea verificată a componentelor

`ComponentReportPublication` deține tranzacția consumatorului. Randarea și finalizarea Reporting scriu un candidat privat; profilul declarat al scenariilor și valorile obligatorii se verifică înaintea promovării atomice. Eșecul randării, inspecției, limitei de dimensiune sau modificarea candidatului păstrează HTML-ul canonic anterior.

Eșecul procesului are o graniță separată de acceptanță. [Dovada recuperării consumatorului cu versiunea fixată a rendererului Extent](../../../artifacts/qualification/report-consumer-recovery/README.md#recuperarea-consumatorului)

| Graniță | Obligația componentei |
|---|---|
| Limită de resurse | JVM-urile izolate folosesc un heap mic declarat, epuizarea reală prin alocări și terminarea abruptă a VM-ului în randare și verificare. |
| Etapă persistentă | Persistă ultima etapă începută înainte de lucru; absența finalizării lasă o chitanță incompletă în loc de reușită. |
| Rezultate originale | Păstrează octeții canonici anteriori și rezultatele JUnit originale ca surse autoritare după eșec. |
| Recuperare | Un proces nou finalizează inspecția și promovarea înainte ca propriul candidat să devină canonic. |
| Limită de calificare | Operațiile de randare controlate califică protocolul tranzacțional, nu alocările rendererului generic sau recuperarea după căderea sistemului de operare. |

```mermaid
flowchart LR
    CAPTURE["Capturi originale ale invocărilor"] -->|randează| PRIVATE["HTML privat"]
    PRIVATE -->|inspectează intenția originală| VERIFY["Profil și sigiliu de octeți"]
    VERIFY -->|acceptă| FINAL["HTML canonic"]
    PRIVATE -->|respinge| DIAG["Chitanța etapei și candidatul disponibil"]
```

<details>
<summary><strong>Legendă: rezultatul testului și rezultatul publicării</strong></summary>

- Publicarea nu rescrie rezultatele JUnit și nu transformă o comparație eșuată în PASS.
- Jurnalul capturilor și chitanța JUnit originală rămân independente de promovarea HTML.
- Un candidat păstrat este dovadă de diagnostic, nu raport canonic calificat.

</details>

| Etapa din chitanță | Semnificație |
|---|---|
| `RENDER_AND_FINALIZE` | Sesiunea Reporting fixată randează și injectează intern navigația; consumatorul nu poate măsura independent cele două operații. |
| `VERIFY` | Verifică dimensiunea artefactului, inventarul declarat și octeții neschimbați. Sigiliile consumatorului citesc incremental fișierul; nu materializează încă un șir HTML complet. |
| `PROMOTE` | Folosește coordonatorul comun de publicare atomică după verificare. |

- [Profilul de memorie](../../../config/report-heap-profile.json) declară profilul de bază și variante independente pentru volumul comparațiilor, volumul corpurilor, densitatea eșecurilor și volumul capturilor, sub același heap al procesului copil, timeout și limită de artefact. Procese izolate verifică fiecare comparație eșuată, valorile complete între părțile corpurilor și payload-uri PNG inline repetate. Fixture-urile nu se numără ca invocări JUnit suplimentare sau poze ale produsului.
- Verificatorul citește în flux textul decodat din elementele PRE, inclusiv valorile împărțite între secțiuni. Plafonul de memorie și termenul procesului copil se aplică tuturor celor șase profiluri de randare. [Recipisa calificării](../../../artifacts/qualification/reporting-heap-qualification.json)

- Producătorul împarte textul obligatoriu folosind aceeași limită transmisă rendererului. Etichetele fragmentelor nu dovedesc valorile complete: un oracol incremental independent verifică fiecare proprietar și sufix original între fragmente și respinge trunchierea la preview chiar dacă inventarul încă se potrivește.

- Chitanțele păstrează durata, heap-ul folosit înainte și după fiecare etapă și limite superioare cumulative ale vârfurilor din pool-urile de memorie. Limita cumulativă nu este vârful izolat al unei etape. Diagnosticele păstrează tipul excepției originale și etapa; oprirea bruscă a procesului lasă ultima etapă începută pentru runnerul proprietar.

- Limita implicită a artefactului este 64 MiB și se configurează prin `atf.component.report-max-bytes`. Limita de octeți nu garantează universal heap-ul: structura DOM, volumul corpurilor și capturile rămân dimensiuni distincte. Vârfurile separate pentru randare și navigație și reducerea copiilor generice țin de proprietarul Reporting; creșterea heap-ului nu le califică singură.

- Fila `Overview` din Extent păstrează panoul standard al bibliotecii `Reporting`. Producătorii rapoartelor nu injectează galerii de capturi, controale de joc sau secțiuni proprii în această filă.

- PNG-urile capturate se încorporează în scenariul și faza originale prin API-ul public de dovezi UI. Cadrele doar observate nu inventează aserțiuni sau un rezultat nou al jocului.

- Previzualizările comparațiilor păstrează limita standard de 240 de caractere; corpurile intrărilor originale rămân complete în secțiunile pliante ale cazului, cu trunchierea afișării corpurilor dezactivată pentru acest producător.

- Structura rapoartelor este în engleză: nume de suite, faze, etichete ale dovezilor și explicații de diagnostic. Textele originale ale aplicației, capturile localizate RO/EN și valorile măsurate rămân neschimbate. Fiecare captură își păstrează titlul și cazul proprietar; toate comparațiile selectate și rezultatul original rămân accesibile în HTML-ul autonom.

- Componentele producătorului verifică fila standard `Overview`, structura în engleză, primul și ultimul caz, cadrele multiple, valorile lungi complete și rezultatele eșuate. Imaginile lipsă, externe sau invalide se refuză înaintea creării raportului. Dovezile release-urilor deja sigilate rămân imuabile; republicarea înregistrează separat identitatea dovezii originale și revizia producătorului.
