# Complete Android history and active-match resumption

## Overview

The installed, signed Whist APK was checked on Android API 28 in portrait at the system’s default text size. The probe resumed a legal four-seat Romanian Whist fixture through the app menu in English.

## Evidence

- The native history dialog exposed 92 settled cells and four pending cells with three cards played in hand 24. The saved checkpoint was byte-identical before leaving the activity, after it stopped and in a new app process.
- The last card was played through the app control. The final dialog exposed all 96 cells across 24 hands, including 28 fulfilled and 68 missed contracts. The probe scrolled the native dialog for every opening.
- The retained evidence includes six PNGs, accessibility trees and the active and final checkpoints. The receipt binds their sizes and hashes to the signed APK and both source editions.

- [Qualification receipt](evidence/qualification.json)
- [Score history contract](../../docs/game/ATF_ScoreHistory.md)

<a id="whist-native-history-scroll-and-focus"></a>

## Native Whist history scrolling and accessibility

The signed Whist 0.34.0 Test APK settled ten four-seat Romanian Whist hands in English on Android API 28 at the standard profile.

```mermaid
flowchart LR
    SCORE["Hand 10 score"] -->|opens| HISTORY["History at first row"]
    HISTORY -->|scrolls to| ROWS["Revealed schedule rows"]
    ROWS -->|moves focus to| FOCUS["Hand 4 score cell"]
    ROWS -->|closes at| SCORE
    SCORE -->|opens| RULES["Scoring details"]
    RULES -->|returns to| SCORE
```

<details>
<summary><strong>Legend — vertical movement, focus and screen ownership</strong></summary>

- A physical vertical drag moved 32 visible score groups by the same 164 px while the Cards, B and P headings and legend stayed fixed. All 40 settled cells were reconciled, and the final scheduled row still showed Hand 24 as pending.
- The Android accessibility event and a separate focus query agreed on the Hand 4 cell for You. Closing preserved all four Hand 10 scores. Reopening created a fresh history at the first row.
- Whist opens Scoring details from the score page. The earlier signed capture covers the settled series awards, with the same score and projection sources in the reviewed APK. [Signed series evidence](../web-paired-play-history/README.md)
- Eight native PNGs match their XML brackets. Hold’em 0.20.0 uses its native betting ledger for action history, as identified by its published APK and pinned source.

</details>

[Native UIX05 qualification receipt](evidence/uix05-native-history.json)
