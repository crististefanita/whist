# Match history and interface qualification

## Overview

Qualify history and interface changes on the installed APK with a declared setup and purpose. [Android testing](../../testing/ATF_Android.md) · [Display contract](../../testing/reporting/ATF_Display.md)

## Native acceptance of proportions and order

**AND-02 · Deferred.** The five-seat checks verified fixed seats and locked manual play during AutoGame. The dossier tracks the remaining compact combinations, enlarged-text visibility and tall-profile actor transitions. [Dossier and evidence](../../../release/and-02/README.md)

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

## Android adapter qualification

- **Concurrency.** Qualify concurrent use of the Android adapter at the consumer. [Test ownership](../../testing/ATF_Android.md#test-areas)
- **Disposable profile.** Controlled components verify interruption and identity. Native acceptance still needs an owned disposable profile to become ready and recover on the signed APK. [Recovery contract](../../testing/execution/ATF_QualificationExecution.md#disposable-user-recovery)
