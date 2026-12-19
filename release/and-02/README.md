# Calificarea Android pentru AND-02

## Pe scurt

Candidatul Whist Lab 0.34.0, semnat TEST, a fost verificat pe Android API 28. Calificarea la cinci locuri acoperă poziția locurilor și blocarea jocului manual în tura AutoGame. Restul matricei compacte, vizibilitatea la text mărit și schimbările de actor pe profilul înalt sunt amânate.

<a id="five-seat-localized-autogame"></a>
## AutoGame la cinci locuri în română și engleză

Același APK 0.34.0 semnat TEST a fost verificat pe Android API 28. În fiecare scenariu, toate cele cinci chenare au păstrat aceleași coordonate între licitare și joc. PNG-ul fizic de 1080×1920 px și cele două ierarhii confirmă un singur actor, AutoGame bifat și cartea indisponibilă pentru joc manual. [Recipisa matricei](receipt-five-seat-matrix.json)

| Profil compact | Actor | Carte manuală / în așteptare (px) | Interval XML și PNG | Dovezi |
|---|---|---:|---:|---|
| RO 100% | Tu | 261 / 261 | 236 ms | [PNG](evidence/five-seat-matrix/ro-100/auto-human-play.png) · [XML dinainte](evidence/five-seat-matrix/ro-100/auto-human-play-before.xml) · [XML de după](evidence/five-seat-matrix/ro-100/auto-human-play-after.xml) |
| EN 130% | You | 261 / 183 | 333 ms | [PNG](evidence/five-seat-matrix/en-130/auto-human-play.png) · [XML dinainte](evidence/five-seat-matrix/en-130/auto-human-play-before.xml) · [XML de după](evidence/five-seat-matrix/en-130/auto-human-play-after.xml) |
| RO 130% | Tu | 261 / 149 | 364 ms | [PNG](evidence/five-seat-matrix/ro-130/auto-human-play.png) · [XML dinainte](evidence/five-seat-matrix/ro-130/auto-human-play-before.xml) · [XML de după](evidence/five-seat-matrix/ro-130/auto-human-play-after.xml) |

Pentru EN 130% și RO 130%, o derulare scurtă a adus controlul AutoGame în zona vizibilă după măsurarea locurilor la licitare și joc. Tabelul consemnează înălțimea vizibilă în fiecare ierarhie.

Caseta AutoGame a fost decupată în EN 130% (37 px) și RO 130% (3 px). Starea bifată este confirmată de XML.

Vizibilitatea integrală a cărții și a comenzii AutoGame în același cadru rămâne deschisă acolo unde tabelul consemnează o carte decupată.

La scor, insigna a lipsit în toate cele trei probe, iar mâna următoare a revenit la licitare manuală. Cele 81 de teste offline au citit 26 de JAR-uri terțe direct din cache-ul comun.

<a id="dense-seats-and-synchronized-autogame"></a>
## Locurile cu zece cărți și captura sincronizată AutoGame

Candidatul 0.34.0 semnat TEST a trecut reluarea focalizată pe Android API 28, la cinci locuri, EN și text 100%. Profilul compact a folosit coordonate de 720×1280 la 360 dpi și rasterul fizic complet de 1080×1920 px. [Recipisa candidatului](receipt-pixel-sync.json)

- În mâna Down & Up cu zece cărți, toate cele cinci chenare au avut aceleași coordonate la licitare și la jocul manual. Banda comună de acțiuni folosește acum înălțimile măsurate ale rândurilor de licitare. [Ierarhie la licitare cu zece cărți](evidence/pixel-sync-five-en-100/dense-manual-bid.xml) · [Ierarhie la joc cu zece cărți](evidence/pixel-sync-five-en-100/dense-manual-play.xml)
- În jocul normal, PNG-ul complet a arătat insigna la You în timp ce AutoGame juca în locul omului. Cele două ierarhii XML din jurul capturii au confirmat că AutoGame era bifat, doar You era la rând și cartea în așteptare nu accepta joc manual. [PNG AutoGame](evidence/pixel-sync-five-en-100/auto-human-play.png) · [XML dinainte](evidence/pixel-sync-five-en-100/auto-human-play-before.xml) · [XML de după](evidence/pixel-sync-five-en-100/auto-human-play-after.xml) · [Timpii capturii](evidence/pixel-sync-five-en-100/capture-brackets.tsv)
- La scor nu a apărut insigna de tură. AutoGame s-a debifat, iar la mâna următoare licitarea manuală a redevenit disponibilă. Rularea offline a trecut 81 de teste de componentă și a citit 26 de JAR-uri terțe direct din cache-ul comun. [Scor](evidence/pixel-sync-five-en-100/auto-score.xml) · [Licitarea următoare](evidence/pixel-sync-five-en-100/returned-manual-bid.xml)

