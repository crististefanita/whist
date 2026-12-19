# Istoricul partidei și calificarea interfeței

## Pe scurt

Califică istoricul și schimbările de interfață pe APK-ul instalat, cu precondițiile și scopul scenariului declarate. [Testarea Android](../../testing/ATF_Android.md) · [Contractul de afișare](../../testing/reporting/ATF_Display.md)

## Acceptanța nativă a proporțiilor și ordinii

**Profil compact, 0.34.0.** La prima tură manuală, fața cărții este vizibilă integral la cinci locuri, EN/RO și text 130%. [Recipisă Android](../../../artifacts/0.34.0/reports/diagnostics/and-02/receipt.json)

- **Candidat AND-02 TEST.** Pe profilul compact la cinci locuri, EN și text 100%, locurile au rămas fixe între licitare și joc în mâna cu zece cărți. PNG-ul complet și ierarhiile din jurul capturii arată că AutoGame juca în locul lui You, cu jocul manual blocat. Diagnosticul anterior de licitare a consemnat comenzile dezactivate și apăsările ignorate. [Dovezile candidatului](../../../release/and-02/README.md#dense-seats-and-synchronized-autogame)
- **Verificarea inițială AND-02.** Pe API 28, la 1080×2448 px, 440 dpi și text la 130%, ambele rulări la cinci locuri au afișat toate cele cinci fețe fără insignă la colectare și scor. În capturile stabile EN, insigna a urmat actorul curent. În toate cele opt combinații pe profilul compact la text 130%, locurile s-au deplasat în sus între licitare și prima tură manuală cu 144–148 px în EN și 212–216 px în RO. [Dovezi native](../../../release/and-02/README.md)
- La trei locuri pe profilul înalt în EN, ierarhia capturată a urmărit actorul curent la locuri fixe. Un PNG arăta încă insigna actorului anterior, iar ierarhiile din jurul capturii indicau actorul nou. Sincronizarea vizuală la acea schimbare rămâne deschisă.
- La șase locuri pe profilul înalt în EN, ultimul actor manual a avut singura insignă. Levata completă a afișat șase fețe, iar insigna a lipsit la levata completă și la scor. Schimbările anterioare de actor rămân de calificat.
- La cinci locuri pe profilul compact, la text 130%, capturile din colectarea AutoGame în EN și RO au afișat toate cele cinci fețe fără insignă. Insigna a lipsit și la scor în ambele limbi. Turele active ale omului și poziția fixă a locurilor rămân deschise în matrice.

Ghidul profilurilor de afișaj deține geometria și textul. Registrul interfeței comune deține extragerea componentelor reutilizabile. [Profiluri](../../testing/reporting/ATF_Display.md#profil-și-domeniu-de-calificare) · [Interfață comună](ATF_CardUi_Extraction.md)

| Prioritate | Calificare rămasă | Criteriu de închidere |
|---|---|---|
| P1 | Schimbarea actorului pe profilul înalt | Reverifică trecerea insignei la trei locuri, probele de actor la șase locuri și observațiile rămase în RO. Păstrează dovezile levatei calificate la cinci locuri în EN și RO. |
| P1 | Matricea actorilor și a locurilor în AutoGame | La 3–6 locuri, în RO/EN și pe profil compact inclusiv cu text mărit, doar actorul curent are insignă la licitare ori joc. AutoGame păstrează insigna jucătorului uman când joacă în locul lui și blochează comenzile manuale. Colectarea și scorul nu marchează un actor. Locurile rămân fixe între faze, iar fața și ridicarea cărții rămân vizibile. |

Componentele verifică proiecția și geometria. Pentru a închide verificările native rămase, păstrați hash-ul APK-ului, captura originală și ierarhia XML pentru scenariul focalizat pe fiecare profil. Celelalte probe de actor AutoGame și combinațiile cu text mărit rămân deschise.

- **Profil compact, 0.32.3.** Toate cele opt probe de poziție și revenire au trecut la text 130%. La cinci locuri în EN, zona accesibilă a cărții proprii a măsurat 142×113 px în primul viewport. Fața completă are propriul criteriu. [Recipisă Android](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json)
- **Profil înalt, 0.33.0.** La 1080×2448, 440 dpi și text 130%, toate cele 13 ranguri și ultima față sunt vizibile la deschidere, la licitare și joc, în RO și EN. O atingere legală lasă 12 cărți. [Recipisă Android](https://github.com/crististefanita/whist/blob/691c6b67253900c8509dd6133689638a104d5b8f/artifacts/0.33.0/reports/diagnostics/native-android/receipt.json)

## Compatibilitatea istoricului

### P1 — calificarea nativă a istoricului cu două coloane

Prefixul nativ confirmă un rând complet și reluarea în română și engleză. Matricea de mai jos urmărește restul populației și marcajele în raster. Componentele califică proiecția, persistența și geometria.

| Suprafață | Criteriu de închidere |
|---|---|
| Două coloane | Afișați licitatul și scorul cumulat al fiecărui jucător după fiecare mână. `P` include zero și valori negative. Verificați prima și ultima mână și toate locurile, în RO/EN cu text normal și mărit pe un APK care include contractul. |
| Dreptunghi de serie | Desenați contur normal după cinci reușite eligibile și roșu după cinci ratări eligibile, chiar când totalul rămâne pozitiv. Ajustarea ±5/±10 apare numai în celula `P` a mâinii care o declanșează. Celelalte celule rămân nemarcate. |
| Randare | Pe APK-ul care include marcajul, capturați cele patru laturi, cifrele și semnul lizibile, spațiul până la contur și eventualele suprapuneri, inclusiv la text mărit. Păstrați rasterul original ca probă de aspect. |
| Tăietură oblică | Afișați o tăietură lizibilă la licitațiile ratate, inclusiv la zero și text mărit. Comparați pixelii Android cu un contract reușit și verificați lizibilitatea cifrei. |
| Integritate | Consultarea istoricului și reluarea păstrează toate rândurile și totalurile, cu marcaje la mâna și locul corect. |
| Separatoare | Țintă de 2,1 dp, cu o singură rotunjire în pixeli. Aliniați separatoarele între antet și corp. Rasterul de componentă verifică geometria și culoarea JVM. APK-ul instalat verifică fonturile și pixelii Android. |

Verifică sufixele cunoscute ale licitațiilor și levatelor și prefixul necunoscut după importul unei salvări vechi, conform [modelului istoricului](../../game/ATF_ScoreHistory.md).

| Prioritate | Cerință rămasă | Criteriu de închidere |
|---|---|---|
| P2 | Acceptanța nativă a importului unui istoric vechi | Reluați partida cu totalurile și prefixul necunoscut intacte. Marcați numai rezultatele cunoscute. Verificați împreună locul, mâna, licitatul, levatele, punctele și totalul. |

## Persistență și coordonare

[Comenzile și salvarea](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/README.md#comenzi-salvare-și-erori) au porturi de componentă pentru refuz, checkpoint, clasament și continuare. Randarea nu înregistrează rezultate; recuperarea stocării native și costul pe dispozitiv păstrează calificare distinctă.

| Prioritate | Lacună și sursă | Nivel și criteriu de închidere |
|---|---|---|
| P2 | Latența checkpoint-ului sincron nu este calificată pe dispozitiv; ordinea componentelor nu certifică reactivitatea. | Mediu și stare identificate, costul scrierii separat de calculul AI și randare; păstrați ordinea și cauza erorii înaintea unei eventuale mutări a I/O între executori. |

## Calificarea modificărilor vizuale

| Prioritate | Suprafață | Verificare necesară înainte de acceptare |
|---|---|---|
| P2 | Colectarea levatei la 3–6 locuri | Verificați limitele și decuparea pe APK-ul identificat. Anularea restaurează transformările, iar ultima levată se încheie înainte de scor. |
| P2 | Întreruperea colectării | Verificați pauza/reluarea, meniurile și dialogurile suprapuse, redimensionările succesive, schimbările de configurație, detașarea și dezactivarea animațiilor. Doar ultima geometrie primește scena. Callback-urile expirate lasă rutele abandonate intacte și păstrează timpul suspendat. Verificați pixelii și fluiditatea pe Android în orientarea portret declarată în manifest. |
| P1 | Masă, carte și atu | Declarați profilurile și verificați textul mărit, intersecțiile reale și maparea coordonatelor logice pe rasterul original. |
| P1 | Istoric și reluare | Accesați fiecare mână încheiată și fiecare loc, păstrând scorul și mâna curentă. |
| P1 | Accesibilitate și localizare | Verificați ordinea navigării asistate, etichetele valorilor necunoscute/negative și primul și ultimul element derulabil în ambele limbi. Verificați titlul complet al dialogului și numele din prima și ultima coloană înainte și după derulare la text mărit. Verificați separat legenda. |
| P2 | Nume configurat și insignă de tură | Verificați nume de lungime maximă în fiecare loc cu insigna activă. Cereți identitate lizibilă, o regulă explicită de prescurtare și acces la numele complet. |

- **Regiunea acțiunii.** Componentele verifică banda măsurată deasupra chenarului la text mărit. E2E folosește același decodor pentru licitare și joc. Pe Android, verificați glifele, încadrarea pe rânduri și etichetele RO/EN complete deasupra fiecărui loc activ, inclusiv după schimbarea turei sau reluare.
- **Istoric.** Verificați prima și ultima coloană după derulare, rangurile cărților și continuitatea separatoarelor dintre jucători.

O schimbare de geometrie sau stil se leagă de sursele și APK-ul inspectate. Calificarea pe dispozitiv și auditul componentelor sunt înregistrări distincte, păstrate extern.

- **Atu comun.** Comparați ramele complete la aceeași densitate și scară de text pentru o carte întoarsă, o culoare și lipsa atuului. Verificați ambele regiuni și identitatea accesibilă, cu starea fără atu în regiunea existentă.
- **Eticheta butonului.** Verificați textul RO/EN complet la font normal și mărit. Conturul retras rămâne distinct de ținta tactilă. [Contractul afișajului](../../testing/reporting/ATF_Display.md)

## Acceptanță nativă Android 17

**AND-03 · P1 · 89/100.** Califică fereastra, reluarea și memoria pe un dispozitiv API 37 identificat. Verifică navigarea prin gesturi și trei butoane, decupajul, tastatura și câteva mâini. Păstrează hash-ul APK-ului, memoria și motivul terminării procesului. [Contractul livrării Android](../../platform/ATF_AndroidDelivery.md)

[Exportul replay din buildul de depanare](../../../whist-lab-app/app/src/debug/java/ro/whistlab/app/fixtures/OriginalMatchReplay.java) înlocuiește atomic observația prin API-ul Android disponibil la minSdk 24. Gestul Back predictiv pentru ținta API 36+ rămâne în acceptanța nativă.

## Memoria adaptorului

Limita de memorie a adaptorului rămâne distinctă de geometria interfeței.

| Prioritate | Lacună și sursă | Nivel și criteriu de închidere |
|---|---|---|
| P2 | [CommandProcess](../../../atf-test-android/src/main/java/atf/android/process/CommandProcess.java) citește fiecare flux integral și nu are limite distincte pentru ieșirea text și binară. | Componentele verifică fiecare buget de ieșire, eroarea explicită la depășire, memoria delimitată și respingerea PNG-ului incomplet înaintea publicării. Păstrați termenul și cauza inițială. |

## Costul acceptanței pe dispozitiv

- Măsoară separat așteptarea rezervării, pregătirea profilului, comenzile ADB, execuția scenariului și restaurarea. Verifică fereastra activă înainte de a atribui o întrerupere altui joc.
- Verifică înainte de predare captura originală pentru fiecare checkpoint Extent păstrat. Reia fluxurile fără dovadă acceptată pentru același APK, snapshot și profil. [Criterii de reluare](../../testing/execution/ATF_QualificationExecution.md#profiluri-de-lucru-pentru-reluare)

## AND-02 · Mâna de 17 cărți pe ecran compact

La prima tură manuală, verifică fața completă înainte de orice gest. Compară aceeași carte după un gest de derulare verticală. La redesenarea aceleiași mâini, masa păstrează poziția verticală de derulare.

- Scenariul din 0.34.0, la trei locuri, a verificat accesul prin derulare la toate cele 17 cărți pe ambele profiluri portret, `720x1280@360` și `1080x1920@440`. [Scenariul pe APK semnat](../../../artifacts/0.34.0/reports/e2e/responsive-ui-sanity/execution.json)
- Pentru probele rămase de actor pe profilul înalt și AutoGame pe profilul compact, păstrează capturile pereche la schimbarea actorului. [Contractul de afișare](../../testing/reporting/ATF_Display.md)

## Calificarea adaptorului Android

- **Concurență.** Califică utilizarea concurentă a adaptorului Android la consumator. [Responsabilitatea testelor](../../testing/ATF_Android.md#suprafețe-testate)
- **Profil temporar.** Componentele controlate verifică întreruperea și identitatea. Acceptanța nativă trebuie să confirme pregătirea și recuperarea profilului temporar deținut, pe APK semnat. [Contractul de recuperare](../../testing/execution/ATF_QualificationExecution.md#recuperarea-utilizatorului-temporar)

<a id="display-launcher-staging"></a>

## Pregătirea surselor în lansatorul Display

**Închis.** [Lansatorul Display](../../../scripts/run-whist-responsive-sanity.ps1) standard a pregătit `card-table-names` și a compilat clasa comună `PlayerNames`. Au trecut 178 de cazuri pe `main` și 163 pe `main_RO`. Fiecare rulare offline a produs rezultate JUnit și un raport Extent, a citit direct 26 de JAR-uri terțe din cache-ul comun și nu a scris copii private ale acestora.

`WORKING_STATE.json` consemnează rularea reușită a componentelor JVM și identifică raportul. [Contractul de execuție Display](../../testing/components/ATF_DisplayComponents.md)
