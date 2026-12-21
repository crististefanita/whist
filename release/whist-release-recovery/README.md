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