## Poziția locurilor și comenzile AutoGame

Observațiile de mai jos provin de pe candidatul TEST anterior.

- La cinci locuri, EN și text 100% pe profilul 720×1280 px la 360 dpi, toate cele cinci dreptunghiuri au rămas fixe între licitare și jocul manual în aceeași mână. Prima carte legală a fost vizibilă integral la 142×261 px. [Licitare](evidence/seat-lock-five-en-100/returned-manual-bid.png) · [Joc manual](evidence/seat-lock-five-en-100/manual-play.png)
- Un diagnostic separat a menținut tura de licitare a omului pe Android. AutoGame a dezactivat toate alegerile și butonul de confirmare. Două apăsări, pe o alegere și pe buton, au lăsat licitația nepusă. [Comenzi blocate](evidence/seat-lock-five-en-100/bid-lock-active.png) · [Ierarhie după apăsări](evidence/seat-lock-five-en-100/bid-lock-after-taps.xml) În jocul normal, ierarhia îl arată pe You la rând în AutoGame, cu o carte care nu acceptă apăsări. PNG-ul din acea rulare a surprins un actor ulterior. [Ierarhie joc](evidence/seat-lock-five-en-100/auto-human-play-hierarchy.xml)
- AutoGame a terminat mâna și a afișat scorul fără insignă de tură. La mâna următoare licitarea manuală era activă, iar AutoGame era debifat. [Scor](evidence/seat-lock-five-en-100/auto-score.xml) · [Revenirea la licitare](evidence/seat-lock-five-en-100/returned-manual-bid.xml)
- În verificarea Down & Up cu zece cărți, titlul a derulat odată cu masa, iar locurile de sus au rămas integral vizibile. Două locuri de sus au avut o diferență verticală de un pixel între licitare și joc. [Joc cu zece cărți](evidence/seat-lock-five-en-100/dense-manual-play.png)
- Candidatul final a fost compilat Maven offline cu cache-ul comun și fără copii private ale JAR-urilor terțe. Referința la patru locuri pe primul candidat a citit direct 26 de JAR-uri și s-a întrerupt când Android și-a repornit serviciile. [Recipisa candidatului](receipt-seat-lock.json)

## Observații native pe versiunea publicată 0.34.0

