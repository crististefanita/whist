# Display verificat prin componente

## Pe scurt

Colecția offline verifică politicile de dimensionare, decodarea observației Android și oracolele geometrice sau raster. Intrările simulate sunt explicite; acceptanța versiunii instalate păstrează o verificare nativă restrânsă.

## Arhitectură

```mermaid
flowchart LR
    MOCK[XML controlat] -->|furnizează| DECODE[Decodor de observații]
    DEVICE[XML capturat nativ] -->|furnizează| DECODE
    DECODE -->|proiectează| SNAPSHOT[Snapshot geometric]
    SNAPSHOT -->|confruntă| ORACLE[Oracol independent]
    ORACLE -->|explică| RESULT[Comparații evaluate]
```

<details>
<summary><strong>Legendă: aceeași cale de verificare pentru date simulate și capturate</strong></summary>

- Fixture-ul descrie regiuni măsurate, fără să apeleze algoritmul de layout al aplicației.
- Decodorul consumă un singur XML; E2E deține capturarea, iar componenta deține interpretarea acelei observații.

</details>

## Ce se mută în componente

[Nucleul UI comun](../../../whist-lab-app/atf-card-table-ui/README.md) are teste JVM proprii pentru meniu, editarea numelui, geometrie și frontiera de dependențe. Aplicația păstrează testele adaptoarelor și ale mesei, iar mutarea implementării nu schimbă oracolele existente; widgeturile și pixelii Android au acceptanță separată.

| Nivel | Intrare controlată | Proprietate verificată | Proprietar |
|---|---|---|---|
| Geometrie întreagă | Înălțimi CSS fracționare produse de zoom sau comenzile browserului | Rotunjește în jos o singură dată înălțimea validă înaintea politicii compacte și a limitei Java întregi; intrările malformate și nepozitive păstrează eroarea explicită | Adaptorul geometric Web |
| Coordonate vizibile | Dreptunghiuri DOM și deplasările observate ale viewport-ului vizual | Compară pozițiile față de viewport-ul vizibil când zoomul sau tastatura deplasează viewport-ul de layout; păstrează deplasările brute în observație | Adaptorul observației de platformă |
| Politici ale aplicației | Lățime, înălțime, densitate, font, număr de jucători și cărți | Distribuirea regiunilor, dimensiuni minime, spațiu disponibil, rotunjire și insets calculate | `app.table`, `app.hand`, `app.window` |
| Nume și acțiune | Înălțimi de text măsurate sau simulate, conținutul chenarului și locul egalizat | Acțiune completă deasupra numelui, spațiu rezervat între ture, chenar mărit fără scalare repetată | `app.seat` |
| Atu | Lățimile de glifuri din [fixture-ul Android și Web](../../../whist-lab-app/app/src/test/resources/whist-trump-text-fit.tsv) | Încadrare în același chenar pentru carte, simbol și textul fără atu, inclusiv cu font mărit. [Paleta de referință](../../../whist-lab-app/app/src/test/resources/whist-trump-palette.properties) și geometria se păstrează la activarea și oprirea AutoPlay și în timpul colectării levatei | [TrumpTileMetrics](../../../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/trump/TrumpTileMetrics.java) |
| Istoric | Fereastră utilă, număr de locuri, densitate și font | Lățime distribuită integral, minime lizibile, antete aliniate, buget vertical pentru legendă și diagonale roșii limitate la licitațiile ratate | `app.score` |
| Colectarea levatei | Centre, actor, istoric public, ceas, viewport și evenimente controlate ale scenei | Levata completă, convergență, suspendare/reluare și curățare unică; refacerea grupează redimensionările, așteaptă închiderea dialogurilor și respinge callback-urile scenei vechi, fără mutații ale partidei | `app.animation`, `app.lifecycle`, `app.navigation`, `app.presentation` |
| Decodare | XML și profil de afișaj | Asociere semantică, fețe de carte, cadre, titlu, atu și fereastră de conținut | [TableViewportObservation](../../../atf-test-android/src/test/java/atf/android/e2e/display/support/TableViewportObservation.java) |
| Oracol geometric | Snapshot cu defecte injectate | Număr, completitudine, centrare, încadrare și absența suprapunerilor | [TableViewportAudit](../../../atf-test-android/src/main/java/atf/android/whist/evidence/TableViewportAudit.java) |
| Oracol raster | Imagine sintetică și coordonate logice | Schimbare de scară, culoare dominantă, contrast și toleranțe | [Componente display](../../../atf-test-android/src/test/java/atf/android/e2e/display/component) |

