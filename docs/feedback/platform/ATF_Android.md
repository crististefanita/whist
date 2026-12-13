# Istoricul partidei și calificarea interfeței

## Pe scurt

Motorul deține datele partidei. Aplicația Android le salvează și le afișează. Calificați schimbările de interfață pe APK-ul instalat, cu precondițiile și scopul scenariului declarate.

## Acceptanța nativă a proporțiilor și ordinii

Ghidul profilurilor de afișaj deține geometria și textul. Registrul interfeței comune deține extragerea componentelor reutilizabile. [Profiluri](../../testing/reporting/ATF_Display.md#profil-și-domeniu-de-calificare) · [Interfață comună](ATF_CardUi_Extraction.md)

| Prioritate | Calificare rămasă | Criteriu de închidere |
|---|---|---|
| P1 | Afișaj dincolo de profilul compact | Pe un profil înalt cu text mărit, verificați 13 cărți, o levată completă la cinci locuri și schimbarea actorului la 3, 5 și 6 locuri. Numele și rangurile cărților rămân lizibile. |
| P1 | Matricea actorilor și a locurilor în AutoGame | La 3–6 locuri, în RO/EN și pe profil compact inclusiv cu text mărit, doar actorul curent are insignă la licitare ori joc. AutoGame păstrează insigna jucătorului uman când joacă în locul lui și blochează comenzile manuale. Colectarea și scorul nu marchează un actor. Locurile rămân fixe între faze, iar fața și ridicarea cărții rămân vizibile. |

| Dovadă existentă | Domeniu |
|---|---|
| Probă compactă arhivată | 13 cărți și lizibilitatea rangurilor, plus exemple la patru locuri cu o carte pentru joc manual, joc automat și ecranul de scor. [Catalogul livrărilor](../../../release/README.md) |
| APK arhivat 0.27.0 | Scenariul Coborâre și urcare la trei locuri a trecut pe API 28 la `1080×1920@440`. Verifică accesul la toate cele 17 cărți și chenarele fixe de la licitare la joc. [Recipisa originală](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/reports/e2e/responsive-ui-sanity/execution.json) |

Componentele verifică proiecția și geometria. Pentru a închide verificările native rămase, păstrați hash-ul APK-ului, captura originală și ierarhia XML pentru scenariul focalizat pe fiecare profil. Insigna în timpul mutării automate rapide și matricea cu text mărit rămân deschise.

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

[ScoreHistory](../../../whist-lab-app/game-core/src/main/java/ro/whistlab/core/session/ScoreHistory.java) păstrează sufixele cunoscute ale licitațiilor și levatelor. Diferența dintre totaluri dă punctele mâinii. Ratarea compară licitatul cu levatele câștigate.

| Prioritate | Cerință rămasă | Criteriu de închidere |
|---|---|---|
| P2 | Acceptanța nativă a importului unui istoric vechi | Reluați partida cu totalurile și prefixul necunoscut intacte. Marcați numai rezultatele cunoscute. Verificați împreună locul, mâna, licitatul, levatele, punctele și totalul. |

Numărul de levate lipsă rămâne necunoscut prin migrare. [Modelul istoricului](../../game/ATF_ScoreHistory.md)

## Meniu, ajutor și configurare

[Componentele regulilor](../../testing/components/ATF_GradleComponents.md) leagă ajutorul RO/EN de motor. Componentele checkpoint-ului verifică setările de serie active și dezactivate pentru ambele variante românești și ambele valori. Scenariul Android păstrează deschiderea și derularea ajutorului, selectarea bonusului și reluarea aceleiași partide după repornire.

Pentru Realizări, componenta prezentării redeschide progresul din stocare simulată și verifică primul capitol și condiția localizată a obiectivului. Sesiunea nativă demonstrează traseul meniu, catalog, detaliu și revenire.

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

- **Precondiție Lint:** eliminați operațiile de fișier API 26 moștenite în fixture-ul de replay pentru API 24 și calificați navigarea predictivă înapoi la target API 36+. Nu exceptați aceste erori și nu declarați Lint integral trecut; cititorul checkpoint-ului folosește API-uri disponibile la minimul declarat.

Protecția ferestrei și calculul spațiului util sunt implementate; acceptanța pe API 37 rămâne distinctă de componente și de verificarea pe un alt sistem Android. Comparația între versiuni cere identitatea ambelor APK-uri și a dispozitivului.

| Prioritate | Cerință rămasă | Criteriu de închidere |
|---|---|---|
| P1 | API 37: fereastră, reluare și memorie | Pe un dispozitiv identificat: navigare prin gesturi și trei butoane, decupaj, tastatură, reluare și câteva mâini; înregistrați memoria, motivul ieșirii și hash-ul APK-ului, fără modificarea limitelor sistemului. |

[Contractul livrării](../../platform/ATF_AndroidDelivery.md) distinge padding-ul cu IME de măsurarea ferestrei fără IME și definește restaurarea și diagnosticul de memorie. Componentele verifică modelul, iar criteriul nativ rămâne deschis până la execuția callback-urilor și a scenariului pe sistemul țintă.

## Memoria adaptorului

Limita de memorie a adaptorului rămâne distinctă de geometria interfeței.

| Prioritate | Lacună și sursă | Nivel și criteriu de închidere |
|---|---|---|
| P2 | [CommandProcess](../../../atf-test-android/src/main/java/atf/android/process/CommandProcess.java) citește fiecare flux integral și nu are limite distincte pentru ieșirea text și binară. | Componentele verifică fiecare buget de ieșire, eroarea explicită la depășire, memoria delimitată și respingerea PNG-ului incomplet înaintea publicării. Păstrați termenul și cauza inițială. |

## Contractele responsabile

- [Scenariile de profil, istoric, clasamente și serii](../../testing/ATF_Android.md#profil-istoric-clasamente-și-serii) dețin mecanismele automatizate și precondițiile; existența scenariului nu califică o versiune.
- [Componentele display](../../testing/components/ATF_DisplayComponents.md) dețin mock-urile și izolarea cache-ului; fonturile și interacțiunea nativă au verificare distinctă.
- [Calificarea publicării](../ATF_Reporting.md) păstrează lacuna validării timpurii a checkpoint-ului; [predarea rezultatelor](../../testing/reporting/ATF_Handoff.md) deține distincția dintre verdictul funcțional și publicare.
- [Guvernanța publicării](../../testing/execution/ATF_ReleaseEvidence.md#valabilitatea-dovezilor) urmărește lansatorul și reluarea după un răspuns GitHub incomplet. [Ghidul RAG](../../testing/execution/ATF_QualificationExecution.md#snapshot-și-preflight-înainte-de-maven) definește identitatea dosarului și legarea auditului publicat.

[Testarea Android](../../testing/ATF_Android.md) · [Profiluri de ecran](../../testing/reporting/ATF_Display.md) · [Atlasul interfeței](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/README.md)

## Costul acceptanței pe dispozitiv

- Măsurați separat rezervarea, pregătirea profilului, comenzile ADB, execuția și restaurarea. Confruntați fereastra activă pentru a atribui corect o întrerupere.
- Validați fiecare referință Extent la captura originală. Reluați fluxurile fără dovadă acceptată pentru același APK, snapshot și profil. [Calificarea livrării](../../testing/execution/ATF_QualificationExecution.md#profiluri-de-lucru-pentru-reluare)

## AND-02 · Mâna de 17 cărți pe ecran compact

- Extinde [probele responsive ale APK-ului](../../../release/README.md) la combinațiile rămase din matricea 3–6 locuri, RO/EN, text mărit și AutoGame. Urmărește accesul la cărțile din zona derulabilă, semnalizarea actorului și pozițiile fixe între licitație, joc și colectare. [Strategia de afișaj](../../testing/reporting/ATF_Display.md)

## Stabilitatea scenariilor Android

- **Închis — notificarea de realizări după scor.** Proba pe 0.30.0 semnat a observat notificarea după scor, a confirmat-o și a regăsit mâna după recreare. [Dovezile ACH-01](../ATF_Achievements.md)
- Scenariile de meniu și realizări pentru APK-ul semnat așteaptă un reper vizibil al meniului în RO sau EN înainte să aleagă controalele. Proba de pornire începe cu un ecran de încărcare.
- Dialogurile ANR păstrează titlul sistemului în verdictul încercării și ierarhia originală în dosar. Dosarul 0.30.0 păstrează proba întreruptă de Pixel Launcher și încercarea ulterioară cu PASS. [Controalele ferestrei](../../../atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java)
- **Închis — recuperarea după o întrerupere externă pe API 28.** Supervizorul a oprit driverul după activarea utilizatorului temporar. O rezervare nouă a restaurat utilizatorul inițial și a eliminat doar utilizatorul din jurnal. Ambele recipise rămân în [dosarul calificării](../../../release/README.md).

```mermaid
flowchart LR
    READY["Profil temporar activ"] -->|oprește driverul probei| STOP["Driver întrerupt"]
    STOP -->|păstrează recipisa originală| RECOVER["Recuperează cu o rezervare nouă"]
    RECOVER -->|verifică utilizatorul și pachetul| RESULT["Utilizator inițial restaurat"]
```

<details>
<summary><strong>Legendă — recipisele recuperării</strong></summary>

- `INTERRUPTED` consemnează unde s-a oprit driverul inițial.
- `RECOVERED` confirmă curățarea profilului. Verdictul aplicației rămâne `NOT_RUN`.

</details>
