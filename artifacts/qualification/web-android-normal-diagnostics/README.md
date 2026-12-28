# APK and Chrome diagnostics on standard Android

## Overview

The retained signed APK and Chrome 101 observations came from one Android API 28 device in standard portrait with default text scale. The reconciled evidence covers the same final-card checkpoint in English and Romanian. The current attempt at an eight-card checkpoint stopped during disposable-user setup.

## Evidence

| Observation | Result in both languages |
| --- | --- |
| Last card | Both clients admitted the same checkpoint and played the legal ace of clubs. |
| Collection | The captures retain all four moving faces. The report records APK bounds in dp and Chrome DOM bounds in CSS pixels. |
| Score | Both clients settled the same trick and final totals. |

The repaired PowerShell publisher read the Reporting version from the project POM and produced Extent with all 12 original captures inline. The eight-card pair and Home and Setup geometry remain in the WEB-16 register.

- [Qualification receipt](evidence/qualification.json)
- [Recorded APK and Chrome procedure](../../../docs/platform/ATF_BrowserPresentation.md#paired-device-evidence)

## Paired score sheet and history

One Android API 28 device, portrait 1080 × 1920 at 440 dpi, default text scale. The signed Whist 0.35.2 APK and Chrome 101 use the same legal checkpoint at four seats in EN and RO.

```mermaid
flowchart LR
    A["Hand 24 · final legal card"] --> B["Signed Whist APK"]
    A --> C["Chrome 101 · Whist Web"]
    B --> D["Score sheet → score history"]
    C --> D
```

| Surface | Agreement in EN and RO |
| --- | --- |
| Score sheet | All five columns fit. Each player’s bid, tricks, hand points and total match the oracle. |
| Score history | Both histories contain 24 hands. The APK shows the final row. Chrome reports the same bids and totals in the DOM. |

In Chrome, the final row was at 591–619 CSS px and Close at 684–724 CSS px in a 571 CSS px viewport. No ancestor offered vertical scrolling. Escape returned to the score sheet in both languages and preserved the final checkpoint.

With the viewport fix, touch scrolling reached hand 24 and Close returned to the same score in EN and RO. Chrome 101 used the measured frame height to keep the reader inside the viewport. [Touch retest](evidence/score-history-chrome101-fix.json)

The PNG and XML captures are bracketed by stable game or render observations. Chrome used the local JVM with the shared JAR through the ADB route. The receipt pins the inputs, builds and capture hashes. [Score and history receipt](evidence/score-history.json)