| Verificare | Profil | Rezultat | Dovezi |
|---|---|---|---|
| Levată manuală la cinci locuri | 1080×2448 px, 440 dpi, EN, text la 130% | Levata completă a afișat cinci fețe distincte, fără insignă de tură. În capturile de joc, insigna a trecut de la You la Mara, Dora și Luca. Pe ecranul de scor nu a apărut o insignă. | [PNG levată completă](evidence/tall-5-en/005.png) · [PNG scor](evidence/tall-5-en/007.png) · [Cronologia capturilor](evidence/tall-5-en/timeline.tsv) |
| Levată manuală la cinci locuri | 1080×2448 px, 440 dpi, RO, text la 130% | Levata completă a afișat cinci fețe distincte, cu locurile fixe și fără insignă de tură. Insigna a lipsit și la scor. Schimbările anterioare de actor în RO rămân deschise. | [PNG levată completă](evidence/tall-5-ro/005.png) · [PNG scor](evidence/tall-5-ro/manual-score.png) · [Cronologia capturilor](evidence/tall-5-ro/timeline.tsv) |
| Joc manual la trei locuri | 1080×2448 px, 440 dpi, EN, text la 130% | Ierarhia a indicat pe rând You, Dinu și Toma la locuri fixe. La o schimbare de tură, PNG-ul arăta încă insigna lui You, iar ierarhia îl indica pe Dinu. Levata completă a afișat trei fețe, iar scorul nu avea insignă. | [PNG la schimbarea turei](evidence/tall-3-en/002.png) · [Ierarhie la schimbarea turei](evidence/tall-3-en/002.xml) · [PNG levată completă](evidence/tall-3-en/004.png) |
| Joc manual la șase locuri | 1080×2448 px, 440 dpi, EN, text la 130% | Ultima tură manuală a afișat cinci cărți și insigna doar la You. Levata completă a afișat șase fețe distincte, iar la levata completă și la scor insigna a lipsit. Schimbările anterioare de actor rămân deschise. | [Înainte de ultima carte](evidence/tall-6-en/001.png) · [PNG levată completă](evidence/tall-6-en/003.png) · [Ierarhie scor](evidence/tall-6-en/manual-score.xml) |
| Comenzile AutoGame la trei locuri | 720×1280 px, 360 dpi, EN, text la 130% | Ierarhia capturată îl indica pe You ca actor în AutoGame, cu toate cărțile manuale dezactivate. Scorul nu avea insignă, iar licitarea manuală a revenit la mâna următoare. PNG-ul a decupat mâna privată, iar acceptanța vizuală completă rămâne deschisă. | [Ierarhie AutoGame activ](evidence/compact-3-en/004.xml) · [Ierarhie scor](evidence/compact-3-en/auto-score.xml) · [Revenirea la licitare](evidence/compact-3-en/returned-manual-bid.xml) |
| Înălțimea accesibilă a cărții în AutoGame | 720×1280 px, 360 dpi, EN/RO, text la 130% | Prima carte disponibilă pentru joc manual a măsurat 261 px în fiecare ierarhie. Când AutoGame juca în locul omului, cartea indisponibilă pentru atingere măsura 117 px la trei locuri în EN și 49 px la trei și patru locuri în RO. PNG-urile originale au decupat afișajul fizic. | [Trei locuri EN](evidence/compact-3-en/004.xml) · [Trei locuri RO](evidence/compact-3-ro/006.xml) · [Patru locuri RO](evidence/compact-4-ro/004.xml) |
| Colectarea levatei în AutoGame la cinci locuri | 720×1280 px, 360 dpi, EN/RO, text la 130% | Levatele complete au afișat cinci fețe distincte, fără insignă. Insigna a lipsit și la scor în ambele limbi. În versiunea publicată, probele au surprins colectarea. | [PNG colectare EN](evidence/compact-5-en-full/005.png) · [PNG colectare RO](evidence/compact-5-ro-full/006.png) |
| Poziția celor cinci locuri la licitare și joc | 720×1280 px, 360 dpi, EN/RO, text la 130% | Toate cele cinci chenare s-au deplasat în sus cu 148 px în EN și 216 px în RO. Lățimea, înălțimea și poziția orizontală au rămas constante. Prima carte disponibilă pentru joc manual a rămas vizibilă integral la 142×261 px. | [Ierarhie licitare EN](evidence/compact-5-en-full/manual-bid.xml) · [Ierarhie joc EN](evidence/compact-5-en-full/manual-play.xml) · [Ierarhie licitare RO](evidence/compact-5-ro/manual-bid.xml) · [Ierarhie joc RO](evidence/compact-5-ro/manual-play.xml) |
| Poziția celor șase locuri la licitare și joc | 720×1280 px, 360 dpi, EN/RO, text la 130% | Toate cele șase chenare s-au deplasat în sus cu 148 px în EN și 216 px în RO. Prima carte disponibilă pentru joc manual a măsurat 261 px în înălțime, iar insigna a lipsit la scor în ambele limbi. Cadrele tranzitorii AutoGame nu au avut ierarhii stabile pentru un verdict vizual. | [Recipisă tehnică](receipt.json) |

## Matricea AutoGame pe profilul compact

Profilul folosește 720×1280 px la 360 dpi. Înălțimea cărții este măsurată în ierarhie. PNG + XML indică acordul între rasterul complet și ierarhia stabilă din jurul capturii.

