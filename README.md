# Whist Lab

## Overview

Whist Lab is a local trick-taking game for 3–6 players and a laboratory for verifying its rules, interfaces and playing policies. Android and browser editions use the same Java engine; the project keeps game correctness, rendered behavior and release qualification as distinct verification responsibilities.

A turn begins with the player’s hand and public plays. The player follows suit when possible. The engine resolves the completed trick and identifies who leads next. [Game rules](docs/game/README.md) · [Proof for one trick](docs/testing/ATF_TestingGuide.md#one-trick-proof)

## Game

- **[Download APK 0.26.0](https://github.com/crististefanita/whist/releases/download/v0.26.0/WhistLab-0.26.0.apk)**
- **[Play on iPhone, Android or desktop](https://crististefanita.github.io/whist/)**

## Module map

### One game, two active interfaces

The game engine owns legal play and state. Three presentation modules separate portable contracts from Android and browser rendering. Game-specific projections remain with the game; shared calculations do not make painted pixels identical by themselves.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    GAME["Game adapter"]
    CORE["card-table-core"]
    ANDROID["Android adapter"]
    WEB["Web adapter"]
    APK["APK"]
    BROWSER["Browser"]
    GAME -->|supplies| CORE
    CORE -->|defines| ANDROID
    CORE -->|defines| WEB
    ANDROID -->|renders| APK
    WEB -->|renders| BROWSER
    WEB -->|packages for| IOS["Local iOS"]
```

<details>
<summary><strong>Legend — commands, state and display</strong></summary>

- The flow describes runtime responsibilities, not build dependencies.
- The engine validates commands and exposes state; adapters own screen interaction and platform measurements.
- Android uses the native table UI.
- The browser runs through a local JVM server or a TeaVM Web Worker; local iOS bundles the complete static interface and engine in WKWebView, without a game backend.
- The portable geometry and typography contracts require separate rendered checks for fonts, insets and touch targets. [Android–Web contract](atf-ui-browser/README.md#what-android-and-web-share)

</details>

<details>
<summary><strong>Installation and local storage</strong></summary>

- Android installs the APK above.
- On iPhone or iPad, open the Web link in Safari and use **Share → Add to Home Screen** (enable **Open as Web App** if offered).
- Open the installed Web app online once to prepare offline play; profile and match remain in local site storage. [Installation and storage](atf-ui-browser/README.md#install-on-iphone-android-or-desktop)

</details>

### At a glance — modules and responsibilities

| Area | Modules or source paths | Responsibility |
|---|---|---|
| Rules and policy | `game-core`, `whist-presentation`, `ai-lab`, `card-table-names` | Legal commands, scoring, Whist projections and offline policy evaluation. |
| Shared presentation | `card-table-core`, `card-table-android` (`whist-lab-app/atf-card-table-ui/`), `card-table-web` (`atf-ui-browser/`) | Portable table contracts with platform-specific Android and Web rendering adapters. |
| Applications | `app`, `ios/` | Android client and a local iOS WebKit host; the browser renderer and bundled iOS interface come from `card-table-web`. |
| Verification | `atf-validation`, `atf-test-android`, `test-audit`, `atf-tests` | Rule validation, Android scenarios, component evidence and project governance. |
| Release | `release-tools`, `scripts/`, `release/` | RAG qualification, build orchestration and the current delivery dossier. |

The local iOS app reuses the bundled browser interface; `ios-bridge` supports independent translated-engine reference tests. iOS release qualification remains parked, and Android–iOS feature and display parity is not established. [iOS scope](docs/platform/ATF_iOSDelivery.md)

### Engine and platforms

This map highlights application-to-engine dependencies and the bundled iOS renderer. The browser path is described above; the experimental iOS bridge remains visible because it is declared by the default Gradle build.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    app["Android app"]
    card_table_android["card-table-android"]
    ios["iOS · local WebKit"]
    card_table_web["Shared UI bundle"]
    ios_bridge["ios-bridge"]
    game_core["game-core"]
    whist_presentation["Whist projection"]
    card_table_names["card-table-names"]
    app -->|uses| card_table_android
    app -->|uses| game_core
    app -->|uses| whist_presentation
    ios -->|uses| card_table_web
    ios_bridge -->|exposes| game_core
    game_core -->|uses| card_table_names
    classDef parked fill:#f5f5f5,stroke:#777,stroke-dasharray:4 3
    class ios,ios_bridge parked
```

<details>
<summary><strong>Legend — dependency direction and release scope</strong></summary>

- Arrows point from consumer to dependency.
- The module inventory and dependency configurations below are checked against the POMs and Gradle files.
- `game-core` owns rules, scoring and AI decisions.
- A playing policy receives its own hand and public table information; offline evaluation belongs to `ai-lab`.
- Android owns screens, preferences and checkpoints. iOS packages the same complete shared interface and engine used by the static browser adapter.
- The Java bridge is reference-test support; native rendering, persistence and signed distribution keep separate acceptance criteria. [Platform scope](docs/platform/ATF_iOSDelivery.md)

</details>

| Area | Owner and guide |
|---|---|
| Rules and policies | [game-core](whist-lab-app/game-core/README.md) · [card-table-names](whist-lab-app/card-table-names/README.md) · [ai-lab](whist-lab-app/ai-lab/README.md) |
| Interfaces and local adapters | [Android](whist-lab-app/app/src/main/java/ro/whistlab/app/README.md) · [Core](whist-lab-app/card-table-core/README.md) · [Android table adapter](whist-lab-app/atf-card-table-ui/README.md) · [Web](atf-ui-browser/README.md) · [Local iOS](ios/README.md) |
| Validation and device scenarios | [atf-validation](atf-validation/README.md) · [atf-test-android](atf-test-android/README.md) |
| Verification and audit | [atf-tests](atf-tests/README.md) · [test-audit](whist-lab-app/test-audit/README.md) · [JVM build](whist-lab-app/algorithm-build/README.md) |
| Execution and delivery | [Scripts](scripts/README.md) · [Release tools](release-tools/README.md) · [Release catalog](release/README.md) |

<details>
<summary><strong>Verified Maven and Gradle declarations</strong></summary>

| Build | Declared modules |
|---|---|
| Maven | atf-validation, atf-test-android, release-tools, atf-tests |
| Gradle | app, game-core, whist-presentation, card-table-core, card-table-android, card-table-web, card-table-names, ai-lab, test-audit, ios-bridge |
| Gradle JVM | game-core, ai-lab, card-table-names, test-audit |

Direct dependencies use the configuration declared by the consuming module.

| Build | Consumer | Configuration | Direct dependencies |
|---|---|---|---|
| Maven | atf-validation | compile | atf-core |
| Maven | atf-validation | test | atf-test-kit |
| Maven | atf-test-android | compile | atf-core, atf-reporting, atf-test-kit |
| Maven | atf-test-android | test | atf-console |
| Maven | release-tools | test | atf-test-kit |
| Maven | atf-tests | compile | atf-test-kit, atf-core, atf-test-android, atf-reporting, atf-governance-kit |
| Maven | atf-tests | test | atf-validation, release-tools |
| Maven | atf-tests | test | atf-console, atf-mock |
| Gradle | app | implementation | game-core, card-table-android, whist-presentation |
| Gradle | app | testImplementation | card-table-core |
| Gradle | card-table-android | api | card-table-core |
| Gradle | card-table-web | api | card-table-core |
| Gradle | card-table-web | implementation | card-table-names |
| Gradle | whist-presentation | api | game-core, card-table-core |
| Gradle | game-core | implementation | card-table-names |
| Gradle | game-core | testImplementation | ai-lab |
| Gradle | ios-bridge | implementation | game-core |
| Gradle | ios-bridge | testImplementation | whist-presentation |
| Gradle | shared fixtures | testImplementation | test-audit |

The Gradle table describes default-build modules and direct dependencies between them. The `shared fixtures` row describes shared test configuration. Maven lists direct dependencies from the ATF group and uses `compile` when a POM omits scope.

</details>

### From source to release

Build output and acceptance evidence have separate owners. A JVM result establishes the exercised contract; device or browser acceptance requires its own platform observation.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Gradle["Gradle"]
    APK["Android APK"]
    JVM["JVM components"]
    Maven["Maven ATF"]
    ReleaseTools["Release tools"]
    Platform["Android · Web"]
    Evidence["Assertions"]
    Gate["Qualification"]
    Dossier["Dossier"]
    Gradle -->|packages| APK
    Gradle -->|tests| JVM
    Maven -->|checks| Evidence
    JVM -->|comparisons| Evidence
    Maven -->|runs| ReleaseTools
    APK -->|candidate| Gate
    Platform -->|observations| Evidence
    Evidence -->|acceptance| Gate
    ReleaseTools -->|advises only| Gate
    Gate -->|records| Dossier
```

<details>
<summary><strong>Legend — what qualification establishes</strong></summary>

- Gradle builds the Android application and runs JVM checks.
- Maven adds the ATF modules, Android scenarios and project governance; browser probes follow their own adapter guide.
- Extent records assertions and diagnostics for the selected checks.
- A component result does not stand in for painted geometry or device behavior.
- RAG qualification relates the selected checks to source and candidate identity.
- The dossier retains APK provenance, qualification and download verification; it is the release record rather than a general project overview. [Qualification contract](docs/testing/ATF_ReleaseQualification.md)

</details>

## Verification and guides

From the repository root, use Java 21, PowerShell 7 and Node.js. The quick collection prepares an isolated run and checks rules and public contexts; consult the collection guide before choosing broader regression, device or research work.

```powershell
.\scripts\run-whist-collection.ps1 -Collection quick
```

<details>
<summary><strong>Technology stack — runtime, reporting and verification</strong></summary>

| Technology | Responsibility in Whist | Canonical declaration |
|---|---|---|
| Java 21 · Java 17 bytecode targets | Maven ATF, validation and release tooling run on Java 21; Android and shared Gradle modules target Java 17. | [Maven compiler](pom.xml) · [Android UI module](whist-lab-app/atf-card-table-ui/build.gradle) |
| Maven · Gradle 9.6.1 | Maven owns the ATF reactor; the pinned Gradle wrapper builds the Android app, shared presentation and JVM policy modules. | [Maven reactor](pom.xml) · [Gradle wrapper](whist-lab-app/gradle/wrapper/gradle-wrapper.properties) |
| Android Gradle Plugin 9.5.0 · Android SDK 36 | Builds the native application and reusable Android table widgets. | [Gradle build](whist-lab-app/build.gradle) · [Android app](whist-lab-app/app/build.gradle) |
| SwiftUI · WKWebView · Xcode | Hosts the complete shared interface locally; platform storage and rendering require native acceptance. | [Native project](ios/project.yml) · [iOS workflow](.github/workflows/ios.yml) |
| TeaVM 0.15.0 | Compiles the Java game path for browser and bundled iOS execution. | [Browser dependencies](atf-ui-browser/pages/teavm-dependencies.xml) |
| Web App Manifest · Service Worker | Installs the browser edition on the home screen and admits a complete, hash-verified offline runtime. | [Installable Web edition](atf-ui-browser/README.md#install-on-iphone-android-or-desktop) |
| J2ObjC 3.1 | Translates the engine for reference conformance tests; it is not linked into the production iOS interface. | [Reference staging](ios/scripts/prepare-shared-core.sh) |
| Checkstyle · PMD/CPD · SpotBugs · ArchUnit | Native static analysis and compiled dependency governance; findings require source review. | [Quality contract](docs/governance/source/ATF_StaticAnalysis.md) · [Maven profile](pom.xml) |
| JaCoCo | Measures instruction, line and branch execution for a selected test cohort. | [Coverage guide](docs/governance/ATF_TestCoverage.md) · [Maven profile](pom.xml) |
| JUnit Jupiter 5.11.0 · JUnit 4.13.2 | Maven governance/scenario tests and Gradle unit/component tests. | [Maven versions](pom.xml) · [Gradle audit fixtures](whist-lab-app/test-audit/build.gradle) |
| ATF Reporting · ExtentReports 5.1.2 | Publishes auditable HTML for selected component and platform suites. Unit tests remain outside Extent. | [Reporting library contract](lib/README.Reporting.md) · [test-audit](whist-lab-app/test-audit/README.md) |
| Playwright for Java 1.49.0 · Node.js | Headless browser interaction, static-site checks and offline policy tooling. | [Playwright dependency](atf-tests/pom.xml) · [Browser checks](atf-ui-browser/README.md) · [AI laboratory](whist-lab-app/ai-lab/README.md) |
| GitHub Actions | Builds and deploys the static browser edition from `main`; provides source-pinned component qualification and a separate native iOS engineering workflow. | [Pages workflow](.github/workflows/whist-pages.yml) · [Component qualification](.github/workflows/whist-components.yml) · [iOS engineering](.github/workflows/ios.yml) |
| PowerShell 7 | Coordinates isolated verification, RAG and release preparation. | [Script entry points](scripts/README.md) · [Release tools](release-tools/README.md) |

The versions above summarize the current build declarations; the linked POMs, Gradle files and dependency manifests remain authoritative.

</details>

### Change, proof and maintenance

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Change["Changed<br/>contract"]
    Owner["Owning<br/>module"]
    Checks["Scoped<br/>checks"]
    Review["Evidence<br/>review"]
    Guide["Current<br/>guide"]
    Feedback["Active<br/>gap"]
    Change -->|locate| Owner
    Owner -->|select| Checks
    Checks -->|inspect| Review
    Review -->|accepted| Guide
    Review -->|incomplete| Feedback
    Feedback -->|correct| Owner
```

<details>
<summary><strong>Legend — governance and lasting documentation</strong></summary>

- Governance checks module facts, source/test conventions, documentation structure, links and edition parity.
- Behavior and platform tests establish their own contracts.
- Select research collections for policy evidence; compare controlled inputs and declared limits before interpreting strength.
- Release acceptance remains a separate decision.
- Update the owner guide when a fix changes a lasting contract.
- Keep unresolved acceptance criteria in feedback and remove completed-result narration.
- EN/RO editions preserve paths, commands and diagram topology.

</details>

| Question | Guide |
|---|---|
| Which checks should run? | [Test strategy](docs/testing/README.md) · [Module × level matrix](docs/testing/ATF_TestingGuide.md#detailed-module--test-level-matrix) · [Collections](docs/testing/execution/ATF_Collections.md) · [Android](docs/testing/ATF_Android.md) |
| Where is the evidence for the latest delivery? | [Android release audit](release/README.md#reading-the-audit) · [Web test dossier](release/WEB/README.md) |
| What protects code and documentation? | [Quality governance](docs/governance/README.md) · [Documentation standard](docs/governance/ATF_Documentation.md) |
| Where do configuration and generated paths belong? | [Project configuration](config/README.md) · [Execution and reuse](docs/testing/execution/ATF_CollectionExecution.md) |
| How are play and policy evaluation defined? | [Rules](docs/game/README.md) · [AI architecture](docs/ai/README.md) |
| Where are deeper contracts and open gaps? | [Documentation index](docs/README.md) · [Active feedback](docs/feedback/README.md) |

Dependency contracts and provenance are collected in the [local library index](lib/README.md).

## Reusable governance

The [library contract](docs/governance/ATF_Governance_Library.md) and [integration guide](lib/README.Governance.md) separate shared rules from local policies. Project JUnit wrappers retain selection, negative fixtures and additional requirements.
