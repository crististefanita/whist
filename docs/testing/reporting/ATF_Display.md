# Interface check on screen profiles

## Overview

The suite checks the configuration, bidding, game and restart mechanisms on the declared display profiles. The aim and number of hands are parameters of the scenario with the limits validated by the runner.

## Execution flow

```mermaid
flowchart LR
    CONFIG[Profiles] -->|select| LEASE[Exclusive booking]
    LEASE -->|allows inspection| PREFLIGHT[Preflight]
    PREFLIGHT -->|permit preparation and execution| RUN[Android scenario]
    RUN -->|capture| TRACE[Control points]
    RUN -->|restore| DISPLAY[Initial Display]
    TRACE -->|compares| AUDIT[Status and pixels]
```

<details>
<summary><strong>Legend: preparation and restoration</strong></summary>

- Parameter validation precedes reservation, and preflight precedes Maven preparation.
- Runner shall maintain initial resolution and density for restoration, including after failure.
- Each profile checks the display; the optional game flow only runs on the first profile.
- The audit mapped the logical coordinates at the raster prior to the comparison of the card, frames and index indicator.

</details>

## Inputs

[Collection of display components](../components/ATF_DisplayComponents.md) checks the application policies, XML decoding and oracles on controlled observations offline. E2E reuses the same decoder; capture and interaction remain in the native scenario.

| Parameter | Contract |
|---|---|
| Profiles | List of forms WIDTHxHEIGHT@DPI, portrait and without duplicates, within the profile component. |
| Hands | Number of hands if `IncludeGameFlow` is activated; flow only runs on the first profile. |
| IncludeGameFlow | Optional. By default, the matrix checks the display and does not play a game at any resolution. |
| DenseLayout | Optional. Check only the 13 card hand and the 9 bid grid on the declared profiles; do not play a game. |
| TableViewportOnly | Optional. Check a maximum hand, a full trick and bid selection. Incompatible with other flow options. |
| HardAiCompatibility | Optional. Check the hard bidding fixture once, first profile. |
| Serial | Android device reserved for scenario. |
| AdbServerSocket | The configured ADB server for the station or VM. |
| ExpectedApi and ExpectedDisplayProfile | API and expected initial profile in WIDTHxHEIGHT@DPI. |
| Results directory | External destination for traces and execution results. |
| ComponentsOnly | Select only the JVM matrix; exclude profile and flow options, reservation and device controls. |

[Runner](../../../scripts/run-whist-responsive-sanity.ps1) and its components define default values and actual limits.

- Normal matrix crosses the menu, configuration and controlled display situations on each profile.
- `-IncludeGameFlow` activates a single normal flow on the first profile.
- For the game flow, `-Hands` accepts 1–2 hands and defaults to 1.
- `-DenseLayout` selects compact display suite: a hand of 13 cards, 9 bids and captures after the selection of the bid. The default profiles check logical widths of approximately 320, 353, 393 and 600 dp; a short run can declare only the compact profile.

```powershell
pwsh -NoProfile -File .\scripts\run-whist-responsive-sanity.ps1 -DenseLayout -Profiles '720x1280@360'
```

For short acceptance of simultaneous visibility, use `-TableViewportOnly` instead of `-DenseLayout`. There are four checkpoints: maximum hand, full trick, bid grid and selection of a value with the frames still.

- **Publication.** `DenseLayout` writes in `<results-directory>\android-artifacts\dense-layout\dense-layout.html`; standard verification and `TableViewportOnly` use `responsive-ui-sanity\responsive-ui-sanity.html` in the same artifact directory.
- **DenseLayout fixture:** checks the 13 whole cards, one line and readable clues in the first view. The title and all boxes remain visible; scrolling cannot recover a clipped region.
- **Grid:** checks the separation of targets, distance from the human seat and stability of frames after selection of value.

## Profiles and field of qualification

The requirement uses the geometry and Android settings, separated from the commercial configuration of a phone. Measure the usable viewport after system bars and cutouts before comparing regions.

