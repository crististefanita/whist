# Trick collection interruptions on Android

## Overview

Detaching the current Whist table suspends the completed-trick interval and drops its pending callbacks. The replacement table resumes the interval on its first draw.

## Evidence

The controlled five-seat cases detach before the first draw and after 400 ms of the 1,500 ms visible interval. A duplicate detach and a simultaneous configuration refresh queue one replacement. Late callbacks from the old table leave the session and the replacement intact.

- The full offline Gradle Display suite reconciled 112 passing JUnit cases with one audit HTML. A control that kept listener cleanup and removed only the refresh notification failed at the detach assertion.
- On the Android API 28 portrait emulator, an instrumented removal of the actual table before pre-draw preserved the 1,500 ms interval with system animations enabled and disabled. Only the replacement started the collection, and the score screen released the collection listeners.
- System overlays and a blank frame limited the original detachment captures to diagnostics. [Android feedback](../../../docs/feedback/ATF_Platform.md#qualification-of-visual-changes) tracks open criteria. The [native portrait configuration evidence](#native-portrait-configuration) documents the display change.

- [Qualification receipt](evidence/qualification.json)
- [Display component contract](../../../docs/testing/components/ATF_DisplayComponents.md)

<a id="native-table-replacement"></a>

## Native replacement after detachment

The signed Whist 0.35.2 APK was tested at four seats in standard portrait on Android API 28. The probe detached the active table with the four played cards visible.

```mermaid
flowchart LR
    OLD["Four played cards"] -->|detaches| WAIT["842 ms held"]
    WAIT -->|first draw| NEW["Replacement table"]
    NEW -->|settles once| SCORE["Final score"]
```

<details>
<summary><strong>Legend — replacement evidence</strong></summary>

- The old table released its draw binding and animation. One replacement resumed the same checkpoint and the same remaining interval.
- The original window PNGs before detachment and after replacement are byte-identical. The fixture reached the score screen once.

</details>

[Native replacement receipt](evidence/native-table-replacement.json)

<a id="native-overlapping-dialogs"></a>

## Overlapping score dialogs during collection

The signed Whist 0.35.2 APK was tested at four seats in standard portrait on Android API 28. The probe opened the current score and then score history while the completed trick was visible.

```mermaid
flowchart LR
    TABLE["Four visible cards"] -->|opens scores| LIVE["Current scores"]
    LIVE -->|opens history| STACK["Two open dialogs"]
    STACK -->|closes history| LIVE
    LIVE -->|closes scores| RESUME["Same four cards"]
    RESUME -->|remaining interval elapses| SCORE["Final score"]
```

<details>
<summary><strong>Legend — dialog and table evidence</strong></summary>

- The remaining visible interval stayed frozen beyond the full 1,500 ms collection window. Closing history left the score dialog open and the interval paused.
- Closing the score dialog resumed the same four cards with the exact remaining time. The checkpoint matched the score oracle and settled once.
- Original Android PNGs show the table and both dialogs. Active accessibility XML binds each dialog capture to its window.

</details>

[Native overlapping-dialog receipt](evidence/native-overlapping-dialogs.json)

<a id="native-collection-frame-pacing"></a>

## Frame pacing during native collection

All trials used the signed Whist 0.35.2 APK on the same 60 Hz Android API 28 emulator, with four seats, English labels, standard portrait, 100% font scale and animations enabled. Each repeat used an independent disposable user.

| Sample | Matched moving frames | Render duration (p50 / p95 / max) | Longest VSync gap |
| --- | ---: | ---: | ---: |
| Baseline sample | 4/4 | 589.174 / 832.839 / 832.839 ms | 300.953 ms |
| Trial 1 | 4/4 | 583.626 / 814.668 / 814.668 ms | 298.393 ms |
| Trial 2 | 4/4 | 483.545 / 741.751 / 741.751 ms | 240.376 ms |
| Trial 3 | 4/4 | 641.871 / 900.769 / 900.769 ms | 341.643 ms |

- VSync gaps exceeded two nominal display intervals in 3/3 repeats. In 1/3 repeats, the longest gap reached at least the baseline maximum of 300.953 ms.
- Window FrameMetrics delivered all matching metric callbacks. Original PNG and accessibility XML captures bracket each trial, and each trial settled the same legal hand once.
- [Android window frame metrics](https://developer.android.com/reference/android/view/FrameMetrics) match movement to actual VSync. These values describe this emulator sample. The [portrait configuration qualification](#native-portrait-configuration) records the display size change.

[Baseline receipt](evidence/native-collection-frame-pacing.json) · [Repeat-trial receipt](evidence/native-collection-frame-pacing-repeat.json)

<a id="native-portrait-configuration"></a>

## Portrait configuration changes

On the signed Whist 0.35.2 APK with four seats and English labels, Android API 28 changed the portrait display from 1080×1920 to 1080×1872 and back to 1080×1920. Density stayed at 440 dpi and font scale at 100%.

```mermaid
flowchart LR
    STANDARD["Four cards in portrait"] -->|real height change| SHORT["Same trick at 1080×1872"]
    SHORT -->|Android size reset| RESTORE["Identical card crops"]
    RESTORE -->|close current scores| SCORE["One score transition"]
```

<details>
<summary><strong>Legend — resize and collection</strong></summary>

- Android callbacks confirmed the height in dp 626 → 608 → 626. The current-score dialog preserved the same completed trick and 1185 ms of its visible interval.
- PixelCopy and accessibility XML cover all three states. After restoring the standard size, the four card crops matched and the window PNG was byte-identical. Closing the score dialog led to one settlement.

</details>

[Native portrait configuration receipt](evidence/native-collection-portrait-configuration.json)

<a id="native-home-resume"></a>

## Home and return during collection

The signed Whist 0.35.1 Test APK completed a legal four-seat trick with English labels at the standard portrait profile on Android API 28. The probe opened Home while the four cards were visible and returned to the same game.

```mermaid
flowchart LR
    TABLE["Four cards on the table"] -->|opens Home| LAUNCHER["Whist in background"]
    LAUNCHER -->|returns to Whist| RESUME["Same four played cards"]
    RESUME -->|settles once| NEXT["Final score"]
```

<details>
<summary><strong>Legend — captured states</strong></summary>

- The window PNGs before Home and after return are byte-identical. Their state observations match the four visible cards.
- The visible interval stayed suspended in the background. After return, a single transition displayed the scores expected by the fixture.

</details>

[Native Home and return receipt](evidence/native-home-resume.json)
