# Verificarea interfeței pe profile de ecran

## Pe scurt

Suita verifică mecanismele de configurare, licitare, joc și reluare pe profile de afișaj declarate. Scopul și numărul de mâini sunt parametri ai scenariului, cu limitele validate de runner.

## Fluxul execuției

```mermaid
flowchart LR
    CONFIG[Profiluri] -->|selectează| LEASE[Rezervare exclusivă]
    LEASE -->|permite citirea| PREFLIGHT[Control preliminar]
    PREFLIGHT -->|permite pregătirea și execuția| RUN[Scenariu Android]
    RUN -->|capturează| TRACE[Puncte de control]
    RUN -->|restaurează| DISPLAY[Afișaj inițial]
    TRACE -->|confruntă| AUDIT[Stare și pixeli]
```

<details>
<summary><strong>Legendă: pregătire și restaurare</strong></summary>

- Validarea parametrilor precede rezervarea, iar preflight-ul precede pregătirea Maven.
- Runnerul păstrează rezoluția și densitatea inițiale pentru restaurare, inclusiv după eșec.
- Fiecare profil verifică afișarea; fluxul opțional de joc rulează numai pe primul profil.
- Auditul mapează coordonatele logice la raster înainte de comparația cărții, ramelor și indicatorului de atu.

</details>

## Intrări

[Colecția de componente display](../components/ATF_DisplayComponents.md) verifică offline politicile aplicației, decodarea XML și oracolele pe observații controlate. E2E reutilizează același decodor; capturarea și interacțiunea rămân în scenariul nativ.

| Parametru | Contract |
|---|---|
| Profiles | Listă de forme WIDTHxHEIGHT@DPI, portret și fără duplicate, în limitele componentei de profil. |
| Hands | Număr de mâini dacă `IncludeGameFlow` este activat; fluxul rulează numai pe primul profil. |
| IncludeGameFlow | Opțional. Implicit, matricea verifică display-ul și nu joacă o partidă la fiecare rezoluție. |
| DenseLayout | Opțional. Verifică numai mâna de 13 cărți și grila de 9 licitații pe profilele declarate; nu joacă o partidă. |
| TableViewportOnly | Opțional. Mână maximă, levată completă și licitare cu selecție, fără meniu ori partidă completă; exclude celelalte opțiuni de flux. |
| HardAiCompatibility | Opțional. Verifică o singură dată fixture-ul de licitare Hard, pe primul profil. |
| Serial | Dispozitivul Android rezervat pentru scenariu. |
| AdbServerSocket | Serverul ADB configurat pentru stație sau VM. |
| ExpectedApi și ExpectedDisplayProfile | API și profil inițial așteptat, în format WIDTHxHEIGHT@DPI. |
| Director de rezultate | Destinație externă pentru trace-ul și rezultatele execuției. |
| ComponentsOnly | Selectează exclusiv matricea JVM; exclude opțiunile de profil și flux, rezervarea și comenzile dispozitivului. |

[Runnerul](../../../scripts/run-whist-responsive-sanity.ps1) și componentele sale definesc valorile implicite și limitele efective.

- Matricea normală parcurge meniul, configurarea și situațiile controlate de afișare pe fiecare profil.
- `-IncludeGameFlow` activează un singur flux normal pe primul profil.
- Pentru fluxul de joc, `-Hands` acceptă 1–2 mâini și are implicit 1.
- `-DenseLayout` selectează suita de afișare compactă: o mână de 13 cărți, 9 licitații și capturi după selectarea licitației. Profilele implicite verifică lățimi logice de aproximativ 320, 353, 393 și 600 dp; o rulare scurtă poate declara numai profilul compact.

```powershell
pwsh -NoProfile -File .\scripts\run-whist-responsive-sanity.ps1 -DenseLayout -Profiles '720x1280@360'
```

Pentru o acceptanță scurtă a vizibilității simultane, folosiți `-TableViewportOnly` în loc de `-DenseLayout`. Sunt patru checkpoint-uri: mâna maximă, levata completă, grila de licitație și selectarea unei valori cu ramele nemișcate.

