# Paritatea recuperării livrării pe Windows

## Pe scurt

Dovezile folosesc dosarul autentic gata de revizie și varianta blocată controlat pentru Whist 0.34.0. Acoperă paritatea reluării, costul rulării neîntrerupte, încărcarea SDK-ului și așteptarea înainte de pornirea etapelor.

## Dovezi

Fiecare coordonator reia rularea după evaluarea sigilată și execută o singură dată verificarea Java finală. Repetarea unei rulări finalizate păstrează recipisele admise și lansează zero etape. Recipisa leagă intrările, cele două verdicte, identitățile acceptate ale raportului și invocărilor JUnit, precum și duratele observate.

- [Recipisa de paritate a recuperării](evidence/qualification.json)
- [Contractul de recuperare și criteriile de adoptare](../../docs/testing/execution/ATF_QualificationExecution.md#criterii-de-adoptare)

<a id="uninterrupted-cost"></a>

## Costul rulării neîntrerupte pe Windows

O gazdă Windows a rulat fiecare dosar sigilat de la început la sfârșit prin ambii coordonatori. Ambele moduri au executat aceleași trei etape o singură dată și au dat același verdict.

| Dosar | Determinist | LangGraph | Diferență față de determinist | În limita de 5% |
| --- | ---: | ---: | ---: | --- |
| Pregătit pentru revizie | 647,7 s | 749,8 s | +15,8% | Nu |
| Blocat (`DIFF_SCOPE`) | 167,0 s | 405,0 s | +142,5% | Nu |

- Tabelul folosește durate măsurate cu un ceas monoton. Recipisa păstrează și admiterea intrărilor, durata fiecărei etape și ordinea observată separat în UTC.
- Prima rulare a inclus accesul inițial la fișiere și o diagnoză a verificatorului.
- Adoptarea cere în continuare gazde reprezentative și măsurarea recuperării.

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
- 2 dintre cele 4 perechi s-au încadrat în limita de 5% pe această gazdă. Rămân deschise probele pe gazde reprezentative și măsurarea recuperării.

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
- O pereche din două s-a încadrat în limita de 5% pe această gazdă. Rămân de calificat gazdele reprezentative și timpul median de recuperare.

- [Recipisa verificărilor comune pe BLOCKED](evidence/blocked-common-checks.json)