## Contractul mock-ului

```mermaid
flowchart LR
    FIXTURE["XML cunoscut și profil de afișare"] -->|modifică un singur element| CASE["Observație validă sau defectă"]
    CASE -->|decodează| DECODER["TableViewportObservation"]
    DECODER -->|restituie limite măsurate| AUDIT["TableViewportAudit"]
    RULES["Limite așteptate independent"] -->|furnizează valori de comparație| AUDIT
    AUDIT -->|înregistrează fiecare verificare| VERDICT["Verdict de geometrie și vizibilitate"]
```

<details>
<summary><strong>Legendă: construirea unei observații controlate</strong></summary>

- Fixture-ul pornește de la o observație validă și introduce un defect în regiunea verificată.
- Driverul componentei respinge orice comandă către dispozitiv și orice captură.
- Limitele măsurate din XML și așteptările calculate independent se întâlnesc numai în oracol.
- Rendererul nativ furnizează fonturile și pixelii pe dispozitiv.

</details>

| Risc | Test sau sursă reprezentativă | Ce dovedește comparația |
|---|---|---|
| Observație invalidă ori invizibilă | [Ierarhie sintetică](../../../atf-test-android/src/test/java/atf/android/e2e/display/component/SyntheticTableHierarchy.java) · [Matrice parametrizată](../../../atf-test-android/src/test/java/atf/android/e2e/display/component/TableViewportObservationComponentTest.java) | Regiunile lipsă, duplicate, cu dimensiune zero sau din afara ferestrei sunt respinse. Decodorul folosește `android:id/content` când există și revine la profilul declarat pentru capturile vechi. |
| Asocierea locului și acțiunii | [PlayerSeatMetrics](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/seat/PlayerSeatMetrics.java) · [Decodor de observații](../../../atf-test-android/src/test/java/atf/android/e2e/display/support/TableViewportObservation.java) | Licitarea și jocul cer acțiunea localizată integral, măsurată deasupra numelui asociat. Pauza cere zero acțiuni active. Spațierea se măsoară față de reuniunea acțiunii și a locului. |
| Ordinea locurilor | [Componenta de ordine a locurilor](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableSeatOrderComponentTest.java) | Numele și cărțile urmează aceeași ordine circulară. Fixture-urile folosesc prima licitație și prima levată din motor pentru fiecare variantă și număr de jucători. Arcul celor patru locuri lasă spațiu levatei. |
| Fețele cărților și rotunjire | [CardFaceMetrics](../../../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/cards/CardFaceMetrics.java) · [Oracolul geometriei mesei](../../../atf-test-android/src/main/java/atf/android/whist/evidence/TableViewportAudit.java) | Cărțile din mână și cele jucate au aceeași proporție portret. Compară fiecare înălțime și lățimea ultimei fețe neacoperite cu toleranță de un pixel. XML-ul arată doar fâșia expusă prin suprapunere, iar lățimile integrale au verificări independente. Cazul cu 13 cărți și densitate 2,25 acoperă rotunjirea fâșiei și ambele margini ale evantaiului. |
| Atu și țintă tactilă | [TrumpIndicatorComponentTest](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrumpIndicatorComponentTest.java) | Verifică regiunile complete pentru titlu și valoare în stările carte, culoare și fără atu, în ambele limbi. Separă conturul desenat de ținta tactilă. |
| Măsurarea istoricului | [ScoreHistoryMeasure](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryMeasure.java) · [HistoryViewportComponentTest](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/layout/HistoryViewportComponentTest.java) | Încadrează antetele, semnele, valorile necunoscute, numele lungi și ultima celulă. Păstrează înălțimea legendei la redimensionare și mărirea fontului. Respinge măsurile invalide ori depășite înainte de aranjare și păstrează cauza eșecului furnizorului de font. |
| Dovezi vizibile ale istoricului | [Auditul legendei](../../../atf-test-android/src/test/java/atf/android/e2e/records/legend/HistoryLegendAuditComponentTest.java) · [Selecția profilurilor](../../../atf-test-android/src/test/java/atf/android/e2e/records/legend/LegendProfilesComponentTest.java) · [Comenzile istoricului](../../../atf-test-android/src/test/java/atf/android/e2e/records/RecordsRunContractComponentTest.java) | Respinge limitele goale sau intersectate și configurațiile invalide ale profilului. Comanda folosește o observație proaspătă, o singură atingere și o recitire proaspătă a regiunii dezvăluite. |
| Totaluri și ajustări | `score.award` | Compară licitația și totalul cumulativ cu aritmetica independentă, inclusiv zero, totaluri negative și prefixul vechi absent. Verifică seriile dezactivate și inversate, ultima mână eligibilă și 3–6 locuri după restaurare. Desenează dreptunghiul de bonus sau penalizare numai în celula `P`. |
| Randare JVM și restaurare | `score.raster` | Compară integral pixelii PNG decodați înainte și după restaurarea unui checkpoint JSON. Compară cu o referință fără marcaje pentru a izola cele patru laturi și culoarea. Păstrează pixelii vecini și rotunjește separatoarele de 2,1 dp pentru fiecare densitate. Verifică separat ultima mână cu o carte. |
| Compatibilitate API Android | [Guvernanța API-urilor Java](../../../atf-tests/src/test/java/atf/tests/governance/source/android/AndroidJavaApiGovernanceTest.java) | Respinge terminalul `Stream.toList()` în sursele Android și permite colectorii portabili. Execuția JVM și compatibilitatea binară Android au dovezi separate. |

