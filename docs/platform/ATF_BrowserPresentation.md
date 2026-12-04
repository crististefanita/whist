# Prezentarea browserului și contractele adaptoarelor

## Pe scurt

Adaptorul browserului aplică politicile comune de masă, tipografie și interacțiune conținutului DOM măsurat. README-ul modulului deține transportul, instalarea și identitatea pachetului; acest ghid deține prezentarea adaptivă și limitele verificării sale.

- [Ghid de intrare](../../atf-ui-browser/README.md)

## Suprafața Whist adaptivă

[Politica viewport-ului](../../atf-ui-browser/src/main/web/viewport.mjs) și [adaptorul DOM](../../atf-ui-browser/src/main/web/surface-fit.mjs) încadrează întreaga prezentare în înălțimea utilă. Etichetele, chenarele, cărțile și comenzile păstrează proporții coerente. Android își păstrează randarea nativă; ambele adaptoare folosesc aceleași politici logice ale mesei și cărților.

| Responsabilitate | Contract |
|---|---|
| Spațiul disponibil | Măsoară lățimea, înălțimea, deplasările și zonele sigure ale viewport-ului vizual. Telefoanele folosesc dimensiunile CSS utile reale ca unități logice native. Desktopul folosește referința 393 × 626 calibrată după APK, centrată cu o singură scară limitată de înălțimea și lățimea ferestrei. Măsurarea conținutului poate extinde înălțimea logică necesară înaintea încadrării. |
| Rolurile textului | Rolurile native pentru titlu, secțiune, acțiune, selecție și text ajutător transpun 25/13/16/14/14 sp în rem la o rădăcină de 16 px. Opțiunile listelor moștenesc dimensiunea controlului. Mărirea textului rădăcină este distinctă de încadrarea ulterioară a scenei; numele, licitațiile, levatele, cărțile și chenarele împart această încadrare. |
| Suprafețe cu înălțime fixă | Licitarea, jocul, meniurile și dialogurile fără istoric încap fără derulare verticală a paginii sau panoului. Dialogurile scurte păstrează înălțimea nativă a conținutului și mărirea scenei; cataloagele realizărilor și clasamentele folosesc înălțimea disponibilă. Sumarul clasamentului rezervă un spațiu de 0,75 rem înaintea primei liste. Măsoară conținutul înaintea încadrării; ascunderea barei de derulare nu dovedește încadrarea. |
| Conținut lung | Regulile, grupele de realizări și clasamentele folosesc pagini limitate; Înapoi/Înainte navighează, iar Închide închide cititorul. Nodurile originale, progresul, ID-urile și acțiunile rămân intacte; formularele păstrează împreună toate câmpurile. Numai istoricul scorului păstrează derularea verticală internă. |
| Adaptarea mesei | Portul Java primește regiunile logice măsurate și scara textului. Măsoară conținutul intrinsec al chenarelor independent de înălțimea atribuită anterior; PlayerSeatMetrics comun păstrează rezerva nativă a titlului și extinderea chenarului. Rezervă banda măsurată a etichetelor de licitare/joc deasupra fiecărui chenar, inclusiv a celor ascunse, înaintea poziționării celulelor. Viewport-ul util al politicii selectează politica nativă compactă. |
| Faze stabile | Păstrează dimensiunile mesei pentru aceeași partidă, același viewport, aceeași limbă și scară de text. Selecția licitației, valorile, numărul de cărți, turele și colectarea nu trebuie să redimensioneze chenarele. Suprapunerile colectării și bifarea AutoGame nu solicită o nouă încadrare. |
| Responsabilitatea geometriei | Whist activează explicit `usesMeasuredSeatFrames`; împrumutarea temei sale vizuale nu selectează această politică. Celelalte adaptoare păstrează geometria brută a locurilor și dețin rezervarea benzii etichetei acțiunii. |
| Rezervarea intrinsecă | `minimumBoardHeight` expune cerința nativă independent de `boardHeight` alocat. Adaptorul o combină cu spațiul măsurat din afara tablei, pregătește masa ascunsă la acea înălțime și confirmă o singură încadrare. Copiii absoluți poziționați anterior nu pot mări mâna următoare. |
| Viewport-ul politicii | Înălțimea CSS utilă a telefonului, ori înălțimea nativă de referință pe desktop, selectează politica pentru ferestre compacte/scunde. Mărirea scenei logice pentru încadrare nu poate schimba politica. Adaptoarele JVM și de pagină statică folosesc aceeași proiecție geometrică. |
| Comenzile paginării | Navigarea moștenește culori explicite ale suprafeței, inclusiv în starea inactivă. Contururile compacte stau în interiorul zonelor de apăsare de 48 de unități și înconjoară integral eticheta localizată. |
| Tastatură și ciclu de viață | Urmărește deplasările viewport-ului vizual când tastatura deplasează pagina. Observă schimbările textului rădăcină; grupează callback-urile și deconectează observatorii la eliberarea adaptorului. |
| Compatibilitate | Whist adoptă suprafața încadrată. Consumatorii existenți și exporturile imuabile păstrează adaptorul admis până la calificarea unui pachet nou de execuție/teste. |

