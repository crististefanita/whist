# Contractul corpusului de partide

## Pe scurt

Corpusul furnizează partide înregistrate pentru reluare, selecție și analiză offline. Schema și validatoarele aparțin proiectului, iar partidele și manifestele stau în depozitul extern configurat. [Registrul de evaluare](ATF_EvaluationRegistry.md) consemnează separat intervalele de seed-uri rezervate și expuse.

## Modelul datelor

Reluarea primește fișierul partidei și valoarea SHA-256 așteptată. Pentru o intrare din arhivă, preia hash-ul din manifestul sursă.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    SOURCE["Fișier de joc"] -->|verifică| GATE{"Hash și reguli"}
    GATE -->|admite| GAME["Partidă validă"]
    GATE -->|respinge| STOP["Reluare refuzată"]
    GAME -->|proiectează| OBS["Observație"]
```

<details>
<summary><strong>Legendă — reluare și vizibilitate</strong></summary>

- Unealta de reluare compară hash-ul așteptat cu octeții fișierului. Validatorul independent verifică apoi partida completă, inclusiv cine deține fiecare carte, mutările legale și scorul.
- Observația cuprinde cărțile jucătorului și istoricul public de la momentul deciziei. Exportul observațiilor pentru antrenare cere și partiția `development`.
- Hash-ul fixează identitatea octeților. Manifestul și registrul consemnează proveniența și eligibilitatea.

</details>

| Entitate | Contract |
|---|---|
| Partidă | Identitate, partiție, profil de reguli, politici și ordinea mâinilor. |
| Mână | Dealer, distribuție, atu și carte întoarsă, licitații ordonate, levate și scor final. |
| Observație | Cărțile jucătorului și acțiunile publice disponibile când decide. |
| Manifest | Fișierele selectate și hash-urile lor, identitatea părintelui și scopul. |
| Registru de evaluare | Alocarea partițiilor și evidența intervalelor de seed-uri expuse. |

## Partiții și integritate

| Partiție | Utilizare permisă |
|---|---|
| `development` | Analiză și ajustare. Fluxul obișnuit de învățare folosește manifestul activ configurat. |
| `heldout` | Evaluarea unui candidat înghețat. Consemnează expunerea în registru înainte de folosirea lotului. |
| `reference` | Verificări de compatibilitate. Afirmațiile despre puterea de joc cer un lot de evaluare dedicat. |

- Verifică identitatea, partiția, căile și hash-urile declarate înainte de utilizare.
- Numără o singură dată distribuțiile sau urmele repetate când verifici independența eșantionului.
- Păstrează seed-ul ca șir zecimal exact pentru a păstra precizia tipului Java `long`.

<a id="independently-recorded-games"></a>

### Partide înregistrate independent

| Pas de admitere | Dovezi de păstrat |
|---|---|
| Identifică înregistrarea | Păstrează fișierul original și hash-ul declarat la sursă, identitatea partidei, modul de înregistrare, regulile și cine sau ce a jucat la fiecare loc. Înregistrează partiția separat de proveniența sursei. |
| Verifică expunerea anterioară | Compară identitățile surselor, distribuțiilor și traseelor canonice cu cele din corpus și din loturile deja expuse. Numără o singură dată materialul repetat. |
| Reia partida | Verifică distribuția, ordinea licitațiilor, fiecare carte jucată și scorul prin reluarea din arhivă. Respinge acțiunile sau rezultatele incoerente înaintea estimării. |
| Compară estimările | În momentul licitației, folosește aceeași mână a jucătorului și același istoric public în ambele estimări. Derivă îndeplinirea exactă a contractului din numărul de levate confirmat independent prin reluare. |

Reluarea din arhivă confirmă legalitatea partidei și integritatea datelor. Admiterea în lot cere și proveniența documentată independent, împreună cu istoricul expunerii.

## Utilizare

| Sarcină | Punct de intrare |
|---|---|
| Localizează arhiva și pointerul activ | [Configurația corpusului](../../config/learning-corpus.json) |
| Verifică fișierul, regulile și scorul la reluare | [Reluarea din arhivă](../../whist-lab-app/ai-lab/tools/corpus/whist-archive-replay.mjs) și [validatorul de partide](../../whist-lab-app/ai-lab/tools/corpus/whist-corpus.mjs) |
| Verifică manifestul curent de dezvoltare | [Curatorul activ](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs) |
| Decide ce partide selectezi și cum evaluezi politicile | [Criteriile selecției](ATF_Selection.md) și [protocolul evaluării](README.md) |

```powershell
$gamePath = Read-Host 'External replay JSON file'
$expectedSha256 = Read-Host 'SHA-256 declared in the source manifest'
node whist-lab-app/ai-lab/tools/corpus/whist-corpus-cli.mjs replay $gamePath $expectedSha256
node whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs verify-current
```

- Gradle expune aceeași reluare prin `:ai-lab:replayArchive`, cu `-Pwhist.archive.file` și `-Pwhist.archive.sha256`. Rulează sarcina explicit pentru datele păstrate. Aceasta rulează în afara `check`.
- Componentele implicite construiesc [fixture-uri legale locale](../../whist-lab-app/ai-lab/tools/testing/legal-game-fixture.mjs), independent de validator. Operațiile asupra datelor păstrate folosesc arhiva externă.

## Publicarea atomică a uneltelor

[Curatorul activ](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs) și [compozitorul loturilor pereche](../../whist-lab-app/ai-lab/tools/learning/whist-learning-batches.mjs) folosesc același [publicator de directoare](../../whist-lab-app/ai-lab/tools/qualification/atomic-directory.mjs). Ambele furnizează un director părinte existent și o destinație nouă, în afara intrărilor imuabile.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    CLAIM["Rezervare"] -->|pregătește| STAGE["Director privat"]
    STAGE -->|verifică și mută| OUTPUT["Rezultat publicat"]
    STAGE -->|la eroare| CLEAN["Curățare selectivă"]
```