- Rendererul JVM folosește proiecția de scor a produsului cu fonturi JVM. Android furnizează măsurarea glifurilor și portul de stocare `SharedPreferences` în execuția nativă.
- Classpath-ul JVM pune dependențele reale înaintea substitutelor SDK echivalente. Păstrează proveniența classpath-ului și înregistrează eșecurile de inițializare separat de aserțiunile UI.

## Colecții și comenzi

Pentru o modificare limitată la istoric, selecția JVM se poate restrânge la `:app:testDebugUnitTest --tests 'ro.whistlab.app.score.ScoreHistory*Test' --tests 'ro.whistlab.app.score.layout.*'`. Folosește colecția de afișaj pentru schimbările comune cu masa.

| Colecție | Precondiții | Rezultat |
|---|---|---|
| `AndroidDisplayComponentSuite` | Java 21, Maven și dependențe deja disponibile | JUnit XML pentru selecția completă și Extent pentru proba de istoric. Rulează fără ADB sau SDK Android și verifică planul de execuție nativă ca date. |
| `whist.displayComponents=true` | Java, Gradle și SDK Android pentru compilare | Componentele JVM ale aplicației; fără instalare sau emulator. |
| `:app:historyRasterTest` | JDK complet, Gradle și clasele aplicației compilate cu SDK | Proiecția totalurilor și imaginile de componentă, fără biblioteci grafice în compilarea Android. |

```mermaid
flowchart LR
    EVENTS["Evenimente controlate de layout, cadru și finalizare"] -->|conduc| SCENE["Portul scenei de colectare"]
    SCENE -->|ordonează callback-urile prin| LIFECYCLE["Navigare și ciclul levatei"]
    LIFECYCLE -->|citește ultima geometrie după eliberare| REBUILD["Scenă înlocuitoare"]
    LIFECYCLE -->|eliberează o singură dată| COMPLETE["Scor sau joc reluat"]
```

<details>
<summary><strong>Legendă: colectarea și refacerea cu timp controlat</strong></summary>

- Selecția de afișaj acoperă modelul colectării, coada de refacere `presentation`, fereastra `CompletedTrick*` și geometria statică.
- Portul scenei poate livra callback-uri după anulare sau în timpul înregistrării. Componentele variază dimensiunile ferestrei pentru fiecare câștigător la 3–6 locuri.
- Tranziția spre scor păstrează bugetul geometric. Când dialogurile se suprapun, ultima închidere validă permite reluarea scenei din prim-plan.
- Ceasul controlat dovedește ordinea evenimentelor. Sanity-ul nativ verifică animatorul Android, timpii și pixelii randați.

</details>

Din rădăcina proiectului:

```powershell
pwsh -NoProfile -File .\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly
```

Lansatorul pregătește sursele Java cerute de profilul Maven Android, inclusiv `PlayerNames` din `card-table-names`. Înregistrează hash-urile surselor pregătite în `source-snapshot.json`.