```mermaid
flowchart LR
    Viewport[Viewport vizual și zone sigure] -->|înălțime și lățime disponibile| Fit[Încadrare proporțională]
    Font[Preferința textului rădăcină] -->|roluri rem| Measure[Conținut măsurat]
    Pages[Pagini limitate ale conținutului] -->|conținut vizibil complet| Measure
    Measure -->|înălțime necesară| Fit
    Native[Geometrie nativă comună] -->|celule și benzi de acțiune| Scene[Masă logică]
    Scene -->|regiuni măsurate| Fit
    Fit -->|o singură scară| Surface[Suprafață cu înălțime fixă]
```

<details>
<summary><strong>Legendă — încadrare măsurată și acceptanță nativă independentă</strong></summary>

- Componentele controlate verifică încadrarea, proprietatea și continuitatea desenării prin observații independente.
- Un traseu de joc ilustrat verifică depunerile și colectarea; componentele dețin combinațiile de rezoluții și număr de jucători.
- Acceptanța glifelor native și verificarea pe același dispozitiv rămân separate de măsurătorile din browser.

</details>

<details>
<summary><strong>Contracte de verificare pe mecanisme</strong></summary>

- [Componentele controlate](../../atf-ui-browser/tests/responsive-surface.test.mjs) exercită învelișul de producție, meniurile localizate, paginarea, formularul profilului, textul mărit și un viewport deplasat de tastatură. Intrările negative și izolarea colectării/ciclului de viață rămân granițe de componentă.
- [Componentele tipografice](../../atf-ui-browser/tests/score-typography.test.mjs) compară etichetele/opțiunile listelor, antetele scorului, valorile și rolurile dialogurilor, păstrând celulele furnizate și legăturile comenzilor. [Componentele ciclului de viață](../../atf-ui-browser/tests/surface-lifecycle.test.mjs) resping callback-urile vechi de paginare, observare și animație după eliberare.
- [Componentele continuității desenării](../../atf-ui-browser/tests/seat-paint.test.mjs) păstrează montate vederile, tablele, rândurile, fețele mâinii și cărțile depuse la schimbarea valorilor și actorilor. Resping rândurile înlocuite cu unele aparent identice, detectează demontările și rescrierea inutilă a stilurilor și verifică mâinile schimbate și acțiunile vechi. Dreptunghiurile furnizate izolează contractul DOM; geometria nativă și probele cu joc real rămân verificări separate.
- [Componentele măsurării intrinseci](../../atf-ui-browser/tests/seat-measurements.test.mjs) execută CSS-ul și încadrarea livrate la valori necunoscute și 0–17, lățimi înguste/largi, RO/EN și text mărit. Păstrați granița nativă de un singur rând `FittedSeatLine`; o mutație a înălțimii cu o unitate trebuie să eșueze.
- [Componentele ciclului de viață al mâinii](../../atf-ui-browser/tests/hand-lifecycle.test.mjs) controlează răspunsurile în curs, ridicările terminate și eliberarea pe un evantai păstrat. Un responsabil nou primește un singur click; cel abandonat nu poate desena, trimite comenzi sau păstra un ascultător. [Revizia resurselor](../../atf-ui-browser/tests/asset-revision.test.mjs) rulează separat de geometria nativă, pentru ca punctul de intrare să nu încarce un adaptor al mâinii învechit.
- [Componentele ocupării automatizării](../../atf-ui-browser/tests/automation-handoff.test.mjs) execută responsabilul de comandă și condiția de disponibilitate din producție cu transport și prezentare controlate. Acoperă selecția în timpul ocupării, debifarea, dialogurile suprapuse, comenzile respinse și comutările rapide; un control negativ respinge vechea condiție care ignora comenzile în curs.
- [Componentele livrării geometriei](../../atf-ui-browser/tests/layout-delivery.test.mjs) preiau responsabilitatea înaintea așteptării fonturilor și execută poziționarea de producție cu răspunsuri întârziate și reordonate. Continuările fonturilor expirate nu pot măsura, stiliza sau solicita geometrie; răspunsurile și erorile vechi nu pot suprascrie poziții mai noi. Navigarea și o confirmare nouă invalidează măsurătorile în curs.
- [Verificarea jocului real](../../atf-ui-browser/tests/responsive-game.mjs) folosește motorul JVM pentru variantele de joc și păstrează aceeași mână la schimbarea viewport-ului, limbii și textului. Verifică banda rezervată acțiunii, chenarele stabile între faze și accesul la evantai prin navigarea orizontală nativă.
- [Verificarea mâinilor consecutive](../../atf-ui-browser/tests/match-continuity.mjs) urmărește prefixul complet de mâini cu o carte și apoi mâini cu două/trei cărți în Whist românesc. Profilurile numite cu patru/cinci locuri măsoară toate chenarele, limitele antetului/tablei/mâinii și pozițiile cărților depuse la joc manual, AutoGame și colectare. Confirmarea notificărilor Realizări se termină înaintea avansării; diagnosticele de timeout păstrează scena și urma originale.
- Folosiți un singur profil desktop lizibil pentru un parcurs E2E ilustrat; profilul `four-desktop` folosește 1920 × 1080. Argumentul opțional cu numărul final de cărți extinde aceeași partidă până la mâini de opt cărți. Alternați mâinile manuale cu AutoGame în locul multiplicării combinațiilor E2E de viewport; componentele dețin matricea geometrică.
- [Punctele de control ordonate](../../atf-ui-browser/tests/table-checkpoints.mjs) compară fiecare depunere observată cu starea anterioară: limitele fiecărui chenar, rândurile numelui/licitației/levatelor, regiunile rezervate, fețele deja depuse și cărțile private neschimbate. O comandă umană reală păstrează propriile stări și capturi înainte/după. Recentrarea intenționată a evantaiului se distinge de deplasarea nepermisă; depunerile individuale omise nu pot primi calificare.
- [Publicarea pentru navigator](../../atf-ui-browser/tests/BrowserExtent.java) emite pași Given/When/Then ordonați și aserțiuni individuale evaluate prin API-ul public Reporting. Fiecare pas păstrează datele originale înainte/după, intervalul observat măsurat și capturile inline proprii. Comenzile executate folosesc `ACTION`; observarea jocului AI sau a colectării folosește `OBSERVE`. Aserțiunile lipsă, ID-urile duplicate și verdictele contradictorii eșuează înaintea creării HTML-ului. Intrările agregate vechi rămân etichetate explicit ca rezumate; pașii istorici absenți nu sunt reconstruiți.
- Concordanța logică și capturile browserului nu stabilesc identitatea fonturilor native. [Acceptanța rămasă](../feedback/platform/ATF_UiBrowser.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) compară un APK identificat și Chrome pe același Android; iOS este în afara acestei calificări.

