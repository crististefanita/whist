# APK and Chrome diagnostics on standard Android

## Overview

The retained signed APK and Chrome 101 observations came from one Android API 28 device in standard portrait with default text scale. The reconciled evidence covers the same final-card checkpoint in English and Romanian. The [eight-card retest](../web-eight-card-android/README.md#eight-card-0352-retest) records the current signed APK and Chrome pair.

## Evidence

| Observation | Result in both languages |
| --- | --- |
| Last card | Both clients admitted the same checkpoint and played the legal ace of clubs. |
| Collection | The captures retain all four moving faces. The report records APK bounds in dp and Chrome DOM bounds in CSS pixels. |
| Score | Both clients settled the same trick and final totals. |

The repaired PowerShell publisher read the Reporting version from the project POM and produced Extent with all 12 original captures inline. Home and Setup geometry for the current builds remains in the WEB-16 register.

- [Qualification receipt](evidence/qualification.json)
- [Recorded APK and Chrome procedure](../../../docs/platform/ATF_BrowserPresentation.md#paired-device-evidence)

## Paired score sheet and history

One Android API 28 device, portrait 1080 × 1920 at 440 dpi, default text scale. The signed Whist 0.35.2 APK and Chrome 101 use the same legal checkpoint at four seats in EN and RO.

```mermaid
flowchart LR
    A["Hand 24 · final legal card"] -->|feeds| B["Signed Whist APK"]
    A -->|feeds| C["Chrome 101 · Whist Web"]
    B -->|renders| D["Score sheet and history"]
    C -->|renders| D
```

<details>
<summary><strong>Legend for inputs and checks</strong></summary>

- The checkpoint fixes the legal last card and the scoring inputs in both clients.
- The APK and Chrome render their own views. PNG and XML captures preserve the same score and history in each client.
- Chrome uses the local JVM with the shared JAR through ADB.

</details>

| Surface | Agreement in EN and RO |
| --- | --- |
| Score sheet | All five columns fit. Each player’s bid, tricks, hand points and total match the oracle. |
| Score history | Both histories contain 24 hands. The APK shows the final row. Chrome reports the same bids and totals in the DOM. |
| Chrome 101 before the fix | The final row was at 591–619 CSS px and Close was at 684–724 CSS px in a 571 CSS px viewport. No container offered vertical scrolling. Escape preserved the score. [Reference receipt](evidence/score-history.json) |
| Chrome 101 after the fix | The measured frame height kept the reader inside the viewport. Touch scrolling reached hand 24 and Close returned to the same score. [Touch retest](evidence/score-history-chrome101-fix.json) |
