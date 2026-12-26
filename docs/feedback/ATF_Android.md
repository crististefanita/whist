# Istoricul partidei și calificarea interfeței

## Pe scurt

Califică istoricul și schimbările de interfață pe APK-ul instalat, cu precondițiile și scopul scenariului declarate. [Testarea Android](../testing/ATF_Android.md) · [Contractul de afișare](../testing/reporting/ATF_Display.md)

## Acceptanța nativă a proporțiilor și ordinii

**AND-02 · Amânat.** Sunt verificate poziția locurilor și blocarea jocului manual în AutoGame în probele la cinci locuri. Dosarul păstrează combinațiile compacte rămase, vizibilitatea la text mărit și schimbările de actor pe profilul înalt. [Dosar și dovezi arhivate (EN)](https://github.com/crististefanita/whist/blob/24e33de5772b9ce221df4ead4a2f6346e7abfef7/artifacts/qualification/and-02/README.md) · [RO](https://github.com/crististefanita/whist/blob/3d14ea4f5818f0c4f64fea9b20923344ce944c1b/artifacts/qualification/and-02/README.md)

## Compatibilitatea istoricului

### P1 — calificarea nativă a istoricului cu două coloane

Folosește [contractul istoricului de scor](../game/ATF_ScoreHistory.md#compatibilitate-și-ui) pentru a stabili valorile și marcajele așteptate. Califică observațiile următoare pe APK-ul instalat. [Dovezile de istoric păstrate](../game/ATF_ScoreHistory.md#verificarea-mecanismului)

| Suprafață | Criteriu de închidere |
|---|---|
| Două coloane | Compară licitatul și scorul cumulat pentru fiecare loc la prima și ultima mână. Include zero și valori negative în `P`, în RO/EN cu text normal și mărit. |
| Dreptunghi de serie | Compară contururile de bonus și penalizare pentru ±5 și ±10, inclusiv o penalizare cu total pozitiv. Verifică apariția marcajului numai în celula `P` care primește ajustarea. |
| Randare | Păstrează rasterul original de pe APK și verifică toate cele patru laturi, lizibilitatea cifrelor și a semnului, precum și spațiul până la contur fără suprapuneri, inclusiv la text mărit. |
| Tăietură oblică | Pe profilurile rămase, compară licitațiile ratate cu cele îndeplinite, inclusiv la zero. Verifică tăietura și lizibilitatea cifrei în rasterul Android original. |
| Integritatea marcajelor | Redeschide istoricul pe profilurile native rămase și verifică mâna și locul fiecărui marcaj afișat. |
| Separatoare | Compară pixelii Android de la antet la rânduri cu [contractul de afișare](../testing/reporting/ATF_Display.md#antet-și-afișarea-scorului) pentru aliniere și o singură rotunjire la pixeli. |

După redeschidere, istoricul nativ păstrează licitațiile de zero ratate și îndeplinite și marcajele de serie ale mâinii, în engleză, cu text la scara standard. [Cinci locuri](../../artifacts/qualification/android-full-history-resume/README.md#five-seat-native-history-marks) · [Șase locuri](../../artifacts/qualification/android-full-history-resume/README.md#six-seat-native-history-marks)

## Calificarea modificărilor vizuale

| Prioritate | Suprafață | Verificare necesară înainte de acceptare |
|---|---|---|
| P2 | Întreruperi native ale colectării | Verificați pixelii la pauză/reluare, dialoguri suprapuse, schimbări de configurație și înlocuirea mesei după detașare, pe APK-ul instalat în portret. Verificați ritmul cadrelor cu animațiile activate. |
| P1 | Masă, carte și atu | Declarați profilurile și verificați textul mărit, intersecțiile reale și maparea coordonatelor logice pe rasterul original. |
| P1 | Accesibilitate și localizare | Verificați ordinea navigării asistate, etichetele valorilor necunoscute/negative și primul și ultimul element derulabil în ambele limbi. Verificați titlul complet al dialogului și numele din prima și ultima coloană înainte și după derulare la text mărit. Verificați separat legenda. |
| P2 | Nume configurat și insignă de tură | Verificați nume de lungime maximă în fiecare loc cu insigna activă. Cereți identitate lizibilă, o regulă explicită de prescurtare și acces la numele complet. |

- **Regiunea acțiunii.** Componentele verifică banda măsurată deasupra chenarului la text mărit. E2E folosește același decodor pentru licitare și joc. Pe Android, verificați glifele, încadrarea pe rânduri și etichetele RO/EN complete deasupra fiecărui loc activ, inclusiv după schimbarea turei sau reluare.
- **Istoric.** Verificați prima și ultima coloană după derulare, rangurile cărților și continuitatea separatoarelor dintre jucători.

O schimbare de geometrie sau stil se leagă de sursele și APK-ul inspectate. Calificarea pe dispozitiv și auditul componentelor sunt înregistrări distincte, păstrate extern.

- **Atu comun.** Comparați ramele complete la aceeași densitate și scară de text pentru o carte întoarsă, o culoare și lipsa atuului. Verificați ambele regiuni și identitatea accesibilă, cu starea fără atu în regiunea existentă.
- **Eticheta butonului.** Verificați textul RO/EN complet la font normal și mărit. Conturul retras rămâne distinct de ținta tactilă. [Contractul afișajului](../testing/reporting/ATF_Display.md)

## Acceptanță nativă Android 17

**AND-03 · P1 · 89/100.** Califică fereastra, reluarea și memoria pe un dispozitiv API 37 identificat. Verifică navigarea prin gesturi și trei butoane, decupajul, tastatura și câteva mâini. Păstrează hash-ul APK-ului, memoria și motivul terminării procesului. [Contractul livrării Android](../platform/ATF_AndroidDelivery.md)

Verifică gestul Back predictiv pentru ținta API 36+ pe dispozitivul identificat.
