# Browser presentation and adapter contracts

## Overview

The browser adapter applies shared table, typography and interaction policies to measured DOM content. The module README owns transport, installation and package identity; this guide owns responsive presentation and its verification boundaries.

- [Entry guide](../../atf-ui-browser/README.md)

## Adaptive Whist surface

The [viewport policy](../../atf-ui-browser/src/main/web/viewport.mjs) and [DOM adapter](../../atf-ui-browser/src/main/web/surface-fit.mjs) fit the whole presentation into usable height. Labels, frames, cards and commands keep coherent proportions. Android retains its native renderer; both adapters use the same logical table and card policies.

| Responsibility | Contract |
|---|---|
| Available space | Measure visual-viewport width, height, offsets and safe areas. Phones use their actual useful CSS dimensions as logical native units. Desktop uses the native-calibrated 393 × 626 reference, centered with one scale constrained by both window height and width. Content measurement can extend the required logical height before fitting. |
| Text roles | Native menu title, section, action, selection and helper roles map 25/13/16/14/14 sp to rem at a 16 px root. Dropdown options inherit their control's size. Root text enlargement is distinct from the subsequent scene fit; names, bids, tricks, cards and frames all share that fit. |
| Fixed-height surfaces | Bidding, play, menus and non-history dialogs fit without vertical page or panel scrolling. Short dialogs retain native content height and scene zoom; achievement catalogues and rankings use the available height. Ranking summaries reserve a 0.75 rem gap before their first dropdown. Measure content before fitting; hiding a scrollbar does not prove that content fits. |
| Long content | Rules, achievement groups and rankings use bounded pages; Previous/Next navigate and Close dismisses the reader. Original nodes, progress, IDs and handlers remain intact; forms retain all fields together. Score history alone retains internal vertical scrolling. |
| Table adaptation | The Java port receives logical measured regions and text scale. Measure intrinsic seat content independently of the previous assigned height; shared PlayerSeatMetrics retains the native heading reserve and frame expansion. Reserve the measured bidding/playing label band above every frame, including hidden labels, before positioning the cells. The useful policy viewport selects the native compact policy. |
| Stable phases | Keep the table footprint for the same match, viewport, language and text scale. Bid selection, fact values, hand size, player turns and collection must not resize the seat frames. Collection overlays and AutoGame toggles do not request a new fit. |
| Geometry ownership | Whist explicitly enables `usesMeasuredSeatFrames`; borrowing its visual theme does not select this policy. Other adapters retain raw seat geometry and own the reservation of their action-label band. |
| Intrinsic reservation | `minimumBoardHeight` exposes the native requirement independently of allocated `boardHeight`. The adapter combines it with measured non-board flow, prepares the hidden table at that height and commits one fit. Previously positioned absolute children cannot enlarge the next hand. |
| Policy viewport | The phone's useful CSS height, or the desktop native reference height, selects compact/short-window policy. Enlarging the logical scene for fitting cannot change that policy. JVM and static-page adapters use the same geometry projection. |
| Paging controls | Navigation inherits explicit surface colors, including disabled states. Compact outlines sit inside 48-unit touch regions and remain clear of the complete localized label. |
| Keyboard and lifecycle | Follow visual-viewport offsets when the keyboard pans the page. Observe root text changes; coalesce callbacks and disconnect observers when the adapter is disposed. |
| Compatibility | Whist opts into the fitted surface. Existing consumers and immutable exports retain their admitted adapter until a new runtime/test package is qualified. |

```mermaid
flowchart LR
    Viewport[Visual viewport and safe areas] -->|available height and width| Fit[Proportional fit]
    Font[Root text preference] -->|rem roles| Measure[Measured content]
    Pages[Bounded content pages] -->|complete visible content| Measure
    Measure -->|required height| Fit
    Native[Shared native geometry] -->|seat cells and action bands| Scene[Logical table]
    Scene -->|measured regions| Fit
    Fit -->|one scale| Surface[Fixed-height surface]
```

<details>
<summary><strong>Legend — measured fit and independent native acceptance</strong></summary>

