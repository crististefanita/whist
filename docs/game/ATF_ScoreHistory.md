# Modelul istoricului de scor

## Pe scurt

O înregistrare păstrează licitația, levatele câștigate și soldul fiecărui loc după o mână încheiată. Android și Web proiectează același istoric în rânduri pentru întregul program, inclusiv valorile indisponibile într-o salvare veche.

## Fluxul datelor

```mermaid
flowchart LR
    END[Mână încheiată] -->|calculează| SCORE[Reguli de scor și serii]
    SCORE -->|adaugă| HISTORY[ScoreHistory]
    HISTORY -->|salvează| STORE[Checkpoint JSON]
    STORE -->|restabilește valorile cunoscute| HISTORY
    HISTORY -->|proiectează prin| COLUMN[ScoreHistoryTable]
    COLUMN -->|afișează| NATIVE[Vizualizare Android]
    COLUMN -->|afișează| WEB[Grilă Web]
```

<details>
<summary><strong>Legendă — scor și prezentare</strong></summary>

- Motorul calculează scorul o singură dată la închiderea mâinii.
- Registrul asociază valorile cu locurile. Ambele interfețe ordonează rândurile după programul mâinilor.
- Proiecția furnizează licitația, punctele mâinii, totalul, rezultatul și marcajul de serie. Fiecare adaptor gestionează afișarea și descrierea accesibilă.

</details>

## Invariante

| Contract | Regulă |
|---|---|
| Puncte și total | Păstrează diferența dintre soldul nou și cel anterior ca puncte ale mâinii, inclusiv ajustarea de serie. Coloana `P` afișează totalul cumulat după mâna rândului. |
| Joc la 0 | Rezultatul final eligibil și clasamentul transformă exact 0 în 500. Celula finală a istoricului păstrează soldul înregistrat. Legenda Android numește jucătorii care au beneficiat de conversie. |
| Licitație și levate | Asociază licitațiile cu locurile indiferent de ordinea acțiunilor. Levatele câștigate sunt întregi în limitele mâinii. Când toate valorile sunt cunoscute, suma pe locuri este mărimea mâinii. |
| Rezultat | Compară licitația cu levatele câștigate pentru a stabili reușita, ratarea sau starea necunoscută. Licitația de zero rămâne un număr cunoscut. |
| Închidere și limite | Adaugă o înregistrare pentru fiecare mână încheiată. Respinge locurile invalide și istoricul care depășește programul. Ultimul sold concordă cu starea jucătorilor și faza sesiunii. |
| Reluare și partidă nouă | Păstrează soldul inițial cunoscut și secvențele finale cu licitații și levate cunoscute. O mână înregistrată complet extinde istoricul fără a completa valori vechi necunoscute. O partidă nouă pornește un registru separat. |

## Compatibilitate și UI

| Responsabil | Atribuție |
|---|---|
| [ScoreHistory](../../whist-lab-app/game-core/src/main/java/ro/whistlab/core/session/ScoreHistory.java) și [GameSessionStore](../../whist-lab-app/app/src/main/java/ro/whistlab/app/persistence/GameSessionStore.java) | Păstrează prefixul necunoscut la salvare și reluare. Secvența finală de levate cunoscute este independentă de cea a licitațiilor cunoscute. Dacă starea salvată a jucătorilor o permite, migrarea recuperează levatele ultimei mâini încheiate. |
| [ScoreHistoryTable](../../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/score/ScoreHistoryTable.java) | Clasifică rândurile ca anterioare, înregistrate, curente sau viitoare. Ultimul rând anterior păstrează soldul de pornire cunoscut. Mâna în curs poate afișa licitațiile cunoscute, iar punctele neacordate rămân necunoscute. |
| [Istoricul Android](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryView.java) | Afișează numărul de cărți, apoi coloane separate pentru licitație și total la fiecare loc. Descrierile accesibile localizate includ numărul mâinii, punctele ei și totalul. Istoricul rămâne disponibil după partidă. |
| [Proiecția Web pentru scor](../../atf-ui-browser/whist/src/main/java/ro/whistlab/browser/WhistScores.java) și [grila DOM](../../atf-ui-browser/src/main/web/records.mjs) | Consumă aceeași ordine a rândurilor și aceleași valori. Afișează grupurile de coloane ale jucătorilor și preia în celulele HTML descrierile și marcajele proiectate. |

