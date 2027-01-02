# Whist pe Android compact

## Pe scurt

APK-ul semnat Whist 0.35.2 și Chrome 101 au folosit același Android API 28 în portret, la 720 × 1280 și 360 dpi (320 dp), cu scara implicită a textului. Ambii clienți au jucat ultima carte legală din aceeași stare la patru locuri, în EN și RO.

## Scor și istoric

```mermaid
flowchart LR
    Play["Ultima carte legală"] -->|încheie| Score["Foaia finală de scor"]
    Score -->|deschide| History["Istoric · mâna 24"]
    History -->|derulează orizontal| Total["Ultimul total · Chrome"]
    Total -->|închide| Score
```

<details>
<summary><strong>Legendă pentru gesturi și dovezi</strong></summary>

- Valorile de referință verifică licitația, levatele, punctele mâinii și totalul de pe foaia finală.
- Derularea tactilă verticală ajunge la mâna 24. În Chrome, derularea orizontală dezvăluie ultimul total. Închide revine la același checkpoint.
- Recipisa înregistrează separat zona vizibilă compactă și dimensiunile capturilor originale.

</details>

- Cele cinci coloane de scor încap. Checkpointul final și numărul de decontări rămân identice după Închide.
- APK-ul afișează licitațiile și totalurile finale la mâna 24. Acestea coincid cu valorile din DOM-ul Chrome.
- În Chrome, derularea tactilă orizontală dezvăluie complet ultimul total al mâinii 24 în ambele limbi. Valoarea afișată coincide cu cea din APK-ul semnat și cu referința de joc.
- [Recipisa derulării orizontale](evidence/compact-horizontal.json) leagă perechile PNG/XML dinainte și de după gest, pozițiile de derulare, textul vizibil și scorul păstrat după Închide.
- [Recipisa compactă](evidence/compact-score-history.json) leagă APK-ul, browserul, JAR-ul, capturile sincronizate PNG/XML și cele opt imagini originale din Extent.
- [Referința la profil normal](../web-android-normal-diagnostics/README.md#foaia-de-scor-și-istoricul-pe-același-android) folosește aceeași stare de joc validă.
- [Acceptanța Web rămasă](../../../docs/feedback/ATF_Platform.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) păstrează celelalte widgeturi și profiluri.
- Proba compactă inițială a folosit utilizatori temporari separați. Retestarea orizontală a folosit un singur utilizator temporar pentru ambele aplicații pe același Android. Fiecare rulare a restaurat contul Owner și afișajul inițial.

<a id="compact-widget-matrix"></a>

## Cititoare și widgeturi pe profil compact

```mermaid
flowchart LR
    Parent["Meniu sau setări"] -->|deschide| Reader["Cititor sau setări"]
    Reader -->|închide prin atingere| Parent
```

<details>
<summary><strong>Legendă pentru dovezile pereche</strong></summary>

- Fiecare limbă folosește APK-ul semnat și Chrome pe același Android compact.
- Recipisa înregistrează un PNG fizic, XML-ul de accesibilitate sau al DOM-ului și comanda tactilă de revenire.
- Rândurile mesei leagă starea de joc validă și trecerea observată la AI de cele două aplicații.

</details>

| Widget | EN / RO |
|---|---|
| Numele jucătorului | Calificat / Calificat ([APK și Chrome EN](../web-reader-paging/README.md#android-dismissal-0380)) |
| Reguli de joc | Calificat / Calificat |
| Clasamente | Calificat / Calificat ([APK și Chrome RO](../web-reader-paging/README.md#android-dismissal-0380)) |
| Realizări | Calificat / Calificat |
| Setări joc | Calificat / Calificat |
| Reguli și program | Calificat / Calificat |
| Predarea turei · 3 locuri | Calificat / Calificat ([APK semnat 0.38.0 și Chrome](#compact-three-seat-0380)) |
| Trecere la AI · 4 locuri | Calificat / Calificat |
| Trecere la AI · 5 locuri | Calificat / Calificat ([APK candidat](#compact-five-fresh)) |
| Trecere la AI · 6 locuri | Calificat / Calificat |

- La cinci locuri în Coborâre și urcare, antetul din APK-ul semnat 0.35.2 este complet deasupra ecranului înainte și după joc, în EN și RO. Chrome afișează antetul. Ambele aplicații au jucat aceeași carte și au ajuns în aceeași stare de joc. [Dovada la cinci locuri](evidence/five-seat-header.json)
- În APK-ul semnat 0.35.2, titlul pe două rânduri din Whist românesc lung la șase locuri taie primii 62 px logici din detaliile mâinii și din chenarul atuului. Dovezile acoperă EN și RO înainte și după depunerea cărții.
- Recipisa identifică ambii utilizatori temporari când o pereche folosește sesiuni separate pe același boot Android, proces System Server și profil compact.

- [Recipisa widgeturilor compacte](evidence/compact-widgets.json) leagă măsurătorile și capturile originale PNG/XML.

<a id="compact-header-fix"></a>

## Corectarea antetului mesei compacte

APK-ul candidat păstrează titlul, detaliile mâinii și atuul în afara zonei derulabile a mesei. Comparația a folosit același Android compact la 720 × 1280 și 360 dpi, cu scara standard a textului, în EN și RO.

| Stare de joc | Observație pereche |
|---|---|
| Coborâre și urcare, cinci locuri | Cele trei zone ale antetului APK rămân complet vizibile înainte și după depunerea cărții legale. Chrome păstrează comenzile corespunzătoare vizibile. |
| Whist românesc lung, șase locuri | Titlul, detaliile mâinii și atuul rămân complet vizibile când titlul trece pe două rânduri. Ambele aplicații ajung la aceeași trecere de tură. |

[Recipisa corectării antetului](evidence/compact-header-fix.json) leagă APK-ul construit local și Chrome, amprentele PNG/XML originale și restaurarea profilului Android. Observațiile de mai sus despre versiunea 0.35.2 păstrează dovada defectelor inițiale.

Calificarea inițială a antetului a capturat Chrome la șase locuri și a folosit cadre Chrome anterioare la cinci. Calificarea de mai jos capturează ambele aplicații la cinci locuri în aceeași sesiune Android.

<a id="compact-five-fresh"></a>

## Comparația reluată la cinci locuri

APK-ul candidat și Chrome au folosit aceeași stare de joc Coborâre și urcare pe Android API 28, la 720 × 1280, 360 dpi și scară de text 100%. Ambele aplicații au jucat cartea legală 2♠ în EN și RO.

[Recipisa perechii](evidence/compact-five-fresh.json) leagă ambele limbi și ambele aplicații de capturile PNG/XML și consemnează restaurarea profilului Android.

<a id="compact-home-0361"></a>

## Meniul compact · APK semnat 0.36.1 și Chrome

[APK-ul semnat 0.36.1](https://github.com/crististefanita/whist/releases/tag/v0.36.1), Chrome 101 și buildul Android local de calificare au folosit același Android API 28 la 720 × 1280, 440 dpi și scara implicită a textului. Capturile sunt separate pentru EN și RO.

| Client | Primul ecran în EN și RO | Cititorul de reguli |
|---|---|---|
| APK semnat 0.36.1 | Se văd 33 din cei 132 px logici ai comenzii de reguli. | Se deschide prin atingere după derulare. |
| Chrome 101 | Încap toate cele șase comenzi și dedicația. Cea mai mică țintă activă măsoară 28,88 px CSS. | Se deschide prin atingere din primul ecran. |
| Build Android local de calificare | Încap toate cele șase comenzi și dedicația. Comanda de reguli păstrează ținta de 132 px logici. | Se deschide prin atingere din primul ecran. |

- [Recipisa pereche](evidence/signed-0361-compact-home.json) identifică APK-urile, Chrome, sursa Web și JAR-ul din cache. SHA-256 leagă fiecare pereche PNG și XML originală din dosarul de probe `web16-0361-menu`.
- PNG-urile fizice au 1080 × 1920. Măsurătorile folosesc profilul logic Android 720 × 1280 și viewportul CSS separat al Chrome.

[APK-ul semnat 0.37.0 și Chrome](https://github.com/crististefanita/whist/blob/a7841dfab8db8acc90aef846809abe2a51c52516/artifacts/0.37.0/reports/diagnostics/web16-compact-home.json) au trecut proba aceluiași meniu compact în EN și RO. Verificările de joc compact și de contrast rămân în registrul WEB-16. [Testele unitare pentru alegerea aspectului](../../../whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/menu/HomeMenuLayoutTest.java)

<a id="compact-three-seat-0370"></a>

## Predarea turei la trei locuri pe Android compact

APK-ul publicat 0.37.0 și Chrome 101 au folosit același dispozitiv Android API 28 la 720 × 1280 și 440 dpi, cu dimensiunea implicită a textului. Distribuția inițială în Coborâre și urcare avea 17 cărți pe loc și seed-ul `370012`.

| Client | Observație în EN și RO |
|---|---|
| APK semnat 0.37.0 | Reluarea jocului salvat se oprește când se deschide licitația. Lățimea disponibilă a mesei scade sub 240 dp. |
| Chrome 101 | Apar toate cele 17 cărți. Cu licitația 6 selectată, mâna interceptează toate atingerile măsurate pe butonul de confirmare. |

[Recipisa pereche](evidence/signed-0370-three-seat.json) identifică 77 de fișiere originale prin SHA-256 și înregistrează restaurarea profilului Android. [Verificările WEB-16 rămase](../../../docs/feedback/ATF_Platform.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor)

### Comparația cu APK-ul semnat local

- **Predarea turei.** APK-ul local montează masa compactă și ajunge la predarea turei cu 3♠ în ambele limbi. Checkpointul RO confirmă cartea și următoarea depunere.
- **Vizibilitate.** În EN, prima zonă vizibilă arată doar o parte din evantai. În RO, fețele cărților sunt sub marginea acestei zone. Derularea până la întreaga mână taie locurile de sus.

Chrome 101 a afișat mâna cu 17 cărți și interval de derulare orizontală. Proba s-a oprit la comanda de derulare înainte de trimiterea licitației. Calificarea pereche rămâne deschisă. [Recipisa QA locală și 99 de originale verificate](evidence/0370-local-qa.json)

<a id="compact-three-seat-0380"></a>

## Predarea turei la trei locuri · APK semnat 0.38.0 și Chrome

Proba a rulat pe același Android API 28, fără repornire, la 720 × 1280, 360 dpi și font implicit. Fiecare aplicație a folosit un utilizator Android temporar.

| Limbă | APK publicat | Chrome |
|---|---|---|
| EN | Calificat | Calificat |
| RO | Calificat | Calificat |

- **Starea inițială.** „Jos și sus”, trei locuri, 17 cărți pe loc și seed 370012. Chrome a folosit pachetul Web construit din commitul sursă al APK-ului semnat.
- **Predarea turei.** Ambele aplicații au acceptat licitația 6 și cartea legală 3♠. Mâna a trecut de la 17 la 16 cărți, iar J♠ și Q♠ au completat levata. Locul 2 a colectat levata și a deschis cu K♠, apoi tura a revenit locului 0.
- **Zona vizibilă a mâinii.** După colectare, mâna din APK a rămas derulată dincolo de cărțile legale de pică. În Chrome acestea erau vizibile.
- **Dovezi.** [Recipisa pereche](evidence/signed-0380-three-seat.json) identifică 148 de fișiere originale prin SHA-256, inclusiv 12 perechi PNG/XML sincronizate. Recipisa consemnează sursa celor două aplicații și restaurarea profilului Android.

<a id="native-fixed-compact-bid-grid"></a>

## Grila fixă de licitație pe Android compact

APK-ul local de probă a rulat pe Android API 28 cu fereastra logică de 720 × 1280, 360 dpi și font implicit.

| Locuri | Cărți | Grilă fixă | Licitație confirmată |
|---:|---:|---|---:|
| 6 | 8 | 5 + 4 | 8 |

- Toate opțiunile legale au fost vizibile din prima, cu confirmarea centrată sub grila fixă.
- Mâna a rămas fixă atunci când toate cărțile încăpeau deja.
- Repornirea serviciilor Android a întrerupt celelalte probe pe APK-ul local. [Probe pe APK-ul semnat](#signed-0390-fixed-compact-bid-grid)
- [Recipisa QA](evidence/fixed-bid-grid-qa.json) leagă 7 perechi PNG/XML sincronizate de APK-ul local și consemnează restaurarea profilului Android.
- [Recipisa Gradle și Extent](evidence/fixed-bid-grid-display.json) consemnează 13 teste Display trecute.

<a id="signed-0390-fixed-compact-bid-grid"></a>

## Grila fixă de licitație pe APK-ul semnat 0.39.0

APK-ul semnat cu SHA-256 `0d257de209b3…` a rulat pe același emulator Android API 28, la 720 × 1280, 360 dpi și font implicit.

| Locuri | Cărți | Opțiuni fixe pe rând | Licitație confirmată | Perechi PNG/XML |
|---:|---:|---|---:|---:|
| 5 | 10 | 6 + 5 | 10 | 12 |
| 3 | 17 | 9 + 9 | 17 | 17 |

- Toate opțiunile legale au fost vizibile din prima. Confirmarea a rămas centrată sub grilă, iar locurile au rămas fixe când mâna a derulat în ambele direcții.
- [Recipisa APK-ului semnat](evidence/signed-0390-fixed-bid-grid.json) leagă 29 perechi PNG/XML sincronizate de APK și de restaurarea profilurilor Android.
- [Așezarea comenzilor native](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/table/GameTablePanel.java)
- [Verificarea surselor JVM](evidence/ui02-source-governance.json) a trecut după mutarea observatorului grilei lângă suportul Display.
- Verdict RAG pentru candidat `READY_FOR_HUMAN_REVIEW`.

<a id="oh-hell-private-hand"></a>

## Derularea mâinii în Oh Hell

Evantaiul de opt cărți stabilește lățimea și spațierea la aceeași lățime disponibilă. Mâinile mai mari se extind pe orizontală în zona cărților proprii, cu masa în aceeași poziție.

Rularea Chromium desktop a trecut 18/18 cu jocul Oh Hell real. La 414 × 896, mâinile cu zece cărți au păstrat cărțile la 63 px în EN și RO, cu 85 px de derulare și ambele capete accesibile. Pagina a rămas fixă. [Recipisă QA locală](evidence/0370-local-qa.json)

APK-ul semnat local și Chrome 101 au folosit același profil Android API 28, la 720 × 1280 și 440 dpi.

- **APK** — Mâinile cu opt și zece cărți au păstrat fața la 173 px și pasul la 69 px. Ultima carte a fost accesibilă, iar masa a rămas fixă în timpul derulării orizontale.
- **Chrome** — Ambele mâini au păstrat fețele la 37,12 px CSS și pasul la 14,73 px CSS. Gestul orizontal a expus integral ultima carte din mâna de zece, iar gestul invers a revenit la prima vedere. Masa și pagina au rămas fixe.

[Recipisa QA locală și indexul capturilor](evidence/0370-local-qa.json)

<a id="dense-hand-test-coverage"></a>

## Testele mâinilor dense

Unitarele acoperă toate mâinile cu 9–17 cărți la 240, 262, 280, 313, 353, 560 și 760 dp, la șapte densități. Pentru fiecare lățime, evantaiul de opt cărți dă spațierea de referință. O mână care depășește lățimea disponibilă își poate expune complet ambele capete prin derulare în propria zonă.

| Nivel | Verificare |
|---|---|
| JUnit unitar | Geometrie, indici lizibili, centrare și ambele capete ale derulării în 441 de combinații cu mâini dense. |
| Componente de afișaj | Ramura Android cu indici măsurați și aranjarea completă a mesei. Chrome verifică identitățile vizibile ale cărților și gestul real cu rotița într-un caz desktop. |
| Dispozitiv Android | Comparația APK–Chrome la 8/10 cărți verifică gestul în zona mâinii și ancorele fixe. Probele native pentru prima afișare și derularea mâinii acoperă [13 cărți la patru locuri](#thirteen-card-all-seats), [17 cărți la trei locuri](#seventeen-card-three-seat-android), [10 cărți la cinci locuri](#ten-card-five-seat-android) și [opt cărți la șase locuri](#eight-card-six-seat-android). |

Suita Web a trecut 114/114 și verificările JVM Android au trecut 88/88. Rapoartele de componentă pentru afișajul aplicației și core păstrează identitățile exacte ale cazurilor rămase. [Comparația Extent și indexul dovezilor](../hand-display-coverage.json)

<a id="thirteen-card-android"></a>

<a id="thirteen-card-first-fold"></a>

<a id="thirteen-card-all-seats"></a>

## Mâna de 13 cărți pe Android compact

APK-ul QA 0.37.0 semnat local a rulat Whist Descending la patru locuri pe același emulator Android API 28, la 720 × 1280 și 440 dpi.

| Pereche PNG și XML | Observație |
|---|---|
| Prima tură manuală de joc, înainte de orice gest | Toate cele patru locuri și mâna pe toți cei 319 px ai înălțimii sunt vizibile. |
| Derulare orizontală până la capătul din dreapta | Toate cele 13 cărți sunt accesibile, iar 10♦ se vede complet la lățimea de 173 px. |
| Derulare orizontală înapoi la capătul din stânga | 2♠ revine în aceeași poziție. Antetul, atuul, masa și toate cele patru locuri rămân fixe. |

[Calificarea locală și indexul PNG/XML](../fan13-all-seats-qualification.json)

- **Masa compactă.** Meciul păstrează același aranjament la licitație și joc. Opțiunile de licitație se derulează lângă butonul fix de confirmare.
- **Display.** Cinci verificări izolate de geometrie a locurilor au trecut la [JUnit portabil](../../../whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/seat/PlayerSeatMetricsTest.java). Gradle a validat referința 101/101, apoi 97/97 Display și 38/38 unitare. Extent a scăzut cu 56.054 B.
- **Referințe.** Prima probă cerea derulare verticală. Proba următoare afișa mâna din prima tură, cu locurile adverse deasupra zonei vizibile. [Proba gestului](../fan13-display-qualification.json) · [Prima afișare a mâinii](../fan13-first-fold-qualification.json)

<a id="seventeen-card-three-seat-android"></a>

## Mâna de 17 cărți la trei locuri

APK-ul 0.37.0 semnat local a pornit un joc normal Descending la trei locuri pe același emulator Android API 28, la 720 × 1280 și 440 dpi.

| Pereche PNG și XML | Observație |
|---|---|
| Licitație | Toate cele trei locuri și mâna sunt vizibile. Zona vizibilă a mâinii măsoară 289 px. |
| Prima tură manuală | Toate cele trei locuri și mâna pe toți cei 319 px ai înălțimii apar înainte de orice derulare a mâinii sau a mesei. |
| Derulare orizontală în mână | Toate cele 17 cărți sunt accesibile. Capturile confirmă traseul 7♠ → 9♦ → 7♠, cu indicele primei cărți lizibil și ultima carte expusă complet. |
| Revenire | Derularea revine la capătul de pornire. Antetul, atuul, masa vizibilă și cele trei locuri rămân fixe. |

[Calificarea locală și indexul PNG/XML](../fan17-three-seat-qualification.json)

Trei verificări ale geometriei cărților jucate au trecut la JUnit portabil. Gradle a validat referința 97/97, apoi 94/94 Display și 41/41 unitare. Extent a scăzut cu 73.407 B.

<a id="ten-card-five-seat-android"></a>

## Mâna de 10 cărți la cinci locuri

APK-ul 0.37.0 semnat local a pornit un joc normal Descending la cinci locuri pe același emulator Android API 28, la 720 × 1280 și 440 dpi.

| Pereche PNG și XML | Observație |
|---|---|
| Licitație | Toate cele cinci locuri sunt vizibile. Zona vizibilă a mâinii măsoară 283 px. |
| Prima tură manuală | Toate cele cinci locuri și mâna pe toți cei 319 px ai înălțimii apar înainte de orice derulare a mâinii sau a mesei. |
| Derulare orizontală în mână | Toate cele 10 cărți sunt accesibile. Capturile confirmă traseul 2♠ → 9♦ → 2♠, cu ultima carte expusă complet la 173 px. |
| Revenire | Derularea revine la capătul din stânga. Antetul, atuul, masa vizibilă și locurile rămân fixe. |

[Calificarea locală și indexul PNG/XML](../fan10-five-seat-qualification.json)

Două verificări de dimensionare a mâinii au trecut la JUnit portabil. Gradle a validat referința 94/94, apoi 93/93 Display și 43/43 unitare. Extent a scăzut cu 16.057 B.

<a id="eight-card-six-seat-android"></a>

## Mâna de opt cărți la șase locuri

APK-ul QA 0.37.0 semnat local a pornit un joc normal Descending la șase locuri pe același emulator Android API 28, la 720 × 1280 și 440 dpi.

| Pereche PNG și XML | Observație |
|---|---|
| Licitație | Toate cele șase locuri sunt vizibile. Zona vizibilă a mâinii măsoară 308 px. |
| Prima tură manuală | Toate cele șase locuri și mâna pe toți cei 319 px ai înălțimii apar înainte de orice derulare a mâinii sau a mesei. |
| Gesturi orizontale | Toți cei opt indici încap. Gesturile în ambele direcții lasă mâna identică la nivel de pixel. Antetul, atuul, masa vizibilă și locurile rămân fixe. |

[Calificarea locală și indexul PNG/XML](../fan8-six-seat-qualification.json)

- **Masa compactă.** Cărțile jucate folosesc un singur rând, cu fețele redimensionate proporțional. Cărțile din mână și butonul de confirmare își păstrează dimensiunea.
- **Display.** Două verificări numerice ale geometriei mesei au trecut la JUnit portabil. Gradle a validat referința 93/93, apoi 92/92 Display și 45/45 unitare. Extent a scăzut cu 9.342 B.

<a id="compact-six-seat-first-trick"></a>

### Licitația și prima levată

Capturile pereche PNG și XML urmăresc licitația și prima levată în jocul normal Descending, pe același APK și profil Android.

| Moment | Observație |
|---|---|
| Licitație | Jucătorul a confirmat valoarea 1. Prima captură din joc consemnează toate cele șase licitații. |
| Prima tură manuală | Toate cele șase locuri și cele opt cărți erau vizibile. Jucătorul a depus legal 9♦. |
| Prima levată strânsă | Mâna a rămas cu șapte cărți, iar Radu a primit singura levată. O a doua captură după colectare a confirmat același total. |

[Calificarea locală și indexul PNG/XML](../fan8-six-first-trick-qualification.json)

Două verificări ale pozițiilor standard ale cărților jucate au trecut la JUnit portabil. Gradle a validat referința 92/92, apoi 90/90 Display și 47/47 unitare. Extent a scăzut cu 54.515 B.

<a id="compact-six-seat-second-trick"></a>

### A doua levată și predarea turei

Proba urmărește două levate dintr-un joc normal pe același profil compact, cu text la dimensiunea implicită. Toate cele șase locuri rămân fixe până la revenirea turei manuale.

| Moment | Acțiune | Cărți în mână | Levate atribuite |
|---|---|---:|---|
| Prima tură manuală | Toate cele șase licitații înregistrate | 8 | 0 |
| Prima colectare și predarea turei | 7♦ | 7 | Vlad a primit prima levată |
| A doua colectare și predarea turei | J♠ | 6 | Toma a luat levata și a deschis următoarea cu A♥. Totalul a rămas 2. |

PNG-urile suplimentare arată întâi cele șase cărți depuse, apoi cartea cu care câștigătorul a deschis levata următoare. Capturile pereche confirmă revenirea la tura manuală.

[Calificarea locală și indexul PNG/XML](../fan8-six-second-trick-qualification.json)

Banda de licitare și rotunjirea arcului advers au trecut la JUnit portabil. Gradle a validat referința 90/90, apoi 88/88 Display și 49/49 unitare. Extent a scăzut cu 188.904 B.

<a id="compact-six-seat-third-trick"></a>

### A treia levată și predarea turei

Un joc normal pe același Android compact, cu fontul implicit, urmărește trei colectări consecutive. Toate cele șase locuri rămân fixe până la a patra tură manuală.

| Moment | Depunere | Cărți în mână | Levate atribuite |
|---|---|---:|---|
| Prima tură manuală | Toate cele șase licitații înregistrate | 8 | 0 |
| Prima colectare și predarea turei | J♦ | 7 | Dinu a primit prima levată |
| A doua colectare și predarea turei | A♠ | 6 | Jucătorul a primit a doua levată |
| A treia colectare și predarea turei | 5♦ | 5 | Teo a primit a treia levată. Totalul a rămas 3. |

Un PNG intermediar arată cinci cărți depuse în a treia levată. Capturile pereche confirmă că acestea au fost colectate, Teo a deschis levata a patra cu 7♣, iar tura a revenit jucătorului.

[Calificarea locală și indexul PNG/XML](../fan8-six-third-trick-qualification.json)

Matricea de încadrare a mesei a trecut la JUnit portabil. Gradle a validat referința 88/88, apoi 87/87 Display și 50/50 unitare. Extent a scăzut cu 16.736 B.

<a id="signed-0380-local-android"></a>

## APK-ul local semnat 0.38.0

Candidatul semnat (cod 95, SHA-256 `6589b42cc0fd…`) a rulat prin fluxul normal Whist și Oh Hell pe Android API 28 la 720 × 1280 și 440 dpi, cu fontul implicit.

| Flux | Dovezi |
|---|---|
| Whist Descending · șase locuri | Toate cele șase licitații și mâna inițială de opt cărți erau vizibile. Mâna a trecut 8 → 7 → 6 → 5. A treia colectare a creditat un singur câștigător, iar la revenirea turei manuale totalul a rămas trei. |
| Oh Hell · opt și zece cărți | Referința cu opt cărți a avut șase locuri, iar proba cu zece a avut cinci. Mâna de zece a păstrat lățimea cărților și pasul de la opt. Derularea limitată la mână a urmat traseul 3♠ → 5♦ → 3♠, cu masa și locurile fixe. |
| Oh Hell · licitație la zece cărți | Confirmarea a fost accesibilă. Fereastra mâinii, de 283 px, a tăiat partea de jos a cărților. La prima tură manuală, înălțimea a ajuns la 319 px. |

[Recipisa candidatului și indexul originalelor PNG/XML](../local-0380-qualification.json)

RAG a admis 386 de invocări din Bidding, Display și Card Table Core pe intrările exacte ale candidatului. Verdictul complet rămâne BLOCKED. Descărcarea Oh Hell publicată și comparația nativă APK–Chrome au propriile criterii de acceptanță.

<a id="signed-0380-oh-hell-bidding-fixed"></a>

### Mâna completă la licitația cu zece cărți pe APK-ul reconstruit

APK-ul local reconstruit 0.38.0 (cod 95, SHA-256 542e905f529a…) a rulat pe același Android API 28 la 720 × 1280 și 440 dpi, cu fontul implicit.

| Moment | Observație |
|---|---|
| Licitație la cinci locuri | Fereastra mâinii a crescut de la 283 la 319 px. Fețele cărților sunt vizibile pe toată înălțimea, toate cele cinci locuri sunt afișate, iar confirmarea este accesibilă. |
| Joc | Fereastra mâinii a avut 319 px. Lățimea de 173 px și pasul de 69 px au rămas ca la opt cărți. Derularea a urmat traseul 7♠ → K♦ → 7♠, cu masa și locurile fixe. |

[Recipisa candidatului și indexul originalelor PNG/XML](../oh-hell-0380-bidding-fixed.json)

RAG a admis 386 de invocări de componentă pentru sursa reconstruită. Verdictul complet rămâne BLOCKED.
