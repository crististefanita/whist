# Trick collection interruptions on Android

## Overview

Detaching the current Whist table suspends the completed-trick interval and drops its pending callbacks. The replacement table resumes the interval on its first draw.

## Evidence

The controlled five-seat cases detach before the first draw and after 400 ms of the 1,500 ms visible interval. A duplicate detach and a simultaneous configuration refresh queue one replacement. Late callbacks from the old table leave the session and the replacement intact.

- The full offline Gradle Display suite reconciled 112 passing JUnit cases with one audit HTML. A control that kept listener cleanup and removed only the refresh notification failed at the detach assertion.
- On the Android API 28 portrait emulator, an instrumented removal of the actual table before pre-draw preserved the 1,500 ms interval with system animations enabled and disabled. Only the replacement started the collection, and the score screen released the collection listeners.
- System overlays and a blank frame limited the original detachment captures to diagnostics. [Android feedback](../../../docs/feedback/ATF_Android.md#qualification-of-visual-changes) tracks the remaining raster checks and the follow-up on measured frame gaps.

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

Measured on the signed Whist 0.35.2 APK with four seats, standard portrait and animations enabled on the Android API 28 emulator.

| Metric | Observation |
| --- | ---: |
| Display | 60 Hz |
| Matched moving frames | 4/4 |
| Render duration (p50 / p95 / max) | 589.174 / 832.839 / 832.839 ms |
| Longest gap between matched VSync times | 300.953 ms |
| Undelivered metric callbacks | 0 |

- A score transition settled the same legal hand once. The PNG and accessibility XML captures bracket the animation.
- [Android window frame metrics](https://developer.android.com/reference/android/view/FrameMetrics) match pre-draw movement by actual VSync. The longest observed VSync gap was over one nominal display interval. The feedback tracks whether those gaps recur.
- [Native frame-pacing receipt](evidence/native-collection-frame-pacing.json)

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
