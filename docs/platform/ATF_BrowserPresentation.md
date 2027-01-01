# Browser presentation and adapter contracts

## Overview

The browser adapter applies shared table, typography and interaction policies to measured DOM content. The module README owns transport, installation and package identity; this guide owns responsive presentation and its verification boundaries.

- [Entry guide](../../atf-ui-browser/README.md)

## Adaptive Whist surface

The [viewport policy](../../atf-ui-browser/src/main/web/viewport.mjs) and [DOM fitter](../../atf-ui-browser/src/main/web/surface-fit.mjs) translate the useful browser viewport into one logical scene. Android provides its own measurements to the shared table policy.

| Viewport | Logical reference | Fitting rule |
|---|---|---|
| Phone | Useful CSS width and height after safe areas | Preserve the visual viewport origin, including keyboard panning. |
| Desktop | Native-calibrated 393 × 626 reference | Center the reference using the smaller width or height scale. |
| Enlarged content | Intrinsic scene and minimum board demand | Measure before painting, then fit the complete scene once. |

```mermaid
flowchart LR
    Viewport["Visual viewport and safe areas"] -->|select the compact policy| Policy["Useful policy viewport"]
    Viewport -->|provide usable width and height| Fit["Apply one proportional scale"]
    Text["Root text size and localized labels"] -->|measure in logical units| Demand["Intrinsic content demand"]
    Policy -->|sets geometry rules| Board["Minimum board and action band"]
    Board -->|reserve logical regions| Fit
    Demand -->|sets required scene height| Fit
    Fit -->|commits| Scene["Centered scene and stable seats"]
```

<details>
<summary><strong>Legend — policy, measurement and committed display</strong></summary>

- The useful policy viewport selects the compact layout. Increasing the required height of a fitted scene leaves that policy unchanged.
- Whist opts into `usesMeasuredSeatFrames`. Other adapters keep raw seat geometry and own their action-label reservation. [Qualified frame opt-in and palette reuse](../../artifacts/qualification/web-measured-frame-adoption/README.md)
- `PlayerSeatMetrics` keeps the native heading reserve and frame expansion. Measure a seat's intrinsic content independently of its previous assigned height.
- Reserve a band for every action label, including hidden labels. Combine measured non-board flow and `minimumBoardHeight` before laying out the hidden table.
- Keep the seat anchors across bidding, play and collection for the same match, viewport, language and text scale. Previous absolute children and AutoGame overlays cannot request a new fit.
- Native title, section, action, selector and helper roles use 25/13/16/14/14 sp. Map these to rem at a 16 px root before fitting the scene. Dropdown options inherit their control size. Bounded pages keep original nodes and handlers, and compact controls preserve 48-unit touch regions.
- Menus, bidding, play and non-history dialogs fit within the available height. History retains internal vertical scrolling. Achievement and ranking pages fill the available space, and ranking summaries reserve 0.75 rem before the first dropdown.
- Follow keyboard panning and root text changes. Coalesce pending callbacks and disconnect observers on disposal.

</details>

<details>
<summary><strong>Verification contracts by mechanism</strong></summary>

