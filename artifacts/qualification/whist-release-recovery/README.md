# Paritatea recuperării livrării pe Windows

## Pe scurt

Dovezile folosesc dosarul autentic gata de revizie și varianta blocată controlat pentru Whist 0.34.0. Acoperă paritatea reluării, costul rulării neîntrerupte, încărcarea SDK-ului și așteptarea înainte de pornirea etapelor.

## Dovezi

Fiecare coordonator reia rularea după evaluarea sigilată și execută o singură dată verificarea Java finală. Repetarea unei rulări finalizate păstrează recipisele admise și lansează zero etape. Recipisa leagă intrările, cele două verdicte, identitățile acceptate ale raportului și invocărilor JUnit, precum și duratele observate.

- [Recipisa de paritate a recuperării](evidence/qualification.json)
- [Contractul de recuperare și criteriile de adoptare](../../../docs/testing/execution/ATF_QualificationExecution.md#criterii-de-adoptare)
- [Referința măsurată în procese separate](#post-evaluation-process-recovery)
- [Verificarea Java finală](#final-java-verification)
- [Studiul încărcării SDK în paralel](#resume-sdk-overlap)

<a id="final-java-verification"></a>

## Verificarea Java finală

Lansatorul de livrare transmite planul cerut verificatorului Java. Verificatorul compară octeții planului cu planul sigilat în verdictul consultativ și reverifică manifestul candidatului și calea permisă a verdictului.

```mermaid
flowchart LR
    P["Planul cerut"] -->|se compară cu octeții sigilați| G["Verificatorul Java final"]
    D["Manifestul candidatului"] -->|leagă identitatea candidatului| G
    V["Verdictul consultativ și planul sigilat"] -->|furnizează rezultatul înregistrat| G
    G -->|emite READY sau BLOCKED verificat| H["Recipisă consultativă"]
    G -->|respinge intrarea modificată| X["Verificarea se oprește"]
```

<details>
<summary><strong>Legendă — verificarea finală</strong></summary>

- Ambele stări valide produc o recipisă doar pentru citire. Responsabilul de livrare păstrează decizia de promovare, semnare sau publicare.
- O copie echivalentă a planului este admisă după octeți. Un plan diferit sau un efect de livrare modificat este respins.
- Verdictele originale și dosarul sunt păstrate împreună cu rezultatele noi ale verificatorului.

</details>

- [Recipisa verificatorului final](evidence/final-plan-verification.json)

Studiile de mai jos păstrează pragurile de comparație și duratele folosite atunci. Măsurătorile descriu condițiile fiecărui experiment.

<a id="uninterrupted-cost"></a>

## Costul rulării neîntrerupte pe Windows

O gazdă Windows a rulat fiecare dosar sigilat de la început la sfârșit prin ambii coordonatori. Ambele moduri au executat aceleași trei etape o singură dată și au dat același verdict.

| Dosar | Determinist | LangGraph | Diferență față de determinist | În limita de 5% |
| --- | ---: | ---: | ---: | --- |
| Pregătit pentru revizie | 647,7 s | 749,8 s | +15,8% | Nu |
| Blocat (`DIFF_SCOPE`) | 167,0 s | 405,0 s | +142,5% | Nu |

- Tabelul folosește durate măsurate cu un ceas monoton. Recipisa păstrează și admiterea intrărilor, durata fiecărei etape și ordinea observată separat în UTC.
- Prima rulare a inclus accesul inițial la fișiere și o diagnoză a verificatorului.

- [Recipisa rulărilor neîntrerupte](evidence/uninterrupted-adoption-observation.json)

<a id="verified-sdk-startup-cost"></a>

## Costul după încărcarea SDK-ului în paralel

Pilotul își verifică fișierele față de revizia curată, apoi încarcă LangGraph în paralel cu calculul amprentelor inventarului. Ambii coordonatori execută apoi aceleași trei comenzi pe fiecare dosar sigilat.

| Dosar | Ordine | Determinist | LangGraph | Diferență | Așteptare SDK la pornirea etapei |
| --- | --- | ---: | ---: | ---: | ---: |
| Pregătit pentru revizie | D → L | 232,3 s | 103,4 s | -55,5% | 0,01 ms |
| Pregătit pentru revizie | L → D | 93,0 s | 47,9 s | -48,5% | 0,01 ms |
| Blocat | L → D | 90,4 s | 449,3 s | +397,2% | 0,02 ms |
| Blocat | D → L | 52,7 s | 112,2 s | +112,7% | 0,01 ms |

- D este lansatorul determinist, iar L este LangGraph. Fiecare pereche folosește directoare noi. Procentul folosește durata monotonă de la pornirea până la ieșirea procesului.
- Coloana SDK măsoară așteptarea înainte ca graful să poată porni etapa. Recipisa păstrează și durata completă de încărcare, admiterea și timpii comenzilor.
- Ambele moduri au dat aceleași verdicte. Suita Node a trecut 16 teste, inclusiv refuzul unui pilot modificat și paritatea recipiselor.

- În evaluarea cea mai lentă, verificarea instantaneului sursă a durat 237,4 s, iar verificarea integrității fișierelor 78,9 s. Ambele verificări sunt comune.
- 2 dintre cele 4 perechi s-au încadrat în limita de 5% pe această gazdă.

- [Recipisa costului și a pornirii verificate](evidence/verified-sdk-startup-cost.json)

<a id="blocked-common-checks"></a>

## Verificările comune pe BLOCKED

Două perechi de rulări noi au folosit același dosar BLOCKED sigilat, cu ordinea coordonatorilor inversată. Motivul așteptat al blocării a fost `DIFF_SCOPE`.

```mermaid
flowchart LR
    D["Determinist"] -->|lansează| E["Evaluator comun"]
    L["LangGraph"] -->|lansează| E
    E -->|verifică| P["Căi, dimensiuni și SHA-256 pentru dosar"]
    P -->|continuă cu| S["Căi, SHA-256 și inventar pentru sursă"]
    S -->|alimentează| V["Verificări rămase și verdict"]
```

<details>
<summary><strong>Legendă — evaluatorul comun</strong></summary>

- Verificarea dosarului și a sursei admite cel mult patru fișiere în paralel în fiecare fază. Căile se validează înainte de citire.
- Verificarea dosarului păstrează prima eroare din manifest. Pentru sursă, diagnosticele urmează aceeași ordine. Evaluatorul păstrează verificările independente de inventar.
- Limita de 5% folosește durata integrală a perechii. Timpii din recipisă arată separat costul verificărilor din evaluator.

</details>

| Ordinea coordonatorilor | Determinist | LangGraph | Diferență | În limita de 5% |
| --- | ---: | ---: | ---: | --- |
| D → L | 143,8 s | 148,2 s | +3,1% | Da |
| L → D | 48,1 s | 81,8 s | +70,2% | Nu |

| Pereche și mod | Integritatea fișierelor | Instantaneul sursă |
| --- | ---: | ---: |
| 1 · Determinist | 4,2 s | 15,6 s |
| 1 · LangGraph | 2,4 s | 12,2 s |
| 2 · Determinist | 0,6 s | 2,9 s |
| 2 · LangGraph | 1,9 s | 6,4 s |

- În perechea inversă, evaluarea comună a durat 38,9 s prin LangGraph și 19,8 s prin coordonarea deterministă. Admiterea anterioară a dovezilor a durat 17,8 s, respectiv 10,3 s.
- O pereche din două s-a încadrat în limita de 5% pe această gazdă.

- [Recipisa verificărilor comune pe BLOCKED](evidence/blocked-common-checks.json)

<a id="blocked-admission-evaluation"></a>

## Admiterea și evaluarea BLOCKED

O rulare BLOCKED completă a încălzit dosarul sigilat înainte de cele două perechi măsurate. Ordinea coordonatorilor a fost inversată, cu un director nou la fiecare rulare.

```mermaid
flowchart LR
    M["Dosar sigilat"] -->|declară| J["Admitere Java"]
    J -->|sigilează| A["Dovezi admise"]
    A -->|furnizează| E["Evaluare Node"]
    E -->|produce| V["Verdict consultativ"]
    V -->|transmite| C["Verificare canonică Java"]
```

<details>
<summary><strong>Legendă — admiterea și evaluarea</strong></summary>

- Admiterea citește în flux fișierele declarate, cu maximum patru citiri simultane. Validează căile, numără octeții, verifică SHA-256 și raportează erorile în ordinea manifestului.
- Evaluarea citește în paralel recipisele independente ale componentelor și păstrează legarea la sursă și citările folosite de verdict.
- Limita de 5% compară duratele integrale măsurate. Încălzirea și etapele individuale au înregistrări proprii.

</details>

| Ordinea coordonatorilor | Determinist | LangGraph | Diferență | În limita de 5% |
| --- | ---: | ---: | ---: | --- |
| D → L | 430,5 s | 143,2 s | -66,74% | Da |
| L → D | 79,4 s | 118,7 s | +49,52% | Nu |

| Pereche și mod | Admiterea dovezilor | Evaluare | Verificarea verdictului |
| --- | ---: | ---: | ---: |
| 1 · Determinist | 44,5 s | 242,9 s | 22,7 s |
| 1 · LangGraph | 26,4 s | 57,5 s | 13,7 s |
| 2 · Determinist | 12,5 s | 38,2 s | 10,9 s |
| 2 · LangGraph | 17,3 s | 56,6 s | 21,7 s |

O singură pereche s-a încadrat în limita de 5%.

- [Recipisa admiterii și evaluării](evidence/blocked-admission-evaluation.json)

<a id="blocked-reverse-order-cost"></a>

## Costul în ordine inversă pe BLOCKED

Dosarul BLOCKED sigilat a parcurs câte o încălzire integrală în fiecare mod, apoi perechea inversată și controlul în ordine directă pe aceeași gazdă Windows.

```mermaid
flowchart LR
    D["Determinist"] -->|lansează| A["Admiterea dovezilor"]
    L["LangGraph"] -->|lansează| A
    A -->|furnizează intrările legate| E["Evaluare Node"]
    E -->|transmite verdictul| V["Verificare Java a verdictului"]
```

<details>
<summary><strong>Legendă — ordinea coordonatorilor și etapele comune</strong></summary>

- D este coordonatorul determinist, iar L este LangGraph. Fiecare rulare cronometrată execută cele trei etape într-un director nou.
- Evaluarea grupează obiectele Git fixate pe ediții. Java folosește aceiași octeți la parsarea și amprentarea verdictului și a manifestului candidat.
- Limita de 5% folosește durata integrală a fiecărei perechi. Diferențele pe etape explică rezultatul, iar cele două încălziri au înregistrări proprii.

</details>

| Ordine | Determinist | LangGraph | Diferență | În limita de 5% |
| --- | ---: | ---: | ---: | --- |
| L → D | 55,4 s | 89,1 s | +60,77% | Nu |
| D → L | 39,0 s | 41,5 s | +6,44% | Nu |

Diferențele pe etape scad timpul determinist din timpul LangGraph.

| Ordine | Legarea intrărilor | Admiterea dovezilor | Evaluare | Verificarea verdictului | Timpul rămas |
| --- | ---: | ---: | ---: | ---: | ---: |
| L → D | +3,1 s | +3,8 s | +25,8 s | +2,4 s | -1,5 s |
| D → L | +2,1 s | -0,0 s | +0,8 s | -0,4 s | +0,1 s |

Ambele perechi au depășit limita de 5%. Verdictul a rămas BLOCKED cu DIFF_SCOPE.

- [Recipisa costului în ordine inversă și a etapelor](evidence/blocked-reverse-order-cost.json)

<a id="blocked-common-evaluator-variation"></a>

## Variația evaluatorului comun pe BLOCKED

Câte o încălzire integrală în fiecare mod a precedat perechea inversată, controlul direct și repetarea inversă, pe același dosar BLOCKED sigilat și pe o singură gazdă Windows.

```mermaid
flowchart LR
    D["Determinist"] -->|lansează| E["Evaluator Node"]
    L["LangGraph"] -->|lansează| E
    E -->|leagă dovezile| B["Legarea surselor componentelor"]
    B -->|verifică catalogul curent| C["Catalogul de guvernanță"]
```

<details>
<summary><strong>Legendă — fluxul integral și verificarea catalogului</strong></summary>

- Catalogul are un inventar independent. Maximum patru citiri validează căile și calculează SHA-256 în flux. Prima eroare urmează ordinea recipisei.
- Timpul catalogului face parte din legarea surselor componentelor. Limita de 5% folosește durata integrală a fluxului.
- Rulările consecutive în același mod arată variația observată pe această gazdă. Măsurarea păstrează ambele ordini și ambele perechi inverse.

</details>

| Ordinea coordonatorilor | Determinist | LangGraph | Diferență | Catalog D / L | În limita de 5% |
| --- | ---: | ---: | ---: | ---: | --- |
| L → D | 192,8 s | 282,9 s | +46,72% | 22,2 s / 15,2 s | Nu |
| D → L | 136,7 s | 193,2 s | +41,34% | 12,0 s / 6,6 s | Nu |
| L → D repetată | 115,5 s | 119,0 s | +3,04% | 4,0 s / 2,8 s | Da |

Diferențele în același mod scad timpul primei rulări din timpul celei următoare.

| Mod consecutiv | Diferență integrală | Diferență evaluare | Diferență catalog |
| --- | ---: | ---: | ---: |
| Determinist | -56,1 s | -60,0 s | -10,2 s |
| LangGraph | -74,2 s | -3,2 s | -3,7 s |

O pereche din trei s-a încadrat în limita de 5%. Verdictul a rămas BLOCKED cu DIFF_SCOPE.

- [Recipisa variației evaluatorului comun și a fluxului integral](evidence/blocked-common-evaluator-variation.json)

<a id="blocked-repeated-source-evaluation"></a>

## Evaluarea repetată a sursei pe BLOCKED

După câte o încălzire integrală în fiecare mod, perechea inversată, controlul direct și repetarea inversă au folosit același dosar sigilat pe o singură gazdă Windows.

```mermaid
flowchart LR
    D["Determinist"] -->|leagă| I["Legarea intrărilor"]
    L["LangGraph"] -->|leagă| I
    I -->|furnizează dosarul| E["Evaluator comun"]
    E -->|verifică sursa| S["Instantaneu sursă"]
    S -->|furnizează instantaneul verificat| C["Clasificarea diferențelor"]
```

<details>
<summary><strong>Legendă — legarea intrărilor și evaluarea sursei</strong></summary>

- D desemnează modul determinist, iar L desemnează LangGraph. Legarea intrărilor amprentează separat candidatul și sursa, în blocuri de 256 KiB.
- Verificarea instantaneului măsoară separat manifestul, fișierele și inventarul independent. Clasificarea refolosește calculul pentru aceeași pereche de surse dintr-o comparație și păstrează decizia fiecărui grup.
- Limita de 5% folosește durata integrală. Etapele comune și comparațiile în același mod arată variația observată în această serie.

</details>

| Ordine | Total D | Total L | Diferență | Evaluator D / L | În limita de 5% |
| --- | ---: | ---: | ---: | ---: | --- |
| L → D | 131,0 s | 264,6 s | +102,02% | 57,4 s / 103,8 s | Nu |
| D → L | 105,6 s | 97,7 s | -7,50% | 45,7 s / 40,5 s | Da |
| L → D repetată | 79,1 s | 68,5 s | -13,40% | 38,9 s / 31,0 s | Da |

| Prima pereche inversată | Determinist | LangGraph |
| --- | ---: | ---: |
| Manifestul sursei | 0,0 s | 0,0 s |
| Fișierele sursei | 19,2 s | 21,5 s |
| Inventarul independent | 0,5 s | 4,0 s |
| Calculul diferențelor | 6,1 s | 12,6 s |

Fiecare diferență scade durata rulării precedente din durata următoarei rulări în același mod.

| Mod consecutiv | Diferență integrală | Diferență evaluator | Diferență instantaneu |
| --- | ---: | ---: | ---: |
| Determinist | -25,3 s | -11,7 s | -8,1 s |
| LangGraph | -29,2 s | -9,5 s | -2,7 s |

Două perechi din trei s-au încadrat în limita de 5%. Toate rulările au dat BLOCKED cu DIFF_SCOPE.

Curățarea profilului Android și o verificare anonimă în browser au coincis cu prima pereche inversată. Timpii reflectă activitatea observată pe această gazdă.

- [Recipisa duratei integrale și a verificărilor comune](evidence/blocked-repeated-source-evaluation.json)

<a id="blocked-input-binding-exclusive"></a>

## Legarea intrărilor într-o fereastră rezervată

O singură gazdă Windows a rulat dosarul BLOCKED sigilat. Câte o încălzire integrală în fiecare mod a precedat cele două perechi inversate și controlul direct.

```mermaid
flowchart LR
    D["Determinist"] -->|leagă| B["Inventarele intrărilor"]
    L["LangGraph"] -->|leagă| B
    B -->|citește independent| P["Dosar"]
    B -->|citește independent| S["Sursă"]
    P -->|furnizează identitatea fișierelor| G["Trei etape reale"]
    S -->|furnizează identitatea sursei| G
    G -->|încheie cronometrul integral| W["Pragul de 5% pe pereche"]
```

<details>
<summary><strong>Legendă — legarea intrărilor și măsurarea</strong></summary>

- D desemnează modul determinist, iar L desemnează LangGraph. Fiecare inventar are opt cititori. Un cititor refolosește un buffer de 256 KiB între fișiere și amprentează exact octeții citiți.
- Același ceas monoton ordonează cele două încălziri și cele șase rulări măsurate. Lucrul programat în proiect s-a încheiat înainte de serie. Inventarele de la capete păstrează procesele de fundal observate.
- Fiecare pereche folosește durata integrală dintre pornirea și ieșirea procesului. Legarea intrărilor are un timp separat pentru diagnostic. Toate rulările au dat BLOCKED cu DIFF_SCOPE.

</details>

| Ordine | Total D | Total L | Supracost | Legarea intrărilor D / L |
| --- | ---: | ---: | ---: | ---: |
| L → D | 66,74 s | 73,46 s | +10,07% | 4,35 s / 8,29 s |
| D → L | 53,88 s | 74,28 s | +37,86% | 6,61 s / 4,56 s |
| L → D repetată | 38,16 s | 39,83 s | +4,38% | 2,69 s / 6,07 s |

- În perechea directă, legarea intrărilor a variat cu −2,05 s, iar evaluatorul cu +23,47 s.
- Între rulările LangGraph consecutive, evaluatorul a variat cu −33,06 s, iar verificarea instantaneului sursă cu −36,32 s.

O pereche din trei s-a încadrat în pragul de 5%.

- [Recipisa cronometrării și intervalele monotone](evidence/blocked-input-binding-exclusive.json)

<a id="blocked-source-snapshot-exclusive"></a>

## Instantaneul sursă într-o fereastră rezervată

Același dosar BLOCKED sigilat cuprinde 208 fișiere în pachet și 1.759 de intrări sursă. Câte o încălzire integrală în fiecare mod a precedat cele două perechi inversate și controlul direct pe o gazdă Windows.

```mermaid
flowchart LR
    D["Determinist"] -->|pornește evaluatorul| M["Manifest sursă"]
    L["LangGraph"] -->|pornește evaluatorul| M
    M -->|declară căile și amprentele| V["Validarea fișierelor"]
    V -->|precedă parcurgerea separată| I["Inventar independent"]
    I -->|încheie verificarea sursei| S["Verdictul sursei"]
```

<details>
<summary><strong>Legendă — instantaneul sursă</strong></summary>

- D desemnează modul determinist, iar L desemnează LangGraph. Apelurile native verifică fiecare segment, tipul fișierului și încadrarea căii rezolvate. Patru cititori asincroni amprentează conținutul integral.
- Inventarul verifică acoperirea printr-o parcurgere independentă. Toate rulările măsurate execută cele trei etape reale și păstrează verdictul BLOCKED cu DIFF_SCOPE.
- Pragul de 5% se aplică duratei integrale a procesului. Același ceas monoton confirmă ordinea rulărilor. Restul lucrărilor programate s-au încheiat înainte de încălzire.

</details>

| Ordine | Total D / L | Supracost | Validare fișiere D / L | Inventar D / L | În 5% |
| --- | ---: | ---: | ---: | ---: | ---: |
| L → D | 35,40 s / 79,86 s | +125,62% | 1,56 s / 3,50 s | 0,30 s / 0,43 s | Nu |
| D → L | 34,90 s / 35,52 s | +1,77% | 1,58 s / 1,57 s | 0,36 s / 0,31 s | Da |
| L → D repetată | 34,11 s / 37,39 s | +9,63% | 1,31 s / 1,49 s | 0,28 s / 0,28 s | Nu |

În prima pereche inversată, legarea intrărilor a variat cu +12,56 s, iar evaluatorul cu +17,50 s. În evaluator, validarea fișierelor sursă a contribuit cu +1,93 s.

O pereche din trei s-a încadrat în prag.

- [Recipisa cronometrării și intervalele monotone](evidence/blocked-source-snapshot-exclusive.json)

<a id="blocked-input-binding-recheck"></a>

## Legarea intrărilor la repetarea ordinii inverse

O singură gazdă Windows a rulat același dosar BLOCKED sigilat. Câte o încălzire integrală în fiecare mod a precedat cele două perechi inversate și controlul direct.

```mermaid
flowchart LR
    D["Determinist"] -->|leagă| B["Proiectul local și codul pilot"]
    L["LangGraph"] -->|leagă| B
    B -->|admite separat| P["Inventarul dosarului"]
    B -->|admite separat| S["Inventarul sursei"]
    P -->|furnizează identitatea conținutului| G["Trei etape reale"]
    S -->|furnizează identitatea conținutului| G
```

<details>
<summary><strong>Legendă — legarea intrărilor și durata integrală</strong></summary>

- D desemnează modul determinist, iar L desemnează LangGraph. Fiecare inventar enumeră până la patru directoare simultan și verifică dacă instantaneul conține numai intrări publice. Citește fișierele integral și păstrează ordinea de amprentare stabilită.
- Pragul de 5% folosește durata integrală a procesului. Timpii legării și ai evaluatorului sunt de diagnostic. Intervalele paralele se pot suprapune în interiorul unui proces.
- Același ceas monoton ordonează rulările. Celelalte lucrări programate se încheie înainte de încălzire. Cele trei etape executabile păstrează verdictul BLOCKED cu DIFF_SCOPE.

</details>

| Ordine | Total D / L | Supracost | Legarea D / L | Supracost ≤5% |
| --- | ---: | ---: | ---: | ---: |
| L → D | 41,80 s / 39,48 s | −5,55% | 2,62 s / 4,30 s | Da |
| D → L | 41,42 s / 38,75 s | −6,44% | 2,58 s / 3,39 s | Da |
| L → D repetată | 42,78 s / 36,40 s | −14,92% | 2,39 s / 3,99 s | Da |

În prima pereche inversată, legarea intrărilor a variat cu +1,67 s, iar evaluarea cu −2,12 s. În perechea repetată, verificarea verdictului a variat cu −8,98 s.

Toate cele trei perechi s-au încadrat în prag.

- [Recipisa cronometrării și intervalele monotone](evidence/blocked-input-binding-recheck.json)

<a id="post-evaluation-process-recovery"></a>

## Recuperarea după evaluare în procese separate

O mașină virtuală Windows a rulat trei perechi pentru fiecare dosar, cu ordinea coordonatorilor alternată. Dosarele sigilate Whist 0.34.0 READY și BLOCKED au păstrat identitățile rapoartelor originale și ale fișierelor JUnit.

```mermaid
flowchart LR
    P["Primul proces"] -->|sigilează admiterea și evaluarea| J["Jurnalul cu punctele 01 și 02"]
    P -->|iese cu codul 75| F["Proces nou de reluare"]
    J -->|furnizează etapele admise| F
    F -->|lansează doar| V["03 · Verificarea Java a verdictului"]
    V -->|sigilează finalizarea| R["Reluare opțională fără comenzi lansate"]
```

<details>
<summary><strong>Legendă — punctul de recuperare și măsurarea</strong></summary>

- Primul proces se oprește după evaluare. Următorul refolosește recipisele celor două etape admise, jurnalele și octeții verdictului, cu același identificator al rulării.
- Cronometrul măsoară procesul nou `--resume` de la pornire până la ieșire. Încălzirile, pregătirea jurnalului și reluările după finalizare rămân în afara perechilor măsurate.
- Seria a comparat medianele modului determinist și ale modului LangGraph pe fiecare dosar, la același punct de întrerupere și pe aceeași gazdă. Studiul a folosit un prag de câștig de 20%.

</details>

| Dosar | Mediană determinist | Mediană LangGraph | Câștig | Câștig ≥20% |
| --- | ---: | ---: | ---: | --- |
| Pregătit pentru revizuire | 13,13 s | 16,14 s | −22,88% | Nu |
| Blocat (DIFF_SCOPE) | 13,15 s | 15,39 s | −17,02% | Nu |

Toate etapele admise au fost refolosite fără relansare. Cele patru reluări după finalizare nu au lansat nicio etapă și au păstrat întregul jurnal.

Reluările LangGraph măsurate au așteptat între 1,41 și 1,96 s încărcarea SDK-ului înainte de verificarea finală. Reluările după finalizare au păstrat SDK-ul neîncărcat.

- [Măsurarea în perechi și referința jurnalului sigilat](evidence/paired-process-resume-qualified.json)
- [Dovada reluării în pereche și a finalizării](../rag-completion-handoff-recovery/README.md#rag-paired-prefix-and-completion)

<a id="resume-sdk-overlap"></a>

## Încărcarea SDK în paralel la reluarea cu etapă restantă

După validarea pilotului față de checkout, jurnalul coerent cu o etapă restantă permite încărcarea SDK LangGraph în timpul inventarierii intrărilor. Identitatea integrală a intrărilor și recipisele admise sunt verificate înainte de lansarea următoarei etape. Reluarea unei rulări finalizate lasă SDK-ul neîncărcat.

```mermaid
flowchart LR
    P["Pilot validat față de checkout"] -->|permite controlul preliminar| J["Prefix de jurnal și etapă restantă"]
    P -->|pornește inventarul| I["Amprentele candidatului și ale sursei"]
    J -->|permite încărcarea anticipată| S["SDK LangGraph"]
    I -->|admit identitatea completă| V["Reverificarea recipiselor, jurnalelor și verdictului"]
    V -->|autorizează etapa restantă| X["Verificarea finală"]
    S -->|furnizează graful după verificare| X
```

<details>
<summary><strong>Legendă — încărcare și lansarea comenzilor</strong></summary>

- Verificarea preliminară poate porni încărcarea SDK. Lansarea unei comenzi cere verificarea integrală a recuperării.
- Modul determinist folosește aceleași comenzi și aceleași intrări sigilate. Reluările după finalizare lansează zero comenzi.
- Studiul a folosit un prag de 20% pentru durata integrală a procesului nou. Așteptarea SDK este un diagnostic separat.

</details>

| Dosar | Mediană determinist | Mediană LangGraph | Câștig | Câștig ≥20% |
| --- | ---: | ---: | ---: | --- |
| Pregătit pentru revizuire | 11,97 s | 14,33 s | −19,72% | Nu |
| Blocat (DIFF_SCOPE) | 11,44 s | 15,59 s | −36,24% | Nu |

Așteptarea SDK la lansarea etapei a fost de 0,010–0,012 ms. Sesiunea anterioară a măsurat 1,41–1,96 s cu aceleași intrări sigilate.

Verificarea finală comună a avut medianele de 8,23 s și 9,29 s pentru READY, respectiv 7,59 s și 9,54 s pentru BLOCKED, în ordinea determinist–LangGraph.

Mașina virtuală locală a rulat trei perechi pentru fiecare dosar și a păstrat toate cele patru reluări de control fără comenzi lansate. Identitățile rapoartelor originale și ale fișierelor JUnit au fost păstrate.

- [Recipisa măsurătorilor cu încărcare în paralel](evidence/resume-sdk-overlap.json)
- [Referința în procese separate](#post-evaluation-process-recovery)

<a id="sealed-pause-replay"></a>

## Reluarea după pauzele sigilate

Recipisa 0.34.0 consemnează etapa de reluare și prefixul sigilat la calificare. [Recipisa istorică](https://github.com/crististefanita/whist/blob/3643840fc6e3bd0800ef25f89e3ae29500758c78/artifacts/0.34.0/reports/diagnostics/rag/pause-replay.json)