- **Publicare:** `DenseLayout` scrie în `<director-rezultate>\android-artifacts\dense-layout\dense-layout.html`; verificarea standard și `TableViewportOnly` folosesc `responsive-ui-sanity\responsive-ui-sanity.html` în același director de artefacte.
- **Fixture-ul DenseLayout:** verifică cele 13 cărți întregi, un singur rând și indicii lizibili în primul viewport. Titlul și toate chenarele rămân vizibile; derularea nu poate recupera o regiune tăiată.
- **Grilă:** verifică separarea țintelor, distanța față de scaunul uman și stabilitatea ramelor după selectarea valorii.

## Profil și domeniu de calificare

Cerința folosește geometria și setările Android, separat de configurația comercială a unui telefon. Rezoluția completă nu este viewport-ul util: barele sistemului și decupajul se măsoară înaintea comparării regiunilor.

| Parametru | Domeniu de verificare |
|---|---|
| Profil înalt de referință | Portret 1080×2448 px; lățimea utilă depinde de insets și DPI-ul logic observat. |
| Densitate | 420/440/480 dpi oferă aproximativ 411/393/360 dp înainte de insets; setările de test nu presupun densitatea implicită a dispozitivului. |
| Text | Scale 1,0/1,15/1,3/1,5 în componente; acceptanța nativă rulează la dimensiunea implicită a textului. |
| Identitate | Numele scenariilor și cerințele folosesc geometria; observațiile brute păstrează dispozitivul și setările efectiv capturate. |