- O diagonală roșie marchează licitația ratată. Un rezultat necunoscut păstrează valoarea fără marcaj și propria descriere accesibilă.
- Dreptunghiul apare doar în celula `P` a locului căruia i se acordă seria. În modurile românești cu serii activate, punctele înregistrate trebuie să difere de scorul obișnuit cu exact bonusul sau penalizarea configurată. Mâinile de o carte, neîncheiate ori cu rezultat necunoscut rămân fără dreptunghi.
- Cinci reușite eligibile consecutive dau bonusul, iar cinci ratări eligibile consecutive dau penalizarea. Penalizarea are contur roșu chiar dacă totalul rămâne pozitiv. Descrierea precizează ajustarea cu semn, inclusiv pentru valorile vechi asimetrice.

## Verificarea mecanismului

### Adaptarea la fereastră

| Responsabilitate | Mecanism Android |
|---|---|
| Spațiu util | [HistoryDialogWindow](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/HistoryDialogWindow.java) urmărește spațiul din interiorul barelor sistemului, cu margini plafonate. Observatorul de dimensiune este eliminat la închiderea dialogului. |
| Lățime și aliniere | [Grila](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryGridMetrics.java) extinde coloanele la lățimea utilă. Lățimile licitației și totalului se rotunjesc o singură dată, iar suma lor aliniază antetul fiecărui jucător cu rândurile. Separatoarele verticale delimitează jucătorii. Măsurarea include spațierea interioară și totalurile afișate, cu zero și semnul minus. |
| Înălțime și derulare | [HistoryViewport](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/HistoryViewport.java) scade din înălțimea utilă antetele și legenda măsurată pe rânduri. Legenda rămâne în afara derulării orizontale. Antetele și rândurile se deplasează împreună orizontal. Dacă nu încape un rând, [containerul](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/HistoryContentScroll.java) permite derularea verticală a întregului dialog și poate reveni la antete fixe după redimensionare. |
| Marcaje lizibile | [Tipografia](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/HistoryTypography.java) păstrează textul scalabil. Minimele măsurate și derularea orizontală păstrează numele și cifrele complete. [Diagonala](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/BidStrikeGeometry.java) își păstrează grosimea independent de text ori de serie. Dreptunghiul măsoară lățimea și înălțimea numărului complet și rămâne în celula sa. |

<a id="score-history-verification"></a>

### Componente și probe grafice

