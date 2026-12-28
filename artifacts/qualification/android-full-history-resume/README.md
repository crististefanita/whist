# Complete Android history and active-match resumption

## Overview

The installed, signed Whist APK was checked on Android API 28 in portrait at the system’s default text size. The probe resumed a legal four-seat Romanian Whist fixture through the app menu in English.

## Evidence

- The native history dialog exposed 92 settled cells and four pending cells with three cards played in hand 24. The saved checkpoint was byte-identical before leaving the activity, after it stopped and in a new app process.
- The last card was played through the app control. The final dialog exposed all 96 cells across 24 hands, including 28 fulfilled and 68 missed contracts. The probe scrolled the native dialog for every opening.
- The retained evidence includes six PNGs, accessibility trees and the active and final checkpoints. The receipt binds their sizes and hashes to the signed APK and both source editions.

- [Qualification receipt](evidence/qualification.json)
- [Score history contract](../../../docs/game/ATF_ScoreHistory.md)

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
- Eight native PNGs match their XML brackets.

</details>

[Native UIX05 qualification receipt](evidence/uix05-native-history.json)

<a id="five-seat-native-history-marks"></a>

## Five-seat zero bids and series marks

The signed Whist 0.34.0 Test APK opened a legal five-seat Hand 10 checkpoint on Android API 28 in English at standard text size. Native horizontal scrolling exposed the last score column at each opening.

| Seat | Bid | Tricks | `P` total | Series adjustment |
|---:|---:|---:|---:|---:|
| 0 | 0 | 2 | −16 | −5 |
| 1 | 1 | 1 | 67 | +10 |
| 2 | 0 | 0 | 68 | +10 |
| 3 | 2 | 2 | 66 | +10 |
| 4 | 1 | 1 | 62 | +10 |

- In both openings, the missed zero had a red diagonal and a readable digit. The fulfilled zero stayed readable with no strike. The raster counted 180 strike pixels for the missed zero and zero for the fulfilled zero.
- All five outlines stayed on the assigned Hand 10 `P` cells. All ten neighboring Hand 9 and Hand 11 score cells stayed clear. The admitted checkpoint remained identical after reopening.
- Four original PNGs with paired XML cover both horizontal positions at both openings. The receipt binds 34 measured raster regions to the exact APK, fixture and source editions.

[Five-seat marker qualification receipt](evidence/five-seat-history-marks.json) · [Score history contract](../../../docs/game/ATF_ScoreHistory.md)

<a id="six-seat-native-history-marks"></a>

## Six-seat zero bids and series marks

The signed Whist 0.34.0 Test APK resumed a legal six-seat checkpoint in English at standard text size, in portrait on Android API 28. In both openings, a vertical drag reached Hands 10–12 and horizontal scrolling exposed the last two seats.

| Seat | Bid | Tricks | `P` total | Series adjustment |
|---:|---:|---:|---:|---:|
| 0 | 0 | 2 | −17 | −5 |
| 1 | 1 | 1 | 71 | +10 |
| 2 | 0 | 0 | 67 | +10 |
| 3 | 2 | 2 | 70 | +10 |
| 4 | 0 | 0 | 69 | +10 |
| 5 | 1 | 1 | 67 | +10 |

- In Hand 11, the missed zero stayed readable and the red strike covered 180 raster pixels. The two fulfilled zeros remained readable and had zero strike pixels in both openings.
- Each opening showed six series outlines on the assigned `P` cells and twelve clear `P` cells in the neighboring hands. The checkpoint stayed byte-identical after the dialog closed and reopened in the same app session.
- Four original PNGs with paired XML cover both horizontal positions at both openings. The receipt binds 42 raster measurements to the APK, the controlled checkpoint and the source editions.

[Six-seat marker qualification receipt](evidence/six-seat-history-marks.json)

<a id="romanian-standard-history-marks"></a>

## History marks in Romanian at standard text size

