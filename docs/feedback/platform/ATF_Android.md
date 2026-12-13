# Match history and interface qualification

## Overview

The engine owns match data. The Android app persists and presents it. Qualify interface changes on the installed APK with a declared setup and purpose.

## Native acceptance of proportions and order

The display profiles guide holds geometry and text. The common interface registry holds the extraction of reusable components. [Profiles](../../testing/reporting/ATF_Display.md#profiles-and-field-of-qualification) · [Common interface](ATF_CardUi_Extraction.md)

| Priority | Remaining qualification | Closure criterion |
|---|---|---|
| P1 | Display beyond the compact profile | On a tall profile with enlarged text, check 13 cards, a full five-seat trick and turn changes at 3, 5 and 6 seats. Names and card ranks stay readable. |
| P1 | AutoGame actor and seat matrix | At 3–6 seats, in RO/EN and on the compact profile including enlarged text, only the current actor has a badge during bidding or play. AutoGame keeps the badge on the human seat while playing for it and locks manual controls. Collection and score have no actor badge. Seats stay fixed across phases and the card face and lift stay visible. |

| Existing evidence | Scope |
|---|---|
| Archived compact sample | 13 cards and rank legibility, plus four-seat, one-card examples of manual and automatic play and the score screen. [Release catalog](../../../release/README.md) |
| Archived APK 0.27.0 | The three-seat Down & Up scenario passed on API 28 at `1080×1920@440`. It checks access to all 17 cards and unchanged seat frames from bidding to play. [Original receipt](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/reports/e2e/responsive-ui-sanity/execution.json) |

Components verify projection and geometry. To close the remaining native rows, keep the APK hash, original capture and hierarchy XML for the focused scenario on each profile. The fast AutoGame badge and enlarged-text matrix remain open.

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

[ScoreHistory](../../../whist-lab-app/game-core/src/main/java/ro/whistlab/core/session/ScoreHistory.java) retains known suffixes of bids and tricks. Total differences give the points for a hand. A missed contract compares the bid with tricks won.

| Priority | Remaining requirement | Closure criterion |
|---|---|---|
| P2 | Native acceptance of a legacy history import | Resume with totals and the unknown prefix intact. Mark only known outcomes. Check the seat, hand, bid, tricks, points and total together. |

Missing trick counts stay unknown through migration. [History model](../../game/ATF_ScoreHistory.md)

## Menu, Help and Configuration

[Rule components](../../testing/components/ATF_GradleComponents.md) connect RO/EN help to the engine. Checkpoint components verify enabled and disabled streak settings for both Romanian variants and both bonus values. The Android scenario keeps opening and reading help, the selection of the bonus and the resumption of the same game after restart.

For Achievements, the presentation component reopens the progress in simulated storage and verifies the first chapter and the localized condition of the target. The native session demonstrates the menu route, catalogue, detail and return.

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

- **Lint prerequisite:** remove inherited API-26 file operations from the API-24 debug replay fixture and qualify predictive-back handling for target API 36+. Do not waive these errors or claim a passing full Lint run; the checkpoint reader uses APIs available at the declared minimum.

Window protection and calculation of useful space are implemented; the acceptance on API 37 remains distinct from the components and verification on another Android system. The comparison between versions requires the identity of both APKs and the device.

| Priority | Remaining requirement | Closure criterion |
|---|---|---|
| P1 | API 37: window, resume and memory | On an identified device: navigation through gestures and three buttons, clipping, keyboard, restart and some hands; record memory, exit reason and APK hash without changing system boundaries. |

[Delivery contract](../../platform/ATF_AndroidDelivery.md) distinguishes insets with the IME from the measurement of the window without the IME and defines the restoration and diagnosis of memory. Components shall verify the model and the native criterion shall remain open until the callbacks and scenario are executed on the target system.

## Adapter memory

The memory limit of the adapter remains distinct from the geometry of the interface.

| Priority | Gap and source | Verification level and closure criterion |
|---|---|---|
| P2 | [CommandProcess](../../../atf-test-android/src/main/java/atf/android/process/CommandProcess.java) reads each stream in full and has no separate limits for text and binary output. | Components exercise each output budget and require a clear failure on overflow, bounded memory and rejection of incomplete PNGs before publication. Preserve the timeout and original cause. |

## Owning contracts

- [Profiling, history, leaderboards and series scenarios](../../testing/ATF_Android.md#profile-history-leaderboards-and-series) has automated mechanisms and preconditions; the existence of the scenario does not qualify for a version.
- [Display components](../../testing/components/ATF_DisplayComponents.md) cover mocked rendering and cache isolation; fonts and native interaction require separate verification.
- [Qualification of publication](../ATF_Reporting.md) keeps the gap in the early validation of checkpoint; [handing over results](../../testing/reporting/ATF_Handoff.md) holds the distinction between functional verdict and publication.
- [Governance of publication](../../testing/execution/ATF_ReleaseEvidence.md#evidence-freshness) follows the launcher and resumes after an incomplete GitHub response. [Guide RAG](../../testing/execution/ATF_QualificationExecution.md#snapshot-and-preflight-before-maven) defines the identity of the file and the connection of the published audit.

[Android testing](../../testing/ATF_Android.md) · [Screen profiles](../../testing/reporting/ATF_Display.md) · [Interface atlas](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/README.md)

## Cost of acceptance on device

- Measure the reservation, profile preparation, ADB commands, execution and restoration separately. Check the active window to correctly assign an interruption.
- Validate each Extent reference to the original capture. Resume the flows without accepted proof for the same APK, snapshot and profile. [Qualification of delivery](../../testing/execution/ATF_QualificationExecution.md#work-profiles-for-resumption)

## AND-02 · A 17-card hand on a compact screen

- Extend [APK's responsive evidence](../../../release/README.md) at the remaining combinations of the matrix 3–6 places, RO/EN, text enlarged and AutoGame. Watch for access to the cards in the scrollable area, the actor's signaling and fixed positions between bid, game and collection. [Display strategy](../../testing/reporting/ATF_Display.md)

## Android scenario stability

- **Closed — post-score achievement notification.** The signed 0.30.0 case observed the notice after scoring, acknowledged it and restored the hand on recreation. [ACH-01 evidence](../ATF_Achievements.md)
- Signed home and achievement scenarios wait for a visible RO or EN home label before choosing their controls. The controlled cold-start fixture begins with an unrelated loading screen.
- Android ANR dialogs retain the platform title in the failure and the original hierarchy in the run. The 0.30.0 dossier retains the interrupted Pixel Launcher attempt and the later passing attempt. [Window controls](../../../atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java)
- **Closed — recovery after external interruption on API 28.** The supervisor stopped the driver after the disposable user became active. A fresh lease restored the original user and removed only the user recorded in the journal. Both receipts remain in the [qualification dossier](../../../release/README.md).

```mermaid
flowchart LR
    READY["Disposable profile active"] -->|stop the owned driver| STOP["Driver interrupted"]
    STOP -->|retain original receipt| RECOVER["Recover with a fresh lease"]
    RECOVER -->|verify user and package state| RESULT["Original user restored"]
```

<details>
<summary><strong>Legend — recovery receipts</strong></summary>

- `INTERRUPTED` records where the original driver stopped.
- `RECOVERED` verifies profile cleanup. The application verdict stays `NOT_RUN`.

</details>
