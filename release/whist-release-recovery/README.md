# Paritatea recuperării livrării pe Windows

## Pe scurt

Dovezile acoperă recuperarea deterministă și prin LangGraph a dosarului Whist 0.34.0 din etapa de prepublicare, pe o gazdă Windows identificată. Proba pune în pereche dosarul autentic gata de revizie și o variantă blocată controlat.

## Dovezi

Fiecare coordonator reia rularea după evaluarea sigilată și execută o singură dată verificarea Java finală. Repetarea unei rulări finalizate păstrează recipisele admise și lansează zero etape. Recipisa leagă intrările, cele două verdicte, identitățile acceptate ale raportului și invocărilor JUnit, precum și duratele observate.

- [Recipisa de paritate a recuperării](evidence/qualification.json)
- [Contractul de recuperare și criteriile de adoptare](../../docs/testing/execution/ATF_QualificationExecution.md#criterii-de-adoptare)
