# iOS parity with Android

## Overview

The local iOS adapter now packages the complete shared interface and TeaVM engine in WKWebView. Native qualification of this adapter is in progress; source reuse does not establish complete rendered Android parity. RAG remains unchanged.

<a id="ios-presentation-parity"></a>

## Governed adapter implementation

The implementation uses the existing complete shared renderer rather than a second SwiftUI game interface. A bundled TeaVM engine and the existing menu, table, profile, achievement, ranking and history modules run locally in WKWebView. Native code owns only bundled-asset admission, loopback delivery, safe-area measurement, text adaptation, bounded frame scheduling, WebKit lifecycle and persistent local origin.

```mermaid
flowchart LR
    Rules["Shared Java rules and presentation"] -->|compiles| Bundle["Source-bound local UI bundle"]
    Bundle -->|renders through| Web["Browser adapter"]
    Bundle -->|renders through| IOS["WKWebView adapter"]
    Rules -->|projects through| Android["Android renderer"]
    Cases["Shared component cases"] -->|checks| Bundle
    Cases -->|checks| Android
```

<details>
<summary>Legend — reused behavior and native ownership</summary>

The bundle contains the engine, fonts, cards and interface assets; it does not fetch the public website during play. The native host serves only admitted packaged files on loopback, keeps the origin stable for local storage, and rejects outside navigation. The previous native bridge remains reference-test support, not a second production engine.

</details>

| Control | Required check before closure |
|---|---|
| Bundle provenance | Compare owned production inputs and every packaged file hash; reject missing, changed, escaping or unlisted assets before loading WebKit. Documentation-only changes must not invalidate an unchanged renderer bundle. |
| Local-only execution | Start without a game backend or public-site navigation. Restrict HTTP requests to the packaged asset namespace and preserve Worker/module/font loading on the same origin. |
| Durable local state | Reopen the same origin after process termination and retain name, language, checkpoint, achievement IDs/progress and rankings. Refuse an occupied local port rather than silently selecting a new storage origin. |
| Runtime coverage | Reuse compiled-engine and renderer components for combinations. Native components exercise the real Worker, storage, mounted record menus and human-to-AI playback; one short UI journey covers setup, manual/AutoGame play, score/history and reopening. |
| Visual acceptance | Measure a matched checkpoint and logical viewport on Android and iOS, including safe areas, RO/EN and enlarged text. Keep IOS-01/IOS-02 open for any unmeasured or mismatching surface. |

[WKWebView](https://developer.apple.com/documentation/webkit/wkwebview) · [Local ATS exception](https://developer.apple.com/documentation/bundleresources/information-property-list/nsapptransportsecurity/nsallowslocalnetworking)

## Acceptance ownership

| ID | Owner | Gate before closure |
|---|---|---|
| IOS-01 | iOS adapter and shared presentation owners | A complete local interface plus matched Android/iOS observations of geometry, glyphs, controls, animation and persisted local features. |
| IOS-02 | Component and native verification owners | Shared case IDs and legal checkpoints, real platform execution, explicit expected/actual comparisons and one short native journey with source-bound captures. |

Every result retains the source commit, owned-input fingerprint, native toolchain and original test outcome. A failed or unexecuted platform case remains open; unrelated Android, Web and release gates are not weakened. Simulator qualification does not establish physical-device installation or distribution.

## IOS-01 — reusable presentation and complete feature parity

| Boundary | Current difference | Required closure |
|---|---|---|
| Table and cards | The WKWebView adapter now consumes the shared geometry, card ink, actor and typography modules; native proportions and glyphs require qualification. | Consume the portable presentation contract through an iOS renderer. Compare the same public checkpoint, available logical viewport, locale and text scale; measure seats, held/played cards, header, trump, labels and hit areas. |
| Actor and collection | Shared pacing, lifting, collection and AutoGame are now bundled; native scheduling and cancellation require acceptance. | Present each accepted move with the shared pacing and collection contract. Cover late callbacks, manual cancellation, pause/resume and the last trick before score. |
| Menus and setup | The shared home, Oh Hell defaults and explicit persisted RO/EN selection are implemented; the native menu and keyboard path is being qualified. | Reuse menu content, setup defaults and explicit persisted RO/EN selection. Preserve navigation, name validation, retained choices and game continuation. |
| Local features | The existing profile, checkpoint, achievement, notice and ranking owners are bundled; native process-restart durability is being qualified. | Adapt the existing repositories, catalog, progression and idempotent result admission to local iOS storage; preserve command ownership and corruption recovery. |
| Score and history | The shared score calculation route, history grid, missed-bid diagonal and streak rectangle are bundled; native rendering remains to be observed. | Reuse score/history projection and markings, including cumulative totals, five-hand rewards/penalties and the final hand. |

Do not reproduce Android geometry as unrelated Swift constants or declare visual parity from equal source hashes. A bridge projection can pass while the renderer, navigation or storage feature is missing.

| Remaining rendering boundary | Required correction and regression |
|---|---|
| Initial bid-strip viewport | The advised bid can remain outside the visible band after a prepared view is committed on WebKit. Restore initial recommendation visibility after committed layout; preserve later manual scrolling and do not change the selected advice. Cover an overflowing long hand as well as a non-overflowing short hand. |
| Trump suit ink | The bundled renderer requests monochrome suit text while the shipped Android trump tile can use platform emoji ink. Define one explicit reusable trump-ink contract and compare the same suit at normal/enlarged text; do not silently change the approved Android reference or infer glyph identity from equal card IDs. |

<a id="ios-conformance-parity"></a>

## IOS-02 — shared conformance cases and native acceptance

| Level | Required mechanism | Evidence boundary |
|---|---|---|
| Shared components | One set of legal checkpoint fixtures, action scripts, expected score/history values and normalized presentation observations, evaluated through Android and iOS adapters. | Same case IDs, preconditions and evaluated expected/actual comparisons. Missing platform actions remain explicit failures or unimplemented cases, never successful skips. |
| Translation components | Run state, validation and checkpoint regressions against the translated engine as well as the original JVM engine. | Java tests do not establish native constructor, equality, collection or numeric semantics. Retain the source/staged identity and the exact native toolchain. |
| Rendering | Common logical coordinates and text roles, followed by small paired native samples. A long hand may scroll horizontally like the Android reference; verify vertical containment and reachability rather than requiring every card to fit simultaneously. | Use the same hand, viewport, RO/EN and normal/enlarged text; compare content bounds, card indices, clipping and rendered captures. System chrome and safe areas are measured separately. |
| E2E | Short local journeys for menu/setup, manual and automated play to score, history and reopen/resume. | At most two hands per sanity journey. Keep steps, assertions and inline captures; resolution/player combinations belong primarily in components. |

The shared fixture catalog supplies Android advice expectations, legal saved states and independently evaluated JVM scores. The same executable conformance driver runs on the host and in the native WebKit Worker; translated-engine reference tests remain separate. IOS-02 closes only after native execution and paired rendered acceptance, not from equal source files or a successful host run.

[Native implementation](../../ios/README.md) · [Android contracts](ATF_Android.md) · [Portable presentation](ATF_CardUi_Extraction.md) · [Test strategy](../testing/ATF_TestingGuide.md)
