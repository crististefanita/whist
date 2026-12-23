# Dovezile regresiei motorului Whist

## Pe scurt

Suita obișnuită `:game-core:quickRegressionTest` a trecut toate cele 285 de teste pe sursa de bază. Trei rulări independente au modificat fiecare câte o regulă într-un checkout temporar și au reluat aserțiunea țintită.

| Regulă | Aserțiunea țintită |
|---|---|
| Atu obligatoriu când jucătorul nu poate urma culoarea | `rw04VoidWithTrumpMustCutAndCannotDiscardEvenAnAce` |
| Cel mai mare atu câștigă levata | `rw05HighestTrumpWinsRegardlessOfSeatOrPlayPosition` |
| Rezultatul opus întrerupe seria la o carte | `rs09OppositeOneCardOutcomeBreaksEitherSeriesWithoutStartingAnother` |

Fiecare aserțiune a respins schimbarea regulii verificate. Recipisa leagă commiturile de bază, dependențele folosite, mutațiile individuale și rezultatele JUnit.

JaCoCo măsoară acoperirea execuției. Rulările negative demonstrează că aserțiunile detectează aceste trei schimbări de reguli.

- [Recipisa de calificare](evidence/qualification.json)
- [Punctul de intrare al testelor motorului](../../../whist-lab-app/game-core/README.md)
