# Qualification of the Web Adapter

## Overview

[Adapter documentation](../../../atf-ui-browser/README.md) explains the APK, shared-package and Pages paths. This register tracks the remaining comparison on the same Android device.

[The shared three-module plan](ATF_CardUi_Extraction.md#ui-three-module-plan) owns extraction and the main display matrix. The [paired sanity contract](../../testing/components/ATF_TableContinuity.md#paired-sanity-roles) governs essential transitions, ordered roles and capture budgets; same-device rendering acceptance remains separate.

## Qualification on the same device

- **Fractional viewport height.** The display contract defines integer normalization and visible viewport coordinates. [Display contract](../../testing/components/ATF_DisplayComponents.md)
- **Recorded browser sanity.** Edge mobile emulation passed two hands in RO at 393 × 819, with a 16 px root font and visual viewport scale 1.25. The receipt identifies the original source and browser. [Original receipt](../../../release/WEB/e2e/table-sanity/execution.json)

Same-device Android Chrome acceptance remains open; desktop mobile emulation does not close that boundary.

| ID | Remaining sample | Closure criterion |
|---|---|---|
| WEB-07 | Up to two Romanian 1–8–1 hands with four seats, from the same legal checkpoint in APK and Chrome on Android. | Compare legal moves, actor, last card and collection, score and history with adjustments. Check settings, Achievements, Play again and resume after reopening in RO/EN, with normal text and enlarged. |
| WEB-11 | A maximum-size hand in Android Chrome at 360 × 800 and 414 × 896, with enlarged text. | Confirm access to all 17 cards, including A, K, Q, J and `10`. Compare glyphs in hand, on the table and during collection, including browsers without `font-variant-emoji`. The shared component also verifies text-presentation output for every rank/suit pair in the hand and compact-table forms; this does not replace native Chrome rendering acceptance. |

### Remaining evidence on API 28

| Step | Evidence to keep |
|---|---|
| Verify inputs | The archived 0.27.0 APK matches its manifest hash. Reuse its signed Android flows and the archived browser sanity for their original scopes. [APK dossier](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/README.md) · [Web dossier](../../../release/WEB/README.md) |
| Admit the device | Confirm the server route from the runner, the expected serial in state `device`, boot completion and API 28. Record the display profile and use the same disposable user for both clients. [Android preflight](../../../scripts/check-android-release-device.ps1) |
| Compare only the missing paths | Load the same legal checkpoint into both clients. Reuse the ordered bidding, play, score and return-to-control roles. Measure the actual viewport and enlarged text in RO and EN. Use the legal long-hand fixture for the distinct 17-card check. [Sanity plan](../../../config/table-sanity-plan.json) · [Checkpoint fixtures](../../../whist-lab-app/ios-bridge/src/test/resources/android-ios-parity.json) |
| Publish the paired observation | Record the same checkpoint hash, device and display profile for both sides. Retain the APK digest, Chrome version, language, text scale, ordered comparisons and their owned captures in `paired-android.json` and Extent. [Publisher](../../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) |

Use the same useful profile and document the density, scale of text, language, browser version and APK hash. Compare geometry by the reserved areas of the system. Record separately the rounding of edges, font measurement and interactive areas. [Display matrix](../../testing/reporting/ATF_Display.md)

Extend coverage of AI decisions, streaks and playing for zero through component tests with a domain oracle. The screenshot-free continuity oracle also checks successive 8-, 5- and 1-card deals for three to six seats, rejects one-unit frame drift in a later deal, and rejects an AI-owned deposit as authority to remove a card from the human hand. Captures and physical interactions remain part of visual verification. [Test strategy](../../testing/README.md)

- Attach native and web inline captures in Extent, along with distribution, controls and comparisons.
- Select the transitions for the sample on the device based on the already available checks. The continuity component runs under the reporting owner and captures its original Node TAP transcript in Extent; it uses no screenshots. [Components and Playwright](../../platform/ATF_BrowserPresentation.md#verification)

## Shared-package adoption

| ID | Remaining work | Closure criterion |
|---|---|---|
| WEB-15 | Distribution stays deferred until Whist Web acceptance is complete. | Close Whist Web display gaps before packaging or distributing to Rentz/Hold’em. Require explicit measured-frame opt-in and negative checks that borrowing its theme leaves legacy geometry unchanged. Then qualify identical runtime/test bytes in consumers without changing Android artifacts; keep admitted packages immutable. |

## WEB-16 Responsive game surface and menu typography

**P1 · 90/100 · Native-calibrated proportional fitting and portable contracts available; same-device APK/browser acceptance remains open.**

Whist shares native seat, card and animation policies. Preserve that boundary and qualify the physical renderers independently.

- The [viewport policy](../../../atf-ui-browser/src/main/web/viewport.mjs) derives one proportional fit from usable height, width and required logical content. [The DOM adapter](../../../atf-ui-browser/src/main/web/surface-fit.mjs) fits menus and dialogs, pages long content and follows keyboard offsets. Published packages remain immutable.
- Explicit typography roles and [native/Web components](../../../atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java) govern frames, cards, commands and the reserved action-label band. Collection overlays and AutoGame changes must not trigger fitting callbacks.

**Required behavior**

| Surface | Contract |
|---|---|
| Scale | Apply one measured fit to the full scene, including seat text, cards, header, help, selects and score tables. Normalize APK coordinates by density and system insets. Use the actual usable CSS viewport on phones and magnify a native-calibrated reference on desktop. Keep relative font sizes and content intact. |
| Overflow | Fit bidding, play, menus and dialogs in the usable height. Page rules, achievement groups and rankings while keeping text, fields, navigation and manual choices available. Score history alone can scroll vertically inside its panel. |
| Seats and action labels | Keep frames fixed from bidding through play and collection, including successive hand sizes. Check unknown and two-digit values, the four-player upper frames and five-player lower frames. Reserve the localized action band in both phases and check for collisions with bids, frames and the human hand in three-player variants. |
| Dense hand | Preserve the horizontal gesture and access to the first and last cards in a 17-card hand while keeping indices readable. |
| Fit inputs | Select the native policy by usable height and measure the scene's intrinsic demand. Track minimum board reservation, allocated slack and absolute child bounds separately. Preserve intrinsic label height and isolate fitted labels from legacy multiline CSS. Keep the original failing trace when correcting a validator. |

[The shared phase contract](../../testing/components/ATF_TableContinuity.md) owns legal combinations for 3–6 players, every actor and every winner through native/Web adapters. Keep the screenshot-free matrix in components and few illustrated E2E journeys; physical native acceptance remains separate.

**Reusable evidence**

| Layer | What it covers |
|---|---|
| HTTP and engine components | [Surface checks](../../../atf-ui-browser/tests/responsive-surface.test.mjs) cover fixed-height dialogs, paging, callback isolation, localized labels and 1.0×/1.3× text. [Real-engine checks](../../../atf-ui-browser/tests/responsive-game.mjs) retain the same hand across resizing and language changes. |
| Geometry components | [Intrinsic handoffs](../../../atf-ui-browser/tests/seat-handoff.test.mjs) cover prepared/mounted frames and inherited bottom anchors. The [phase trace](../../../atf-ui-browser/tests/table-continuity.test.mjs) covers 3–6 seats and successive 8-, 5- and 1-card deals, including later-deal frame drift and the ownership of played cards. Extent retains the original TAP transcript without screenshots. |
| Lifecycle components | [Hand ownership](../../../atf-ui-browser/tests/hand-lifecycle.test.mjs) and [delayed layout](../../../atf-ui-browser/tests/layout-delivery.test.mjs) isolate stale callbacks, including font completion before layout. |
| Illustrated E2E | The [Web dossier](../../../release/WEB/README.md) holds a short representative journey with before/after deposit checks, AI-to-human handoffs and assertions for frames, fact rows and deposited faces. |

**Remaining acceptance**

| Surface | Required observation |
|---|---|
| Layout and text | Record visible bounds and scroll ranges on compact and desktop profiles. Include three-player labels and dense hands. Compare intrinsic seat sizes and native heading/frame reserves. Confirm that options inherit the selected-value text role, dialogs apply text scale once, and score cells distinguish bid, tricks, hand delta and total. |
| Paging and paint | Verify compact outlines, contrast and actual dismissal in both languages and enabled/disabled states. Keep Previous/Next distinct from Close. At 3–6 seats compare headers, trump, seat rows, painted text, hand nodes, scroll and deposited faces across AI/human handoffs. |
| Same-device comparison | Open the same saved checkpoint and home/setup menus in the APK and Chrome on one Android device. Use a compact profile, RO/EN and normal/enlarged text. Add a desktop browser profile. Capture viewport, density, browser/APK identity, text, bounds, scroll verdicts and visible game facts in Extent with inline images. |
| Verdict | Leave native acceptance open while the paired comparison is pending or any widget reports an error, even with zero assertion failures. Record the APK and test artifact identities before interpreting the result. |

Use Chess Web's explicit typography and viewport-derived limits as design references, retaining Whist's own engine and adapter ownership. WEB-07 and WEB-11 remain separate flow and glyph criteria.
