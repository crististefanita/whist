# Android AutoGame during a hand

## Overview

The signed Whist debug APK was exercised on Android API 28 at default text scale, in English and Romanian. Both four-seat Romanian Whist scenarios resumed a recorded position through the app menu. The scenarios used the real game engine, controls and saved checkpoints.

## Evidence

| Phase | Observed result in English and Romanian |
| --- | --- |
| Bidding and play | The control started unchecked, accepted AutoGame selection, stayed checked in play and the engine recorded four legal bids. |
| Pause and resume | The open game menu held the final-card position for at least 2.45 seconds while AutoGame stayed selected. Dismissing the menu with Back played the pending card from seat 0 without another toggle. |
| Score and next hand | The control was absent at score. Continuing opened hand two in manual bidding. |
| Play again | The final score offered Play again. It opened a new match at hand one in manual bidding. |

The first English next-hand capture caught a layout replacement. The subsequent mounted-control check confirmed the unchecked state. The original capture is retained as a diagnostic.

- [Qualification receipt](evidence/qualification.json)
- [Focused Android acceptance](../../../docs/testing/ATF_Android.md#focused-android-acceptance)
