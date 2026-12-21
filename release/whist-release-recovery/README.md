# Paritatea recuperării livrării pe Windows

## Pe scurt

Dovezile acoperă recuperarea deterministă și prin LangGraph a dosarului Whist 0.34.0 din etapa de prepublicare, pe o gazdă Windows identificată. Proba pune în pereche dosarul autentic gata de revizie și o variantă blocată controlat.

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
