# Istoricul partidei și calificarea interfeței

## Pe scurt

Califică istoricul și schimbările de interfață pe APK-ul instalat, cu precondițiile și scopul scenariului declarate. [Testarea Android](../testing/ATF_Android.md) · [Contractul de afișare](../testing/reporting/ATF_Display.md)

## Acceptanța nativă a proporțiilor și ordinii

**AND-02 · Amânat.** Sunt verificate poziția locurilor și blocarea jocului manual în AutoGame în probele la cinci locuri. Dosarul păstrează combinațiile compacte rămase, vizibilitatea la text mărit și schimbările de actor pe profilul înalt. [Dosar și dovezi arhivate (EN)](https://github.com/crististefanita/whist/blob/24e33de5772b9ce221df4ead4a2f6346e7abfef7/artifacts/qualification/and-02/README.md) · [RO](https://github.com/crististefanita/whist/blob/3d14ea4f5818f0c4f64fea9b20923344ce944c1b/artifacts/qualification/and-02/README.md)

## Compatibilitatea istoricului

### P1 — calificarea nativă a istoricului cu două coloane

Folosește [contractul istoricului de scor](../game/ATF_ScoreHistory.md#compatibilitate-și-ui) pentru a stabili valorile și marcajele așteptate. Califică observațiile următoare pe APK-ul instalat. [Dovezile de istoric păstrate](../game/ATF_ScoreHistory.md#verificarea-mecanismului)

Pe Whist 0.35.2 sunt calificate la patru locuri și text normal [proba EN cu serii ±5](../../artifacts/qualification/android-full-history-resume/README.md#four-seat-current-native-history) și [proba RO cu serii ±10](../../artifacts/qualification/android-full-history-resume/README.md#four-seat-romanian-native-history). Ambele acoperă licitațiile și totalurile primei și ultimei mâini, licitațiile de zero ratate și îndeplinite și separatoarele de șase pixeli.

| Suprafață | Criteriu de închidere |
|---|---|
| Două coloane | Compară licitațiile și totalurile primei și ultimei mâini la celelalte numere de locuri și la text mărit. Include punctaje cumulate zero și negative. |
| Dreptunghi de serie | Verifică la patru locuri RO ±5 și EN ±10, apoi celelalte profiluri vizate. Include o penalizare cu total pozitiv și verifică dacă fiecare contur rămâne în celula de puncte care primește ajustarea. |
| Randare | Păstrează rasterul original de pe APK și verifică toate cele patru laturi, lizibilitatea cifrelor și a semnului, precum și spațiul până la contur fără suprapuneri, inclusiv la text mărit. |
| Tăietura și marcajele de scor | Extinde [probele calificate](../game/ATF_ScoreHistory.md#verificarea-mecanismului) la text mărit și la numerele de locuri rămase. Compară licitațiile ratate și îndeplinite, inclusiv la zero, în rasterul Android original. Verifică cifra și tăietura, apoi asociază fiecare marcaj cu mâna și locul după redeschidere. |
| Separatoare | Compară pixelii Android de la antet la rânduri cu [contractul de afișare](../testing/reporting/ATF_Display.md#antet-și-afișarea-scorului) pentru aliniere și o singură rotunjire la pixeli. |

## Calificarea modificărilor vizuale

| Prioritate | Suprafață | Verificare necesară înainte de acceptare |
|---|---|---|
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
