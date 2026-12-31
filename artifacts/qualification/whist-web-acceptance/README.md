# Acceptanța Whist Web pe profilul standard

## Pe scurt

Sursele Whist au fost verificate prin lansatorul JVM local și prin buildul Pages compilat cu TeaVM. În ambele trasee a rulat Whist românesc, dificultate Normal, în engleză și la patru locuri, în Microsoft Edge la 1280 × 720, DPR 1 și zoom 100%.

```mermaid
flowchart LR
    SOURCE[Revizia surselor Whist] -->|rulează pe| JVM[Server JVM pentru browser]
    SOURCE -->|compilează prin TeaVM| PAGES[Site static Pages]
    JVM -->|execută| GAME[Sesiune Whist la patru locuri]
    PAGES -->|execută| GAME
    PAGES -->|publică| LIVE[Sesiune publică anonimă]
```

<details>
<summary><strong>Legendă — trasee executabile și dovezi</strong></summary>

- Ambele trasee locale au încheiat o mână manuală și una prin AutoGame. Istoricul a afișat licitațiile și totalurile confirmate pentru toate cele patru locuri.
- Închiderea istoricului și reluarea din meniul principal au păstrat a doua mână. După reîncărcare, traseul JVM a continuat direct, iar Pages a reluat prin opțiunea de reluare din meniu.
- Buildul Pages local a coincis octet cu octet cu versiunea publică pentru toate cele 28 de intrări din manifest. Sesiunea anonimă din browser a încheiat prima mână cu o licitație și o carte legale.

</details>

## Dovezi

| Verificare | Rezultat |
| --- | --- |
| JVM și TeaVM | Două mâini încheiate pe fiecare traseu. Jocul a revenit la comenzi manuale la mâna 3 în ambele sesiuni. |
| Contractele Pages | Au trecut șase verificări de navigare și șapte pentru adaptorul compilat. Browserul a încărcat workerul și motorul, cu zero cereri către API-ul de joc. |
| Pages public | Un browser anonim cu profil nou a încărcat buildul publicat, a afișat patru rânduri de scor confirmat și a salvat un punct de reluare local. |

