# Card Table UI 0.3 în Hold’em și Rentz

## Pe scurt

Arborele de surse publicat pentru Hold’em fixează coordonata `ro.cardtable:card-table-ui:0.3` în aplicația Android. AAR-ul și recipisa de producție au aceiași octeți ca în dosarul versiunii semnate Rentz.

```mermaid
flowchart LR
    P["Commitul Whist fixat"] -->|furnizează sursele| M["Reconstrucție exactă"]
    J["JAR-urile de surse publicate"] -->|confirmă terminatorii de linie| M
    M -->|reproduce 81 de amprente| R["Manifestul versiunii 0.3"]
    R -->|confirmă recipisa publicată| H["Consumatorul Android Hold’em"]
    R -->|confirmă recipisa publicată| T["Consumatorul Android Rentz"]
```

<details>
<summary><strong>Legendă — materializarea sursei și consumatorii</strong></summary>

- Amprenta exactă a exportului acoperă 81 de intrări de producție din Whist 5d41b45b. JAR-urile de surse publicate confirmă câte un LF între terminatori CRLF în fiecare dintre cele trei fișiere divergente.
- Verificatorul aplică acei terminatori obiectelor Git imuabile și compară octeții cu ambele recipise. Respinge toate cele 16 controale negative.
- Pachetul, comenzile native și comparația costului de build au dovezi proprii.

</details>

Toate cele 13 fișiere din cele trei coordonate fixate coincid cu Rentz. AAR-ul de 95.564 de octeți are amprenta SHA-256 așteptată, iar verificatorul a respins modificarea unui octet.

