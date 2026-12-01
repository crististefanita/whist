# iOS parity with Android

## Overview

The local iOS application embeds the shared rules engine through J2ObjC and presents a basic SwiftUI interface. It is not a feature-complete or visually equivalent Android port. Native simulator success qualifies only the commands, state and journey actually exercised; RAG remains unchanged.

<a id="ios-presentation-parity"></a>

## IOS-01 — reusable presentation and complete feature parity

| Boundary | Current difference | Required closure |
|---|---|---|
| Table and cards | SwiftUI uses a vertically scrolling summary, fixed card frames and text faces; Android uses shared table geometry, card ink, actor badges and typography. | Consume the portable presentation contract through an iOS renderer. Compare the same public checkpoint, available logical viewport, locale and text scale; measure seats, held/played cards, header, trump, labels and hit areas. |
| Actor and collection | The iOS bridge advances computer actions in one call; it does not expose the Android animation sequence or AutoGame cancellation. | Present each accepted move with the shared pacing and collection contract. Cover late callbacks, manual cancellation, pause/resume and the last trick before score. |
| Menus and setup | iOS opens setup directly and defaults to Romanian Whist; Android opens the home menu and defaults to Oh Hell. Language follows the device locale in iOS. | Reuse menu content, setup defaults and explicit persisted RO/EN selection. Preserve navigation, name validation, retained choices and game continuation. |
| Local features | iOS stores the active checkpoint but has no matching profile, achievements, notifications or high-score routes. | Adapt the existing repositories, catalog, progression and idempotent result admission to local iOS storage; preserve command ownership and corruption recovery. |
| Score and history | iOS lists scores and history without the Android score calculation route, missed-bid diagonal or streak-cell rectangle. | Reuse score/history projection and markings, including cumulative totals, five-hand rewards/penalties and the final hand. |

Do not reproduce Android geometry as unrelated Swift constants or declare visual parity from equal source hashes. A bridge projection can pass while the renderer, navigation or storage feature is missing.

<a id="ios-conformance-parity"></a>

## IOS-02 — shared conformance cases and native acceptance

| Level | Required mechanism | Evidence boundary |
|---|---|---|
| Shared components | One set of legal checkpoint fixtures, action scripts, expected score/history values and normalized presentation observations, evaluated through Android and iOS adapters. | Same case IDs, preconditions and evaluated expected/actual comparisons. Missing platform actions remain explicit failures or unimplemented cases, never successful skips. |
| Translation components | Run state, validation and checkpoint regressions against the translated engine as well as the original JVM engine. | Java tests do not establish native constructor, equality, collection or numeric semantics. Retain the source/staged identity and the exact native toolchain. |
| Rendering | Common logical coordinates and text roles, followed by small paired native samples. | Use the same hand, viewport, RO/EN and normal/enlarged text; compare content bounds, card indices, clipping and rendered captures. System chrome and safe areas are measured separately. |
| E2E | Short local journeys for menu/setup, manual and automated play to score, history and reopen/resume. | At most two hands per sanity journey. Keep steps, assertions and inline captures; resolution/player combinations belong primarily in components. |

A shared human-advice fixture is consumed by both JVM and XCTest components. The remaining native XCTest cases and one journey are a baseline, not a 1:1 mapping of the Android suites. A common engine is useful reuse, but it does not cover the absent iOS presentation and application owners.

[Native implementation](../../ios/README.md) · [Android contracts](ATF_Android.md) · [Portable presentation](ATF_CardUi_Extraction.md) · [Test strategy](../testing/ATF_TestingGuide.md)