<details>
<summary><strong>Legendă — proprietate și vizibilitate</strong></summary>

- Rezervarea exclusivă coordonează procesele cooperative. Directorul privat și directorul final sunt alăturate, pe același sistem de fișiere.
- Uneltele sincronizează fișierele și scriu manifestul ultimul. Publicatorul reverifică rezervarea, proprietatea directorului privat și absența destinației înainte de redenumire.
- Cititorii acceptă numai directorul final complet. Curățarea păstrează eroarea inițială și consemnează erorile proprii.

</details>

| Situație | Comportament cerut |
|---|---|
| Cale existentă | Refuză o destinație ocupată, inclusiv un director gol sau o legătură. Verificarea căilor canonice respinge și aliasurile către intrările imuabile. |
| Identitatea intrărilor | Păstrează octeții originali ai partidelor și invocărilor, hash-urile, populația perechilor și eșecurile înregistrate. Identitățile rezultatelor provin din intrări. |
| Eroare tratată | Elimină doar directorul privat deținut și rezervarea originală. Păstrează rezultatul deja publicat dacă eșuează curățarea ulterioară. |
| Oprire brutală | Verifică dacă procesul s-a oprit, destinația lipsește, directorul și rezervarea au încă proprietatea înregistrată și octeții de intrare coincid. Elimină doar acel director privat și acea rezervare, apoi reia din intrările originale. Rezervările nu expiră automat. |

Garanția de vizibilitate acoperă procesele cooperative și publicarea prin redenumire pe același sistem de fișiere. Durabilitatea la căderea alimentării și înlocuirea ostilă a căilor rămân în afara contractului.

[Componentele de publicare](../../atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java) generează partide local, compară independent hash-urile surselor și rezultatelor, injectează erori de scriere și redenumire și verifică recuperarea ambelor unelte după o oprire brutală. Recuperarea reverifică rezervarea exactă și hash-urile sursă. Compozitorul verifică și octeții invocării și populația completă a perechilor.

<details>
<summary><strong>Proba de acoperire deterministă a lecțiilor</strong></summary>

- Rulează 100, 1.000 și 5.000 de urme sintetice unice după încălzirea cu 128 de intrări. Cere acoperirea a 64/64 de lecții în limita a 100 de partide.
- Reține octeții intrării serializate, numărul selectat, hash-urile selecției în ordine directă și inversă, durata și memoria JavaScript reținută după colectarea explicită.
- Procesul copil declară un heap de 128 MiB și o limită de 60 de secunde. Memoria reținută măsoară alocările rămase după colectare. Alte componente acoperă I/O-ul arhivei, publicarea și recuperarea.

</details>

## Calificarea sarcinii declarate

[Profilul versionat al sarcinii](../../whist-lab-app/ai-lab/tools/qualification/corpus-workload-profile.json) declară populația arhivei, seed-urile distincte, numărul de locuri, regulile seriilor, plafonul activ și bugetele de octeți, heap, RSS și timp. [Componentele sarcinii](../../atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java) construiesc independent fixture-uri legale și rulează validatorul și curatorul de producție.

1. Cere o urmă semantică distinctă pentru fiecare înregistrare.
2. Parcurge arhiva, validează, selectează, copiază și publică. Întrerupe și recuperează aceeași operație pe aceeași arhivă imuabilă.
3. Reconciliază inventarul, hash-urile surselor și copiilor, santinela `heldout`, directorul publicat și selecția recuperată.
4. Înregistrează hash-ul profilului, octeții efectivi, durata pregătirii inițiale și durata reluării după curățarea verificată.

Raportul distinge trei măsurători.

- Portul sistemului de fișiere observă scrierea, sincronizarea și promovarea la prima rulare. Restul duratei de pregătire include citirea, validarea și selecția.
- Raportul păstrează maximul dintre vârfurile RSS ale celor două procese, inclusiv pregătirea fixture-urilor. Heap-ul procesului copil are buget separat, impus la lansare.
- Calificarea se aplică sarcinii sintetice și bugetelor declarate. Proveniența și puterea de joc au dovezi proprii.