</details>

```mermaid
sequenceDiagram
    participant Adapter as Adaptorul jocului
    participant Input as Responsabilul intrării mâinii
    participant Layout as Geometria măsurată
    participant View as Masa montată
    Adapter->>Input: Eliberează responsabilul anterior
    Adapter->>Layout: Pregătește vederea și fixează generația
    Layout-->>Adapter: Răspunde numai cât generația este actuală
    Adapter->>View: Confirmă chenarele și fețele compatibile păstrate
    Adapter->>Input: Leagă o singură dată evantaiul confirmat
    Input-->>Adapter: Trimite numai revizia actuală
```

<details>
<summary><strong>Legendă: afișaj păstrat și responsabilitate înlocuibilă a comenzilor</strong></summary>

- Identitatea afișajului și responsabilitatea intrării au cicluri de viață separate: nodurile stabile nu păstrează acțiuni vechi ale comenzilor.
- `retainHand` este explicit deoarece cărțile anterioare pot deține ascultători direcți.
- O compoziție schimbată primește o mână nouă.
- Continuările fonturilor și transportului validează aceeași generație înaintea aplicării geometriei.

</details>

- Scara prezentării este `min(usableHeight / requiredHeight, usableWidth / logicalWidth)`. Aplic-o o singură dată scenei, fără mărirea independentă a etichetelor. Textul modal folosește aceleași roluri logice înaintea propriei încadrări unice.
- Pe telefon, pixelii CSS sunt unități logice; măsurătorile Android de referință exclud întâi barele sistemului și împart pixelii fizici la densitate. Nu înlocui geometria logică prin pixelii capturii sau raportul pixelilor dispozitivului.
- Whist include fețele Roboto obișnuită și îngroșată folosite de Androidul de referință, astfel încât Windows să nu substituie Segoe UI. Terminarea încărcării fonturilor solicită o măsurare nouă a geometriei; rutele JVM locale și Pages servesc aceste resurse. [Notificarea Roboto](../../atf-ui-browser/src/main/web/Roboto-NOTICE.txt) însoțește fonturile.