| Parameter | Verification domain |
|---|---|
| High reference profile | Portrait 1080×2448 px; useful width depends on the insets and logical DPIs observed. |
| Density | 420/440/480 dpi offers about 411/393/360 dp before insets; test settings do not assume default density of the device. |
| Text | Scale 1,0/1,15/1,3/1,5 in components; native acceptance runs at the default text size. |
| Identity | Scenario names and requirements describe geometry; original observations retain the device and settings actually captured. |

Compare the turn label, hand and all seat boxes in the same observed state. [History](../../game/ATF_ScoreHistory.md) holds the semantics of columns; [Feedback Android](../../feedback/ATF_Platform.md#android-native-qualification) only keeps the qualifications still required.

[Archived AND-02 evidence](https://github.com/crististefanita/whist/blob/24e33de5772b9ce221df4ead4a2f6346e7abfef7/artifacts/qualification/and-02/README.md) records fixed seats and manual-play lock during AutoGame at five seats. [RO archive](https://github.com/crististefanita/whist/blob/3d14ea4f5818f0c4f64fea9b20923344ce944c1b/artifacts/qualification/and-02/README.md)

## Minimum matrix by risk

The selection shall cover differences that may produce another geometry or interaction. The combinations respect the game variant; impossible states receive negative samples in components without being presented as valid Android games.

| Risk | Component and Variation | Sanity native selected |
|---|---|---|
| Hand and card selected | One card, the legal maximum for the variant, and the exposed and lifted card regions. Seat count preserves face proportions. | Check the smallest and largest hand required by the critical profile. |
| Bidding | Allowed current hand values, distinct targets, distances to places and stable frames after selection. | The most dense legal grid and selection of a value through displayed control. |
| Relay and order | Places at 3–6 players, each actor and winner, break and delayed events. | A full trick and a representative transition; add other places when changing the layout. |
| History and Resume | First/last cell, totals, series and prefix unknown; RO/EN, enlarged text and compact widths. | Legend, marking, actual scrolling and same state after relaunch, on the APK that includes change. |
| Window and font | Useful budgets, fractional densities, measurements and text scale. | Compact profile and high profile when distinguishing risk; system bars and font are actually observed. |

- **Flow:** menu, configuration and a representative flow check the connections between the screens. The rest of the matrix uses declared small states and focused checkpoints.
- **Extension:** add a combination for a reproduced defect, a geometric branch or a new risk; the same already qualified formula does not automatically require a complete match to each screen profile.
- **Limit:** screenshot, XML, model geometry and interaction result are distinct evidence. The execution file shows what was checked and where only the JVM model remains.

## Visual and interaction invariants

### Window, hand and seats

```mermaid
flowchart LR
    INPUT["Usable window, font scale and seat order"] -->|defines| LAYOUT["Shared table geometry"]
    LAYOUT -->|positions| SEATS["Seat boxes and turn labels"]
    LAYOUT -->|reserves| CARDS["Hand, bidding and trick regions"]
    SEATS -->|feed| REVIEW["Viewport audit"]
    CARDS -->|feed| REVIEW
```

<details>
<summary><strong>Legend: measured layout and stable positions</strong></summary>

- The usable window excludes system bars and cutouts. A logical display profile describes the measured viewport and its density.
- When a uniform advance overflows, Android tries the measured rank and suit of each card and centers the hand if the final face fits. Narrower viewports retain horizontal panning.
- The table reserves space for the larger of bidding and trick play across the hand schedule. Seat positions stay fixed between phases.
- The audit checks the full occupied region of each seat, including its action label, and the complete visible card faces.
- The compact native check requires these regions to fit in the initial viewport, with the turn marker and a legal card visible before play.

</details>

| Region | Layout and interaction contract |
|---|---|
| Menu and table | Keep setup controls accessible. Very low windows may scroll, preserving position when the current hand changes from bidding to play. Compact sanity requires simultaneous visibility without scrolling. |
| Seats | At four players, opponents use the upper arc and the trick forms a cross with the human to the south. At 3–6 players, seat and card order follow circular engine indices, including when a trick resumes. |
| Turn label | Reserve the greater measured height of the bidding or play label at every seat. Wrap at the true seat width without ellipsis. Keep the actor visible in AutoGame until collection or the score screen. |
| Card faces | Use a shared ratio of approximately 5:7. The hand uses 63×88 dp. The table uses 46×64 or 50×70 dp according to window height. Additional cards change overlap; narrow hands preserve horizontal access. Reserve the full face and lift in both phases. |
| Dense and maximum hands | Three seats can require room for 17 cards. The separate compact fixture checks 13 complete faces and a 9-bid grid; a second fixture shows a full four-card trick with 12 cards still in hand. |
| Bidding | Keep the grid clear of the seats and preserve distinct labels, selection outlines and touch targets. The standard choice target is 48 dp. On compact Android, fit all legal choices in a fixed grid with smaller targets and keep horizontal scrolling in the hand. |
| Layout budget | Allow 25% extra height for the active seat header, rounded up. Reserve the requested 28 dp above the hand and preferred table spacing only to the extent allowed by surplus height. Compact mode takes font scale into account before dropping decorative content. |

### Header and score displays

| Surface | Display contract |
|---|---|
| Header typography | Title 14 sp, progress 11 sp, both bid summary lines 11.7 sp (+30% from 9 sp). Measure wrapped lines after font scaling. [Typography](../../../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/theme/GameHeaderTypography.java) · [Component](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/theme/GameHeaderTypographyComponentTest.java) |
| AutoGame and progress | Keep the toggle at the top right beside the title when it fits. The title uses up to two lines and keeps its full accessible name. The toggle can move to the next row; trump and progress stay below. Keep the bid count and total on separate lines. [Shared header](../../../whist-lab-app/atf-card-table-ui/README.md#table-header) |
| Trump | Use the active seat's fill and outline. Reserve 57 dp width and at least 48 dp height, with the same measured title and value regions for card, suit and no-trump text. Keep the full identity accessible. |
| Bid submit | Keep the label at 13 sp and the target at 119×48 dp. In the compact stacked layout, center the confirmation below the grid. The standard outline is 15% smaller on both axes with pixel rounding and can expand for larger text. |
| Score history | Prefer 29.7 dp for cards and 18.9/23.4 dp for bids/totals. Use 2.1 dp separators, 30% thinner than 3 dp, rounded once. Let columns expand before scrolling; keep figures legible. The diagonal line crosses only the missed bid, including zero. [Score history contract](../../game/ATF_ScoreHistory.md) |

### Reading the evidence

- **Component geometry.** [TableViewportAudit](../../../atf-test-android/src/main/java/atf/android/whist/evidence/TableViewportAudit.java) uses controlled observations for missing seats, clipped faces, scrolling, overlaps and displaced cards.
- **Native raster.** [DisplayRaster](../../../atf-test-android/src/main/java/atf/android/evidence/DisplayRaster.java) accepts the exact physical or active logical PNG dimensions, rejecting mixed axes, cropping and arbitrary scaling. The raster mapping supports dominant-fill comparisons, including text over a sample point.
- **Native actions.** Compare each action with its resulting observation. Verify that resume retains the score history, and inspect accessible text and history markings in the declared language and font profile.
- **Trace and report.** Read complete geometry in the captured XML and the native pixels in the original PNG. Extent retains named assertions and bounded summaries. The report's profile defines the scope of any native result.

## Governance of enforcement

Comparison of the same state uses a common XML snapshot. [History scenario](../../../atf-test-android/src/test/java/atf/android/e2e/records/NameHistoryScenarios.java) renews the observation after navigation and scrolling; the snapshots are not reused after a mutation. The capture and verdict of the checkpoint remain in the original trace, without repeated ADB reads for each field of the same stable state.

1. Check parameters, configured binaries and profile, driver and publisher contracts.
2. Book the device and record the initial status.
3. Run the declared fixtures on all profiles and at most a game stream if enabled.
4. Capture actions, observations and assertions, then publish the Extent report.
5. Restore display settings and free the reservation.
6. Keep the external result with its explicit limits.

[Android contract](ATF_Android.md) · [Preparing the device](../ATF_Android.md) · [Handoff](ATF_Handoff.md)
