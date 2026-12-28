# Testarea Whist Lab pe Android

## Pe scurt

JVM verifică regulile jocului și tranzițiile controlate de stare. Verificările native folosesc aplicația `ro.whistlab.app` instalată pe un dispozitiv Android identificat și observă starea rezultată.

## Suprafețe testate

| Suprafață | Responsabil | Dovezi |
|---|---|---|
| Motor și AI | `whist-lab-app/game-core` și `ai-lab` | Reguli, licitații, levate, scoruri, persistență și evaluări reproductibile ale strategiilor. |
| Adaptor Android | `atf-test-android` | Comenzi ADB, rezervarea dispozitivului, capturi și restaurare. |
| Aplicație instalată | Scenariul Android selectat | Controale vizibile, tranziții observate, comparații independente și profilul dispozitivului. |

[Test Kit](../../lib/README.TestKit.md#scope-și-integrare) deține primitivele comune și verificările lor controlate. Consumatorul care execută adaptorul Android califică utilizarea sa concurentă.

Calificarea la consumator a suprapus două fluxuri ADB cu seriale și directoare de ieșire distincte. Cazurile au folosit un termen-limită explicit și pozitiv în ambele ediții. [Calificarea concurenței adaptorului](../../artifacts/qualification/android-adapter-concurrency/README.md)

## Pregătire și izolare

```mermaid
flowchart LR
    CONFIG["Scenariu și rută către dispozitiv"] -->|preflight| LEASE["Rezervare exclusivă"]
    APK["APK cerut și SHA-256"] -->|leagă de| INSTALL["Instalare verificată"]
    LEASE -->|admite| INSTALL
    INSTALL -->|rulează| ACTION["Acțiune pe un control vizibil"]
    ACTION -->|observă| TRACE["Stare, timp și captură"]
    EXPECTED["Așteptare independentă"] -->|compară| TRACE
    ACTION -->|încheie| CLEANUP["Restaurare și eliberare"]
```

<details>
<summary><strong>Legendă — când un flux stabilește acceptanța</strong></summary>

- Preflight-ul identifică ruta ADB, dispozitivul și scenariul. Dovada instalării leagă traseul acțiunilor de APK-ul exact.
- Oracolul compară starea așteptată cu cea observată. Succesul transportului confirmă doar că ADB a acceptat comanda.
- Restaurează modificările proprii și verifică operațiile de curățare înainte de a elibera dispozitivul.
- La întreruperea unui scenariu pe APK semnat în timpul pornirii, păstrează ierarhia originală și identifică fereastra activă înainte de a atribui eroarea. [Recuperarea utilizatorului temporar](execution/ATF_QualificationExecution.md#recuperarea-utilizatorului-temporar)

</details>

## Verificări offline

- [Colecțiile de componente](execution/ATF_Collections.md) dețin verificările JVM și precondițiile.
- [Verificările adaptorului fără dispozitiv](../../atf-test-android/README.md#verificare-fără-dispozitiv) acoperă contractele infrastructurii Android.
- [Validarea AI](../../scripts/run-whist-ai-validation.ps1) rulează experimente de strategie offline. Verificarea Android opțională observă meniul și tranziția de reluare, cu verdict propriu.

## Recuperarea stocării

```mermaid
flowchart LR
    JVM["Contracte de intrare JVM"] -->|furnizează| CASES["Cazuri de stocare ordonate"]
    HOST["Rezervare și APK original verificat"] -->|pregătește| USER["Utilizator Android temporar"]
    USER -->|rulează| NATIVE["Stocare Android reală"]
    CASES -->|selectează| NATIVE
    NATIVE -->|înregistrează| RECEIPT["Recipisa fazei"]
    NATIVE -->|restaurează| ORIGINAL["Binarul original și starea dispozitivului"]
```

<details>
<summary><strong>Legendă — cazurile de stocare și restaurarea</strong></summary>

- JVM separă checkpoint-ul absent de JSON-ul invalid, tipul greșit de preferință sau XML-ul ilizibil. Aplicația păstrează octeții corupți și raportează eroarea în limba selectată. Erorile clasamentului păstrează și ele fișierul original.
- Runnerul nativ folosește `SharedPreferences` și `AtomicFile`, inclusiv scrieri întrerupte, proces nou, recuperare exactă și mesaje de eroare RO/EN.
- Android partajează codul pachetului între utilizatori. Verifică APK-ul original instalat înainte de pregătire, apoi elimină utilizatorul propriu și restaurează APK-ul original.
- Recipisa fazei păstrează intrările, așteptările și rezultatele efective. Verificatorul refuză faze lipsă sau străine și verdicte contradictorii.

</details>

| Intrare | Configurare |
|---|---|
| Runner de instrumentare | Construiește cu `-Patf.nativeRunner=ro.whistlab.app.persistence.nativecomponent.StorageRecoveryInstrumentation`. Runnerul implicit verifică componentele istoricului. |
| Lansator nativ | Furnizează un `RunRoot` extern nou, `ApkPath`, `TestApkPath` și `OriginalApkPath`. [Lansator](../../scripts/run-native-storage-components.ps1) |
| Inventarul fazelor | Folosește ordinea și ID-urile cazurilor din proiect. [Planul fazelor de stocare](../../config/native-storage-components.json) |
| Limita probei | Componentele native de stocare păstrează comparațiile datelor și recipisele fazelor. Calificarea release-ului, afișarea randată și latența checkpoint-ului au dovezi separate. |
| Durata checkpointului | Proba nativă măsoară separat pregătirea, scrierea sincronă și salvarea completă pe firul care deține sesiunea Android. [Dovezile măsurătorilor](../../artifacts/qualification/android-checkpoint-latency/README.md) |
| Recuperare nativă pe APK-ul semnat | Cele patru faze au verificat toate cele 19 cazuri pe Android API 28. Proba a acoperit scrierile întrerupte, recuperarea exactă între procese și păstrarea datelor deteriorate, cu mesaje de eroare în ambele limbi. [Calificarea recuperării stocării](../../artifacts/qualification/android-storage-recovery/README.md) |

[Exportul replay din buildul de depanare](../../whist-lab-app/app/src/debug/java/ro/whistlab/app/fixtures/OriginalMatchReplay.java) scrie un fișier temporar lângă observație, apoi înlocuiește atomic observația cu `Os.rename`. API-ul Android de fișiere este disponibil la minSdk 24.

## E2E-ul Whist Lab

| Runner | Selecție |
|---|---|
| [Sanity responsive](../../scripts/run-whist-responsive-sanity.ps1) | Verifică afișarea pe profilele selectate. Fluxul de joc opțional rulează numai pe primul profil. |
| [Sanity APK semnat](../../artifacts/README.md) | Verifică tranzițiile esențiale din aplicație, inclusiv o mână manuală și una AutoGame când sunt selectate. |
| [Contractul responsive](reporting/ATF_Display.md) | Definește limitele profilului și configurarea probelor de afișare. |

- Selectează un checkpoint legal pentru a ajunge la scorul final sau la clasament. Matricele de reguli, scor și recuperare rămân în verificările offline. Auditează partidele istorice cu proveniența originală.
- Indică lansatorului Windows un `RunRoot` extern nou pentru recipise de instalare, APK-uri temporare, profile și exporturi de partide. Păstrează fixture-urile versionate lângă intrări.
- Selectează semantic controalele vizibile. Evaluează fiecare stare după acțiune și capturează acea stare. Păstrează distincte verdictul testului, revizia vizuală și rezultatul partidei.
- Măsoară separat așteptarea rezervării, pregătirea profilului, comenzile ADB, scenariul și restaurarea.
- Verifică originalul fiecărei capturi Extent păstrate. Reia fluxurile fără dovadă admisă pentru același APK, snapshot și profil. [Criterii de reluare](execution/ATF_QualificationExecution.md#profiluri-de-lucru-pentru-reluare)

<a id="focused-android-acceptance"></a>

## Acceptanță Android punctuală

| Observație | Dovadă |
|---|---|
| Actorul mesei | Păstrează ierarhia locurilor alături de captură. Descrierea locului include marcajul turei când profilul compact nu are un nod separat pentru insignă. |
| Locuri fixe | Compară dreptunghiurile exacte între licitare și joc. Înregistrează limitele cărții, APK-ul, limba, scara textului și profilul. |
| AutoGame | Înregistrează starea bifei la licitare și joc, checkpointul stabil pe durata pauzei, prima mutare la reluare, scorul și revenirea la licitare manuală. [Calificarea nativă a ciclului AutoGame](../../artifacts/qualification/android-autogame-lifecycle/README.md) |
| Nume Unicode | Înregistrează intrarea și lipirea nativă, selecția, al zecelea punct de cod, respingerea celui de-al unsprezecelea și numele după repornirea activității. |
| Colectarea levatei la 3–6 locuri | APK-ul de depanare semnat a fost verificat la fiecare număr de locuri pentru limitele cărților, decupare, restaurarea după anulare și colectarea normală înainte de scorul final. [Calificarea nativă a colectării](../../artifacts/qualification/android-collection-seat-matrix/README.md) |

O probă acoperă profilul, limba și numărul de locuri înregistrate. Păstrează încercarea eșuată și reia doar observația rămasă.

[Feedback Android](../feedback/ATF_Platform.md#android-native-qualification) · [Feedback UI comun](../feedback/ATF_Platform.md#shared-card-interface) · [Dovezi de release](../../artifacts/README.md)

## Profil, istoric, clasamente și serii

[Scenariul pentru înregistrări](../../atf-test-android/src/test/java/atf/android/e2e/records/WhistRecordsE2eTest.java) calculează așteptările înainte de acțiunea Android.

| Stare inițială | Comparație |
|---|---|
| Profil de jucător izolat | Salvează numele din dialog și verifică-l după relansare. În scenariul pentru înregistrări verifică resetarea și numele adversarilor. |
| Stocare de profil simulată | Verifică anularea, callback-urile întârziate, conflictul de nume, scrierea refuzată, reîncercarea, resetarea și reîncărcarea. [Componenta de profil](../../whist-lab-app/app/src/test/java/ro/whistlab/app/profile/PlayerProfileEditComponentTest.java) |
| Intrare Unicode | Verifică tastarea și lipirea a zece și unsprezece caractere non-BMP, selecția și NFC în componenta de intrare. Observația nativă acoperă focusul și selecția din tastatura sistemului. [Componenta de intrare](../../whist-lab-app/app/src/test/java/ro/whistlab/app/profile/PlayerNameInputComponentTest.java) |
| Istoric sau loc pregătit de motor | Compară primul și ultimul rând, celulele întregi, licitațiile, totalurile, etichetele de la masă, textul mărit și controalele umane inactive cât timp licitează AI. |
| Serie sau ultima carte umană pregătită | Selectează ±5 sau ±10, încheie jucând cărți în Android și verifică păstrarea scorului la relansare. Verifică pozițiile omului și ale AI în Top 20, limitele Top 10/20 și izolarea configurațiilor. |

<details>
<summary><strong>Legendă — proveniența dovezilor din scenariul pentru înregistrări</strong></summary>

- `whist.records.runRoot` leagă metadatele instalării și ale rezervării. `atf.android.artifacts` identifică directorul rezultatului. [Componentele fixture-urilor](../../atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java)
- `setup-install.json` leagă `installedPath`, `installedApkSha256` și `requestedApkSha256`. [Contractul sesiunii](../../atf-test-android/src/test/java/atf/android/e2e/records/RecordsRunContract.java) verifică proprietarul înaintea fiecărei comenzi de transport.
- Compară hash-urile fișierelor restaurate înainte de redeschiderea aplicației. Intrările de diagnostic rămân în afara clasamentului utilizatorului.
- Evaluează celula observată integral și fiecare poziție din clasament. Snapshot-ul JSON are o amprentă canonică. Recuperarea fișierelor corupte și reluarea integrală a unei partide au verificări proprii.

</details>

- `historyPresentationAcrossDeclaredPortraitProfiles` leagă jocul, acțiunile active și istoricul într-un singur traseu pe `atf.android.sanity.profiles`. Compară formatarea numărului mâinii, separatoarele și alinierea antetului. Oprește separat licitarea AI și avansarea cărților AI pe build-ul debug când investighezi afișarea.
- Denumește capturile după profil și scara textului. Păstrează directoare distincte pentru observațiile repetate.

## Sanity-ul legendei istoricului

| Control | Contract |
|---|---|
| Plan implicit | `historyLegendWrapsWithinTheDialogAndStaysFixedWhileColumnsScroll` folosește un fixture de 24 de mâini pregătit de motor și un APK identificat. Verifică RO/EN la 1,0 și 1,5 pe profilul compact și EN la 1,3 pe profilul înalt. [Profile tipizate](../../atf-test-android/src/test/java/atf/android/e2e/records/legend/LegendProfiles.java) |
| Suprascriere | `whist.history.legend.cases` acceptă până la opt cazuri unice separate prin virgulă în forma `WIDTHxHEIGHT@DPI:SCALE:EN\|RO`, cu scări 1,0–1,5. Respinge planurile invalide înainte de crearea contextului Android. |
| Oracol nativ | Observă încadrarea pe rânduri, rama fixă a legendei, deplasarea coloanelor la scara 1,5 și păstrarea istoricului. Reține acțiunea, comparația și PNG-ul pentru fiecare derulare sau navigare. |
| Limită offline | Componentele acoperă validarea planului și interpretarea XML. Fonturile randate, derularea și PNG-ul aparțin observației native. |

Restaurează exact valoarea anterioară a `font_scale`. Folosește `settings delete` când setarea era absentă. [Modelul de restaurare](../../atf-test-android/src/main/java/atf/android/evidence/FontScaleRestoration.java)

## Păstrarea rezultatelor

- Folosește serialul, rezervarea exclusivă și runnerul dedicat pentru verificările native. Doar o verificare executată și trecută califică comportamentul selectat.
- Pornește de la versiunea curentă din [catalogul release-urilor](../../artifacts/README.md). Deschide indexul E2E Android și citește împreună fluxul, hash-ul APK-ului, API-ul, profilul de afișare și recipisa execuției.
- Păstrează rulările brute extern și reține în dosar doar dovezile selectate. Înregistrează problemele rendererului comun în [feedback-ul de raportare](../feedback/README.md).
