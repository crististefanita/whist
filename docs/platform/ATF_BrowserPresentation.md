# Prezentarea browserului și contractele adaptoarelor

## Pe scurt

Adaptorul browserului aplică politicile comune de masă, tipografie și interacțiune conținutului DOM măsurat. README-ul modulului deține transportul, instalarea și identitatea pachetului; acest ghid deține prezentarea adaptivă și limitele verificării sale.

- [Ghid de intrare](../../atf-ui-browser/README.md)

## Suprafața Whist adaptivă

[Politica viewportului](../../atf-ui-browser/src/main/web/viewport.mjs) și [încadrarea în DOM](../../atf-ui-browser/src/main/web/surface-fit.mjs) transpun viewportul util al browserului într-o singură scenă logică. Android furnizează propriile măsurători politicii comune a mesei.

| Viewport | Referință logică | Încadrare |
|---|---|---|
| Telefon | Lățimea și înălțimea CSS utile după zonele de siguranță | Păstrează originea viewportului vizual, inclusiv la deplasarea produsă de tastatură. |
| Desktop | Referința calibrată nativ de 393 × 626 | Centrează referința după factorul minim dat de lățime și înălțime. |
| Conținut mărit | Cerința intrinsecă a scenei și înălțimea minimă a mesei | Măsoară înainte de randare și încadrează o singură dată scena completă. |

```mermaid
flowchart LR
    Viewport["Viewport vizual și zone de siguranță"] -->|selectează politica compactă| Policy["Viewport util pentru politică"]
    Viewport -->|furnizează lățimea și înălțimea utile| Fit["Aplică o singură scalare proporțională"]
    Text["Mărimea textului rădăcină și etichetele localizate"] -->|măsoară în unități logice| Demand["Necesarul intrinsec al conținutului"]
    Policy -->|stabilește regulile de geometrie| Board["Masă minimă și bandă de acțiune"]
    Board -->|rezervă regiuni logice| Fit
    Demand -->|stabilește înălțimea necesară| Fit
    Fit -->|aplică| Scene["Scenă centrată și locuri stabile"]
```

<details>
<summary><strong>Legendă — politică, măsurare și afișaj aplicat</strong></summary>

- Viewportul util pentru politică selectează așezarea compactă. Creșterea înălțimii necesare pentru încadrare păstrează politica selectată.
- Whist activează explicit `usesMeasuredSeatFrames`. Celelalte adaptoare păstrează geometria brută a locurilor și gestionează rezerva pentru etichetele de acțiune. [Calificarea chenarelor măsurate și a paletei reutilizate](../../artifacts/qualification/web-measured-frame-adoption/README.md)
- `PlayerSeatMetrics` păstrează rezerva nativă a antetului și extinderea chenarului. Măsoară conținutul intrinsec al unui loc independent de înălțimea atribuită anterior.
- Rezervă o bandă pentru fiecare etichetă de acțiune, inclusiv pentru etichetele ascunse. Combină fluxul măsurat din afara mesei cu `minimumBoardHeight` înainte de a așeza masa ascunsă.
- Păstrează ancorele locurilor între licitare, joc și colectare pentru aceeași partidă, același viewport, aceeași limbă și aceeași scară a textului. Copiii poziționați anterior și suprapunerile AutoGame nu pot cere o nouă încadrare.
- Rolurile native pentru titlu, secțiune, acțiune, selector și indiciu folosesc 25/13/16/14/14 sp. Transpune-le în rem la o rădăcină de 16 px înainte de încadrarea scenei. Opțiunile selectorului preiau mărimea controlului. Paginile delimitate păstrează nodurile și acțiunile, iar controalele compacte păstrează ținte tactile de 48 de unități.
- Meniurile, licitarea, jocul și dialogurile în afara istoricului încap în înălțimea disponibilă. Istoricul păstrează derularea verticală internă. Paginile de realizări și clasamente folosesc spațiul disponibil, iar rezumatul clasamentului rezervă 0,75 rem înaintea primului selector.
- Urmărește deplasarea tastaturii și schimbarea textului rădăcină. Grupează apelurile în așteptare și deconectează observatorii la închidere.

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
- Concordanța logică și capturile browserului nu stabilesc identitatea fonturilor native. [Acceptanța rămasă](../feedback/ATF_Platform.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) compară un APK identificat și Chrome pe același Android; iOS este în afara acestei calificări.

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

