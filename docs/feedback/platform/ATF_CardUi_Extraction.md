# Common card game interface

## Overview

Whist integrates the shared Android module. This register tracks native and consumer acceptance, Unicode name limits and extensions that need a shared contract. [Library contract](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorities and closing conditions

| ID | What remains | Closure criterion |
|---|---|---|
| UIX01 · UIX02 | Geometry and drawing in consumers | With each game's pinned AAR, compare anchors, rounding and readability on the same screen profile. Record configuration, captured region and APK identity. |
| UIX03 | Keyboard, selection and focus on APK | In RO/EN, type and paste ten non-BMP characters, reject eleven and preserve selection and focus. [Input components](../../testing/ATF_Android.md#profile-history-leaderboards-and-series) qualify the Whist rule and simulated Android input ranges. |
| UIX04 | Table positions and projections | Complete the Whist [Android matrix](ATF_Android.md#native-acceptance-of-proportions-and-order). Each consumer verifies its own seat order and applies a legal move exactly once. |
| UIX05 | Adoption of common score and history widgets | `score` now owns neutral content, Android rendering, measured columns and synchronized panes. Keep Whist and Rentz captions, awards and row actions in their adapters. Qualify native scrolling, focus, restoration and unchanged game-specific columns in each consumer before closing parity. [Widget contract](../../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md) |
| UIX06 | Cost and acceptance of AAR consumers | Compare the source build with the AAR on the same inputs. Run native samples on the admitted version and retain its identity. [Packaging and consumption](../../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption) |

## Shared AutoGame control

- Check touch targets and control spacing on compact APKs and with enlarged text in both languages. Rebuilding the header preserves the game-provided value, and one tap produces one intent. [Header contract](../../../whist-lab-app/atf-card-table-ui/README.md#table-header)
- Keep the active control stoppable while an AI response is pending. A controlled executor delivers that response after stopping; the revision and command journal must remain unchanged.
- Verify the ticker during bidding, score stops, pause and replay in Whist. Separately check header placement in each AAR consumer. [Native acceptance](ATF_Android.md#native-acceptance-of-proportions-and-order)

For UIX06, record each consumer's AAR coordinate and native verdict for the header, checkboxes and notifications. [Adapter documentation](../../../atf-ui-browser/README.md#adapter-library) owns Web JAR packaging and qualification.

## Regression and delivery

```mermaid
flowchart LR
    Source["Pinned shared sources"] -->|qualify| Regression["Whist component regression"]
    Regression -->|identify| Inputs["Input manifest and hashes"]
    Inputs -->|bind| Android["Android AAR"]
    Inputs -->|bind| Web["Browser JAR and tests JAR"]
    Android -->|supply| Adapter["Rentz adapters"]
    Web -->|supply| Adapter
    Adapter -->|verify| Consumer["Consumer components"]
    Consumer -->|prepare| Native["Focused native acceptance"]
```

<details>
<summary><strong>Legend</strong></summary>

- Sources and manifests identify the reusable library independently of each game adapter.
- Consumer components verify integration; native acceptance observes platform rendering and input.

</details>

- Run the UI library and Whist display, command, bidding, history and achievement components in one Gradle launch; verify each Extent report against JUnit. Keep rule and documentation checks as a distinct selection. [Component process](../../testing/README.md)
- Reuse a passed selection only when its relevant production inputs, tests and evidence are unchanged. A failed documentation control requires a corrected rerun of that selection without repeating unrelated display tests.
- Compare production manifests and artifacts before building: unchanged inputs reuse the same AAR/JAR bytes, while changed inputs require a new version. Deliver runtime, tests, checksums and provenance receipts together.
- Rentz verifies binary adoption, the shared viewport contract and its public projections. Keep sequence layout, scoring and rules in game adapters; require consumer evidence before closing UIX06.

The shared matrix covers 3–6 seats, compact and tall windows, enlarged fonts and anchors that remain fixed across phases. Browser components cover the 414 × 896 reference frame, phone viewports and desktop height/width constraints; browser checks measure the actual DOM and scaling. [Display strategy](../../testing/components/ATF_DisplayComponents.md)

## Result action acceptance

Action typography follows intent rather than filled/quiet styling. The portable owner provides one command role and one supporting role; Android and Web apply accessibility scaling exactly once. Titles, score cells and touch targets keep their independent contracts.

| Family | Actions | Logical size |
|---|---|---|
| Command | Home: New game, Resume game; setup: Start game, Back; score: Next hand, Score history, Main menu | 16 |
| Supporting | Home: Rankings, Achievements, Rules; score: Scoring details | 14 |

- Components must compare the same semantic roles across home, setup and score, preserve callbacks, and reject stale or doubled scaling in RO/EN and enlarged text. Supporting labels may be smaller; their touch target remains at least 48 logical units.
- Native raster acceptance must additionally observe complete labels, vertical fit and the last action on identified Whist and Rentz APKs. Shared roles or controlled DOM measurements alone do not certify Android clipping. Keep UI-02 open until that boundary is observed.

## Shared presentation acceptance

<a id="ui-three-module-plan"></a>

Portable models, geometry, text roles and deterministic effects belong to `card-table-core`. The Android and Web projects depend on that core; `whist-presentation` keeps game-owned projections outside Android. Existing Java packages and component identities remain stable. [Architecture and executable matrix](../../testing/ATF_TestingGuide.md)

| ID | Priority | Remaining boundary | Closure criterion |
|---|---|---|---|
| UI-04 | P1 | Native glyph and repaint acceptance | Qualify the mounted Whist bindings for font clipping, enlarged text and late-owner repaint on an identified native renderer. Reuse the portable header width units and measured-profile components as lower-layer evidence. |

[Measured renderer observations](../../testing/components/ATF_DisplayComponents.md#measured-renderer-observations) owns the native API, mounted Whist bindings, epoch guard and independent content oracle. Native font observations remain a separate acceptance boundary.

The first-draw component delivers the obsolete callback after a table replacement. The replacement keeps its callback and starts collection once. Native glyph bounds and enlarged text remain open on the identified APK. [Callback control](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java)

<details>
<summary><strong>Test change controls for first draw</strong></summary>

```yaml
testChanges:
  - id: UI04-FIRST-DRAW-EN
    status: ACTIVE
    base: 33d9470f94750e000a97b0805f4a85ac9db24623
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: UI04-FIRST-DRAW-RO
    status: ACTIVE
    base: d85c7437d3fbcd1b2662fb029bc524a33d55dfd0
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
```

</details>
