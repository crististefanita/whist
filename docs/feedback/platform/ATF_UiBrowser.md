# Qualification of the Web Adapter

## Overview

[Adapter documentation](../../../atf-ui-browser/README.md) explains the APK, shared-package and Pages paths. This register tracks the remaining comparison on the same Android device.

[The shared three-module plan](ATF_CardUi_Extraction.md#ui-three-module-plan) owns extraction and the main display matrix. The [paired sanity contract](../../testing/components/ATF_TableContinuity.md#paired-sanity-roles) governs essential transitions, ordered roles and capture budgets; same-device rendering acceptance remains separate.

## Qualification on the same device

- **Fractional viewport height.** The display contract defines integer normalization and visible viewport coordinates. [Display contract](../../testing/components/ATF_DisplayComponents.md)
- **Recorded browser sanity.** Edge mobile emulation passed two hands in RO at 393 × 819, with a 16 px root font and visual viewport scale 1.25. The receipt identifies the original source and browser. [Original receipt](../../../artifacts/WEB/e2e/table-sanity/execution.json)

Same-device Android Chrome acceptance remains open; desktop mobile emulation does not close that boundary.

| ID | Remaining sample | Closure criterion |
|---|---|---|
| WEB-07 | Up to two Romanian 1–8–1 hands with four seats, from the same legal checkpoint in APK and Chrome on Android. | Compare legal moves, actor, last card and collection, score and history with adjustments. Check settings, Achievements, Play again and resume after reopening in RO/EN, with normal text and enlarged. |
| WEB-11 | A maximum-size hand in Android Chrome at 360 × 800 and 414 × 896, with enlarged text. | Confirm access to all 17 cards, including A, K, Q, J and `10`. Compare glyphs in hand, on the table and during collection, including browsers without `font-variant-emoji`. The shared component also verifies text-presentation output for every rank/suit pair in the hand and compact-table forms; this does not replace native Chrome rendering acceptance. |

### Remaining evidence on API 28

| Step | Evidence to keep |
|---|---|
| Verify inputs | The archived 0.27.0 APK matches its manifest hash. Reuse its signed Android flows and the archived browser sanity for their original scopes. [APK dossier](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/README.md) · [Web dossier](../../../artifacts/WEB/README.md) |
| Admit the device | Confirm the server route from the runner, the expected serial in state `device`, boot completion and API 28. Record the display profile and use the same disposable user for both clients. [Android preflight](../../../scripts/check-android-release-device.ps1) |
| Compare only the missing paths | Load the same legal checkpoint into both clients. Reuse the ordered bidding, play, score and return-to-control roles. Measure the actual viewport and enlarged text in RO and EN. Use the legal long-hand fixture for the distinct 17-card check. [Sanity plan](../../../config/table-sanity-plan.json) · [Checkpoint fixtures](../../../whist-lab-app/ios-bridge/src/test/resources/android-ios-parity.json) |
| Publish the paired observation | Record the same checkpoint hash, device and display profile for both sides. Retain the APK digest, Chrome version, language, text scale, ordered comparisons and their owned captures in `paired-android.json` and Extent. [Publisher](../../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) |

The [display matrix](../../testing/reporting/ATF_Display.md) owns profiles and normalization. Keep original APK and Chrome captures for the shared device checkpoint.

## Shared-package adoption

| ID | Remaining work | Closure criterion |
|---|---|---|
| WEB-15 | Distribution stays deferred until Whist Web acceptance is complete. | Close Whist Web display gaps before packaging or distributing to Rentz/Hold’em. Require explicit measured-frame opt-in and negative checks that borrowing its theme leaves legacy geometry unchanged. Then qualify identical runtime/test bytes in consumers without changing Android artifacts; keep admitted packages immutable. |

## WEB-16 Responsive game surface and menu typography

**P1 · 90/100.** [Browser presentation](../../platform/ATF_BrowserPresentation.md) owns single-fit geometry, typography, paging and component evidence. Use the same legal checkpoint and compare the actual Android APK and Chrome renderers. [Retained Web observations](../../../artifacts/WEB/README.md)

**Remaining acceptance**

| Surface | Required observation |
|---|---|
| Layout and text | Record visible bounds and scroll ranges on compact and desktop profiles. Include three-player labels and dense hands. Compare intrinsic seat sizes and native heading/frame reserves. Confirm that options inherit the selected-value text role, dialogs apply text scale once, and score cells distinguish bid, tricks, hand delta and total. |
| Paging and paint | Verify compact outlines, contrast and actual dismissal in both languages and enabled/disabled states. Keep Previous/Next distinct from Close. At 3–6 seats compare headers, trump, seat rows, painted text, hand nodes, scroll and deposited faces across AI/human handoffs. |
| Same-device comparison | Open the same saved checkpoint and home/setup menus in the APK and Chrome on one Android device. Use a compact profile, RO/EN and normal/enlarged text. Add a desktop browser profile. Capture viewport, density, browser/APK identity, text, bounds, scroll verdicts and visible game facts in Extent with inline images. |
| Verdict | Leave native acceptance open while the paired comparison is pending or any widget reports an error, even with zero assertion failures. Record the APK and test artifact identities before interpreting the result. |

WEB-07 verifies the paired flow. WEB-11 verifies glyphs and access to all cards.