Transmite classpath-ul JVM produs de `Start-WhistBrowser.ps1 -BuildOnly`, un dosar nou extern de dovezi și, opțional, un executabil Chromium către `tests/responsive-game.mjs`. Dovezile consemnează viewport-ul, browserul, limba, textul, limitele și faptele jocului; [publicatorul](../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) include capturile în Extent standard în engleză. Navigarea orizontală a mâinii păstrează contractul APK pentru mâini dense; este distinctă de derularea verticală a paginii.

### Împachetare și adaptoare portabile

```powershell
.\atf-ui-browser\Package-CardTableBrowser.ps1 -WorkRoot $WorkRoot -Version $BrowserLibraryVersion
```

- Alegeți `$BrowserLibraryVersion` și porniți dintr-un checkout Git curat. Exportul scrie cele două JAR-uri, amprentele și `browser-build.json` în directorul extern al versiunii. Registrul leagă fișierele de commitul sursă și de inventarul intrărilor.
- Verificați commitul și SHA-256 la adoptare. Manifestul instalat lângă cele două JAR-uri arată ce versiune folosește fiecare adaptor.
- Exportul reutilizează directorul aceleiași versiuni după confruntarea intrărilor și a octeților. Schimbarea intrărilor cere o versiune nouă. Proba de integrare pornește prima partidă prin JAR-ul fizic, adaptor și dependențele jocului.
- Promovați aceiași octeți și aceleași amprente în consumatorii calificați. Versiunea cache-ului din HTML urmărește actualizarea resurselor site-ului. [Verificarea în consumatori](#verificare)

### Contractele portabile ale adaptoarelor Web și APK

Whist folosește aceeași politică nativă a mesei prin [WhistBoardAdapter](../../atf-ui-browser/whist/src/main/java/ro/whistlab/browser/presentation/WhistBoardAdapter.java). Browserul furnizează unitățile CSS măsurate și scara textului rădăcinii; Android furnizează densitatea și scara textului din sistem. Referința browserului compară astfel regiuni logice, nu pixeli fizici bruți.

| Frontieră de componentă | Contract verificat |
|---|---|
| Geometria mesei | Toate modurile, 3–6 locuri, lățimi compacte și mari, 1–17 cărți și text mărit; licitarea și jocul păstrează aceleași ancore ale jucătorilor. |
| Adaptarea unităților | Normalizarea densității Android la coordonatele logice Web. Limita de rotunjire ține cont de conversiile repetate ale dimensiunilor și de plasarea întreagă în fiecare renderer; la densitate unitară, coordonatele trebuie să coincidă exact. Whist furnizează regiunile logice înaintea încadrării proporționale după înălțime; scalarea desktop anterioară rămâne în adaptorul său. |
| Prezentarea cărților | Cele 52 de combinații rang/culoare păstrează marcajele, rolul culorii și proporțiile prin adaptoarele reale ale mâinii. |
| Interacțiune | Scenariul comun verifică refuzul, evidențierile legale, expirarea întârziată și o singură depunere acceptată; cadrele colectării sunt comparate prin ambele adaptoare. |
| Limita acceptanței | Componentele execută cod portabil de producție, nu View-uri Android sau rasterizarea fonturilor din browser. Acceptanța vizuală pe același dispozitiv rămâne separată. |

[Componentele adaptorului](../../atf-ui-browser/tests/whist-surface-contract.test.mjs) compilează numai dependențele portabile cu JDK, fără Gradle, SDK sau emulator. [Responsabilul JUnit](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java) capturează observațiile reale în Extent. Scara implicită a textului rămâne neschimbată; intrările de scară invalide sunt refuzate la frontiera geometriei.


## Verificare

- Componentele dețin combinațiile, cu precondiții explicite și date controlate ale rendererului, fără capturi. [Regresia trecerii între jucători](../../atf-ui-browser/tests/seat-handoff.test.mjs) variază scara textului, lățimea, ancora, înălțimea anterioară și starea activă prin adaptorul de măsurare din producție; compară cerința intrinsecă cu o probă independentă fără ancore. [Continuitatea fazelor tablei](../../atf-ui-browser/tests/table-continuity.test.mjs) parcurge licitarea, transferul AI, depunerea cărții de către jucător și colectarea pentru trei până la șase locuri; recentrarea evantaiului este permisă doar după depunerea unei fețe, iar deplasarea chenarelor cu un pixel este respinsă.

- Păstrați puține E2E-uri ilustrate: un viewport lizibil și un parcurs relevant manual/AutoGame, cu observații ordonate înainte/după și aserțiuni individuale. [Dosarul Web curent](../../release/WEB/README.md) leagă rapoartele originale prin căi relative și separă parcursul activ, componentele refolosite, referințele și diagnosticele respinse. Componentele califică combinațiile; parcursul browser confirmă integrarea fără a pretinde acceptanță nativă APK.

Meniul mesei expune direct istoricul scorului în Whist și Rentz prin adaptorul comun de meniu. Deschiderea istoricului suspendă programarea automată; închiderea dialogului reia aceeași masă fără repetarea comenzilor. Componentele verifică etichetele localizate, un callback per alegere, închiderea la click în exterior și planurile de meniu imuabile.

- Adaptorul Web mărește cu 50% rangurile 2–A ale cărților obișnuite. Centrează indicii în aceeași bandă, măsurată cu `10`, și limitează rangul feței compacte la spațiul disponibil. Fețele, simbolurile culorilor și atuul își păstrează dimensiunile de referință.
- Lățimea indicelui vizibil stabilește suprapunerea în evantai, inclusiv pentru `10` și pentru mâinile de 17 cărți.
- Antetul Web păstrează ancorele titlului, progresului și atuului din APK. Progresul și sumarul licitațiilor, meniul de joc, meniul principal și setările folosesc text cu 50% mai mare în Web. Chenarul de atu păstrează înălțimea naturală a celor două rânduri și restrânge textul care depășește lățimea disponibilă.
- În Web, butonul este singurul îndemn vizual al jucătorului la licitarea manuală.
- Atingerea mesei în afara meniului de joc închide meniul. Probează separat țintele din interior și din exterior, inclusiv după redesenarea mesei.
- După mutările adversarilor, tabla vizibilă își păstrează geometria până când următoarea stare este așezată. Proba de componentă întârzie măsurarea chiar înainte să revină rândul jucătorului. Chenarul atuului își păstrează poziția și culorile în jocul manual, în AutoGame și în timpul colectării.
- Chenarele au aceleași coordonate la licitare, joc și colectare. Proba de componentă compară toate chenarele în mâini de o carte la cinci și șase jucători, manual și cu AutoGame.
- [Continuitatea turelor](../../atf-ui-browser/tests/turn-continuity.mjs) eșantionează levate reale, manuale și automate, la cinci și șase jucători. Rulați proba cu un classpath JVM sau URL publicat și un director extern nou; fiecare profil are stocare independentă. Proba înregistrează identitatea chenarelor/rândurilor, deplasarea, colectarea și deselectarea fără a pretinde acceptarea pixelilor nativi.
- Simbolurile cărților folosesc cerneala aceleiași fețe în mână, pe masă și la colectare. Tema furnizează culorile, iar adaptorul Web cere randarea simbolurilor ca text.
- În Whist Web, rolurile explicite ale sumarului licitațiilor și selecției păstrează proporțiile aprobate de 90%, respectiv 75%. Verificarea la 360 și 414 px măsoară selectorul Normal/Dificil pe același rând cu eticheta românească.
- Contractul de viewport compară telefonul portret/landscape, desktopul limitat de înălțime sau lățime, scalarea monotonă, fereastra îngustă și măsurătorile nevalide. Proba din browser citește cadrul efectiv după redimensionare și confirmă centrarea și scara față de viewportul util.

Folosiți `-BuildOnly` la cele trei lansatoare și treceți valorile de classpath returnate către suita de componente. Procesele JVM servesc adaptoarele pe loopback, iar suita trimite cereri HTTP și verifică starea publică. `$EvidenceRoot` indică un director extern, existent și dedicat rulării.

```powershell
node .\atf-ui-browser\tests\run-components.mjs $EvidenceRoot $WhistClasses $RentzClasses $HoldemClasses
java -cp $WhistClasses .\atf-ui-browser\tests\WhistParity.java > (Join-Path $EvidenceRoot 'whist-parity.json')
```

Pentru UI, pregătiți ediția Pages în `$Site` și generați `hand-fixture.json` cu proba `verify-card-adapter.mjs`. Rularea folosește Playwright Java cu Chromium headless, locatori după rol și câte un context izolat pentru fiecare scenariu. [Locatori și așteptări Playwright](https://playwright.dev/docs/locators)

`-BrowserExecutable` permite alegerea unei instalări Chrome sau Edge. Chromium compatibil trebuie să fie disponibil atunci când parametrul este omis.

```powershell
node .\atf-ui-browser\pages\verify-card-adapter.mjs $Site $AdapterEvidence
.\atf-ui-browser\tests\Run-BrowserUi.ps1 -Site $Site -HandFixture (Join-Path $AdapterEvidence 'hand-fixture.json') -EvidenceRoot $EvidenceRoot
.\atf-ui-browser\tests\Publish-BrowserExtent.ps1 -EvidenceRoot $EvidenceRoot -MavenClasspathFile $MavenClasspath
```

- `-Check viewport` verifică referința cadrului din pachetele exportate în Edge sau Chrome. Sursa Whist încadrată curentă folosește `tests/responsive-surface.test.mjs` și `tests/responsive-game.mjs` pentru viewport, meniuri și masă.
- Proba așteaptă conținutul paginii și evenimentul de redimensionare, apoi verifică cadrul logic, transformarea CSS și centrarea.
- JAR-ul comun include contractul Node independent pentru telefon, desktop, redimensionare monotonă, dimensiuni nevalide și depășirea ambelor axe.

`$MavenClasspath` este lista de dependențe produsă de poarta Maven de [componente](../testing/README.md). Raportul leagă comparațiile și imaginile inline de rularea browserului. [Criteriile de paritate încă deschise](../feedback/platform/ATF_UiBrowser.md)

| Nivel | Responsabilitate |
|---|---|
| Componentă | Verifică reviziile, refuzurile, geometria, profilul și decontarea prin contractul HTTP sau motorul Pages, cu stocare și temporizare controlate. |
| UI Web | Verifică în Chromium indicele `10` și accesul la ultima carte într-o mână de 17 cărți, inclusiv cu text la 200%. Verifică și licitarea de la tastatură, atingerea respinsă, AutoGame și profilul după reîncărcare. Scrie `browser-ui-checks.json` și capturile în directorul rulării. |
| UI desktop | Verifică în Chrome și Edge, cu zoom de browser 100% și 125%, cadrul la 1280 × 720, 1920 × 1080 și într-o fereastră îngustă. Măsoară viewportul util și poziția cadrului. Confirmă focusul vizibil și parcursul profil, licitare și carte legală de la tastatură. |
| Comparație pe Android | Compară APK și Chrome la același viewport, la licitare și joc. Verifică în RO și EN pozițiile antetului și ale atuului din carte, din simbol și fără atu, inclusiv la text mărit. Înregistrează viewportul, densitatea și SHA-ul APK-ului în `paired-android.json`. |
| Raportare | Extent citește rezultatele fiecărui nivel și atașează capturile PNG inline. |

Chenarul de atu încarcă local un subset Noto Sans Symbols 2 cu cele patru simboluri de suită. [Licența OFL](../../atf-ui-browser/src/main/web/card-suits-OFL.txt)

### Spațiul etichetei de acțiune

| Contract | Responsabilitate |
|---|---|
| Măsurare | Shell-ul transmite `actorClearance` pentru eticheta aflată deasupra chenarului. |
| Probă DOM | Nod invizibil, măsurat în unități CSS și eliminat imediat; scalarea scenei nu schimbă rezerva. |
| Adaptor | Respectă celula nativă: adaugă banda etichetei independentă de fază la înălțimea măsurată, apoi plasează chenarul vizibil sub bandă. Centrul și celelalte chenare rămân disjuncte față de etichetă. |
| Compatibilitate | Jocurile care nu consumă parametrul păstrează geometria existentă. |
| Componente | Etichetă vizibilă sau ascunsă, înălțimi diferite și eliminarea probei. |

### Textul scorului și verificările comune de redare

- `ScoreTypography` deține dimensiunile logice ale punctajului. Android folosește sp, iar adaptorul Whist Web exportă aceleași roluri ca rem la o rădăcină de 16 px. Scorul nu moștenește dimensiunile rolurilor meniului; mărirea textului rădăcină și încadrarea coerentă a suprafeței se aplică fiecare o singură dată. Consumatorii anteriori își păstrează politica viewport-ului.
- O zonă derulabilă, accesibilă prin focus, cu minime de coloană determinate de text, păstrează coloanele mărite accesibile în ferestre înguste. Dimensiunile native ale scorului și calculul jocului se păstrează.

- Testele comune execută constructorul Web și colectarea reale, cu DOM și ceas controlate. Actorul este semnalizat înaintea cărții; fețele măsurate își păstrează originea, dimensiunile și destinația până la terminarea colectării.
- Ștergerea prematură este control negativ. Câștigătorii levatelor, premiile și regulile secvențelor rămân în testele fiecărui consumator.

- `shared-presentation.test.mjs` este livrat în JAR-ul de teste. Setați `ATF_BROWSER_WEB_ROOT` către resursele Web din execuția extrasă, `ATF_BROWSER_RUNTIME_JAR` către JAR-ul de execuție livrat și `ATF_BROWSER_EXECUTABLE` către Edge sau Chrome, apoi rulați `node --test shared-presentation.test.mjs`. Profilele browserului folosesc rădăcina temporară externă; sunetul este oprit. Probele de tipografie folosesc conținut de joc controlat și DOM/CSS de producție, nu raster Android.
- Închiderea browserului cere ieșirea normală și așteaptă procesul propriu. Curățarea profilului este asincronă, cu reîncercări limitate, pentru ca Windows să elibereze handle-urile înaintea ștergerii directorului.


## Tipografia acțiunilor de rezultat

Acțiunile scorului au roluri comune dedicate: acțiunile principale folosesc 24 de unități logice, iar cele secundare 21, cu 50% peste rolurile vechi 16/14. Android consumă sp, iar Web rem; mărirea accesibilă se aplică o singură dată.

- Adaptorul nativ folosește `ScreenViews.scoreActionButton` sau `addScoreAction`. Etichetele împachetate folosesc înălțimea conținutului, cu țintă tactilă minimă de 48 de unități; controalele discrete cu înălțime fixă rămân separate.
- Adaptorul Web folosește aceleași tokenuri `ScoreTypography` exportate. Whist încadrează pagina completă a scorului în înălțimea utilă, inclusiv acțiunile localizate mărite. Numai istoricul scorului păstrează derularea verticală internă.
- Coloanele numerice, celulele istoricului, rangurile cărților, dialogurile generice și celelalte meniuri își păstrează rolurile. Adaptoarele jocurilor dețin textele localizate, valorile confirmate și callback-urile.
- Testele consumatorilor execută rendererul livrat și compară rolurile reale din AAR/JAR. Acoperiți RO/EN, ferestre scunde, text mărit, acțiuni accesibile, ordinea neschimbată a callback-urilor și respingerea stilurilor vechi sau scalate dublu.


## Adaptoare comune pentru meniu și istoric

| Contract | Adaptor Android | Adaptor pentru navigator |
|---|---|---|
| Plan localizat al meniului | Leagă intrările imuabile TableMenuContent de acțiunile deținute de ciclul de viață. | Leagă aceleași identități, etichete și ordine prin menuFromEntries. |
| Aspectul istoricului | Transmite HistoryAppearance vizualizării comune ScoreHistoryView. | Aplică proprietățile CSS exportate de acesta în reprezentarea comună a istoricului. |
| Vizibilitate | Jocul definește disponibilitatea rezultatului confirmat; platforma ascunde oprirea când automatizarea este oprită. | Aceeași disponibilitate se aplică fără introducerea unor rute nesuportate în timpul jocului. |

Profilul obișnuit al istoricului elimină antetele îngroșate și folosește două unități logice cu nuanța separatorului Whist. Apelanții existenți păstrează constructorul nativ anterior și aspectul implicit neschimbat pentru navigator. Aspectul aparține fiecărui tabel; eliminarea lui restabilește valorile implicite fără modificarea altor stiluri.

Coordonatele UI comune noi folosesc versiuni 0.x cu două segmente. Coordonatele existente cu trei segmente se pot doar reutiliza după verificarea manifestului intrărilor și a hash-urilor; octeții modificați cer o coordonată nouă. Biblioteca de execuție, testele portabile și hash-urile se livrează împreună.

### Contract comun, adaptoare separate pe platformă

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Game["Proiecția jocului"] -->|definește| Plan["Contractul meniului<br/>și istoricului"]
    Plan -->|leagă acțiunile și<br/>densitatea| Android["Adaptor Android"]
    Plan -->|leagă acțiunile și<br/>unitățile CSS| Web["Adaptor pentru<br/>navigator"]
    Tests["Contracte portabile<br/>de componentă"] -->|verifică aceleași<br/>intrări| Android
    Tests -->|verifică aceleași<br/>intrări| Web
    Android -->|afișează| Native["Widgeturi native"]
    Web -->|afișează| DOM["DOM-ul<br/>navigatorului"]
```

<details>
<summary><strong>Legendă: intenție comună și afișare pe platformă</strong></summary>

- Jocurile furnizează intrările localizate, disponibilitatea și valorile confirmate ale istoricului; biblioteca comună deține politicile imuabile de prezentare.
- Adaptoarele dețin navigarea și acțiunile ciclului de viață.
- Densitatea Android și unitățile CSS se normalizează la dimensiuni logice.
- Contractele de componentă verifică modelele, ordinea, stilurile și izolarea acțiunilor.
- Acceptanța rasterului nativ, a tastaturii și a gesturilor rămâne separată de măsurătorile DOM.

</details>