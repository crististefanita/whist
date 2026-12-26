# Match history and interface qualification

## Overview

Qualify history and interface changes on the installed APK with a declared setup and purpose. [Android testing](../testing/ATF_Android.md) · [Display contract](../testing/reporting/ATF_Display.md)

## Native acceptance of proportions and order

**AND-02 · Deferred.** The five-seat checks verified fixed seats and locked manual play during AutoGame. The dossier tracks the remaining compact combinations, enlarged-text visibility and tall-profile actor transitions. [Archived dossier and evidence (EN)](https://github.com/crististefanita/whist/blob/24e33de5772b9ce221df4ead4a2f6346e7abfef7/artifacts/qualification/and-02/README.md) · [RO](https://github.com/crististefanita/whist/blob/3d14ea4f5818f0c4f64fea9b20923344ce944c1b/artifacts/qualification/and-02/README.md)

## The compatibility of history

### P1 - Native qualification of the two-column history

Use the [score history contract](../game/ATF_ScoreHistory.md#compatibility-and-ui) to set the expected values and markers. Qualify the following observations on the installed APK. [Retained history evidence](../game/ATF_ScoreHistory.md#verification-of-mechanism)

| Surface | Closure criterion |
|---|---|
| Two columns | Compare the bid and cumulative score for every seat in the first and last hands. Include zero and negative values in `P`, in RO/EN at normal and enlarged text. |
| Streak rectangle | Compare bonus and penalty outlines for ±5 and ±10, including a penalty with a positive total. Verify the marker appears only in the triggering `P` cell. |
| Rendering | Keep the original APK raster and check all four outline sides, legible digits and sign, and clearance without overlap, including at enlarged text. |
| Missed-contract slash | On the remaining profiles, compare missed and fulfilled bids, including zero. Check the visible stroke and digit in the original Android raster. |
| Marker integrity | On the remaining native profiles, reopen history and reconcile each visible mark against its hand and seat. |
| Separators | Compare Android pixels from the headings through the rows against the [display contract](../testing/reporting/ATF_Display.md#header-and-score-displays) for alignment and one rounding to device pixels. |

Native history at standard text size in English preserves missed and fulfilled zero bids and their row’s series marks after reopening. [Five seats](../../artifacts/qualification/android-full-history-resume/README.md#five-seat-native-history-marks) · [Six seats](../../artifacts/qualification/android-full-history-resume/README.md#six-seat-native-history-marks)

## Qualification of visual changes

| Priority | Surface | Required check prior to acceptance |
|---|---|---|
| P2 | Native collection interruptions | Verify pixels around pause/resume, overlapping dialogs, configuration changes and replacement after detachment on the installed portrait APK. Check frame pacing with animations enabled. |
| P1 | Table, card and trump | Declare profiles and check enlarged text, actual intersections and logical coordinates mapped to the original raster. |
| P1 | Accessibility and localization | Verify assistive traversal order, labels for unknown/negative values and the first and last scrollable item in both languages. Check the full dialog title and the first and last column names before and after scrolling at enlarged text. Check the legend separately. |
| P2 | Configured name and turn badge | Verify maximum-length names at every seat with the badge active. Require legible identity and a defined abbreviation rule with access to the full name. |

- **Action region.** Components verify the measured band above the frame at enlarged text. E2E uses the same decoder for bidding and play. On Android, verify glyphs, wrapping and full RO/EN action labels above every active seat, including after a turn change or resume.
- **History.** Check the first and last column after scrolling, card ranks and continuous player separators.

A change of geometry or style is linked to the sources and APK inspected. The device qualification and component audit are separate records, kept externally.

- **Shared trump.** Compare complete frames at the same density and text scale for a turned card, a suit and no trump. Check both regions and accessible identity, with the no-trump state in its existing region.
- **Button label.** Check the full RO/EN label in normal and enlarged text. The inset outline is distinct from the touch target. [Display contract](../testing/reporting/ATF_Display.md)

## Native acceptance on Android 17

**AND-03 · P1 · 89/100.** Qualify the actual window, resume and memory behavior on an identified API 37 device. Exercise gesture and three-button navigation, cutouts, keyboard and several hands. Capture the APK hash, memory use and process exit reason. [Android delivery contract](../platform/ATF_AndroidDelivery.md)

Verify predictive Back for target API 36+ on the identified device.
