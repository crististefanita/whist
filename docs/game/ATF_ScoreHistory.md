# Score history model

## Overview

An entry records each seat’s bid, tricks won and balance after a completed hand. Android and Web project the same history into rows for the entire schedule, including values that a legacy save could not supply.

## Data flow

```mermaid
flowchart LR
    END[Completed hand] -->|scores| SCORE[Score rules and series]
    SCORE -->|appends| HISTORY[ScoreHistory]
    HISTORY -->|saves| STORE[Checkpoint JSON]
    STORE -->|restores known values| HISTORY
    HISTORY -->|projects through| COLUMN[ScoreHistoryTable]
    COLUMN -->|renders| NATIVE[Android view]
    COLUMN -->|renders| WEB[Web grid]
```

<details>
<summary><strong>Legend — score and presentation</strong></summary>

- The engine calculates the score once when the hand closes.
- The ledger associates values with seats. Both renderers order rows by scheduled hand.
- The projection supplies the bid, hand delta, total, outcome and series marker. Each adapter owns its visible and accessible rendering.

</details>

## Invariants

| Contract | Rule |
|---|---|
| Points and total | Keep the difference between the new and previous balance as hand points, including any series adjustment. Display the cumulative total after that row’s hand in column `P`. |
| Playing for zero | The eligible final result and ranking convert exactly 0 to 500. The final history cell keeps the recorded balance. Android names converted players in its legend. |
| Bid and tricks | Match bids to seats regardless of action order. Tricks won are integers within the hand size and sum across seats to that size when all values are known. |
| Outcome | Compare bid with tricks won to determine success, miss or unknown. A bid of zero remains a known number. |
| Closure and limits | Append one entry per completed hand. Reject invalid seats and history beyond the schedule. The last balance reconciles with the players’ state and session phase. |
| Restore and new game | Preserve the known opening balance and any known bid and trick suffixes. A new fully recorded hand extends history without filling unknown older values. A new game starts a separate ledger. |

## Compatibility and UI

| Owner | Responsibility |
|---|---|
| [ScoreHistory](../../whist-lab-app/game-core/src/main/java/ro/whistlab/core/session/ScoreHistory.java) and [GameSessionStore](../../whist-lab-app/app/src/main/java/ro/whistlab/app/persistence/GameSessionStore.java) | Preserve the unknown prefix through save and restore. The known trick suffix is independent of the known bid suffix. A migration can recover the latest completed hand’s tricks from the saved player state where available. |
| [ScoreHistoryTable](../../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/score/ScoreHistoryTable.java) | Classify rows as earlier, recorded, current or future. The last earlier row retains the known opening balance. An in-progress hand can show known bids, and unawarded points remain unknown. |
| [Android history view](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryView.java) | Show card count, then separate bid and total columns per seat. Localized accessible descriptions include chronological hand identity, hand points and total. History remains available after the match. |
| [Web score projection](../../atf-ui-browser/whist/src/main/java/ro/whistlab/browser/WhistScores.java) and [DOM grid](../../atf-ui-browser/src/main/web/records.mjs) | Consume the same row order and cell values. Render player column groups and transfer the projected descriptions and markers to the HTML cells. |

- A diagonal red stroke marks a missed bid; an unknown outcome keeps the unmarked value and its own accessible description.
- A rectangle belongs only in the affected seat’s `P` cell on the hand that pays the series. In Romanian modes with series enabled, the recorded hand delta must differ from ordinary scoring by exactly the configured bonus or penalty. One-card, unfinished and unknown hands do not earn a rectangle.
- Five consecutive eligible successes pay a bonus; five consecutive eligible misses pay a penalty. A penalty uses a red outline, including when the displayed total stays positive. The description conveys the signed adjustment, including legacy asymmetric values.

## Verification of mechanism

### Adaptation to the window

| Responsibility | Android mechanism |
|---|---|
| Usable viewport | [HistoryDialogWindow](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/HistoryDialogWindow.java) follows the area inside system bars with capped margins. The size observer is removed when the dialog closes. |
| Width and alignment | [Grid](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryGridMetrics.java) expands columns to the usable width. Bid and total widths are rounded once, and their sum aligns each player heading with the rows. Vertical dividers separate players. Measurement includes padding and the displayed totals, including zero and minus signs. |
| Height and scrolling | [HistoryViewport](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/HistoryViewport.java) subtracts the measured headings and wrapped legend from the usable height. The legend stays outside horizontal scroll. Headers and rows move together horizontally. If a row cannot fit, [the scroll container](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/HistoryContentScroll.java) exposes the full dialog vertically and can return to fixed headers after resizing. |
| Readable marks | [Typography](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/HistoryTypography.java) keeps scalable text. Preserve full names and digits with measured minima and horizontal scrolling. [Bid strike](../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/layout/BidStrikeGeometry.java) preserves stroke thickness independently of text or series. The series frame measures width and height around the complete number and stays inside its cell. |

