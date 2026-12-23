# Card Table Browser adapter

## Overview

Whist uses the Java engine and portable table contracts in both APK and browser. Web runs either via local JVM server or as a static site with the engine compiled via TeaVM. Rentz and Hold'em integrate fixed versions of the Web library through their own adapters.

**Quick links** · [Android–Web contract](#what-android-and-web-share) · [Run on the Web](#web-execution-paths) · [JAR and AAR](#adapter-library) · [Verification](../docs/platform/ATF_BrowserPresentation.md#verification)

## Mechanism map

| Owner guide | Responsibility |
|---|---|
| [Browser presentation and adapter contracts](../docs/platform/ATF_BrowserPresentation.md) | The browser adapter applies shared table, typography and interaction policies to measured DOM content. |

<a id="what-android-and-web-share"></a>

## What Android and Web share

| Shared presentation contract | Responsibility |
|---|---|
| Actor label | An optional consumer-owned `actorLabel` preserves the visible game action, including the human seat. Hidden headings are excluded before layout. |
| Seat text | `SeatTypography` supplies roles; measured text fits horizontally without changing row height. |
| Seat measurement | Fitted native-style names and facts keep one line, complete text and a stable intrinsic height across unknown, one-digit and two-digit values. Intrinsic probes reset every inset, including inherited bottom anchors, before measuring automatic height. Prepared and mounted frames therefore use the same measurement. |
| Score text | `ScoreTypography` supplies logical sizes to native sp and Web rem adapters; accessibility scaling applies once. |
| Frame identity | Prepared redraws keep the view, board, header, trump, compatible seat rows and deposited faces mounted. A delegated unchanged hand retains its fan, face nodes and scroll; incompatible tables and changed hands mount fresh content. |
| Input ownership | The adapter disposes the old hand owner before preparing a view and binds one owner to the committed fan. Disposed replies and lift completions cannot paint or submit a command; ordinary cancellation keeps the current listener usable. Fresh menu callbacks retain the open state. |
| Trick continuity | Native-style tables attach controls only for visible actions. Automatic-only and action-free states create no empty sibling or extra flex gap; real bidding controls and legacy prompts remain visible. |
| Component boundary | Checks execute the delivered constructor and adapters. Native raster and painted geometry have separate platform acceptance. |

The two interfaces share game rules and portable table calculations. Each adapter measures and draws with the tools of its platform.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Android["Android interface"]
    Web["Web interface"]
    Engine["Whist engine"]
    Table["Table model"]
    Android -->|command| Engine
    Web -->|command| Engine
    Android -->|apply| Table
    Web -->|apply| Table
```

<details>
<summary><strong>Legend on rules, geometry and rendering</strong></summary>

- The engine validates the bids and the cards, settles the score and sets the actor.
- Adapters publish visible table state and available player actions.
- The table model includes geometry, fan, card appearance and timing.
- Android applies it through Views, and Web through font measurements and DOM elements.
- Typography and system insets shall be measured separately.
- Samples with the same inputs check the formulae, and the APK-browser comparison on the device measures the rendered result. [Display components](../docs/testing/components/ATF_DisplayComponents.md)

</details>

<a id="web-execution-paths"></a>

## Web execution paths

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Page["Table in browser"]
    Http["JVM server"]
    Worker["Web Worker"]
    Adapter["Whist adapter"]
    Engine["Java engine"]
    Page -->|dispatches through| Http
    Page -->|send through| Worker
    Http -->|calls| Adapter
    Worker -->|calls| Adapter
    Adapter -->|executes| Engine
```

<details>
<summary><strong>Legend on the route of controls and local data</strong></summary>

- JVM server runs the game in local process and serves Web resources.
- The server owns each match session and associates it with its browser tab.
- The static site loads the adapter and engine compiled into JavaScript.
- The messages to Web Worker remain on the device.
- Local transport keeps the profile and checkpoint through browser storage.
- The diagram follows a command; its response returns the revision, legal options and public state through the same transport. [Transport of the static edition](pages/web/local-transport.mjs)

</details>

| Layer | Responsibility |
|---|---|
| [The game contract](src/main/java/ro/cardtable/browser/BrowserGame.java) | Publishes seats, permitted cards, legal commands and scores. Each game engine owns validation. |
| [Server](src/main/java/ro/cardtable/browser/BrowserServer.java) | Serves same-origin resources, isolates matches by tab, validates revisions and rejects repeated commands. |
| [Geometry](src/main/java/ro/cardtable/browser/BrowserGeometry.java) | Apply the Java plan used in Android for seats and fans. Whist measures the usable viewport, applies a height-led proportional fit and retains native table geometry; existing consumers keep their legacy adapter. |
| [Adapter Whist](whist/src/main/java/ro/whistlab/browser/WhistBrowser.java) | Uses dealing, AI policies and engine settlement. Recommendations use the same human-player selection as Android. |

## Whist on GitHub Pages

The static edition distributes the Java engine compiled with TeaVM in a Web Worker. The table sends the same commands and reads the same public projection through local messages. After loading resources, bidding, AutoGame and settlement shall not make requests to an API.

| Contract shared with Android | Application in browser |
|---|---|
| [Header typography](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/theme/GameHeaderTypography.java) and [palette](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/theme/TableColors.java) | The adapter transmits the text's roles and colors. The contract applies to the header, menu and table. |
| [Table reservation](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/table/TableLayoutMetrics.java) | Measure the window and keep the same centre reserved for all hands of the variant. |
| [Bidding controls](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/bidding/BidGridMetrics.java) | The bid value and confirmation retain a touch target of 48 logical units. Outlines are inset; column count and the dismissible row follow APK policy. |
| [Move pacing](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/turn/TurnPacing.java) | Each automatic card appears after the delay defined by APK. The adapter plays the actor, card and collection in order produced by the engine. |

[Table contract](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/TableGeometry.java) receives the measured dimensions and phase reservation. Android applies the rectangle in the ViewGroup, and the web applies it in the DOM.
[Collection curve](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/animation/TrickCollectionMotion.java) assesses progress on Android and provides web-based frames that the browser interpolates.

| Data | Retention in the static edition |
|---|---|
| Language | The Romanian or English option is saved in the browser. The menu, rules, table status and achievements use the texts of the APK. |
| Profiles, Achievements and Rankings | The browser saves the name, progress and leaderboards in the same local record as the game. The leaderboards use the top, the filter by configuration and the AI and Example markings in the APK. |
| Match | The menu allows for the resuming after reopening. The browser saves the checkpoint at each accepted command and uses the same validation as the APK. |
| Site data | Wiping the site storage or changing the browser starts a new profile. If storage is disabled, the session uses the memory of the tab. |

- [Checkpoint codec](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/persistence/GameCheckpointCodec.java) restores distribution, tricks and history at the last accepted command. The identity of the match remains stable and prevents duplication of results. A damaged checkpoint can be removed independently of profile and progress.
- Web Locks serializes writes between supporting tabs. A tab with an outdated revision reloads the checkpoint before its next command. If the browser refuses writing, the game can continue in memory and display the storage error.
- The history displays all hands and total after each hand in column P. A red diagonal marks the missed bid. In column P, a box marks the streak bonus, and a red box marks the penalty.
- Settings use [Same default values as APK](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/screens/MatchSetup.java). The change of language keeps the options on the screen, and the rules dialogue shows the schedule of the option for the selected number of players.
- In the game menu, the current score opens up the history when there are completed hands. At the last score, **Play again** retains the configuration and replaces the local game with a new deal and identifier.
- Player boxes display the name, bid and tricks won from the APK projection. The gold tag shows the playable cards. The total appears in score and history.
- [Hand adapter](src/main/java/ro/cardtable/browser/BrowserHandAdapter.java) sends gestures to the common model used in the APK. The refusal highlights the pressed card and legal options for 1,100 ms. When choosing a legal card, the play follows a 150 ms card lift. The adapter projects the same fan curve and layers as the APK.
- Whist card faces use the Android hand design. The rank and symbol in the corner, the central symbol and the inverted corner shall be proportionately scaled in the trick. Collection animates copies of the card faces away from the table. Accessible text includes the player and the card.
- Whist’s main menu uses the Android locale’s dedication and the same photo, copied from application resources during the build.
- [The contract of the trump box](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/trump/TrumpTileMetrics.java) provides the basic dimensions and typography. Android measures with native font, and Web with Canvas. [Shared text-fit cases](../whist-lab-app/app/src/test/resources/whist-trump-text-fit.tsv) checks both adapters.
- The collection shall apply the time-setting in the common module. The complete trick and the winner's current trick count are in the collection event. The hand is laid out again immediately after a card is played, and the stable table contains the cards in the current trick. Resize can remove the temporary drawing, and the next card retains its scheduled delay.
- AutoGame is activated for the current hand. Pending commands and open dialogs pause scheduling while preserving selection; completion resumes it only when both owners release the gate. Deselection cancels the next decision and committed moves finish. A rejected automated command stops without retries. Score and the main menu clear selection.

- The build requires PowerShell 7, JDK 21, Maven and the achievement-catalog generator. `$WorkRoot` and `$EvidenceRoot` indicate external directories.
- The Node.js check verifies the public inventory and play through the compiled engine. For gestures and profile reopening, run the [Playwright scenarios](../docs/platform/ATF_BrowserPresentation.md#verification).

```powershell
$Site = .\atf-ui-browser\Build-WhistPages.ps1 -WorkRoot $WorkRoot
node .\atf-ui-browser\pages\verify.mjs $Site $EvidenceRoot
```

- For bidding changes, AutoGame, language or achievements, run `node .\atf-ui-browser\pages\verify-controls.mjs $Site $EvidenceRoot`. The sample uses the engine compiled and replaces the timer and the browser storage in controlled cases.
- With `verify.mjs`, `--ui-only` selects geometry and move pacing. Supply the Chrome or Edge executable before the option to include rendered checks. `--browser-only` selects only the browser journey and requires that executable.
- For score history and checkpoint compatibility, generate legal data with [WhistRecordsFixture](pages/WhistRecordsFixture.java) and run [checking Pages](pages/verify-records.mjs) with site directory, evidence file and JSON data file. The fixture compiles with the JVM launcher and `ScoredHandFixture` of the application tests. [Paired final play and score history evidence](../artifacts/qualification/web-paired-play-history/README.md)
- For language, settings, navigation and Play again, run `node .\atf-ui-browser\pages\verify-navigation.mjs $Site $EvidenceRoot`. The sample also produces a local checkpoint for visual check of resumption from the final score. [Standard Android and Chrome navigation evidence](../artifacts/qualification/web-navigation-reopen/README.md)
- For bookmarking, trick order and resize, run `node .\atf-ui-browser\pages\verify-effects.mjs $Site $EvidenceRoot`.
- For reaction to card pressing, lifting and trick face, run `node .\atf-ui-browser\pages\verify-card-adapter.mjs $Site $EvidenceRoot`. The JVM check and the UI module test consume the same [gestures scenario](../whist-lab-app/card-table-core/src/test/resources/hand-feedback.tsv).
- Use `--contract-only` to check only geometry on phases and curve samples from the compiled artifact. For this selection, omit the browser executable.

The workflow [.github/workflows/whist-pages.yml](https://github.com/crististefanita/whist/blob/main/.github/workflows/whist-pages.yml) builds and verifies the static site before deploying it from `main` through GitHub Actions. After deployment, open the public URL in an anonymous session and verify the assets and the start of a hand.

The Pages workflow uploads the static-site artifact and deploys it through GitHub Pages; it does not require a separate publishing branch. The [TeaVM dependencies](pages/teavm-dependencies.xml) file serves the Pages building independently of the Maven ATF reactor.

## Install on iPhone, Android or desktop

Open the [public Whist game](https://crististefanita.github.io/whist/) online before installing it.

| Platform | Installation |
|---|---|
| iPhone / iPad | Safari: **Share → Add to Home Screen**; enable **Open as Web App** if offered, then **Add**. |
| Android | Chrome: **Install app** or **Add to Home screen**. |
| Desktop | Chrome or Edge: use installation when the site is eligible. |

Browser wording varies. The Android APK remains a separate native package; it cannot be installed on iOS. [Apple installation guide](https://support.apple.com/guide/iphone/iphea86e5236/ios)

The Web edition uses the same local game engine, interface and checkpoint store on every supported browser. Installation does not convert an APK or add a server account.

- Open the installed app online once so its own complete offline cache can be prepared.
- Keep using the installed app for its saved profile; a browser tab and an installed app may have separate storage on iOS.
- Clearing site/app data, private browsing or browser storage eviction can remove saved progress.
- Installation is not a cloud backup.

### Offline admission and updates

The [manifest](pages/web/manifest.webmanifest) fixes the application identity and scope to the project directory. [Packaging](pages/build-offline-app.mjs) records every static asset's size and SHA-256, binds the worker template to the build identity and rejects indirect paths or incomplete icons. Fonts, cards, menus and the engine are packaged locally.

```mermaid
flowchart LR
    ONLINE[Complete online load] -->|downloads| VERIFY[Verify every asset]
    VERIFY -->|admits| CACHE[Versioned project cache]
    CACHE -->|supplies| PLAY[Local engine and saved match]
    UPDATE[New deployment] -->|stages| WAIT[Wait for existing pages to close]
    WAIT -->|resumes| VERIFY
```

<details>
<summary><strong>Legend: admission and activation</strong></summary>

- The cache contains only verified bytes.
- Waiting updates preserve open documents; profiles and checkpoints have their own local store.

</details>

- The [delivery adapter](src/main/web/web-app.mjs) registers only on the matching HTTPS project origin. Native iOS loopback and JVM delivery retain their existing lifecycle.
- The [worker](pages/offline-worker.template.js) verifies the complete download before installing. Failed downloads or cache writes cannot replace the previous complete installation. A new worker neither forces activation nor takes control of an open game.
- Cached resources are verified again before use. Repair accepts only the expected build bytes; a mixed deployment or missing offline resource produces an explicit unavailable response. Unknown URLs and game commands never enter the static cache.
- Profile, language, achievements, rankings and checkpoints remain in the existing local record, outside the asset cache. Close all game windows and reopen online to activate a waiting update. The first load, and recovery after complete browser-cache eviction, require network access.

### Verification boundaries

| Layer | Responsibility |
|---|---|
| Units | Deterministic identities and invalid manifests, without Extent. |
| Components | Real worker and registration adapter with controlled network/cache/message ports; preconditions and original assertions in Extent, without pictures. |
| Browser E2E | One hand, then close and reopen without network; check the same saved profile and score. |
| Safari acceptance | iPhone simulator, separately from native APK/WebKit parity and Apple distribution. |

[Test index](tests/README.md)

## Running locally

Run the project command with PowerShell 7, JDK 21 and the environment Gradle Android configured for the catalog generation. `$WorkRoot` indicates the external directory for the build and profile data. Open the full terminal address in Edge or Chrome.

```powershell
.\atf-ui-browser\Start-WhistBrowser.ps1 -WorkRoot $WorkRoot
```

For a phone connected to the test network, `-ListenAddress $LocalLanAddress` selects the local address accessible. Open the full address in your phone browser.

## Data in the JVM server

| Date | Where to store |
|---|---|
| Name and identifier | On the device, for the same web origin as defined by protocol, host and port. In a new tab, Whist gets his profile back. The browser copy can remake the name if his file is missing from the server. |
| Achievements | In `$WorkRoot/whist-profile-data`, associated with the identifier and credited from the results confirmed by the engine. |
| Party | Independent on the tab. The same tab can resume the game by recharging while the server process is running. |

- Wiping the site data, changing the browser or changing the origin creates a new profile. In private mode, retention follows browser policy.
- Whist generates the catalog in `whist-presentation` without Android configuration and uses `org.json:json:20240205`. `-JsonLibrary` selects a JAR from another directory; `-CatalogSource` reuses output generated from the same checkout.

<a id="package-for-adapters"></a>

## Adapter library

Whist builds Web and APK from sources. The library for other games is exported in two formats with own checks on each consumer.

- Browser 0.7 is the shared pair qualified through the Rentz and Hold’em launchers. [Package, provenance and APK identity](../artifacts/qualification/web-browser-07-shared-package/README.md)
- Pinned Web library 0.6 has consumer evidence from the Rentz launcher. The qualification records the runtime and test JAR identities and the observed Rentz behavior. [Rentz qualification](../artifacts/qualification/web-rentz-pinned-adoption/README.md)
- Hold’em Web 0.5 has downstream evidence for the pinned runtime and tests and the normal adapter. [Hold’em qualification](../artifacts/qualification/web-holdem-pinned-adoption/README.md)

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Shared["Portable<br/>calculations"]
    Native["Android Views"]
    Browser["Server and DOM"]
    Aar["AAR Android"]
    Jar["JAR Web"]
    Native -->|include in| Aar
    Shared -->|enter| Aar
    Shared -->|enter| Jar
    Browser -->|include in| Jar
```

<details>
<summary><strong>Legend on the content of the packages</strong></summary>

- [Android AAR](../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption) contains native widgets, themes and resources and declares its [portable core](../whist-lab-app/card-table-core/README.md) JAR dependency.
- [Web launcher](Start-CardTableBrowser.ps1) builds complete core and Web source roots into separate module JARs, then compiles the game adapter against them.
- It maintains no individual shared-source list.
- The compatibility JAR assembles the server, contracts and DOM resources; each game supplies its engine and projection.
- The Web test archive is exported separately.
- It checks resources, revisions, menus, card lift, collection and browser frames.
- Exported JARs have adjacent SHA-256 files.
- Whist site uses [alt build](Build-WhistPages.ps1), which produces static resources from the Whist adapter and engine.
- Pages test and JARs acceptance by Rentz or Hold'em have different inputs.

</details>

<a id="current-qualified-package-05"></a>

### Published compatibility pair 0.5

The adjacent `browser-build.json` binds this release to its source commit, input inventory and artifact hashes.

- Runtime: [Card Table Browser 0.5](lib/atf-ui-browser-0.5.jar) · [SHA-256](lib/atf-ui-browser-0.5.jar.sha256)
- Shared tests: [Card Table Browser tests 0.5](lib/atf-ui-browser-0.5-tests.jar) · [SHA-256](lib/atf-ui-browser-0.5-tests.jar.sha256)
- Provenance: [browser-build.json](lib/browser-build.json)

The admitted package retains the legacy viewport API with a 414 × 896 logical desktop frame and bounded readability floor. Whist's current source uses the adaptive contract below; existing consumers retain their pin until a new export is qualified. Package identity never implies acceptance of a game's native renderer.

The source packaging plan exports pagination, mounted-board continuity, automation ownership, delayed layout and responsive-dialog components. For a matching export, extract resources and tests externally and set `ATF_BROWSER_WEB_ROOT` and `ATF_BROWSER_RUNTIME_JAR` before running Node. `ATF_COMPONENT_CAPTURE_DIR` collects comparisons and photographs; consumer engine and adapter checks remain separate.

## Whist presentation contracts

| Area | Owning sections |
| --- | --- |
| <a id="adaptive-whist-surface"></a><a id="packaging-and-portable-adapters"></a><a id="portable-web-and-apk-adapter-contracts"></a>Layout and adapters | [Adaptive surface](../docs/platform/ATF_BrowserPresentation.md#adaptive-whist-surface) · [Packaging](../docs/platform/ATF_BrowserPresentation.md#packaging-and-portable-adapters) · [Portable Web and APK contracts](../docs/platform/ATF_BrowserPresentation.md#portable-web-and-apk-adapter-contracts) |
| <a id="action-label-clearance"></a><a id="score-text-and-shared-playback-checks"></a><a id="result-action-typography"></a>Labels and controls | [Action-label clearance](../docs/platform/ATF_BrowserPresentation.md#action-label-clearance) · [Score text and playback](../docs/platform/ATF_BrowserPresentation.md#score-text-and-shared-playback-checks) · [Result actions](../docs/platform/ATF_BrowserPresentation.md#result-action-typography) |
| <a id="shared-menu-and-history-adapters"></a><a id="shared-contract-separate-platform-adapters"></a>Menus and history | [Shared adapters](../docs/platform/ATF_BrowserPresentation.md#shared-menu-and-history-adapters) · [Platform boundaries](../docs/platform/ATF_BrowserPresentation.md#shared-contract-separate-platform-adapters) |

## Verification

- [Browser verification](../docs/platform/ATF_BrowserPresentation.md#verification) defines which checks to run and what evidence to retain.
- [Whist Web acceptance on the standard profile](../artifacts/qualification/whist-web-acceptance/README.md) records the JVM and Pages runs and the anonymous deployment check.
