# Android and Web feedback

## Overview

Acceptance criteria for the installed APK and Whist Web on representative display profiles at the default text size. [Feedback index](README.md) · [Platform guides](../platform/README.md)

<a id="android-native-qualification"></a>

## Android native qualification

[Android tests](../testing/ATF_Android.md) · [Display contract](../testing/reporting/ATF_Display.md)

### Score history

Extend the [retained history samples](../game/ATF_ScoreHistory.md#verification-of-mechanism) to the remaining seat counts.

- Compare the first and last bids and totals, including zero and negative totals. Check missed and fulfilled zero bids and verify the corresponding marks after reopening.
- Check the four sides of bonus and penalty outlines, including a penalty with a positive total. Match each outline to its points cell and keep the digits and sign clear.
- Verify divider alignment from the headings through all rows against the [display contract](../testing/reporting/ATF_Display.md#header-and-score-displays). Round to device pixels once.

### Qualification of visual changes

| Surface | Open check |
|---|---|
| Table, cards and trump | Compare real intersections in the original APK raster with logical bounds on each selected profile. Keep the frames and accessible labels for a turned card, a suit and no trump. |
| Turn and controls | Verify complete EN and RO labels after a turn change or resume. Check that maximum-length configured names remain identifiable at each seat when the turn badge is active, with access to the full name. Check the inset outline and touch target separately. |
| History and accessibility | Verify traversal order, labels for unknown and negative values, and the first and last scrollable item. Check the full dialog title, both end columns and the legend. |

### Native acceptance on Android 17

**AND-03 · P1 · 89/100.** Qualify window geometry, resume and memory on an identified API 37 device. Exercise gesture and three-button navigation, predictive Back for target API 36+, cutouts, keyboard and several hands. Capture the APK hash, memory use and process exit reason. [Android delivery contract](../platform/ATF_AndroidDelivery.md)

<a id="shared-card-interface"></a>

## Shared card interface

- **UIX01 · UIX02.** Compare anchors, rounding and card readability on the remaining Whist APK and Web layouts. The desktop matrix covers the first four-card hand at three through six seats in EN and RO. [Desktop qualification](../../artifacts/qualification/whist-web-acceptance/README.md#standard-shared-card-layout) · [Legal card feedback](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-legal-card-feedback) · [Shared display checks](../testing/components/ATF_DisplayComponents.md)
- **Oh Hell hand.** The rebuilt signed local APK 0.38.0 shows the full card height in ten-card bidding on compact Android. The bid button stays reachable, and hand-only scrolling keeps all five seats and the table fixed. Requalify the published download when available. [Signed local qualification](../../artifacts/qualification/web-compact-android/README.md#signed-0380-oh-hell-bidding-fixed) · [Dense hand test coverage](../../artifacts/qualification/web-compact-android/README.md#dense-hand-test-coverage)
- **Thirteen-card hand.** At the first manual play turn on compact Android, the signed local APK shows all four seats and the full hand height. Horizontal hand scrolling reaches the complete 10♦ and returns to 2♠ with all four seats fixed. [Paired PNG and XML](../../artifacts/qualification/web-compact-android/README.md#thirteen-card-all-seats)
- **Seventeen cards at three seats.** A normal Descending game on the signed local APK displays all three seats and the full hand height on the first manual play turn. Horizontal hand scrolling reaches both ends and fully exposes the last card. [Paired PNG and XML](../../artifacts/qualification/web-compact-android/README.md#seventeen-card-three-seat-android)
- **Ten cards at five seats.** A normal Descending game on the signed local APK shows all five seats and the full hand height on the first manual play turn. Horizontal hand scrolling reaches both ends and fully exposes the last card. [Paired PNG and XML](../../artifacts/qualification/web-compact-android/README.md#ten-card-five-seat-android)
- **Three tricks at six seats.** The signed local APK 0.38.0 showed all seats and the opening hand on compact Android at default text size. After three legal plays and collections, the manual turn returned with five cards and a total of three tricks. [Paired PNG and XML](../../artifacts/qualification/web-compact-android/README.md#signed-0380-local-android)
- **Shared AutoGame control.** In Whist, check touch targets and spacing on the compact APK at the default text size in both languages. [Header contract](../../whist-lab-app/atf-card-table-ui/README.md#table-header) · [Desktop AutoGame target and menu pause](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-autogame-menu-pause)

[Library contract](../../whist-lab-app/atf-card-table-ui/README.md) · [Display matrix](../testing/components/ATF_DisplayComponents.md) · [Web package qualification](../../atf-ui-browser/README.md#package-for-adapters)

<a id="compact-bidding-controls"></a>

### UI-02 Compact bidding controls

**P1 · 95/100.** Restore a fixed bid grid on representative compact Android layouts at the default text size.

- APK 0.38.0 places the confirmation button beside the bid options and can keep the scrollable band for the largest hand on the schedule.
- Use the earlier compact grid as the size reference. Check every legal choice and the confirmation control by touch.
- Scroll the hand horizontally in both directions. Verify that bid controls, seats and the table stay fixed.

- Local compact Android QA passed for 6 seats / 8 cards. The index tracks the remaining acceptance. [Fixed grid evidence](../../artifacts/qualification/web-compact-android/README.md#native-fixed-compact-bid-grid)

[Native bid layout](../../whist-lab-app/app/src/main/java/ro/whistlab/app/table/GameTablePanel.java) · [Web bid viewport](../../atf-ui-browser/src/main/web/bid-viewport.mjs) · [Touch and hand evidence](../../artifacts/qualification/web-compact-android/README.md#signed-0380-oh-hell-bidding-fixed)

<a id="web-adapter-qualification"></a>

## Qualification of the Web Adapter

[Paired APK and Chrome procedure](../platform/ATF_BrowserPresentation.md#paired-device-evidence) · [Adapter documentation](../../atf-ui-browser/README.md) · [Shared display plan](../testing/ATF_TestingStrategy.md#ui-three-module-plan)

### Qualification on the same device

<a id="paired-evidence-for-web-07-on-api-28"></a>

| ID | Remaining sample | Closure criterion |
|---|---|---|
| WEB-07 | Four-seat Romanian 1–8–1 on the same API 28 Android device at the default text size in RO/EN. | Compare settings, Achievements, Play again and reopening in the APK and Chrome. Retain the original captures. |

[Retained desktop evidence](../../artifacts/qualification/web-navigation-reopen/README.md#desktop-enlarged-navigation) covers the same controls in EN and RO, including resuming from the saved checkpoint in a fresh document.

### WEB-16 Responsive game surface and menu typography

**P1 · 90/100.** Compare the actual APK and Chrome renderers from the same legal checkpoint. [Browser presentation](../platform/ATF_BrowserPresentation.md) · [Layout and transport verification](../platform/ATF_BrowserPresentation.md#layout-transport-and-wide-viewports)

[Standard score and history](../../artifacts/qualification/web-android-normal-diagnostics/README.md#paired-score-sheet-and-history) · [Eight-card retest](../../artifacts/qualification/web-eight-card-android/README.md#eight-card-0352-retest) · [Compact history and widget evidence](../../artifacts/qualification/web-compact-android/README.md#compact-widget-matrix)

- The signed 0.38.0 APK and Chrome confirmed the three-seat handoff in EN and RO on the same compact Android at default text size. [Paired Android evidence](../../artifacts/qualification/web-compact-android/README.md#compact-three-seat-0380)
- The desktop reference checks Cancel in the EN name editor and Close in RO Rankings. Both return to a working home menu with focus restored. [Desktop dismissal reference](../../artifacts/qualification/web-reader-paging/README.md#desktop-dismissal)
- The signed 0.38.0 APK and Chrome closed the EN name editor and RO Rankings by touch, then reopened both from the working home menu. [Paired Android dismissal evidence](../../artifacts/qualification/web-reader-paging/README.md#android-dismissal-0380)
- The normal desktop reference follows the turned trump, the full-deck hand without trump and the next turned card. [Desktop trump handoff](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-trump-handoff)
- The normal desktop audit leaves contrast open for the active Achievements paging outline, the settled score summary and the column headings. [Measurements in EN and RO](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-normal-contrast)
- The candidate APK keeps the header, hand details and trump visible before and after the played card at five and six seats in EN and RO. [Paired header qualification](../../artifacts/qualification/web-compact-android/README.md#compact-header-fix)
- At five seats, fresh APK and Chrome captures in EN and RO use the same compact Android session and legal checkpoint. [Five-seat qualification](../../artifacts/qualification/web-compact-android/README.md#compact-five-fresh)
- Earlier signed 0.36.0 retries stopped in Android framework services before the compact gameplay captures. [Signed retry receipt](../../artifacts/qualification/web-compact-android/evidence/signed-0360-compact-retry.json) · [Health after restart](../../artifacts/qualification/web-compact-android/evidence/signed-0360-post-restart-health.json) · [Latest health receipt](../../artifacts/qualification/web-compact-android/evidence/signed-0360-latest-health.json)
- [Signed 0.36.1 baseline and local repair](../../artifacts/qualification/web-compact-android/README.md#compact-home-0361) retain the original compact captures.
- Signed 0.37.0 and Chrome showed all six home actions and the dedication at 720 × 1280 and 440 dpi in EN and RO. Touch opened the rules reader in both clients. [Same-device qualification](../../artifacts/0.37.0/reports/diagnostics/web16-compact-home.json)

| Surface | Open check |
|---|---|
| Layout and text | Compare visible bounds, scroll ranges, heading and frame reserves, option typography and score values on the normal and compact profiles at the default text size. Keep a desktop reference for those surfaces. [Retained desktop score evidence](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-enlarged-score-roles) |
| Paging and paint | Check outlines and contrast. In the remaining handoffs, compare headers, trump, seat rows, painted labels, scroll position and deposited faces. |
| Paired evidence | In Extent, bind the original captures to the viewport, density, APK, Chrome and test artifact identities. A missing comparison or a widget error keeps acceptance open. |

[Parent index](README.md).