Indică prin `-MavenRepository` un [cache comun pregătit](../../../scripts/README.md#precondiții-după-intrare) ca Maven să citească direct JAR-urile terțe în modul offline. Rularea scrie artefactele reactorului în repository-ul privat și verifică hash-urile JAR-urilor ATF și amprenta cache-ului comun.

Regresia pentru inițializarea cache-ului ține un JAR deschis în timpul pregătirii repository-ului privat și verifică păstrarea octeților originali și a hash-urilor bibliotecilor ATF rezolvate.

Dintr-o copie temporară a aplicației, cu dependențele pregătite:

```powershell
.\gradlew.bat :app:testDebugUnitTest -Pwhist.displayComponents=true --offline --no-daemon
```

Setează `whist.historyRasterOutput` la un director extern pentru a păstra imaginile PNG ale istoricului. Când proprietatea lipsește, testele folosesc directoarele lor temporare.

```powershell
$historyRasterOutput = Join-Path ([IO.Path]::GetTempPath()) 'whist-history-raster'
.\gradlew.bat :app:historyRasterTest "-Pwhist.historyRasterOutput=$historyRasterOutput" --offline --no-daemon
```

- `historyRasterTest` redă proiecția aplicației cu fonturile JVM și fixture-uri legale. Compilează sursele din `src/rasterTest/java` pe JDK, iar `check` rulează atât colecția de raster, cât și testele JVM Android.
- [Contractul istoricului scorului](../../game/ATF_ScoreHistory.md) trimite la dovezile separate de pe APK-ul instalat.

## Raportarea componentelor istoricului

[AndroidHistoryComponentSuite](../../../atf-test-android/src/test/java/atf/android/suites/AndroidHistoryComponentSuite.java) selectează oracolele legendei și planurile de profil. Invocarea înregistrează intrările componentei și comparațiile evaluate înaintea publicării HTML.

```mermaid
flowchart LR
    TEST["Invocarea componentei de istoric"] -->|înregistrează intrări și comparații| KIT["Auditul componentei în Test Kit"]
    KIT -->|exportă observația și timpul fazei| ADAPTER["Publicatorul componentelor Android"]
    ADAPTER -->|formatează| EXTENT["HTML Extent"]
    ADAPTER -->|formatează aceleași date| FALLBACK["HTML fallback"]
```

<details>
<summary><strong>Legendă: o invocare înregistrată și două renderere</strong></summary>

- `ComponentAuditExtension` înregistrează fazele, duratele măsurate și cauza inițială. `TEST_BODY` cere o aserțiune auditată.
- `ComponentInputs` furnizează XML-ul și profilul. `AuditedAssertions` păstrează valorile așteptate și efective evaluate.
- Publicatorul folosește `AssertionAuditReport.publishStep` cu setările capturate o singură dată. Publicarea folosește datele deja înregistrate și nu rulează teste.
- Identitatea JUnit leagă fiecare invocare imbricată sau parametrizată de rezultatul original.

</details>

| Responsabil | Contract |
|---|---|
| Test Kit | `ComponentAuditExtension` păstrează fazele, durata și cauza originală; `TEST_BODY` cere o aserțiune auditată. |
| Testul | Folosește `AuditedAssertions` și declară inputurile prin `ComponentInputs`; fixture-ul nu este prezentat ca o captură Android. |
| Adaptorul Android | [Compoziția](../../../atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentReports.java) capturează setările o singură dată; [ownerul](../../../atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentRun.java) publică inputurile integrale și comparațiile în HTML. |
| Reporting | API-ul binar `AssertionAuditReport.publishStep` furnizează grupul standard pliabil; Extent și fallback au aceleași comparații capturate. |

Dintr-o copie TMP, cu repository-ul Maven propriu deja pregătit:

```powershell
mvn -B -o -pl atf-test-android -am -Phistory-components '-Dtest=AndroidHistoryComponentSuite' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

| Câmp din raport | Cum se citește |
|---|---|
| Invocare | Selectorul `HistoryLegendAuditComponentTest` produce raportul clasei. Suita setează `atf.test.run.scope=suite` și folosește un singur responsabil pentru raport. |
| Fișier și renderer | Directorul implicit este `%TEMP%/whist-component-reports`. Setează `atf.android.component.report-directory` la o cale absolută pentru alt loc. Setează `atf.android.component.renderer=fallback` pentru HTML fallback sau păstrează valoarea implicită `extent`. |
| Valori capturate | Raportul păstrează XML-ul și datele profilului în corpuri text pliabile. Valorile așteptate și efective care depășesc limita de previzualizare rămân în observația integrală după redactare. |
| Corpuri lungi și timp | Secțiunile numerotate păstrează corpul integral peste limita de afișare. Timpul fazei provine din Test Kit. Sesiunea raportului începe la publicarea HTML-ului. |

### Familii care folosesc același audit

| Suită | Responsabilitate |
|---|---|
| `AndroidDisplayComponentSuite` | Geometrie, ierarhie, planuri de ecran, driver și fixture-uri ale istoricului. |
| `AndroidComponentSuite` | Intrare primară pentru toate componentele Maven ale adaptorului, inclusiv selecțiile focalizate de mai jos. |
| `AndroidUiFlowTimingComponentSuite` | Trace, publicare, republicare read-only și separarea timpului execuției de publicare. |
| `GameReportComponentSuite` | Contractele consumatorului pentru corpuri, politici și predarea rapoartelor. |

Clasele folosesc aserțiunile auditate, iar [lansatorul agregării](../reporting/ATF_Audit.md#agregarea-componentelor-pe-sursa-live) completează adaptorul numai când nu există unul explicit. Suitele display, istoric și timing sunt selecții focalizate; nu se adună peste populația intrării primare.

Selecțiile Gradle ale aplicației, motorului și bibliotecii grafice folosesc [puntea de audit Gradle](ATF_GradleComponents.md) și nu sunt incluse implicit în agregatul Maven. Fiecare task publică propriul HTML canonic și confruntă invocările cu JUnit-ul temporar; prezența raportului altei selecții nu îi califică auditul.

- **Contract:** [Controalele producătorului Jupiter](../../../atf-test-android/src/test/java/atf/android/component/AndroidComponentReportContractTest.java) și [controalele punții Gradle](../../../whist-lab-app/test-audit/src/test/java/atf/gradle/audit/GradleAuditBridgeComponentTest.java) califică proprietatea comună, eșecurile originale, execuțiile abandonate, aserțiunile lipsă și valorile lungi integrale. [Calificarea producătorilor](../reporting/ATF_Audit.md#inventarul-guvernat-al-producătorilor) rămâne separată de migrarea execuțiilor istorice.

- **Lansator:** `-ComponentsOnly -ComponentSuite History` și `-ComponentRenderer fallback` restrâng selecția; `Display` este implicit. Raportul apare în `component-reports` al rulării externe, iar `WORKING_STATE.json` identifică exemplarul și domeniul.
- **Compilare:** profilele Maven selectează testele la execuție; profilul larg nu omite sursele de istoric din compilare.

## Observații măsurate ale rendererului

`AndroidSurfaceObservation` citește View-uri așezate, dreptunghiuri vizibile și linii `TextView.Layout`. `BoardLayout.observeSurface` furnizează View-urile reale ale jucătorilor; apelantul leagă explicit antetul, rândurile de valori, atuul și cărțile. Nu trimite planuri de geometrie așteptată drept observații.

`GameScreen.observeTable()` din Whist leagă pagina montată prin `WhistSurfaceObservation`.

- [`mountedWhistViewsSupplyCurrentHeaderTrumpAndCardBindings`](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistBindingComponentTest.java) verifică antetul, detaliile, atuul și indicii cărților private și publice curente prin tagurile reale ale obiectelor View și Layout controlate. Cărțile detașate ies din suprafața observată.
- Rolurile obligatorii lipsă sau duplicate sunt refuzate înainte de măsurare.
- Înlocuirea sau părăsirea ecranului invalidează proprietarul original. O redesenare în timpul capturii trebuie refuzată de verificarea finală a epocii.
- Un callback întârziat de primă desenare se oprește înainte de a modifica ascultătorul mesei noi. Callback-ul curent pornește colectarea o singură dată.
- Detașarea mesei curente elimină ambii ascultători ai colectării și suspendă intervalul vizibil. Masa nouă reia intervalul la prima desenare, iar apelurile întârziate ale mesei vechi nu o afectează. [Dovezile colectării pe Android](../../../artifacts/qualification/collection-interruption/README.md)
- [`missingDuplicateClippedAndDisposedWhistBindingsAreRejected`](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistBindingComponentTest.java) folosește View-uri Android controlate și verifică refuzul `STALE_RENDER_OWNER` când proprietarul este invalidat în timpul capturii. Capturile ulterioare se opresc înainte de citirea View-urilor. [Acceptanța pe dispozitiv](../reporting/ATF_Display.md) verifică separat randarea reală. [Rulare directă a ambelor cazuri controlate](../../../atf-ui-browser/tests/whist-native-bindings.test.mjs).

Calificarea pe Android compact urmărește trei colectări consecutive la șase locuri. Capturile de după fiecare levată confirmă câștigătorul și revenirea la tura manuală. [Trei levate și predarea turei pe Android compact](../../../artifacts/qualification/web-compact-android/README.md#compact-six-seat-third-trick)

```mermaid
flowchart LR
    NATIVE["Android View și Layout"] -->|măsoară| PORT["RenderedSurface"]
    PORT -->|inspectează| ORACLE["Oracol de vizibilitate și continuitate"]
    DOM["Măsurători DOM existente"] -->|compară geometria| GEOMETRY["SurfaceContinuity"]
    ORACLE -->|normalizează cadrele măsurate| GEOMETRY
    EPOCH["Tichet cu proprietar și revizie"] -->|admite| NATIVE
```

<details>
<summary><strong>Legendă: observația și așteptarea rămân independente</strong></summary>

- Observația portabilă păstrează cadrele în pixeli, regiunile vizibile, limitele liniilor și elidarea.
- Densitatea normalizează continuitatea o singură dată.
- Oracolul respinge conținutul tăiat chiar dacă planurile cadrelor așteptate și efective sunt egale.

</details>

- Capturează pe firul principal Android după așezare. Așezarea încă solicitată, View-urile ascunse sau străine și lipsa structurii textului sunt eșecuri explicite.
- Păstrează tichetul original `SurfaceEpoch` în callback-urile întârziate. Înlocuirea sau eliminarea proprietarului îl invalidează; proprietarul se verifică înainte și după citirea View-urilor.
- Unitarele dețin normalizarea și combinațiile de valori invalide, fără Extent. Componentele execută adaptorul Android de producție cu răspunsuri API controlate și păstrează câmpurile măsurate și refuzurile originale, fără poze.
- Compilarea API și răspunsurile controlate nu certifică rasterizarea glifelor Android, fonturile de rezervă sau un APK consumator. Acceptanța nativă rămâne obligatorie pentru dispozitivul, limba și profilul de font identificate.

## Ce păstrează verificarea nativă

[Componentele grafice native](../../../whist-lab-app/app/src/androidTest/README.md) verifică desenul claselor Android într-un părinte real, fără activitate ori partidă. Sunt distincte de rasterul JVM și de fluxurile E2E; derularea internă a textului se aplică înaintea evaluării pixelilor marcajelor.

| Proprietate | Verificare rămasă pe Android |
|---|---|
| Font și glyph | Măsurare reală, fallback, text mărit, trunchiere și lizibilitatea capturii. |
| Fereastră | Consumul efectiv al insets, tastatură, decupaj și navigarea sistemului pe API-ul țintă. |
| Interacțiune | Tap acceptat, focus, hit testing, animație și tranziția observată. |
| Compoziție | Aceeași stare conține toate regiunile necesare în rasterul real. |

O modificare de formulă rulează întâi componentele; o schimbare de randare sau de integrare cu sistemul adaugă [sanity-ul nativ selectat](../reporting/ATF_Display.md). Rezultatele sunt externe și identifică sursele verificate.

### Dovezi de livrare

[Auditul livrării](../../../artifacts/README.md#parcurgerea-auditului) indexează rapoartele de componente și fluxurile pe APK-ul semnat pentru versiunea curentă. Selecțiile pentru adaptorul Android, afișajul aplicației și istoricul aplicației au recipise de execuție proprii.

Recipisele pentru APK-ul semnat identifică hash-ul buildului și profilul de afișaj pentru fiecare flux. [Comparația pereche cu Chrome](../../feedback/ATF_Platform.md#web-adapter-qualification) are criterii proprii de acceptanță.

## Frontiera componentelor UI reutilizabile

[atf-card-table-ui](../../../whist-lab-app/atf-card-table-ui/README.md) are propriile componente pentru geometrie, meniu, editare și modelele vizibile ale mesei. Gardele de sursă refuză importurile de motoare sau sesiuni în producția și testele comune.

| Comun | Integrare Whist, păstrată în aplicația Whist |
|---|---|
| Proporții, centrare, regiuni și chenare | Ordinea actorilor motorului și legalitatea cărții. |
| Fapte ordonate și imuabile, însemne și identități | Licitație, atu, levate, punctaj și restaurare. |
| Widgeturi și porturi de selecție | Snapshot → proiecție, comanda originală și lifecycle. |

Aceleași teste Whist rulează înainte/după extragere cu surse și identități păstrate. Regulile și proiecțiile aparțin adaptorului fiecărui joc; clasele de licitație sau punctaj Whist nu se mută în suita comună doar pentru a reutiliza desenul.