- [Reconstrucția exactă a sursei](evidence/card-table-0.3-source-materialization.json)
- [Recipisa pachetului](evidence/holdem-card-table-0.3.json)
- [Contractul bibliotecii comune](../../../whist-lab-app/atf-card-table-ui/README.md#împachetare-și-consum)
- [Controalele Android native Hold’em](#holdem-native-standard-profile)
- [Geometria mesei native](#native-table-geometry)

<a id="source-versus-aar-build-cost"></a>

## Costul buildului din sursă și cu AAR

Același consumator Android Hold’em și aceleași 81 de intrări verificate au stat la baza ambelor fluxuri de build. Fiecare rulare măsurată a asamblat aceeași variantă de aplicație cu instrumentele din cache.

```mermaid
flowchart LR
    C["Același consumator și aceleași intrări"] -->|include proiectele release| S["Build din sursă"]
    C -->|rezolvă artefactele release fixate| A["Build cu AAR"]
    S -->|asamblează| O["Aceeași variantă APK"]
    A -->|asamblează| O
```

<details>
<summary><strong>Legendă — fluxuri de build comparabile</strong></summary>

- Fluxul din sursă construiește biblioteca din intrările producătorului reconstruite. Cel cu AAR folosește pachetul Card Table Android și dependența core fixate. Dependența pentru politica de nume rămâne fixată.
- Intervalele acoperă comanda Gradle integrală, în mod offline. Fiecare flux folosește dependențele și procesul Gradle deja încălzite. Cache-urile de build și de configurare sunt dezactivate în ambele fluxuri.
- Fiecare pereche include un build curat, o reluare fără schimbări și aceeași editare doar în aplicație. Recipisa păstrează rezoluția ambelor classpath-uri și comparația APK-urilor.

</details>

| Pereche de builduri curate și ordine | Sursă | AAR | Sursă − AAR |
| --- | ---: | ---: | ---: |
| 1 · AAR → Sursă | 21,20 s | 31,20 s | −9,99 s |
| 2 · Sursă → AAR | 18,34 s | 12,45 s | +5,88 s |

| Fază | Mediană sursă | Mediană AAR | Sursă − AAR |
| --- | ---: | ---: | ---: |
| Build curat | 19,77 s | 21,82 s | −2,05 s |
| Reluare fără schimbări | 4,46 s | 4,25 s | +0,21 s |
| Editare doar în aplicație | 4,63 s | 4,13 s | +0,50 s |

Fluxul mai rapid la buildul curat s-a schimbat între perechi. APK-urile admise au aceiași octeți în manifest și resurse și același semnatar. Partiționarea DEX și clasele auxiliare generate diferă.

- [Recipisa costurilor și a rezoluției](evidence/card-table-0.3-source-vs-aar-cost.json)

<a id="holdem-native-standard-profile"></a>

## Hold’em pe profilul Android standard

Două builduri Hold’em 0.20.0 au rulat un turneu Normal la patru locuri pe Android API 28, la scara standard a ecranului. APK-ul publicat folosește Card Table UI 0.1.10. APK-ul debug păstrat folosește AAR-ul Card Table UI 0.3 fixat.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    SETUP["Setare masă"] -->|deschide| TABLE["Antetul mesei"]
    TABLE -->|comută| AUTO["Joc automat"]
    TABLE -->|încheie| SCORE["Scorul mâinii"]
    SCORE -->|arată| NOTICE["Realizări"]
    NOTICE -->|revine la| SCORE
```

<details>
<summary><strong>Legendă — controalele native și progresul în aplicație</strong></summary>

- Bifa din configurare a comutat afișarea șansei de câștig. În mâna 1, bifa comună de joc automat a fost activată și dezactivată prin atingere și și-a păstrat zona de 235 × 132 px.
- Primul showdown a acordat realizarea în aplicație. Închiderea dialogului a păstrat același scor final al mâinii, iar mâna 2 a pornit cu jocul automat debifat și cu șansa de câștig afișată.
- Capturile PNG native sunt încadrate de instantanee XML de accesibilitate. Două capturi de configurare ale APK-ului publicat includ un banner tranzitoriu al lansatorului deasupra bifei măsurate. Fiecare rulare a restaurat inventarul original al profilului Owner.

</details>

| Build | Verificări pe profilul standard |
| --- | --- |
| APK publicat · Card Table UI 0.1.10 | Sunt confirmate poziția antetului, bifa din configurare, comutarea în aceeași mână și dialogul realizării câștigate. |
| APK debug păstrat · Card Table UI 0.3 | Același traseu a trecut pe APK-ul identificat separat din buildul cu pachetul AAR. |

[Dovezi Android pe profilul standard](evidence/holdem-native-standard-profile.json)

[Dovezi native pentru Card Table UI 0.3](evidence/holdem-aar03-standard-profile.json)

[Dialogul de realizări Rentz](../rentz-native-table-acceptance/README.md#rentz-native-achievement-notice)

<a id="native-table-geometry"></a>

## Geometria mesei native

Calificarea acoperă patru locuri pe Android API 28 la 1080 × 1920, 440 dpi, în engleză cu text la 100%. Folosește ca reper APK-ul Hold’em semnat cu AAR 0.1.10, buildul Hold’em păstrat cu AAR 0.3 și APK-ul Rentz 0.36.6 semnat, tot cu AAR 0.3.

```mermaid
flowchart LR
    APK["APK exact"] -->|rulează pe| DEVICE["Profil comun"]
    DEVICE -->|capturează| FRAME["PNG și XML"]
    FRAME -->|verifică| TABLE["Geometria mesei"]
```

<details>
<summary><strong>Legendă — captură și contract</strong></summary>

- Manifestul leagă fiecare APK de AAR-ul său. Capturile folosesc același profil de ecran și aceeași configurație de patru locuri.
- XML-ul concordant înainte și după fiecare PNG identifică masa vizibilă și fereastra activă. Geometria se verifică după regulile de așezare ale fiecărui joc.

</details>

| Consumator | Scene calificate | Geometrie observată |
|---|---|---|
| Hold’em cu AAR 0.1.10 și 0.3 | Preflop și showdown pe ambele APK-uri, flop în joc pe APK-ul semnat | Dreptunghiurile locurilor coincid între APK-uri în fiecare scenă echivalentă. Cărțile proprii au 110 × 154 px, cele comune 94 × 132 px, ambele cu spații de 12 px. La showdown, cărțile comune câștigătoare se ridică cu 11 px. |
| Rentz cu AAR 0.3 | Prima carte și următorul tur manual din prima mână de levate | Toate cele patru dreptunghiuri ale locurilor rămân fixe. Cartea 10♠ pleacă din evantaiul de opt cărți în centru, iar la următorul tur manual rămân șapte cărți. |

Capturile PNG originale au furnizat 38 de măsurători ale fețelor, marginilor evantaiului și contururilor comune goale. La Hold’em, cărțile proprii obișnuite au conturul retras cu 8 px sus și 0 px la mijloc. La Rentz, cartea 10♠ din centru are retrageri de 17 px la colț și 3 px la mijloc, cu rangul desenat vizibil în negru.

- [Dovada geometriei la patru locuri](evidence/native-table-geometry.json)
- [Verificările comune ale mesei native](../../../whist-lab-app/atf-card-table-ui/README.md#native-table-verification)

<a id="rentz-five-six-native-layouts"></a>

### Rentz la cinci și șase locuri

APK-ul Rentz 0.36.6 semnat, cu AAR 0.3, a rulat prima mână de Levate pe profilul standard Android API 28, în engleză, cu text la 100%.

| Locuri | Mâna de deschidere | Cartea depusă | Cărți înainte de mutare → tura următoare |
|---:|---|---|---|
| 5 | 1/40 | 6♠ | 8 → 7 |
| 6 | 1/48 | 3♠ | 8 → 7 |

- Ancorele locurilor au rămas fixe în timpul mutării legale și până la următoarea tură a jucătorului. Centrul mesei și celulele levatei au coincis cu planul calculat cu biblioteca fixată și adaptorul Rentz.
- Planul prevede fețe de 138 × 193 px și spații orizontale de 183–187 px între celulele levatei. Cele 15 mostre din capturi acoperă nouă fețe depuse și șase fețe din mână. La șase locuri, spațiul dintre fețele de pe rândurile ocupate a fost de 11 px.
- În celulele măsurate, fața cărții se retrage cu 17 px spre colțurile de sus și cu 3 px pe linia mediană. Rangurile și simbolurile culorilor au fost lizibile în toate cele șase cadre de joc.

[Dovada nativă Rentz la cinci și șase locuri](evidence/rentz-aar03-native-five-six-seat-geometry.json)

<a id="holdem-five-six-seat-preflight"></a>

## Hold’em la cinci și șase locuri

Proiecția JVM și rularea cu Browser 0.7 în copia de calificare au verificat o mărire legală la cinci și la șase locuri. Pe APK-ul Hold’em instalat cu AAR 0.3, proba nativă a confirmat ordinea locurilor și o mutare legală.

```mermaid
flowchart LR
    GAME["Turneu Normal"] -->|mapează| TABLE["Locuri fizice"]
    TABLE -->|identifică| TURN["Jucător activ"]
    TURN -->|trimite| MOVE["Mutare legală"]
    MOVE -->|predă tura| NEXT["Următorul loc activ"]
```

<details>
<summary><strong>Legendă — ordinea locurilor, mutarea și reluarea</strong></summary>

- Turneul JVM cu seed fix a așezat jucătorul la locul fizic 3. Ordinea de afișare a pornit de acolo și a parcurs fiecare alt loc fizic o singură dată.
- O mărire de 40 a mutat tura de la locul fizic 3 la 4, a crescut potul de la 30 la 70 și a conservat jetoanele. Reîncărcarea checkpointului a reprodus întreaga proiecție.
- Edge a rulat la 1280 × 720, DPR 1 și zoom 100%, cu versiunea 0.7 fixată în copia de calificare. Fiecare clic a avansat o singură revizie. Numele și dreptunghiurile locurilor au rămas fixe în cadrele dinainte și de după mutare.

</details>

- [Bonul pentru ordinea locurilor și mutarea legală](evidence/holdem-five-six-seat-preflight.json) · [Pachetul Web și adoptarea](../web-browser-07-shared-package/README.md#holdem-five-six-seat-web)

<a id="holdem-five-six-seats-native"></a>

### APK-ul instalat pe Android

APK-ul de depanare Hold’em 0.20.0 cu AAR 0.3 a rulat pe profilul standard Android API 28, în engleză, cu text la 100%. Proba a identificat locurile fizice după ancorele versiunii fixate a bibliotecii și marcajele pentru dealer, blind mic și blind mare.

| Locuri | Ordine în sens orar de la jucătorul uman | Următorul jucător după Call |
|---:|---|---|
| 5 | 3 → 4 → 0 → 1 → 2 | Alex |
| 6 | 3 → 4 → 5 → 0 → 1 → 2 | Toma |

- La fiecare masă, o atingere pe `Call · 20` a mărit potul de la 30 la 50, a predat tura unui adversar și a înregistrat acțiunea jucătorului în jurnal.
- La reluarea într-un proces nou, masa s-a refăcut complet și a păstrat acțiunea inițială în timp ce jocul a continuat.
- Un mesaj de sistem a acoperit etichetele de sus în trei PNG-uri. XML-urile pereche consemnează masa completă înainte de Call la șase locuri și după ambele reluări.

[Dovada nativă pentru ordinea locurilor și mutarea legală](evidence/holdem-aar03-native-five-six-seat.json) · [Geometria Android la patru locuri](#native-table-geometry) · [Mutare legală în Rentz la patru locuri](../rentz-native-table-acceptance/README.md)

<a id="native-unicode-name-editor"></a>

## Editorul nativ pentru nume Unicode

Proba folosește tastatura sistemului pentru caracterele obișnuite și comanda nativă de lipire pentru Unicode. Toate buildurile au rulat pe profilul standard Android API 28, cu text la 100%.

```mermaid
flowchart LR
    OPEN["Editor de nume"] -->|focalizează| INPUT["Text selectat"]
    INPUT -->|înlocuiește| NAME["Nume Unicode"]
    NAME -->|salvează| SAVED["Nume afișat"]
    SAVED -->|redeschide| RESTORED["Editor restaurat"]
```

<details>
<summary><strong>Legendă — focus, introducere și persistență</strong></summary>

- În fiecare probă, câmpul a selectat `Ana`, a primit `Ștefan` prin lipire și `abcd` de la tastatură. Perechile PNG și XML arată selecția, numele salvat și redeschiderea imediată.
- Apăsarea unei taste în plus la limita de zece caractere a păstrat textul. Numele afișat și cel din editorul redeschis au coincis după salvare și după repornirea procesului.

</details>

| Build | Limbă și profil | Rezultat calificat |
|---|---|---|
| Hold’em 0.20.0 semnat | EN, patru locuri | `Ștefanabcd` s-a păstrat la redeschiderea imediată și la rece. |
| APK-ul de depanare Hold’em 0.20.0 cu AAR 0.3 | RO | Editorul a afișat `Ștefanabcd` la redeschidere și după repornirea aplicației. |
| Whist 0.35.0 semnat | RO, patru locuri | `Ștefanabcd` s-a păstrat la redeschiderea imediată și la rece. |

Pentru APK-urile semnate, captura PNG de pe ecranul principal după repornire arată numele salvat, iar XML-ul editorului redeschis confirmă textul. Captura PNG a editorului redeschis a păstrat cadrul anterior, de pe ecranul principal.

În proba cu AAR 0.3, primul PNG din timpul tastării este negru, iar PNG-ul editorului după repornire arată încă ecranul principal. Captura selecției arată `Ana` și Gboard. Captura ecranului principal și cele două XML-uri ale editorului de după repornire confirmă `Ștefanabcd`.

- [Dovada nativă pentru Unicode și focus pe APK-urile semnate](evidence/native-unicode-name-editor.json)
- [Dovada editorului nativ pentru Hold’em cu AAR 0.3](evidence/holdem-aar03-native-names.json)
- [Tastatura și repornirea Rentz](../rentz-native-name-acceptance/README.md)