| Dovadă | Ce verifică |
|---|---|
| Scoruri și checkpoint-uri controlate | [Componenta seriilor](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistorySeriesComponentTest.java) folosește un oracol independent pentru solduri și serii și restaurează stări de licitare, joc și scor. [Reluarea din arhivă](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ArchivedScoreHistoryReplayTest.java) se activează explicit și verifică licitația, diferența și totalul după restaurarea intrării externe identificate. |
| Valori și marcaje complete | [Măsurarea coloanelor](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryMeasureComponentTest.java) folosește totalurile afișate, inclusiv pentru ultimul rând și ultimul loc. [Geometria conturului](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/award/SeriesPointsFrameComponentTest.java) verifică densități fracționare, numere lungi și text mărit. [Rasterul JVM](../../whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryCumulativeComponentTest.java) verifică 3–6 locuri în RO/EN, valorile necunoscute și diferențele limitate la celulele `P` marcate, inclusiv penalizarea la un total pozitiv. |
| Redimensionare și restaurare | [Grila adaptivă](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryGridMetricsComponentTest.java) verifică lățimea, minimele și rotunjirile. [Rasterul redimensionabil](../../whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryResponsiveRasterComponentTest.java) limitează modificările diagonalei la licitațiile ratate. [Rasterul de recuperare](../../whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryRecoveryRasterComponentTest.java) compară istoricul înainte și după restaurarea checkpoint-ului, inclusiv ultima mână eligibilă pentru serie. O mână finală de o carte păstrează premierea anterioară fără un marcaj nou pe ultimul rând. |
| Adaptorul Web | [Verificările de meniu și istoric](../../atf-ui-browser/tests/menu-history.test.mjs) acoperă geometria măsurată a istoricului și aplicarea integrală sau respingerea valorilor de aspect. Verifică separat contractul Web, independent de APK-ul instalat. |
| Rezultatul Android păstrat | APK-ul 0.27.0 a trecut o verificare de istoric și reluare cu antete RO/EN pe API 28 la `1080x1920@440`. Raportul Extent include cinci PNG-uri inline, dintre care două la checkpoint-uri. [Recipisa originală](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/reports/e2e/history-release-sanity/execution.json) · [Extent](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/reports/e2e/history-release-sanity/report.html) |
| Istoric vechi pe Android | APK-ul instalat a reluat o salvare în formatul 2. Istoricul a păstrat prefixul necunoscut, rezultatele recuperabile și totalurile originale. [Recipisa importului](../../artifacts/qualification/android-legacy-history/README.md) |
| Istoric nativ complet și reluare | Pe APK-ul Android semnat au fost accesibile toate cele 24 de mâini la patru locuri. Un al doilea proces a restaurat mâna activă și scorurile intermediare din salvarea aplicației, înainte de jocul ultimei cărți. [Calificarea istoricului complet](../../artifacts/qualification/android-full-history-resume/README.md) |
| Patru locuri pe Whist 0.35.2 | La text normal, APK-ul a păstrat licitațiile și totalurile primei și ultimei mâini, rezultatele licitațiilor de zero și separatoarele de șase pixeli în ambele limbi și la ambele ajustări de serie. După redeschidere, ultima mână s-a încheiat o singură dată în fiecare probă. [Matricea istoricului nativ](../../artifacts/qualification/android-full-history-resume/README.md#four-seat-standard-history-matrix) |
| Marcaje native pentru licitații și serii | APK-urile Whist semnate au redeschis mâna 10 la cinci locuri și mâna 11 la șase locuri, în engleză și română la text standard. Licitațiile de zero ratate și-au păstrat tăietura, cele îndeplinite au rămas fără marcaj, iar fiecare contur de serie a rămas în celula `P` corespunzătoare. [Cinci locuri în EN](../../artifacts/qualification/android-full-history-resume/README.md#five-seat-native-history-marks) · [Șase locuri în EN](../../artifacts/qualification/android-full-history-resume/README.md#six-seat-native-history-marks) · [Ambele configurații în RO](../../artifacts/qualification/android-full-history-resume/README.md#romanian-standard-history-marks) |
| Istoricul comparat pe Android și Chrome | APK-ul semnat și Chrome pe Android au redeschis același istoric ajustat în română și engleză. Mâna 9 a păstrat toate cele patru marcaje de serie, iar rândurile vecine au rămas fără marcaje. [Dovezi pentru istoricul în pereche](../../artifacts/qualification/web-paired-play-history/README.md) |
| Istoricul pe Android compact și Chrome | Gesturile tactile au ajuns la mâna 24 și au afișat ultimul total în Chrome. Valoarea a coincis cu APK-ul semnat și cu oracolul jocului în EN și RO. [Dovezi pentru istoricul compact](../../artifacts/qualification/web-compact-android/README.md) |
| Observația Web arhivată | Dosarul public Web păstrează observațiile din browser de la publicarea inițială. Verificarea ulterioară în pereche are o recipisă proprie. [Dosarul Web](../../artifacts/WEB/README.md) |

[Motorul](../../whist-lab-app/game-core/README.md) · [Persistența și interfața](../../whist-lab-app/app/src/main/java/ro/whistlab/app/README.md)
