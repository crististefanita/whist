# Whist engine regression evidence

## Overview

The normal `:game-core:quickRegressionTest` suite passed all 285 tests against the original source. Three independent runs each changed one rule in a temporary checkout and reran its targeted assertion.

| Rule | Targeted assertion |
|---|---|
| Cut with trump when unable to follow suit | `rw04VoidWithTrumpMustCutAndCannotDiscardEvenAnAce` |
| Highest trump wins the trick | `rw05HighestTrumpWinsRegardlessOfSeatOrPlayPosition` |
| Opposite outcome breaks a one-card streak | `rs09OppositeOneCardOutcomeBreaksEitherSeriesWithoutStartingAnother` |

Each assertion rejected the change to its rule. The receipt binds the baseline commits, resolved dependencies, individual mutations and JUnit results.

JaCoCo measures execution coverage. The negative runs demonstrate that the assertions distinguish these three rule changes.

- [Qualification receipt](evidence/qualification.json)
- [Engine test entry point](../../../whist-lab-app/game-core/README.md)