- [Dovada acceptanței Whist Web](evidence/qualification.json)
- [Traseele de execuție Web](../../../atf-ui-browser/README.md#traseele-de-execuție-web)
- [Istoricul scorului pe desktop](../web-score-history-desktop/README.md)

<a id="verify-retained-web-originals"></a>

## Verificarea originalelor Web păstrate

- Rulează fiecare comandă din rădăcina checkoutului.
- Pentru o copie autorizată, folosește `--archive-root <directorul-rulării>` cu directorul care conține `result.json`.
- Pentru cartea permisă și jocul automat, păstrează `scenario.json` lângă directorul rulării. Pentru trecerea între stările de atu și scorul la text mărit, păstrează-l în directorul rulării.

Auditul verifică amprentele fișierelor originale, dimensiunile declarate și dimensiunile PNG din recipisă. Rezultatul afișează și starea măsurării sau calificării consemnate în recipisă.

<a id="standard-shared-card-layout"></a>

## Dispunerea standard a interfeței comune de cărți

Lansator JVM în Edge, 1920 × 1080, DPR 1 și 100%, la 3–6 locuri în EN și RO.

| Mână | Faze | Rezultat |
| --- | --- | --- |
| Prima mână cu o carte | Licitație și joc | Geometrie comună, locuri fixe și carte lizibilă în 16 capturi. [Dovadă](evidence/standard-card-layout.json) |
| Prima mână cu patru cărți, la trei locuri | Licitație și joc cu mouse-ul, apoi colectarea primei levate | Locuri fixe, rotunjire exactă a lățimii cărților și 16 indici verificați în capturi în EN și RO. Motorul confirmă licitația, cartea jucată și fețele colectate. [Dovadă](evidence/four-card-layout-desktop-three-seats.json) |
| Prima mână cu patru cărți, la patru și cinci locuri | Licitație și joc de la tastatură, colectarea unei levate | Focus vizibil și comenzi cu denumiri accesibile. Locurile și indicii cărților urmează geometria comună. Motorul confirmă licitația, cartea jucată și levata colectată, în EN și RO. [Patru locuri](evidence/four-card-keyboard-desktop.json) · [Cinci locuri](evidence/four-card-keyboard-desktop-five-seats.json) |
| Prima mână cu patru cărți, la șase locuri | Licitație și joc | Locuri fixe, abatere de cel mult 1 px CSS față de proiecția comună și rotunjire exactă a lățimii cărților, în EN și RO. [Dovadă](evidence/four-card-layout-desktop-six-seats.json) |
| Prima mână cu opt cărți | Licitație, joc și colectarea unei levate | Ancore fixe și 128 de indici lizibili în 16 capturi. Alte 8 capturi arată cărțile colectate, confirmate și de motor. [Dovadă](evidence/eight-card-layout-desktop.json) |
| Mâna de deschidere cu 17 cărți la trei locuri, în Coborâre și urcare | Afișarea mâinii, licitație și prima carte jucată | Aceeași mutare legală reduce mâna de la 17 la 16 cărți în EN și RO. Antetul, atuul și locurile își păstrează pozițiile. [Dovadă](evidence/three-seat-17-card-handoff-desktop.json) |

[Configurații rămase](../../../docs/feedback/ATF_Platform.md#shared-card-interface)

<a id="desktop-legal-card-feedback"></a>

## Indicii pentru cărțile permise pe desktop

Lansatorul JVM a deschis aceeași mână de Whist românesc la patru locuri, cu dificultate Normală, în Edge, în EN și RO, cu text la 100%.

| Regulă | Clic refuzat și indiciu vizibil | Clic acceptat |
| --- | --- | --- |
| Urmează culoarea cerută | După deschiderea cu A♣, clicul pe J♥ este refuzat, iar J♣ și Q♣ sunt evidențiate. | J♣ |
| Joacă atu când nu ai din culoarea cerută | După deschiderea cu pică, mâna nu are pică. Clicul pe Q♣ este refuzat, iar J♥ este evidențiat. | J♥ |

[Recipisa de calificare](evidence/desktop-forced-card-feedback.json) leagă indiciile randate de răspunsurile motorului. Clicurile refuzate au păstrat starea jocului și pozițiile cărților. Fiecare clic acceptat a depus o singură carte permisă.

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs --receipt artifacts/qualification/whist-web-acceptance/evidence/desktop-forced-card-feedback.json
```

<a id="desktop-autogame-menu-pause"></a>

## Pauza jocului automat în meniul desktop

[Recipisa de calificare](evidence/desktop-autogame-menu-pause.json) acoperă aceeași mână de Whist românesc la patru locuri, cu dificultate Normală, în Edge, în EN și RO, cu text la 100%.

| Stare | Verificare |
| --- | --- |
| Joc manual | Eticheta și caseta erau accesibile. Comanda avea spațiu propriu lângă titlu, meniu și atu. |
| Meniu deschis | Comanda „Automat” a rămas bifată. Mâna și revizia au rămas neschimbate. |
| Meniu închis | Prima comandă automată a jucat o carte permisă din starea pusă în pauză. Mâna s-a încheiat cu jocul automat oprit. |

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs --receipt artifacts/qualification/whist-web-acceptance/evidence/desktop-autogame-menu-pause.json
```

<a id="desktop-trump-handoff"></a>

## Atu la trecerea dintre mâini pe desktop

[Recipisa desktop](evidence/desktop-trump-handoff.json) reproduce același scenariu de Whist românesc la patru locuri, cu dificultate Normală, în Edge, în EN și RO, cu text la 100%.

| Mână | Indicatorul de atu |
| --- | --- |
| 10, șapte cărți | Cartea întoarsă 9♠ este afișată ca atu. |
| 11, opt cărți | Textul FĂRĂ ATU înlocuiește cartea de atu. |
| 15, șapte cărți | Cartea întoarsă A♥ stabilește noul atu. |

Comanda „Mâna următoare” din scor a declanșat ambele treceri. Indicatorul a rămas în antet, iar descrierea accesibilă a corespuns stării vizibile.

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs --receipt artifacts/qualification/whist-web-acceptance/evidence/desktop-trump-handoff.json
```

<a id="desktop-score-text-roles"></a>

## Rolurile textului în configurare și scor pe desktop

Lansator JVM în Edge la 1920 × 1080, DPR 1 și 100%. Proba a încheiat primele două mâini de Whist românesc Normal la patru locuri, în fiecare limbă.

| Suprafață | Verificat |
| --- | --- |
| Configurare | Cele cinci selectoare au denumiri accesibile. Opțiunile și valorile selectate folosesc aceeași tipografie. |
| Scor | Browserul expune coloane distincte pentru licitat, levate, punctele mâinii și total. În toate cele 16 rânduri, valorile afișate corespund motorului. |
| Reguli și istoric | Dialogul regulilor folosește dimensiunile implicite pentru text, titlu și comandă. Licitatul confirmat și totalurile din istoric corespund scorului, în ambele limbi. |

[Dovada pentru text și scor pe desktop](evidence/desktop-score-text-roles.json) · [Verificări Web rămase](../../../docs/feedback/ATF_Platform.md#web-adapter-qualification)

<a id="desktop-enlarged-score-roles"></a>

## Scorul pe desktop la text 130%

[Recipisa desktop](evidence/desktop-enlarged-score-roles.json) acoperă două mâini încheiate în fiecare limbă în Whist românesc la patru locuri, cu dificultate Normală. Edge a folosit lansatorul JVM la 1920 × 1080 și text de bază 130%.

- Numele jucătorilor și coloanele scorului au fost vizibile până la ultimul total.
- Toate cele 64 de valori afișate pentru licitații, levate, punctele mâinii și totaluri au corespuns motorului. Verificarea rasterului a confirmat randarea anteturilor și a celulelor.

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs --receipt artifacts/qualification/whist-web-acceptance/evidence/desktop-enlarged-score-roles.json
```

<a id="desktop-normal-contrast"></a>

## Contrast pe desktop, profil normal

[Recipisa de contrast și locația arhivei](evidence/desktop-normal-contrast.json) compară culorile calculate cu pixelii capturați în Edge, la text 100%, în EN și RO. Măsurătorile din scor și istoric urmează primei mâini de Whist românesc cu patru locuri, la dificultate Normală.

Arhiva externă păstrează cele 18 originale ale rulării `run-02`. Cititorii cu acces autorizat folosesc `raw.archive` pentru a găsi fișierele și a verifica amprentele SHA-256 declarate.

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs
```

[Rulează auditul din rădăcina checkoutului](#verify-retained-web-originals).

| Element măsurat | Raport minim | Pragul auditului | Rezultat |
| --- | ---: | ---: | --- |
| Textul comenzilor active și inactive din Realizări | 8,39:1 și 4,66:1 | 4,5:1 și 3:1 | Trecut |
| Conturul comenzilor active de paginare din Realizări | 2,71:1 | 3:1 | Deschis |
| Rezumatul și anteturile scorului la final de mână | 4,41:1 și 4,20:1 | 4,5:1 | Deschis |
| Textul din istoric, inclusiv licitațiile ratate și totalurile negative | 6,43:1 | 4,5:1 | Trecut |

Corectează contrastul rămas deschis în Web și verifică APK-ul și Chrome pe același Android, pe compact și cu text mărit.