- Controlled components verify fitting, ownership and paint continuity with independent observations.
- One illustrated real-game journey checks deposits and collection; components own resolution and player-count combinations.
- Native glyph and same-device acceptance remain separate from browser measurements.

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
- Logical agreement and browser captures do not establish native font identity. The [remaining acceptance](../feedback/platform/ATF_UiBrowser.md#web-16-responsive-game-surface-and-menu-typography) compares an identified APK and Chrome on the same Android; iOS is outside this qualification.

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

- Components own the combinations, using explicit preconditions and controlled renderer data without screenshots. [Seat handoff regression](../../atf-ui-browser/tests/seat-handoff.test.mjs) varies text scale, width, anchor, prior frame height and active state through the production measurement adapter; it compares intrinsic demand against an independently unanchored probe. [Table phase continuity](../../atf-ui-browser/tests/table-continuity.test.mjs) drives bidding, AI handoff, human card deposit and collection for three to six seats; it permits fan recentering only after a deposited face and rejects one-unit frame drift.

- Keep illustrated E2E coverage small: one readable viewport and a relevant manual/AutoGame journey, with ordered before/after observations and individual assertions. [Current Web dossier](../../release/WEB/README.md) links original reports by relative path and separates the active flow, reused components, references and rejected diagnostics. Components qualify the combinations; a browser flow confirms their integration without claiming native APK acceptance.

The table menu exposes score history directly in Whist and Rentz through the common menu adapter. Opening history pauses automatic scheduling; closing the dialog resumes the same table without replaying commands. Component checks cover localized labels, one callback per choice, outside-click dismissal and immutable menu plans.

- The Web adapter enlarges the 2–A ranks of regular cards by 50%. It centres indices in the same band, measured with `10`, and limits compact-face ranks to the available space. Card faces, suit symbols and the trump retain their reference dimensions.
- The width of the visible index sets the overlap in the fan, including `10` and 17 cards.
- The Web header retains the APK anchors for the title, progress and trump. Progress and bid summaries, the game menu, the main menu and settings use text enlarged by 50% on Web. The trump tile retains the natural height of its two rows and constrains text to the available width.
- In the Web, the button is the player's only visual prompt to manually bid.
- Touching the table outside the game menu closes the menu. Probe inside and outside targets separately, including after redrawing the table.
- After opponents move, the visible board retains its geometry until the next state is laid out. The component fixture delays measurement just before the player's turn returns. The trump tile retains its position and colours during manual play, AutoGame and collection.
- Player frames retain the same coordinates during bidding, play and collection. The component fixture compares every frame in one-card hands with five and six players, during manual play and AutoGame.
- [Turn continuity](../../atf-ui-browser/tests/turn-continuity.mjs) samples actual manual and automatic tricks at five and six seats. Run it with a JVM classpath or published URL and a new external output directory; each profile has independent storage. It records frame/row identity, displacement, collection and deselection without claiming native pixel acceptance.
- The symbols of the cards use the same face ink in hand, on the table and when collecting. The theme provides the colors, and the Web adapter requires the rendering of symbols as text.
- In Whist Web, explicit bid-summary and selection roles preserve the approved 90% and 75% proportions respectively. The check at 360 and 414 px measures the Normal/Hard selector on the same row as its Romanian label.
- The viewport contract compares phone portrait/landscape, desktop height-limited and width-limited sizes, monotonic scale, narrow-window fallback, and invalid measurements. The browser check reads the actual frame after resize and confirms its centering and scale from the useful viewport.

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

`$MavenClasspath` is the dependency list produced by the Maven [component gate](../testing/README.md). The report links comparisons and inline images to the browser run. [Open parity criteria](../feedback/platform/ATF_UiBrowser.md)

| Test layer | Responsibility |
|---|---|
| Component | Check revisions, refusals, geometry, profile and settlement through HTTP contract or Pages engine with controlled storage and timing. |
| UI Web | Check the Chromium index `10` and access to the last card in a hand of 17 cards, including text at 200%. Check the keyboard bid, rejected touch, AutoGame and post-reload profile. Write `browser-ui-checks.json` and the captures in the running directory. |
| UI desktop | Check in Chrome and Edge with browser zoom 100% and 125%, frame at 1280 × 720, 1920 × 1080 and in a narrow window. Measure the useful viewport and frame position. Confirm visible focus and profile, bid and legal card path from the keyboard. |
| Comparison on Android | Compare APK and Chrome at the same viewport during bidding and play. Check header and trump positions in EN and RO, with card, symbol and no-trump presentations, including enlarged text. Record viewport, density and APK SHA in `paired-android.json`. |
| Reporting | Extent reads the results of each level and attaches the captures of PNG inline. |

The trump tile loads a local subset of Noto Sans Symbols 2 containing the four suit symbols. [OFL licence](../../atf-ui-browser/src/main/web/card-suits-OFL.txt)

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


## Result action typography

Score actions have dedicated shared roles: primary actions use 24 logical units and secondary actions use 21, a 50% increase over the legacy 16/14 roles. Android consumes sp and Web consumes rem; user accessibility scaling applies once.

- The native adapter uses `ScreenViews.scoreActionButton` or `addScoreAction`. Wrapped labels use content height with a minimum 48-unit touch target; fixed-height quiet controls remain separate.
- The Web adapter uses the same exported `ScoreTypography` tokens. Whist fits the complete score page into usable height, including enlarged localized actions. Only score history retains internal vertical scrolling.
- Numeric columns, history cells, card ranks, generic dialogs and other menus keep their own roles. Game adapters own localized captions, confirmed values and callbacks.
- Consumer tests execute the delivered renderer and compare the actual AAR/JAR roles. Cover RO/EN, short windows, enlarged text, reachable actions, unchanged callback order and rejection of stale or double-scaled styles.


## Shared menu and history adapters

| Contract | Android adapter | Browser adapter |
|---|---|---|
| Localized menu plan | Bind immutable TableMenuContent entries to lifecycle-owned callbacks. | Bind the same entry IDs, labels and order through menuFromEntries. |
| History appearance | Pass HistoryAppearance to the shared ScoreHistoryView. | Apply its exported CSS tokens to the shared history renderer. |
| Visibility | The game defines confirmed-result availability; the platform hides Stop when automation is off. | The same availability applies without inventing unsupported in-game routes. |

The regular history profile removes bold headings and uses two logical units with the Whist divider color. Existing callers retain the legacy native constructor and the unchanged default Web appearance. Appearance is per table; clearing it restores defaults without changing unrelated styles.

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