<a id="score-history-verification"></a>

### Graphical components and samples

| Evidence | What it checks |
|---|---|
| Controlled scores and checkpoints | [Series component](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistorySeriesComponentTest.java) uses an independent oracle for totals and series and restores bidding, play and score states. [Archive replay](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ArchivedScoreHistoryReplayTest.java) is opt-in and checks bid, delta and total after restoring the identified external input. |
| Full values and markers | [Column measurements](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryMeasureComponentTest.java) use the displayed totals, including the last row and seat. [Frame geometry](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/award/SeriesPointsFrameComponentTest.java) checks fractional density, long numbers and enlarged text. [JVM raster](../../whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryCumulativeComponentTest.java) checks 3–6 seats in RO/EN, unknown values and differences confined to the marked `P` cells, including a penalty with a positive total. |
| Resize and restoration | [Adaptive grid](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryGridMetricsComponentTest.java) verifies width, minima and rounding. [Responsive raster](../../whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryResponsiveRasterComponentTest.java) confines bid-strike changes to missed bids. [Recovery raster](../../whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryRecoveryRasterComponentTest.java) compares the history before and after checkpoint restore, including the last eligible series hand. A final one-card hand keeps the earlier award without adding one on the final row. |
| Web adapter | [Menu and history checks](../../atf-ui-browser/tests/menu-history.test.mjs) cover measured history layout and all-or-nothing application of appearance values. These checks cover the Web contract independently of the installed APK. |
| Retained Android result | APK 0.27.0 passed one history/resume invocation with RO/EN headings on API 28 at `1080x1920@440`. Its Extent report has five inline PNGs, two at checkpoints. [Original receipt](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/reports/e2e/history-release-sanity/execution.json) · [Extent](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/reports/e2e/history-release-sanity/report.html) |
| Legacy Android history | The installed APK resumed a version 2 checkpoint. The score history retained the unknown prefix, the recoverable outcomes and the original totals. [Legacy history receipt](../../artifacts/qualification/android-legacy-history/README.md) |
| Complete native history and resumption | On the signed Android APK, all 24 hands were available across four seats. A second process restored the active hand and running scores from the app checkpoint before the final card was played. [Full history qualification](../../artifacts/qualification/android-full-history-resume/README.md) |
| Four seats on Whist 0.35.2 | At standard text size, the installed APK preserved first and final bids and totals, zero bid outcomes and six-pixel dividers in both languages and both series configurations. Each reopened checkpoint settled the last hand once. [Native history matrix](../../artifacts/qualification/android-full-history-resume/README.md#four-seat-standard-history-matrix) |
| Native bid and series marks | Signed Whist APKs reopened Hand 10 at five seats and Hand 11 at six seats in English and Romanian at standard text size. Missed zero bids kept their strike, fulfilled zeros stayed clear, and each series outline stayed on the assigned `P` cell. [Five seats in EN](../../artifacts/qualification/android-full-history-resume/README.md#five-seat-native-history-marks) · [Six seats in EN](../../artifacts/qualification/android-full-history-resume/README.md#six-seat-native-history-marks) · [Both capacities in RO](../../artifacts/qualification/android-full-history-resume/README.md#romanian-standard-history-marks) |
| Paired Android and Chrome history | The signed APK and Android Chrome reopened the same adjusted score history in Romanian and English. Row 9 kept all four signed series marks, with the adjacent rows clear. [Paired history evidence](../../artifacts/qualification/web-paired-play-history/README.md) |
| Compact Android and Chrome history | Touch reached hand 24 and exposed the last total in Chrome. The value matched the signed APK and game oracle in EN and RO. [Compact history evidence](../../artifacts/qualification/web-compact-android/README.md) |
| Archived Web observation | The public Web dossier preserves the browser observations from its original publication. The later paired history check has its own receipt. [Web dossier](../../artifacts/WEB/README.md) |

[Engine](../../whist-lab-app/game-core/README.md) · [Persistence and interface](../../whist-lab-app/app/src/main/java/ro/whistlab/app/README.md)