- [Controlled components](../../atf-ui-browser/tests/responsive-surface.test.mjs) exercise the production shell, localized menus, paging, profile form, text enlargement and a panned keyboard viewport. Negative inputs and collection/lifecycle isolation remain component boundaries.
- [Typography components](../../atf-ui-browser/tests/score-typography.test.mjs) compare dropdown labels/options, score headings, values and dialog roles while preserving supplied cells and command bindings. [Lifecycle components](../../atf-ui-browser/tests/surface-lifecycle.test.mjs) reject stale paging, observer and animation callbacks after disposal.
- [Paint continuity components](../../atf-ui-browser/tests/seat-paint.test.mjs) preserve mounted views, boards, rows, hand faces and deposited cards through changed facts and actors. They reject identical-looking replacement rows, detect unmounts and redundant style writes, and check changed hands and legacy callbacks. Supplied rectangles isolate the DOM contract; native geometry and real-game sampling remain separate checks.
- [Intrinsic measurement components](../../atf-ui-browser/tests/seat-measurements.test.mjs) execute the delivered CSS and fitter with unknown and 0–17 fact values, narrow/roomy widths, RO/EN and enlarged text. Preserve the native `FittedSeatLine` single-line boundary; a one-unit height mutation must fail the oracle.
- [Hand lifecycle components](../../atf-ui-browser/tests/hand-lifecycle.test.mjs) control pending replies, completed lifts and disposal on a retained fan. A fresh owner receives one click; an abandoned owner cannot paint, submit or keep a listener. [Asset revision](../../atf-ui-browser/tests/asset-revision.test.mjs) runs separately from native geometry so the entry point cannot load an obsolete hand adapter.
- [Automation ownership components](../../atf-ui-browser/tests/automation-handoff.test.mjs) run the production command owner and gate with controlled transport and presentation. Cover selection while busy, deselection, overlapping dialogs, rejected commands and rapid toggles; a negative control rejects the former gate that ignored pending commands.
- [Layout delivery components](../../atf-ui-browser/tests/layout-delivery.test.mjs) acquire ownership before awaiting fonts and execute production placement with delayed and reordered replies. Expired font continuations cannot measure, style or request layout; old replies and errors cannot overwrite newer geometry. Navigation and a new commit invalidate pending measurements.
- [Real-game verification](../../atf-ui-browser/tests/responsive-game.mjs) uses the JVM engine across the game variants and retains the identical hand while changing viewport, language and text. It checks the reserved action band, phase-stable frames and access to the native horizontal hand fan.
- [Successive-hand verification](../../atf-ui-browser/tests/match-continuity.mjs) follows the complete one-card prefix and subsequent two/three-card hands in Romanian Whist. Named four/five-seat profiles measure all frames, header/board/hand bounds and deposited-card slots through manual play, AutoGame and collection. Acknowledgement of achievement notices completes before advancing; timeout diagnostics retain the original scene and trace.
- Use one readable desktop profile for an illustrated E2E journey; the `four-desktop` profile uses 1920 × 1080. Its optional final-card-count argument extends the same game through hands of up to eight cards. Alternate manual hands and AutoGame rather than multiplying E2E viewport combinations; components own the geometry matrix.
- [Ordered checkpoints](../../atf-ui-browser/tests/table-checkpoints.mjs) compare each observed deposit with its preceding state: individual frame bounds, name/bid/trick rows, reserved regions, already deposited faces and unchanged private cards. A real human command retains its own before/after snapshots and captures. Intentional fan recentering is distinguished from unrelated drift; skipped individual deposits cannot qualify.
- [Browser publication](../../atf-ui-browser/tests/BrowserExtent.java) emits ordered Given/When/Then steps and individual evaluated assertions using the public Reporting API. Each step keeps original before/after data, the measured observation interval and its own inline captures. Driver actions use `ACTION`; observing AI play or collection uses `OBSERVE`. Missing assertions, duplicate IDs and contradictory verdicts fail before HTML creation. Older aggregate inputs remain explicitly labelled as summaries; no absent historical steps are reconstructed.
- Logical agreement and browser captures do not establish native font identity. The [remaining acceptance](../feedback/ATF_Platform.md#web-16-responsive-game-surface-and-menu-typography) compares an identified APK and Chrome on the same Android; iOS is outside this qualification.

</details>

```mermaid
sequenceDiagram
    participant Adapter as Game adapter
    participant Input as Hand input owner
    participant Layout as Measured layout
    participant View as Mounted table
    Adapter->>Input: Dispose previous owner
    Adapter->>Layout: Prepare next view and capture generation
    Layout-->>Adapter: Reply only while generation is current
    Adapter->>View: Commit retained frames and compatible faces
    Adapter->>Input: Bind once to committed fan
    Input-->>Adapter: Submit current revision only
```

<details>
<summary><strong>Legend: retained display and replaceable command ownership</strong></summary>

- Display identity and input ownership have separate lifecycles: stable nodes do not retain old command callbacks.
- `retainHand` is explicit because legacy cards may own direct listeners.
- A changed composition receives a fresh hand.
- Font and transport continuations validate the same generation before applying any geometry.

</details>

- The presentation scale is `min(usableHeight / requiredHeight, usableWidth / logicalWidth)`. Apply it once to the scene rather than enlarging individual labels independently. Modal text uses the same logical roles before its own single fit.
- On phones, CSS pixels are logical units; Android reference measurements first exclude system bars and divide physical pixels by density. Do not substitute screenshot pixels or browser device-pixel ratio for logical geometry.
- Whist bundles the regular and bold Roboto faces used by the Android reference so Windows does not substitute Segoe UI. Font completion requests a fresh geometry measurement; local JVM routes and Pages serve these assets. [Roboto notice](../../atf-ui-browser/src/main/web/Roboto-NOTICE.txt) accompanies the fonts.

Pass the JVM classpath produced by `Start-WhistBrowser.ps1 -BuildOnly`, a new external evidence directory and optionally a Chromium executable to `tests/responsive-game.mjs`. Evidence records viewport, browser, language, text, bounds and game facts; the [publisher](../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) embeds captures in standard English Extent. Horizontal hand navigation preserves the APK contract for dense hands; it is distinct from vertical page scrolling.

### Packaging and portable adapters

```powershell
.\atf-ui-browser\Package-CardTableBrowser.ps1 -WorkRoot $WorkRoot -Version $BrowserLibraryVersion
```

- Choose `$BrowserLibraryVersion` and start out from a clean checkout Git. The packager writes both JARs, checksums and `browser-build.json` into the external version directory. The receipt binds those files to their source commit and input inventory.
- Check the commit and SHA-256 at adoption. The manifest installed near the two JARs shows which version each adapter uses.
- Packaging reuses an existing version only after comparing its inputs and bytes. Changed inputs require a new version. Consumer verification starts the first match through the packaged JARs, adapter and game dependencies.
- Promote the same bytes and same fingerprints in qualified consumers. The version of the HTML cache aims at updating the site's resources. [Consumer verification](#verification)

### Portable Web and APK adapter contracts

Whist uses the same native table policy through [WhistBoardAdapter](../../atf-ui-browser/whist/src/main/java/ro/whistlab/browser/presentation/WhistBoardAdapter.java). The browser supplies measured CSS units and root text scale; Android supplies density and system text scale. A browser reference therefore compares logical regions rather than raw physical pixels.

| Component boundary | Checked contract |
|---|---|
| Table geometry | All modes, 3–6 seats, compact and wide widths, 1–17 cards and enlarged text; bidding and play retain identical seat anchors. |
| Unit adaptation | Normalize Android density to Web logical coordinates. The rounding bound accounts for repeated dimension conversions and integer placement in each renderer; unit-density coordinates must match exactly. Whist supplies logical regions before the height-led presentation fit; legacy desktop scaling remains in its own adapter. |
| Card presentation | All 52 rank/suit combinations retain visible marks, color role and proportional sizing through the actual hand adapters. |
| Interaction | The shared gesture fixture checks rejection, legal highlights, stale expiry and one accepted deposit; collection keyframes are compared through both adapters. |
| Acceptance limit | These components execute portable production code, not Android Views or browser font rasterization. Same-device visual acceptance remains separate. |

[Adapter components](../../atf-ui-browser/tests/whist-surface-contract.test.mjs) compile only the portable dependency closure with the JDK, without Gradle, SDK or emulator. Their [JUnit owner](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java) captures actual observations in Extent. The default text scale remains unchanged; invalid scale inputs are rejected at the layout boundary.


## Verification

Use the [Web evidence index](../../artifacts/WEB/README.md) to read the original browser and component reports. Use the [Android dossier](../../artifacts/README.md) to identify the separately qualified APK.

| Evidence | What it establishes |
|---|---|
| Controlled components | [Seat handoff](../../atf-ui-browser/tests/seat-handoff.test.mjs) isolates intrinsic demand across text scales, widths and prior frames. [Phase continuity](../../atf-ui-browser/tests/table-continuity.test.mjs) rejects seat drift across bidding, handoff, deposit and collection. |
| Recorded browser journey | The [Web E2E index](../../artifacts/WEB/e2e/README.md) binds the manual and AutoGame observations to their original profile and captures. |
| Native comparison | The [open parity criteria](../feedback/ATF_Platform.md#web-adapter-qualification) require the APK and Chrome on the same Android device. The native APK dossier and the recorded browser journey each establish their own scope. |

| Surface | Component observations |
|---|---|
| Menu and history | Whist and Rentz expose score history directly. Opening it pauses scheduling and closing it resumes the same table. Check outside-tap dismissal, localized labels and one callback for each entry. |
| Card faces and fan | Enlarge ordinary 2–A ranks by 50% and fit compact ranks to their band. Use the visible width of `10` to check the overlap in a 17-card fan. Preserve face ink, suit text and reference trump dimensions across hand, table and collection. |
| Header and bidding | Keep APK title, progress and trump anchors. Fit both trump rows within the available width. Check the bid button as the manual prompt, the 90% bid-summary and 75% selector roles, and the Romanian difficulty selector at widths of 360 and 414 px. |
| Stable table | Delay the next layout before the player's turn and compare every frame across phases. Check five and six seats in one-card hands and preserve the position and colors of the trump during collection. |
| Viewport | Compare portrait and landscape, desktop width and height limits, monotonic resize, narrow fallback and invalid measurements. Read the actual frame after resize. |

[Turn continuity](../../atf-ui-browser/tests/turn-continuity.mjs) samples real manual and automatic tricks for five and six seats. Each JVM or published-URL profile uses independent storage and records frame and row identity, displacement, collection and deselection.

```mermaid
flowchart LR
    Build["Recorded public asset identity"] -->|selects| Web["Web dossier"]
    Controls["Controlled renderer observations"] -->|admit geometry and behavior| Web
    Journey["Short browser journey"] -->|records actions and captures| Web
    Native["Identified APK and Chrome"] -->|compares on the same Android| Pair["Separate paired acceptance"]
```

<details>
<summary><strong>Legend — recorded evidence and paired acceptance</strong></summary>

- The Web dossier distinguishes controlled components, a primary table sanity and supplemental delivery journeys.
- The [offline report](../../artifacts/WEB/e2e/offline/extent.html) records a scored hand, online repair after asset-cache eviction and a fresh document offline with the same profile and score.
- The [Safari report](../../artifacts/WEB/e2e/safari/extent.html) records a simulator restart and resume. Physical-device and installed-app lifecycle acceptance need separate evidence.
- The evidence index retains each report's original publication identity. Read that identity before comparing it with the current source checkout.

</details>

Use `-BuildOnly` with the three launchers and pass the returned classpaths to the component suite. JVM processes serve the adapters on loopback; the suite sends HTTP requests and checks public state. `$EvidenceRoot` identifies an existing external directory dedicated to the run.

```powershell
node .\atf-ui-browser\tests\run-components.mjs $EvidenceRoot $WhistClasses $RentzClasses $HoldemClasses
java -cp $WhistClasses .\atf-ui-browser\tests\WhistParity.java > (Join-Path $EvidenceRoot 'whist-parity.json')
```

For UI checks, prepare the Pages edition in `$Site` and generate `hand-fixture.json` with `verify-card-adapter.mjs`. The run uses Playwright Java with headless Chromium, role locators and an isolated context for each scenario. [Playwright locators and expectations](https://playwright.dev/docs/locators)

`-BrowserExecutable` allows the choice of a Chrome or Edge installation. Compatible chromium should be available when the parameter is omitted.

```powershell
node .\atf-ui-browser\pages\verify-card-adapter.mjs $Site $AdapterEvidence
.\atf-ui-browser\tests\Run-BrowserUi.ps1 -Site $Site -HandFixture (Join-Path $AdapterEvidence 'hand-fixture.json') -EvidenceRoot $EvidenceRoot
.\atf-ui-browser\tests\Publish-BrowserExtent.ps1 -EvidenceRoot $EvidenceRoot -MavenClasspathFile $MavenClasspath
```

- `-Check viewport` checks the reference-frame contract of exported packages in Edge or Chrome. The current fitted Whist source uses `tests/responsive-surface.test.mjs` and `tests/responsive-game.mjs` for its viewport, menus and table.
- The browser check waits for page content and the resize event, then verifies the logical frame, CSS transform and centering.
- The shared JAR includes the independent Node component contract for phone, desktop, monotonic resize, invalid dimensions and overflow on both axes.

`$MavenClasspath` is the dependency list produced by the Maven [component gate](../testing/README.md). The report links comparisons and inline images to the browser run. [Open parity criteria](../feedback/ATF_Platform.md#web-adapter-qualification)

| Test layer | Responsibility |
|---|---|
| Component | Check revisions, refusals, geometry, profile and settlement through HTTP contract or Pages engine with controlled storage and timing. |
| UI Web | Check the Chromium index `10` and access to the last card in a hand of 17 cards, at the default text size. Check the keyboard bid, rejected touch, AutoGame and post-reload profile. Write `browser-ui-checks.json` and the captures in the running directory. |
| UI desktop | Check in Chrome and Edge at default browser zoom with a frame of 1280 × 720 or 1920 × 1080. Measure the useful viewport and frame position. Confirm visible focus and profile, bid and legal card path from the keyboard. |
| Comparison on Android | Compare APK and Chrome at the same viewport during bidding and play. Check header and trump positions in EN and RO, with card, symbol and no-trump presentations, at the default text size. Record viewport, density and APK SHA in the paired receipt. |
| Reporting | Extent reads the results of each level and attaches the captures of PNG inline. |

The trump tile loads a local subset of Noto Sans Symbols 2 containing the four suit symbols. [OFL licence](../../atf-ui-browser/src/main/web/card-suits-OFL.txt)

<a id="paired-device-evidence"></a>

### Evidence for paired APK and Chrome runs

| Step | Evidence to keep |
|---|---|
| Verify inputs | Record the signed APK and its manifest hash. Admit archived APK and browser evidence within their original scopes. [Artifact catalog](../../artifacts/README.md) · [Web dossier](../../artifacts/WEB/README.md) |
| Admit the device | Confirm the server route from the runner, the expected serial in state `device`, boot completion and the API level required by the scenario. Record the display profile and use the same disposable user for both clients. [Android preflight](../../scripts/check-android-release-device.ps1) |
| Compare the remaining paths | Load the same legal checkpoint into both clients. Reuse the ordered bidding, play, score and return-to-control roles. Record the measured viewport and selected text scale in RO and EN. [Sanity plan](../../config/table-sanity-plan.json) |
| Publish the paired observation | Record the same checkpoint hash, device and display profile for both sides. Bind the APK digest, Chrome version, language, text scale, ordered comparisons and original captures to the paired receipt and Extent. [Publisher](../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) |

The [display matrix](../testing/reporting/ATF_Display.md) defines profiles and normalization. The [paired sanity contract](../testing/components/ATF_TableContinuity.md#paired-sanity-roles) defines the ordered roles and capture budgets.

- On one API 28 Android emulator in standard portrait with default text scale, the signed debug APK and Chrome used the same Romanian 1–8–1 final checkpoint. Both languages passed setup, Achievements, Play again and reopening. [Paired standard navigation evidence](../../artifacts/qualification/web-navigation-reopen/README.md)
- The standard Android qualification pairs the signed APK and Chrome on one emulator. It covers Home and Setup bounds, the eight-card checkpoint, and manual bidding and play in EN and RO. [Eight-card Android evidence](../../artifacts/qualification/web-eight-card-android/README.md)
- The paired play probe used separate legal checkpoints for the final trick and the adjusted history. It observed all four faces moving before score and verified the signed history markers after reopening. [Paired final trick and adjusted history](../../artifacts/qualification/web-paired-play-history/README.md)
- Reconciliation of the retained Android pair records the four moving faces and score in both languages with APK bounds in dp and Chrome bounds in CSS pixels. The POM-bound publisher carries the original captures inline in Extent. [Standard Android widget diagnostics](../../artifacts/qualification/web-android-normal-diagnostics/README.md)

See [score history verification and device evidence](../game/ATF_ScoreHistory.md#score-history-verification) for the compact touch and adjusted-score results.

### Action-label clearance

| Contract | Responsibility |
|---|---|
| Measurement | The shell supplies `actorClearance` for the label above the seat frame. |
| DOM probe | An invisible node is measured in CSS units and removed immediately; scene scaling does not change the reservation. |
| Adapter | Match the native seat cell: add the phase-independent badge band to its measured height, then place the visible frame below that band. The center and other frames remain disjoint from the label. |
| Compatibility | Games that do not consume the parameter retain their existing geometry. |
| Components | Visible or hidden labels, different heights and probe removal. |

### Score text and shared playback checks

- `ScoreTypography` owns the logical score sizes. Android uses sp and the Whist Web adapter exports the same roles as rem at a 16 px root. The score does not inherit menu-role sizes; root text enlargement and the coherent surface fit each apply once. Legacy consumers retain their own viewport policy.
- A focusable scroll region with intrinsic column minima keeps enlarged score columns accessible in narrow windows. Native score sizes and game scoring are preserved.

- The shared tests execute the real Web constructor and collection code with a controlled DOM and clock. Actor cues precede cards; measured faces retain their origins, dimensions and destination until collection finishes.
- Premature clearing is a negative control. Game-specific trick winners, awards and sequence rules remain in each consumer's tests.

- `shared-presentation.test.mjs` is shipped in the test JAR. Set `ATF_BROWSER_WEB_ROOT` to the extracted runtime's Web resources, `ATF_BROWSER_RUNTIME_JAR` to the delivered runtime JAR and `ATF_BROWSER_EXECUTABLE` to Edge or Chrome, then run `node --test shared-presentation.test.mjs`. Browser profiles use the external temporary root; audio is muted. Typography checks use controlled game content and the production DOM/CSS, rather than an Android raster.
- Browser teardown requests a graceful exit and waits for the owned process. Profile cleanup is asynchronous with bounded retries so Windows handle release can finish before directory removal.


### Resuming a saved Web match

```mermaid
flowchart LR
  SAVE["Checkpoint"] -->|loads the save| MENU["Resume with current revision"]
  MENU -->|starts continuation| AI["Apply pending bot turns"]
  AI -->|hands back control| TURN["Human turn or score"]
```

<details>
<summary><strong>Legend — resumption in Pages</strong></summary>

- Restore reads the existing checkpoint. **Resume** checks the tab revision and preserves the match ID.
- Pages writes only when bots advance. A settled score keeps the original checkpoint bytes.

</details>

The [Pages resumption probe](../../atf-ui-browser/pages/verify-records.mjs) advances Toma’s pending bid to the human decision, preserves the match ID and verifies HTTP 409 for a stale tab revision. The remaining [same-device APK and Chrome acceptance](../feedback/ATF_Platform.md#qualification-on-the-same-device) compares the actual renderers from a shared checkpoint.

## Result action typography

Score actions have dedicated shared roles: primary actions use 24 logical units and secondary actions use 21, a 50% increase over the legacy 16/14 roles. Android consumes sp and Web consumes rem; user accessibility scaling applies once.

- The native adapter uses `ScreenViews.scoreActionButton` or `addScoreAction`. Wrapped labels use content height with a minimum 48-unit touch target; fixed-height quiet controls remain separate.
- The Web adapter uses the same exported `ScoreTypography` tokens. Whist fits the complete score page into usable height, including enlarged localized actions. Only score history retains internal vertical scrolling.
- Numeric columns, history cells, card ranks, generic dialogs and other menus keep their own roles. Game adapters own localized captions, confirmed values and callbacks.
- Consumer tests execute the delivered renderer and compare the actual AAR/JAR roles. Cover RO/EN at the default text size on representative windows, reachable actions, unchanged callback order and rejection of stale or double-scaled styles.

| Native sample | Qualified profile | Result |
|---|---|---|
| Last score action | Whist 0.32.2 and Rentz 0.36.6 · Android API 28 · 720×1280 at 360 dpi · RO/EN · text at 100%/130% | One scroll fully exposed the 48 dp action. Tapping returned to the menu in all eight cases. [Receipt](https://github.com/crististefanita/whist/blob/22b545aeb86fe6074ecbe93b78de4019d5f241e7/artifacts/0.32.2/reports/diagnostics/ui02/receipt.json) |

## Shared menu and history adapters

| Contract | Android adapter | Browser adapter |
|---|---|---|
| Localized menu plan | Bind immutable TableMenuContent entries to lifecycle-owned callbacks. | Bind the same entry IDs, labels and order through menuFromEntries. |
| History appearance | Pass HistoryAppearance to the shared ScoreHistoryView. | Apply its exported CSS tokens to the shared history renderer. |
| Visibility | The game defines confirmed-result availability; the platform hides Stop when automation is off. | The same availability applies without inventing unsupported in-game routes. |

The regular history profile removes bold headings and uses two logical units with the Whist divider color. Existing callers retain the legacy native constructor and the unchanged default Web appearance. Appearance is per table; clearing it restores defaults without changing unrelated styles.

- The standard desktop Whist Pages qualification covers paging and dismissal for Game Rules and Achievements in English and Romanian. It records both disabled boundaries and the return to a working home menu. [Reader qualification](../../artifacts/qualification/web-reader-paging/README.md)
- The standard desktop high-scores qualification covers Top 10 and Top 20, both paging boundaries and menu return in English and Romanian. The displayed rows are reconciled with the compiled engine response. [High-scores qualification](../../artifacts/qualification/web-high-scores-paging/README.md)
- The standard desktop Whist Pages qualification covers Score history from the final score and from the menu of an active game in English and Romanian. It records reader dismissal and continuation from the same checkpoint. [Desktop score history](../../artifacts/qualification/web-score-history-desktop/README.md)

New shared UI coordinates use two-part 0.x versions. Existing three-part coordinates may only be reused after their input manifest and artifact hashes are verified; changed bytes require a new coordinate. Runtime, portable tests and checksums are delivered together.

### Shared contract, separate platform adapters

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Game["Game projection"] -->|defines| Plan["Menu and history<br/>contract"]
    Plan -->|binds callbacks and<br/>density| Android["Android adapter"]
    Plan -->|binds callbacks and<br/>CSS units| Web["Browser adapter"]
    Tests["Portable component<br/>contracts"] -->|checks the same inputs| Android
    Tests -->|checks the same inputs| Web
    Android -->|renders| Native["Native widgets"]
    Web -->|renders| DOM["Browser DOM"]
```

<details>
<summary><strong>Legend: shared intent and platform rendering</strong></summary>

- Games supply localized entries, availability and confirmed history values; the shared library owns immutable presentation policies.
- Adapters own navigation and lifecycle callbacks.
- Android density and browser CSS units normalize to logical dimensions.
- Component contracts verify models, ordering, styles and callback isolation.
- Native raster, keyboard and gesture acceptance remains separate from DOM measurements.

</details>
## Card faces and maximum hand

```mermaid
flowchart LR
    H["Hand · face, scroll, hit target"] -->|plays| T["Table · face, rank, suit"]
    T -->|collects| C["Collection · same face in motion"]
```

<details>
<summary><strong>Legend: Card face continuity</strong></summary>

- Check the same face in the hand, on the table and during collection.

</details>

| Layer | Evidence |
|---|---|
| Component | Text presentation uses U+FE0E for card suits. The hand, table and collection share the bundled `CardTableSuits` font. The trump marker has its own presentation. [Display frame tests](../../atf-ui-browser/tests/display-frame.test.mjs) · [Stylesheet](../../atf-ui-browser/src/main/web/table.css) |
| Browser layout | The three-seat descending schedule deals 17 cards. The responsive check scrolls each card into view and verifies its exposed area resolves to that card. [Responsive probe](../../atf-ui-browser/tests/responsive-game.mjs) |
| Android Chrome | Chrome 101 on API 28 returned no support for `font-variant-emoji`. It resolved the original face to Noto Color Emoji and the candidate rule to the bundled text font. Both viewports reached all 17 cards at 130% root text size. Across the hands, all 52 faces were observed, with live table and collection observations at both sizes. [Candidate rule evidence and captures](../../artifacts/WEB/diagnostics/web-11/android-chrome.json) |

## Layout transport and wide viewports

```mermaid
flowchart LR
    M["Measure board and hand in CSS pixels"] -->|submits| A["Admit dimensions from 1 to 2400"]
    A -->|validates| G["Apply shared geometry"]
    A -->|outside range| E["Reject invalid layout"]
```

<details>
<summary><strong>Legend: CSS dimension boundary</strong></summary>

- The adapter measures geometry and the shared contract determines whether it can be applied.

</details>

| Observation | Evidence |
|---|---|
| Regression input | Edge at 1280 × 720 with 130% text sent board and hand widths of 1240. Four identical requests exceeded the former 1200 limit. |
| Transport contract | The JVM host and the compiled Web adapter call the same geometry. Board, hand and viewport dimensions use the same validated bound. [Implementation](../../atf-ui-browser/src/main/java/ro/cardtable/browser/BrowserGeometry.java) |
| Regression result | The descending 17-card case reached 74 layout responses with zero HTTP errors in 18 observations. The probe checks the response statuses alongside visible geometry. [Responsive probe](../../atf-ui-browser/tests/responsive-game.mjs) |
