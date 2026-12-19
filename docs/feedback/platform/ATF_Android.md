# Match history and interface qualification

## Overview

Qualify history and interface changes on the installed APK with a declared setup and purpose. [Android testing](../../testing/ATF_Android.md) · [Display contract](../../testing/reporting/ATF_Display.md)

## Native acceptance of proportions and order

**Compact profile, 0.34.0.** The full card is visible at the first manual turn with five seats, EN/RO and 130% text. [Android receipt](../../../artifacts/0.34.0/reports/diagnostics/and-02/receipt.json)

- **AND-02 TEST candidate.** On the compact profile at five seats, seat bounds stayed fixed from bidding to play in EN and RO at 100% and 130% text. PNG and XML confirm the human turn with manual play locked. The EN 100% evidence also covers the ten-card Down & Up hand. Simultaneous visibility of the full card and AutoGame control at enlarged text stays open. [Candidate evidence](../../../release/and-02/README.md#five-seat-localized-autogame)
- **AND-02 baseline.** On API 28 at 1080×2448 px, 440 dpi and 130% text, both five-seat runs showed all five trick faces without a badge at collection or score. Stable EN samples showed the badge follow the active turn. All eight compact combinations at 130% text moved the seats up from bidding to the first manual turn by 144–148 px in EN and 212–216 px in RO. [Native evidence](../../../release/and-02/README.md)
- At three seats on the tall profile in EN, the sampled hierarchy followed the active turn at fixed seats. One PNG still showed the previous badge while the surrounding hierarchy marked the new actor. Visual synchronization in that transition remains open.
- At six seats on the tall profile in EN, the last manual actor had the sole badge. The completed trick showed six faces, and the badge was absent on the complete trick and score. Earlier actor transitions still need qualification.
- At five seats on the compact profile at 130% text, the sampled AutoGame collections in EN and RO showed all five faces without a badge. Both scores had no badge. These results describe the published 0.34.0 release.

The display profiles guide holds geometry and text. The common interface registry holds the extraction of reusable components. [Profiles](../../testing/reporting/ATF_Display.md#profiles-and-field-of-qualification) · [Common interface](ATF_CardUi_Extraction.md)

| Priority | Remaining qualification | Closure criterion |
|---|---|---|
| P1 | Tall-profile actor changes | Recheck the three-seat badge transition, verify six-seat actor changes and complete the remaining RO observations. Keep the qualified five-seat EN and RO trick evidence. |
| P1 | AutoGame actor and seat matrix | At 3–6 seats, in RO/EN and on the compact profile including enlarged text, only the current actor has a badge during bidding or play. AutoGame keeps the badge on the human seat while playing for it and locks manual controls. Collection and score have no actor badge. Seats stay fixed across phases and the card face and lift stay visible. |

Components verify projection and geometry. To close the remaining native rows, keep the APK hash, original capture and hierarchy XML for the focused scenario on each profile. The remaining AutoGame actor samples and enlarged-text combinations stay open.

- **Compact profile, 0.32.3.** All eight seat-position and return-to-control cases passed at 130% text. At five seats in EN, the private card had 142×113 px of accessible bounds in the first viewport. Full-face visibility has its own criterion. [Android receipt](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json)
- **Tall profile, 0.33.0.** At 1080×2448, 440 dpi and 130% text, all thirteen indices and the full last face fit on entry, in bidding and play, in RO and EN. A legal tap leaves twelve cards. [Android receipt](https://github.com/crististefanita/whist/blob/691c6b67253900c8509dd6133689638a104d5b8f/artifacts/0.33.0/reports/diagnostics/native-android/receipt.json)

## The compatibility of history

### P1 - Native qualification of the two-column history

The native prefix confirms a complete row and the resumption in Romanian and English. The matrix below follows the rest of the population and the raster markings. The components qualify for projection, persistence and geometry.

| Surface | Closure criterion |
|---|---|
| Two columns | Show each player's bid and cumulative score after each hand. `P` includes zero and negative values. Check the first and last hand and every seat, in RO/EN at normal and enlarged text on an APK with this contract. |
| Streak rectangle | Draw a regular outline after five eligible successes and red after five eligible failures, even with a positive total. The ±5/±10 award appears only in the `P` cell of the triggering hand. All other cells remain clear. |
| Rendering | On the APK that contains the marking, capture all four sides, legible digits and sign, clearance to the outline and any overlaps, including at enlarged text. Keep the original raster as the evidence for appearance. |
| Missed-contract slash | Show a legible slash on missed bids, including zero and enlarged text. Compare its Android pixels with a fulfilled contract and verify that the digit remains readable. |
| Integrity | Browsing history and resuming keep all rows and totals, with marks on the correct hand and seat. |
| Separators | Target 2.1 dp, with one rounding to device pixels. Align boundaries between headings and body. The component raster establishes JVM geometry and color. The installed APK establishes Android fonts and pixels. |

Check known bid and trick suffixes and the unknown prefix after a legacy import against the [history model](../../game/ATF_ScoreHistory.md).

| Priority | Remaining requirement | Closure criterion |
|---|---|---|
| P2 | Native acceptance of a legacy history import | Resume with totals and the unknown prefix intact. Mark only known outcomes. Check the seat, hand, bid, tricks, points and total together. |

## Persistence and coordination

[Commands and persistence](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/README.md#commands-persistence-and-errors) have component ports for rejection, checkpoints, rankings and continuation. Rendering does not record results; native storage recovery and device cost require separate qualification.

| Priority | Gap and source | Verification level and closure criterion |
|---|---|---|
| P2 | Synchronous checkpoint latency is not qualified on-device; component ordering does not establish responsiveness. | Identify environment and state; measure writing separately from AI computation and rendering. Preserve ordering and original errors before moving I/O between executors. |

## Qualification of visual changes

| Priority | Surface | Required check prior to acceptance |
|---|---|---|
| P2 | Trick collection at 3–6 seats | Verify bounds and clipping on the identified APK. Cancelling restores transforms and the last trick finishes before score. |
| P2 | Collection interruption | Check pause/resume, menus and overlapping dialogs, successive resizes, configuration changes, detachment and disabled animations. Only the latest geometry receives a scene. Stale callbacks leave abandoned routes untouched and preserve suspended time. Check pixels and fluidity on Android in the portrait configuration declared by the manifest. |
| P1 | Table, card and trump | Declare profiles and check enlarged text, actual intersections and logical coordinates mapped to the original raster. |
| P1 | History and resume | Access every settled hand and seat while preserving the score and current hand. |
| P1 | Accessibility and localization | Verify assistive traversal order, labels for unknown/negative values and the first and last scrollable item in both languages. Check the full dialog title and the first and last column names before and after scrolling at enlarged text. Check the legend separately. |
| P2 | Configured name and turn badge | Verify maximum-length names at every seat with the badge active. Require legible identity and a defined abbreviation rule with access to the full name. |

- **Action region.** Components verify the measured band above the frame at enlarged text. E2E uses the same decoder for bidding and play. On Android, verify glyphs, wrapping and full RO/EN action labels above every active seat, including after a turn change or resume.
- **History.** Check the first and last column after scrolling, card ranks and continuous player separators.

A change of geometry or style is linked to the sources and APK inspected. The device qualification and component audit are separate records, kept externally.

- **Shared trump.** Compare complete frames at the same density and text scale for a turned card, a suit and no trump. Check both regions and accessible identity, with the no-trump state in its existing region.
- **Button label.** Check the full RO/EN label in normal and enlarged text. The inset outline is distinct from the touch target. [Display contract](../../testing/reporting/ATF_Display.md)

## Native acceptance on Android 17

**AND-03 · P1 · 89/100.** Qualify the actual window, resume and memory behavior on an identified API 37 device. Exercise gesture and three-button navigation, cutouts, keyboard and several hands. Capture the APK hash, memory use and process exit reason. [Android delivery contract](../../platform/ATF_AndroidDelivery.md)

The [debug replay export](../../../whist-lab-app/app/src/debug/java/ro/whistlab/app/fixtures/OriginalMatchReplay.java) replaces its observation atomically through the Android file API available at minSdk 24. Predictive Back for target API 36+ remains part of native acceptance.

## Adapter memory

The memory limit of the adapter remains distinct from the geometry of the interface.

| Priority | Gap and source | Verification level and closure criterion |
|---|---|---|
| P2 | [CommandProcess](../../../atf-test-android/src/main/java/atf/android/process/CommandProcess.java) reads each stream in full and has no separate limits for text and binary output. | Components exercise each output budget and require a clear failure on overflow, bounded memory and rejection of incomplete PNGs before publication. Preserve the timeout and original cause. |

## Cost of acceptance on device

- Measure lease waiting, profile preparation, ADB commands, scenario execution and restoration separately. Check the foreground window before attributing an interruption to another game.
- Check the original capture at each retained Extent checkpoint before handoff. Resume flows that lack accepted evidence for the same APK, snapshot and profile. [Resumption criteria](../../testing/execution/ATF_QualificationExecution.md#work-profiles-for-resumption)

## AND-02 · A 17-card hand on a compact screen

At the first manual turn, check the full face before any gesture. Compare the same card after a vertical swipe. Redrawing the same hand preserves the table’s vertical scroll position.

- The 0.34.0 three-seat scenario reached all 17 cards by scrolling on both portrait profiles, `720x1280@360` and `1080x1920@440`. [Signed scenario](../../../artifacts/0.34.0/reports/e2e/responsive-ui-sanity/execution.json)
- For the remaining tall actor samples and compact AutoGame checks, keep paired captures across actor changes. [Display contract](../../testing/reporting/ATF_Display.md)

## Android adapter qualification

- **Concurrency.** Qualify concurrent use of the Android adapter at the consumer. [Test ownership](../../testing/ATF_Android.md#test-areas)
- **Disposable profile.** Controlled components verify interruption and identity. Native acceptance still needs an owned disposable profile to become ready and recover on the signed APK. [Recovery contract](../../testing/execution/ATF_QualificationExecution.md#disposable-user-recovery)

<a id="display-launcher-staging"></a>

## Display launcher staging

**Closed.** The standard [Display launcher](../../../scripts/run-whist-responsive-sanity.ps1) staged `card-table-names` and compiled the shared `PlayerNames` class. It passed 178 cases from `main` and 163 from `main_RO`. Each offline run produced JUnit results and one Extent report, read 26 third-party JARs directly from the shared cache and wrote no private copies of those JARs.

`WORKING_STATE.json` records the successful JVM component run and identifies the report. [Display execution contract](../../testing/components/ATF_DisplayComponents.md)