| Locuri | Limbă | Text | Deplasare verticală (px) | Carte manuală / în așteptare (px) | Actor uman și blocarea comenzilor | Colectare | Scor și revenire |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 3 | EN | 100% | −57 | 261 / — | Deschis | PNG + XML | Fără insignă, licitare manuală |
| 3 | RO | 100% | −57 | 261 / — | Deschis | PNG + XML | Fără insignă, licitare manuală |
| 4 | EN | 100% | −57 | 261 / — | Deschis | PNG + XML | Fără insignă, licitare manuală |
| 4 | RO | 100% | −57 | 261 / — | Deschis | PNG + XML | Fără insignă, licitare manuală |
| 5 | EN | 100% | 0 | 261 / 261 | [PNG + XML](#dense-seats-and-synchronized-autogame) | Deschis | Fără insignă, licitare manuală |
| 5 | RO | 100% | 0 | 261 / 261 | [PNG + XML](#five-seat-localized-autogame) | PNG + XML | Fără insignă, licitare manuală |
| 6 | EN | 100% | −61 | 261 / — | Deschis | PNG + XML | Fără insignă, licitare manuală |
| 6 | RO | 100% | −61 | 261 / — | Deschis | PNG + XML | Fără insignă, licitare manuală |
| 3 | EN | 130% | −144 | 261 / 117 | XML | PNG + XML | Fără insignă, licitare manuală |
| 3 | RO | 130% | −212 | 261 / 49 | XML | PNG + XML | Fără insignă, licitare manuală |
| 4 | EN | 130% | −144 | 261 / — | Deschis | PNG + XML | Fără insignă, licitare manuală |
| 4 | RO | 130% | −212 | 261 / 49 | XML | XML | Fără insignă, licitare manuală |
| 5 | EN | 130% | 0 | 261 / 183 | [PNG + XML](#five-seat-localized-autogame) | PNG + XML | Fără insignă, licitare manuală |
| 5 | RO | 130% | 0 | 261 / 149 | [PNG + XML](#five-seat-localized-autogame) | PNG + XML | Fără insignă, licitare manuală |
| 6 | EN | 130% | −148 | 261 / — | Deschis | Deschis | Fără insignă, licitare manuală |
| 6 | RO | 130% | −216 | 261 / — | Deschis | Deschis | Fără insignă, licitare manuală |

- La text 130%, toate cele opt combinații au revenit la licitarea manuală după scorul AutoGame. În cinci combinații, rasterul complet și ierarhia stabilă confirmă lipsa insignei la colectare. Capturile actorului pentru candidatul TEST sunt consemnate în tabel.
- În versiunea 0.34.0 publicată, la text 100%, în 7 din 8 combinații insigna a lipsit la scor și a revenit licitarea manuală. PNG-ul și ierarhia stabilă confirmă colectarea în 7 cazuri. La cinci locuri în RO, locurile s-au deplasat în sus cu 61 px. [PNG RO](evidence/compact-5-ro-100/007.png)
- La cinci locuri în EN, cu text la 100%, captura versiunii 0.34.0 publicate a pierdut fereastra jocului. Rezultatul din tabel provine de pe candidatul TEST mai nou.

## Probe istorice de afișare

| Versiune și profil | Observație | Dovadă |
|---|---|---|
| 0.34.0, compact, cinci locuri | La prima tură manuală și după derulare verticală, fața cărții a rămas complet vizibilă la 142×261 px în EN și RO, cu text la 130%. | [Recipisă Android](../../artifacts/0.34.0/reports/diagnostics/and-02/receipt.json) |
| 0.34.0, trei locuri | Derularea a oferit acces la toate cele 17 cărți pe ambele profiluri portret, `720x1280@360` și `1080x1920@440`. | [Scenariu pe APK semnat](../../artifacts/0.34.0/reports/e2e/responsive-ui-sanity/execution.json) |
| 0.32.3, compact | Au trecut cele opt probe de poziție și revenire la text 130%. La cinci locuri în EN, limitele accesibile ale cărții proprii au măsurat 142×113 px în primul viewport. | [Recipisă Android](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) |
| 0.33.0, profil înalt | La 1080×2448 px, 440 dpi și text 130%, toate cele 13 ranguri și ultima față erau vizibile la intrare, la licitare și joc, în EN și RO. O atingere legală a lăsat 12 cărți. | [Recipisă Android](https://github.com/crististefanita/whist/blob/691c6b67253900c8509dd6133689638a104d5b8f/artifacts/0.33.0/reports/diagnostics/native-android/receipt.json) |

<a id="display-launcher-staging"></a>
## Verificarea lansatorului Display

Lansatorul a pregătit `card-table-names` și a compilat `PlayerNames`. Au trecut 178 de cazuri pe `main` și 163 pe `main_RO`. [Contractul componentelor Display](../../docs/testing/components/ATF_DisplayComponents.md)

Rulările offline au citit 26 de JAR-uri terțe direct din cache-ul comun. Recipisele `WORKING_STATE.json`, rezultatele JUnit și rapoartele Extent sunt păstrate în arhiva externă `android-display-playernames`.

## Rularea Maven de referință

Pe API 28 la 1080×1920 px, 440 dpi, testul Maven la patru locuri pe APK-ul semnat a trecut. AutoGame a jucat doar mâna curentă și a redat controlul la următoarea licitare manuală. Classpath-ul offline a citit direct 26 de JAR-uri terțe din cache-ul comun, cu zero copii private.

- Interfața sistemului Android a încetat să răspundă în testul AutoGame la patru locuri, iar Maven a înregistrat o eroare.
- A doua încercare a ajuns la scorul manual și la licitarea AutoGame înainte să se întrerupă sesiunea gazdă.
- Utilizatorii Android temporari au fost eliminați, iar utilizatorul inițial a fost păstrat.

## Dovezi păstrate

[Recipisa tehnică](receipt.json) identifică APK-ul, fișierele originale selectate și valorile lor SHA-256. Încercările complete se află în arhiva externă a rulării.

- Capturile pe profilul înalt păstrează ierarhia dinainte și de după fiecare PNG.
- Capturile compacte la cinci locuri din licitare și joc păstrează rasterul fizic de 1080×1920 px. Măsurătorile locurilor și cărții folosesc coordonatele ierarhiei de 720×1280 px.