The signed Whist 0.35.1 Test APK reopened both fixtures in Romanian on Android API 28 in portrait at standard text size.

| Seats | Hand | Series outlines on that row | Clear neighboring `P` cells |
| ---: | ---: | ---: | ---: |
| 5 | 10 | 5 | 10 |
| 6 | 11 | 6 | 12 |

- At both openings, missed zero bids kept the visible strike and fulfilled zeros stayed clear.
- Both horizontal positions were captured at each opening. XML before and after each PNG confirms the displayed cells, and the checkpoint read from the app matches the admitted fixture.

[Romanian history qualification receipt](evidence/romanian-standard-history-marks.json)

<a id="four-seat-current-native-history"></a>

## Four-seat score history on Whist 0.35.2

The signed Whist 0.35.2 APK reopened a legal four-seat match in English at standard text size on Android API 28. A separate arithmetic check reconciled all 24 hands before the checkpoint was admitted.

| Native observation | Verified result |
| --- | --- |
| First and last hands | The bid and cumulative total for every seat matched the expected values. Hand 24 showed its bids and pending totals until the final card was played. |
| Missed and fulfilled zero | Both Hand 9 bids stayed legible. The missed bid kept its diagonal after reopening. |
| Series and separators | All four sides of each ±5 frame stayed in the triggering points cell. The penalty left a positive total of 10. Divider bands measured six pixels through the headings and sampled rows. At the scrolled Hand 14 right edge, the frame remained continuous against the scrollbar-tinted background. |
| Reopen and finish | Reopening preserved the checkpoint. Playing the final card appended one row and history displayed all four final totals. |

[Compact receipt with PNG and XML identities](evidence/four-seat-native-history-0.35.2.json) · [Score history contract](../../../docs/game/ATF_ScoreHistory.md)

<a id="four-seat-romanian-native-history"></a>

### Romanian history and ±10 series marks

The signed Whist 0.35.2 APK reused the legal four-seat schedule in Romanian at standard text size on Android API 28. An independent calculation checked the ±10 adjustments before the profile admitted the checkpoint.

| Native observation | Verified result |
| --- | --- |
| First and last hand | The actual L and P cells matched the expected bids and totals in each seat. The final row kept its bids and pending totals until the last card was played. |
| Zero and negative values | Hand 9 kept the strike on the missed zero and left the fulfilled zero clear. The screenshots also showed a negative cumulative total and the zero reached in Hand 14. |
| Series and separators | All four sides of each ±10 frame stayed in the triggering points cell. The Hand 9 penalty left a positive total of 5. The Hand 14 right edge stayed continuous under the scrollbar tint. The player separators measured six pixels. |
| Reopen and finish | Reopening preserved the checkpoint. Playing the last card appended row 24 once and the history showed all four final totals. |

[Compact Romanian receipt with PNG and XML identities](evidence/four-seat-native-history-ro-0.35.2.json)

<a id="four-seat-standard-history-matrix"></a>

### Four-seat language and series matrix at standard text size

The signed Whist 0.35.2 APK ran on Android API 28 in portrait at 1080×1920, 440 dpi and 100% text size.

| Language | ±5 series | ±10 series |
| --- | --- | --- |
| EN (B and P) | [EN ±5](#four-seat-current-native-history) | [EN ±10](evidence/four-seat-native-history-matrix-0.35.2.json) |
| RO (L and P) | [RO ±5](evidence/four-seat-native-history-matrix-0.35.2.json) | [RO ±10](#four-seat-romanian-native-history) |

- The two new runs verified bids and totals for 104 seat cell groups in 14 synchronized PNG and XML pairs.
- Hand 9 kept all four frame sides and the visible strike on the missed zero. The cumulative total stayed positive after the penalty, at 10 in RO ±5 and 5 in EN ±10.
- Both runs preserved the 23 recorded hands on reopening and appended Hand 24 once.
