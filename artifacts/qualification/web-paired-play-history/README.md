# Paired final trick and adjusted score history

## Overview

The signed debug APK and Chrome 101 used identical input bytes for each of two four-seat Romanian 1–8–1 checkpoints. Both clients ran on the same Android API 28 emulator in standard portrait with default text scale and system animations enabled. Each checkpoint was used in Romanian and English.

## Evidence

| Checkpoint | Observed result in both clients |
| --- | --- |
| Hand 24, before the final card | The human played the ace of clubs to complete the ordered four-card trick. The four faces moved toward seat 0 before the score appeared. The winner, final trick, match identity and the balances after all 24 hands matched the reference. |
| Hand 9, adjusted history | The four `P` cells showed −14, 62, 60 and 60. The penalty of −5 and the three bonuses of +10 appeared only in their assigned cells. The adjacent rows had no markers. Both clients showed the same values and marks after reopening. |

- The APK final-play save matched the retained native reference byte for byte. Chrome preserved the qualified match and scoring fields in a save with a different digest.
- Android added the default ranking-eligibility field when admitting the adjusted-history fixture. The reopened history kept the same saved state and visible cells.

- [Qualification receipt](evidence/qualification.json)
- [Paired APK and Chrome procedure](../../../docs/platform/ATF_BrowserPresentation.md#paired-device-evidence)
- [Score history contract](../../../docs/game/ATF_ScoreHistory.md)