Folosește [indexul dovezilor Web](../../artifacts/WEB/README.md) pentru rapoartele originale de browser și componente. Folosește [dosarul Android](../../artifacts/README.md) pentru a identifica APK-ul calificat separat.

| Dovadă | Ce stabilește |
|---|---|
| Componente controlate | [Trecerea între jucători](../../atf-ui-browser/tests/seat-handoff.test.mjs) izolează necesarul intrinsec pentru diferite scări ale textului, lățimi și chenare anterioare. [Continuitatea fazelor](../../atf-ui-browser/tests/table-continuity.test.mjs) respinge deplasarea locurilor la licitare, trecere, depunere și colectare. |
| Parcurs browser înregistrat | [Indexul E2E Web](../../artifacts/WEB/e2e/README.md) leagă observațiile manuale și AutoGame de profilul și capturile originale. |
| Comparație nativă | [Criteriile de paritate deschise](../feedback/ATF_Platform.md#web-adapter-qualification) cer APK și Chrome pe același dispozitiv Android. Dosarul APK nativ și parcursul browser înregistrat își stabilesc fiecare propriul domeniu. |

| Suprafață | Observații de componentă |
|---|---|
| Meniu și istoric | Whist și Rentz expun direct istoricul scorului. Deschiderea lui suspendă programarea, iar închiderea reia aceeași masă. Verifică închiderea la atingere în exterior, etichetele localizate și un callback pentru fiecare intrare. |
| Fețe și evantai | Mărește cu 50% rangurile obișnuite 2–A și încadrează rangurile compacte în banda lor. Folosește lățimea vizibilă a lui `10` pentru a verifica suprapunerea într-un evantai de 17 cărți. Păstrează cerneala feței, simbolul textual și dimensiunile de referință ale atuului în mână, pe masă și la colectare. |
| Antet și licitare | Păstrează ancorele titlului, progresului și atuului din APK. Încadrează cele două rânduri ale atuului în lățimea disponibilă. Verifică butonul ca îndemn manual, rolurile de 90% pentru sumar și 75% pentru selector și selectorul românesc de dificultate la lățimi de 360 și 414 px. |
| Masă stabilă | Întârzie așezarea următoare înaintea turei jucătorului și compară toate chenarele între faze. Verifică cinci și șase locuri la mâini de o carte și păstrează poziția și culorile atuului la colectare. |
| Viewport | Compară portretul cu peisajul, limitele de lățime și înălțime pe desktop, redimensionarea monotonă, fereastra îngustă și măsurătorile nevalide. Citește cadrul efectiv după redimensionare. |

[Continuitatea turelor](../../atf-ui-browser/tests/turn-continuity.mjs) eșantionează levate reale manuale și automate la cinci și șase locuri. Fiecare profil JVM sau URL publicat are stocare independentă și înregistrează identitatea chenarelor și a rândurilor, deplasarea, colectarea și deselectarea.

```mermaid
flowchart LR
    Build["Identitatea înregistrată a resurselor publice"] -->|selectează| Web["Dosarul Web"]
    Controls["Observații controlate de randare"] -->|admit geometria și comportamentul| Web
    Journey["Parcurs scurt în browser"] -->|înregistrează acțiuni și capturi| Web
    Native["APK și Chrome identificate"] -->|compară pe același Android| Pair["Acceptanță pereche separată"]
```

<details>
<summary><strong>Legendă — dovezi înregistrate și acceptanță pereche</strong></summary>

- Dosarul Web distinge componentele controlate, proba principală a mesei și parcursurile suplimentare de livrare.
- [Raportul offline](../../artifacts/WEB/e2e/offline/extent.html) consemnează o mână cu punctaj, repararea online după evacuarea cache-ului de resurse și un document nou offline cu același profil și scor.
- [Raportul Safari](../../artifacts/WEB/e2e/safari/extent.html) consemnează repornirea și reluarea pe simulator. Acceptanța pe dispozitiv fizic și a ciclului de viață al aplicației instalate necesită dovezi separate.
- Indexul dovezilor păstrează identitatea publicării originale pentru fiecare raport. Consultă acea identitate înainte de a compara cu sursa curentă.

</details>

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

`$MavenClasspath` este lista de dependențe produsă de poarta Maven de [componente](../testing/README.md). Raportul leagă comparațiile și imaginile inline de rularea browserului. [Criteriile de paritate încă deschise](../feedback/ATF_Platform.md#web-adapter-qualification)

| Nivel | Responsabilitate |
|---|---|
| Componentă | Verifică reviziile, refuzurile, geometria, profilul și decontarea prin contractul HTTP sau motorul Pages, cu stocare și temporizare controlate. |
| UI Web | Verifică în Chromium indicele `10` și accesul la ultima carte într-o mână de 17 cărți, la dimensiunea implicită a textului. Verifică și licitarea de la tastatură, atingerea respinsă, AutoGame și profilul după reîncărcare. Scrie `browser-ui-checks.json` și capturile în directorul rulării. |
| UI desktop | Verifică în Chrome și Edge, la zoomul implicit, cu un cadru de 1280 × 720 sau 1920 × 1080. Măsoară viewportul util și poziția cadrului. Confirmă focusul vizibil și parcursul profil, licitare și carte legală de la tastatură. |
| Comparație pe Android | Compară APK și Chrome la același viewport, la licitare și joc. Verifică în RO și EN pozițiile antetului și ale atuului din carte, din simbol și fără atu, la dimensiunea implicită a textului. Înregistrează viewportul, densitatea și SHA-ul APK-ului în recipisa pereche. |
| Raportare | Extent citește rezultatele fiecărui nivel și atașează capturile PNG inline. |

Chenarul de atu încarcă local un subset Noto Sans Symbols 2 cu cele patru simboluri de suită. [Licența OFL](../../atf-ui-browser/src/main/web/card-suits-OFL.txt)

<a id="paired-device-evidence"></a>

### Dovezi pentru rulările pereche APK și Chrome

| Pas | Dovadă de păstrat |
|---|---|
| Verificarea intrărilor | Înregistrează APK-ul semnat și hash-ul manifestului. Admite dovezile arhivate pentru APK și browser în limitele lor originale. [Catalogul artefactelor](../../artifacts/README.md) · [Dosarul Web](../../artifacts/WEB/README.md) |
| Admiterea dispozitivului | Confirmă ruta serverului de la runner, serialul așteptat în starea `device`, pornirea completă și nivelul API cerut de scenariu. Consemnează profilul de afișaj și folosește același utilizator temporar pentru ambii clienți. [Preflight Android](../../scripts/check-android-release-device.ps1) |
| Compararea traseelor rămase | Încarcă același checkpoint legal în ambii clienți. Refolosește rolurile ordonate pentru licitație, joc, scor și revenirea controlului. Consemnează viewportul măsurat și scara aleasă a textului în RO și EN. [Planul sanity](../../config/table-sanity-plan.json) |
| Publicarea observației pereche | Înregistrează același hash pentru checkpoint, același dispozitiv și același profil de afișaj pentru ambele părți. Leagă hash-ul APK-ului, versiunea Chrome, limba, scara textului, comparațiile ordonate și capturile originale de recipisa pereche și de raportul Extent. [Publicator](../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) |

[Matricea afișajului](../testing/reporting/ATF_Display.md) definește profilurile și normalizarea. [Contractul sanity pereche](../testing/components/ATF_TableContinuity.md#rolurile-sanity-pereche) definește rolurile ordonate și bugetele capturilor.

- Pe același emulator Android API 28, în portret standard și cu scara implicită a textului, APK-ul de depanare semnat și Chrome au folosit același checkpoint final românesc 1–8–1. Setările, Realizările, „Joacă din nou” și redeschiderea au trecut în ambele limbi. [Dovezi pentru navigarea standard în pereche](../../artifacts/qualification/web-navigation-reopen/README.md)
- Calificarea Android la profil standard compară APK-ul semnat și Chrome pe același emulator. Acoperă limitele meniului principal și ale configurării, checkpointul de opt cărți și acțiunile manuale în EN și RO. [Dovezi Android pentru opt cărți](../../artifacts/qualification/web-eight-card-android/README.md)
- Proba pereche a folosit checkpointuri legale distincte pentru ultima levată și istoricul ajustat. A observat mișcarea celor patru cărți înaintea scorului și a verificat semnul marcajelor de serie după redeschidere. [Ultima levată și istoricul ajustat în pereche](../../artifacts/qualification/web-paired-play-history/README.md)
- Reconcilierea perechii Android arhivate consemnează cele patru fețe în mișcare și scorul în ambele limbi, cu limitele APK în dp și Chrome în pixeli CSS. Publicatorul citește versiunea din POM și păstrează capturile originale inline în Extent. [Diagnostice pe Android standard](../../artifacts/qualification/web-android-normal-diagnostics/README.md)

[Verificarea istoricului și dovezile pe dispozitiv](../game/ATF_ScoreHistory.md#score-history-verification) consemnează derularea pe profilul compact și scorul ajustat.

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


### Reluarea unei partide Web salvate

```mermaid
flowchart LR
  SAVE["Checkpoint"] -->|deschide salvarea| MENU["Reia cu revizia curentă"]
  MENU -->|pornește continuarea| AI["Execută turele de bot rămase"]
  AI -->|predă controlul| TURN["Rândul jucătorului sau scor"]
```

<details>
<summary><strong>Legendă — reluarea în Pages</strong></summary>

- Restaurarea citește salvarea existentă. **Reia partida** verifică revizia filei și păstrează identitatea partidei.
- Pages persistă doar dacă boții avansează. Un scor încheiat păstrează octeții originali ai salvării.

</details>

[Proba de reluare în Pages](../../atf-ui-browser/pages/verify-records.mjs) avansează licitația lui Toma până la decizia jucătorului, păstrează identificatorul partidei și verifică răspunsul HTTP 409 pentru o filă cu revizie veche. [Acceptanța rămasă pentru APK și Chrome pe același dispozitiv](../feedback/ATF_Platform.md#calificarea-pe-același-dispozitiv) compară randarea efectivă pornind din același checkpoint.

## Tipografia acțiunilor de rezultat

Acțiunile scorului au roluri comune dedicate: acțiunile principale folosesc 24 de unități logice, iar cele secundare 21, cu 50% peste rolurile vechi 16/14. Android consumă sp, iar Web rem; mărirea accesibilă se aplică o singură dată.

- Adaptorul nativ folosește `ScreenViews.scoreActionButton` sau `addScoreAction`. Etichetele împachetate folosesc înălțimea conținutului, cu țintă tactilă minimă de 48 de unități; controalele discrete cu înălțime fixă rămân separate.
- Adaptorul Web folosește aceleași tokenuri `ScoreTypography` exportate. Whist încadrează pagina completă a scorului în înălțimea utilă, inclusiv acțiunile localizate mărite. Numai istoricul scorului păstrează derularea verticală internă.
- Coloanele numerice, celulele istoricului, rangurile cărților, dialogurile generice și celelalte meniuri își păstrează rolurile. Adaptoarele jocurilor dețin textele localizate, valorile confirmate și callback-urile.
- Testele consumatorilor execută rendererul livrat și compară rolurile reale din AAR/JAR. Acoperiți RO/EN la dimensiunea implicită a textului în ferestre uzuale, acțiuni accesibile, ordinea neschimbată a callback-urilor și respingerea stilurilor vechi sau scalate dublu.

| Probă nativă | Profil verificat | Rezultat |
|---|---|---|
| Ultima acțiune de scor | Whist 0.32.2 și Rentz 0.36.6 · Android API 28 · 720×1280 la 360 dpi · RO/EN · text 100%/130% | O derulare a expus complet acțiunea de 48 dp. Atingerea a revenit la meniu în toate cele opt cazuri. [Recipisă](https://github.com/crististefanita/whist/blob/22b545aeb86fe6074ecbe93b78de4019d5f241e7/artifacts/0.32.2/reports/diagnostics/ui02/receipt.json) |

## Adaptoare comune pentru meniu și istoric

| Contract | Adaptor Android | Adaptor pentru navigator |
|---|---|---|
| Plan localizat al meniului | Leagă intrările imuabile TableMenuContent de acțiunile deținute de ciclul de viață. | Leagă aceleași identități, etichete și ordine prin menuFromEntries. |
| Aspectul istoricului | Transmite HistoryAppearance vizualizării comune ScoreHistoryView. | Aplică proprietățile CSS exportate de acesta în reprezentarea comună a istoricului. |
| Vizibilitate | Jocul definește disponibilitatea rezultatului confirmat; platforma ascunde oprirea când automatizarea este oprită. | Aceeași disponibilitate se aplică fără introducerea unor rute nesuportate în timpul jocului. |

Profilul obișnuit al istoricului elimină antetele îngroșate și folosește două unități logice cu nuanța separatorului Whist. Apelanții existenți păstrează constructorul nativ anterior și aspectul implicit neschimbat pentru navigator. Aspectul aparține fiecărui tabel; eliminarea lui restabilește valorile implicite fără modificarea altor stiluri.

- Calificarea Whist Pages pe desktop standard acoperă paginarea și închiderea pentru Reguli de joc și Realizări în engleză și română. Dovezile consemnează ambele limite inactive și revenirea la meniul principal funcțional. [Calificarea cititoarelor](../../artifacts/qualification/web-reader-paging/README.md)
- Calificarea clasamentelor pe desktop standard acoperă Top 10, Top 20, ambele limite ale paginării și revenirea la meniu în engleză și română. Rândurile afișate sunt confruntate cu răspunsul motorului compilat. [Calificarea clasamentelor](../../artifacts/qualification/web-high-scores-paging/README.md)
- Calificarea Whist Pages pe desktop standard acoperă istoricul scorului deschis din scorul final și din meniul unei partide active, în engleză și română. Dovezile consemnează închiderea istoricului și continuarea din același checkpoint. [Istoricul scorului pe desktop](../../artifacts/qualification/web-score-history-desktop/README.md)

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
## Fețele cărților și mâna maximă

```mermaid
flowchart LR
    H["Mână · față, derulare, zonă apăsabilă"] -->|depune| T["Masă · față, rang, culoare"]
    T -->|mută| C["Colectare · aceeași față în mișcare"]
```

<details>
<summary><strong>Legendă: Traseul feței cărții</strong></summary>

- Verifică aceeași față în mână, pe masă și în colectare.

</details>

| Strat | Dovadă |
|---|---|
| Componentă | Simbolul culorii folosește U+FE0E pentru prezentare ca text. Mâna, masa și colectarea folosesc fontul livrat `CardTableSuits`. Marcajul atuului are prezentare proprie. [Testele cadrului](../../atf-ui-browser/tests/display-frame.test.mjs) · [Foaia de stil](../../atf-ui-browser/src/main/web/table.css) |
| Geometrie în browser | Schema descrescătoare la trei locuri împarte 17 cărți. Proba responsivă derulează până la fiecare carte și verifică dacă zona ei expusă răspunde la apăsare. [Proba responsivă](../../atf-ui-browser/tests/responsive-game.mjs) |
| Chrome Android | Chrome 101 pe API 28 a raportat lipsa suportului pentru `font-variant-emoji`. Fața inițială folosea Noto Color Emoji, iar regula candidată a selectat fontul de text livrat. La 360 × 800 și 414 × 896, toate cele 17 cărți au fost accesibile cu text la 130%. Împreună, mâinile au acoperit toate cele 52 de fețe, iar masa și colectarea au fost observate la ambele dimensiuni. [Dovezile și capturile regulii candidate](../../artifacts/WEB/diagnostics/web-11/android-chrome.json) |

## Transportul de layout și viewporturile late

```mermaid
flowchart LR
    M["Măsoară masa și mâna în pixeli CSS"] -->|trimite| A["Admite dimensiuni de la 1 la 2400"]
    A -->|validează| G["Aplică geometria comună"]
    A -->|în afara intervalului| E["Respinge măsurătoarea invalidă"]
```

<details>
<summary><strong>Legendă: Limita dimensiunilor CSS</strong></summary>

- Adaptorul măsoară geometria, iar contractul comun decide dacă o poate aplica.

</details>

| Observație | Dovadă |
|---|---|
| Intrarea de regresie | Edge la 1280 × 720 cu text la 130% a trimis lățimile 1240 pentru masă și mână. Patru cereri identice au depășit limita anterioară de 1200. |
| Contractul de transport | Gazda JVM și adaptorul Web compilat apelează aceeași geometrie. Dimensiunile mesei, mâinii și viewportului folosesc aceeași limită validată. [Implementare](../../atf-ui-browser/src/main/java/ro/cardtable/browser/BrowserGeometry.java) |
| Rezultatul regresiei | Cazul descrescător de 17 cărți a primit 74 de răspunsuri de layout, cu zero erori HTTP în 18 observații. Proba verifică stările HTTP împreună cu geometria vizibilă. [Proba responsivă](../../atf-ui-browser/tests/responsive-game.mjs) |
