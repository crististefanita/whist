# Istoricul partidei și calificarea interfeței

## Pe scurt

Califică istoricul și schimbările de interfață pe APK-ul instalat, cu precondițiile și scopul scenariului declarate. [Testarea Android](../../testing/ATF_Android.md) · [Contractul de afișare](../../testing/reporting/ATF_Display.md)

## Acceptanța nativă a proporțiilor și ordinii

**AND-02 · Amânat.** Sunt verificate poziția locurilor și blocarea jocului manual în AutoGame în probele la cinci locuri. Dosarul păstrează combinațiile compacte rămase, vizibilitatea la text mărit și schimbările de actor pe profilul înalt. [Dosar și dovezi](../../../release/and-02/README.md)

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

## Calificarea adaptorului Android

- **Concurență.** Califică utilizarea concurentă a adaptorului Android la consumator. [Responsabilitatea testelor](../../testing/ATF_Android.md#suprafețe-testate)
- **Profil temporar.** Componentele controlate verifică întreruperea și identitatea. Acceptanța nativă trebuie să confirme pregătirea și recuperarea profilului temporar deținut, pe APK semnat. [Contractul de recuperare](../../testing/execution/ATF_QualificationExecution.md#recuperarea-utilizatorului-temporar)
