# Whist on compact Android

## Overview

The signed Whist 0.35.2 APK and Chrome 101 used the same API 28 Android in portrait at 720 × 1280 and 360 dpi (320 dp), with default text scale. Both clients played the last legal card of the same four-seat checkpoint in EN and RO.

## Score and history

```mermaid
flowchart LR
    Play["Last legal card"] -->|settles| Score["Final score sheet"]
    Score -->|opens| History["History · hand 24"]
    History -->|returns| Score
```

<details>
<summary><strong>Legend for gestures and evidence</strong></summary>

- The oracle checks bids, tricks, hand points and totals on the final score sheet.
- A vertical touch gesture reaches hand 24. Close returns to the same checkpoint.
- The receipt records the compact viewport separately from the original capture dimensions.

</details>

- All five score columns fit. The final checkpoint and settlement count are unchanged after Close.
- The APK shows the final bids and totals on hand 24. They match the Chrome DOM.
- The last total extends beyond the visible portion of the Chrome table at the captured horizontal position. Verifying its visibility after horizontal touch scrolling remains open in both languages.
- [Compact receipt](evidence/compact-score-history.json) binds the APK, browser, JAR, synchronized PNG/XML and eight original images inline in Extent.
- [Normal-profile reference](../web-android-normal-diagnostics/README.md#paired-score-sheet-and-history) uses the same legal checkpoint.
- [Remaining Web acceptance](../../../docs/feedback/ATF_Platform.md#web-16-responsive-game-surface-and-menu-typography) owns the other widgets and profiles.
- The APK replays used disposable users distinct from the browser run on the same Android boot and System Server process. Each run restored the Owner and original display.