Acțiunea integrală, mâna și toate locurile se confruntă în aceeași stare. [Istoricul](../../game/ATF_ScoreHistory.md) deține semantica coloanelor; [feedback-ul Android](../../feedback/ATF_Platform.md#android-native-qualification) păstrează numai calificările încă necesare.

[Dovezile arhivate AND-02 (EN)](https://github.com/crististefanita/whist/blob/24e33de5772b9ce221df4ead4a2f6346e7abfef7/artifacts/qualification/and-02/README.md) consemnează poziția fixă a locurilor și blocarea jocului manual în AutoGame, la cinci locuri. [Arhiva RO](https://github.com/crististefanita/whist/blob/3d14ea4f5818f0c4f64fea9b20923344ce944c1b/artifacts/qualification/and-02/README.md)

## Matricea minimă după risc

Selecția acoperă diferențele care pot produce altă geometrie sau altă interacțiune. Combinațiile respectă varianta jocului; stările imposibile primesc probe negative în componente, fără a fi prezentate ca partide Android valide.

| Risc | Componentă și variație | Sanity nativ selectat |
|---|---|---|
| Mână și carte selectată | O carte, maximul legal al variantei și zonele cărților expuse sau ridicate. Numărul locurilor păstrează proporțiile fețelor. | Centrare la minim și lizibilitate la maxim pe profilul critic; fără repetarea partidei complete. |
| Licitare | Valorile permise ale mâinii curente, ținte distincte, distanțe până la locuri și rame stabile după selecție. | Cea mai densă grilă legală și selectarea unei valori prin controlul afișat. |
| Levata și ordinea | Locuri la 3–6 jucători, fiecare actor și câștigător, pauză și evenimente întârziate. | O levată completă și o tranziție reprezentativă; se adaugă alte locuri când schimbă aranjarea. |
| Istoric și reluare | Prima/ultima celulă, totaluri, serii și prefix necunoscut; RO/EN, text mărit și lățimi compacte. | Legendă, marcaj, derulare reală și aceeași stare după relansare, pe APK-ul care include schimbarea. |
| Fereastră și font | Bugete utile, densități fracționare, măsurători și scală de text. | Profil compact și profil înalt când disting riscul; barele sistemului și fontul se observă efectiv. |

- **Parcurs:** meniul, configurarea și un flux reprezentativ verifică legăturile dintre ecrane. Restul matricei folosește stări mici declarate și checkpoint-uri focalizate.
- **Extindere:** adăugați o combinație pentru un defect reprodus, o ramură geometrică ori un risc nou; aceeași formulă deja calificată nu cere automat o partidă completă la fiecare DPI.
- **Limită:** screenshot-ul, XML-ul, geometria modelului și rezultatul interacțiunii sunt dovezi distincte. Dosarul execuției arată ce a fost verificat și unde rămâne numai modelul JVM.

## Invariante vizuale și de interacțiune

### Fereastră, mână și locuri

```mermaid
flowchart LR
    INPUT["Fereastră utilă, scară de text și ordine la masă"] -->|definește| LAYOUT["Geometria comună a mesei"]
    LAYOUT -->|poziționează| SEATS["Chenare și etichete de acțiune"]
    LAYOUT -->|rezervă| CARDS["Zone pentru mână, licitație și levată"]
    SEATS -->|alimentează| REVIEW["Verificarea ferestrei utile"]
    CARDS -->|alimentează| REVIEW
```

<details>
<summary><strong>Legendă: geometrie măsurată și poziții stabile</strong></summary>

- Fereastra utilă exclude barele de sistem și decupajele. Profilul logic descrie zona măsurată și densitatea ei.
- Când pasul uniform depășește lățimea, Android măsoară rangul și suita fiecărei cărți și centrează mâna dacă încape și ultima față. Pe lățimi mai mici rămâne derularea orizontală.
- Masa rezervă pe durata programului de mâini spațiul mai mare dintre licitație și jocul levatei. Locurile rămân fixe între faze.
- Verificarea urmărește întreaga zonă ocupată de fiecare loc, inclusiv eticheta de acțiune, și fețele complete ale cărților vizibile.
- Verificarea nativă compactă cere ca aceste zone să încapă în prima vedere, cu indicatorul de tură și o carte legală vizibile înainte de joc.

</details>

| Zonă | Contract de afișare și interacțiune |
|---|---|
| Meniu și masă | Păstrează accesibile controalele de configurare. Ferestrele foarte joase permit derularea și păstrează poziția între licitație și joc în aceeași mână. Verificarea compactă cere vizibilitate simultană fără derulare. |
| Locuri | La patru jucători, adversarii ocupă arcul de sus, iar levata formează o cruce cu omul la sud. La 3–6 jucători, locurile și cărțile urmează indicii circulari din motor, inclusiv la reluarea levatei. |
| Etichetă de acțiune | Rezervă pentru toate locurile înălțimea măsurată mai mare dintre eticheta de licitație și cea de joc. Împarte textul pe rânduri la lățimea reală, fără elipsă. Păstrează actorul vizibil în AutoGame până la colectare sau ecranul de scor. |
| Fețele cărților | Folosește proporția comună de aproximativ 5:7. Mâna folosește 63×88 dp. Masa folosește 46×64 sau 50×70 dp în funcție de înălțime. Cărțile suplimentare modifică suprapunerea; mâinile înguste păstrează accesul orizontal. Rezervă fața completă și ridicarea în ambele faze. |
| Mâini dense și maxime | La trei locuri poate fi necesar spațiu pentru 17 cărți. Cazul compact separat verifică 13 fețe complete și grila cu 9 licitații; al doilea caz prezintă o levată completă de patru cărți cu 12 cărți rămase în mână. |
| Licitație | Păstrează grila în afara locurilor și distinge etichetele, contururile de selecție și țintele tactile. Dimensiunea standard a țintelor este de 48 dp. Pe Android compact, așază toate opțiunile legale în grila fixă cu ținte mai mici și păstrează derularea orizontală în mână. |
| Buget de spațiu | Rezervă 25% în plus pentru antetul locului activ, rotunjit în sus. Spațiul cerut de 28 dp deasupra mâinii și distanțele preferate la masă sunt limitate la spațiul rămas. Modul compact ține cont de scara textului înainte să elimine decorul. |

### Antet și afișarea scorului

| Suprafață | Contract de afișare |
|---|---|
| Tipografia antetului | Titlu 14 sp, progres 11 sp, cele două rânduri ale licitației 11,7 sp (+30% față de 9 sp). Măsoară rândurile după scalarea textului. [Tipografie](../../../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/theme/GameHeaderTypography.java) · [Componentă](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/theme/GameHeaderTypographyComponentTest.java) |
| AutoGame și progres | Păstrează bifa în dreapta sus lângă titlu când încape. Titlul ocupă cel mult două rânduri și păstrează numele accesibil integral. Bifa se poate muta pe rândul următor; atuul și progresul rămân dedesubt. Numărul licitațiilor și totalul au rânduri distincte. [Antet comun](../../../whist-lab-app/atf-card-table-ui/README.md#antetul-mesei) |
| Atu | Folosește umplerea și conturul locului activ. Rezervă 57 dp lățime și cel puțin 48 dp înălțime, cu aceleași zone măsurate pentru titlu și valoare în stările carte, culoare și fără atu. Păstrează identitatea completă accesibilă. |
| Confirmarea licitației | Menține eticheta la 13 sp și ținta la 119×48 dp. În configurația compactă pe verticală, centrează confirmarea sub grilă. Conturul standard este cu 15% mai mic pe ambele axe, cu rotunjire în pixeli, și se poate extinde pentru text mărit. |
| Istoricul scorului | Preferă 29,7 dp pentru cărți și 18,9/23,4 dp pentru licitații/totaluri. Folosește separatoare de 2,1 dp, cu 30% mai subțiri decât cele de 3 dp, rotunjite o singură dată. Permite extinderea coloanelor înaintea derulării și păstrează cifrele lizibile. Diagonala taie doar licitația ratată, inclusiv zero. [Contractul istoricului](../../game/ATF_ScoreHistory.md) |

### Citirea dovezilor

- **Geometrie de componentă.** [TableViewportAudit](../../../atf-test-android/src/main/java/atf/android/whist/evidence/TableViewportAudit.java) folosește observații controlate pentru locuri absente, fețe tăiate, derulare, suprapuneri și cărți deplasate.
- **Raster nativ.** [DisplayRaster](../../../atf-test-android/src/main/java/atf/android/evidence/DisplayRaster.java) acceptă dimensiunile fizice sau logice active exacte ale PNG-ului și respinge axele amestecate, decuparea și scalarea arbitrară. Maparea în raster permite comparații ale umplerii dominante, inclusiv când textul acoperă un punct de eșantionare.
- **Acțiuni native.** Compară fiecare acțiune cu observația care rezultă. Verifică păstrarea istoricului la reluare și consultă textele accesibile și marcajele istoricului în limba și profilul de font declarate.
- **Trasă și raport.** Citește geometria completă în XML și pixelii nativi în PNG-ul original. Extent păstrează aserțiunile numite și sumarele limitate. Profilul raportului delimitează rezultatul nativ.

## Guvernanța execuției

Comparațiile aceleiași stări folosesc un snapshot XML comun. [Scenariul istoricului](../../../atf-test-android/src/test/java/atf/android/e2e/records/NameHistoryScenarios.java) reînnoiește observația după navigare și derulare; snapshot-ul nu se reutilizează după o mutație. Captura și verdictul checkpoint-ului rămân în urma originală, fără recitiri ADB pentru fiecare câmp al aceleiași stări stabile.

1. Verificați parametrii, binarele configurate și contractele profilului, driverului și publicatorului.
2. Rezervați dispozitivul și consemnați starea inițială.
3. Executați fixture-urile declarate pe toate profilurile și cel mult un flux de joc, dacă a fost activat.
4. Capturați relația acțiune–observație–comparație și publicarea Extent.
5. Restaurați setările de afișaj și eliberați rezervarea.
6. Păstrați rezultatul extern, cu limitele sale explicite.

[Contractul Android](ATF_Android.md) · [Pregătirea dispozitivului](../ATF_Android.md) · [Handoff](ATF_Handoff.md)
