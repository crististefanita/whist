# Qualification of the Web Adapter

## Overview

This register tracks same-device APK and Chrome acceptance and the checks still required for consumer adoption. [Adapter documentation](../../../atf-ui-browser/README.md) · [Shared display plan](../../testing/ATF_TestingGuide.md#ui-three-module-plan)

## Qualification on the same device

| ID | Remaining sample | Closure criterion |
|---|---|---|
| WEB-07 | Up to two Romanian 1–8–1 hands with four seats, starting from the same APK–Chrome checkpoint. | Compare the last card, collection and adjusted history. Extend the checks for settings, Achievements, Play again and reopening to enlarged text in RO/EN. |

### Paired evidence for WEB-07 on API 28

Qualify the remaining WEB-07 sample on API 28 using the [paired APK and Chrome procedure](../../platform/ATF_BrowserPresentation.md#paired-device-evidence). Retain original captures for the remaining play and history comparisons and for the functional checks with enlarged text in RO/EN.

## Shared-package adoption

| ID | Remaining work | Closure criterion |
|---|---|---|
| WEB-15 | Distribution stays deferred until Whist Web acceptance is complete. | Close Whist Web display gaps before packaging or distributing to Rentz/Hold’em. Require explicit measured-frame opt-in and negative checks that borrowing its theme leaves legacy geometry unchanged. Then qualify identical runtime/test bytes in consumers without changing Android artifacts; keep admitted packages immutable. |

## WEB-16 Responsive game surface and menu typography

**P1 · 90/100.** [Browser presentation](../../platform/ATF_BrowserPresentation.md) owns single-fit geometry, typography, paging and component evidence. Use the same legal checkpoint and compare the actual Android APK and Chrome renderers. [Retained Web observations](../../../artifacts/WEB/README.md)

The API 28 sample covers four-seat resumption and two score checkpoints. For the remaining acceptance, measure dense hands, setup options and paging across the profiles below. [Layout boundary and Edge evidence](../../platform/ATF_BrowserPresentation.md#layout-transport-and-wide-viewports)

**Remaining acceptance**

| Surface | Required observation |
|---|---|
| Layout and text | Record visible bounds and scroll ranges on compact and desktop profiles. Include three-player labels and dense hands. Compare intrinsic seat sizes and native heading/frame reserves. Confirm that options inherit the selected-value text role, dialogs apply text scale once, and score cells distinguish bid, tricks, hand delta and total. |
| Paging and paint | Verify compact outlines, contrast and actual dismissal in both languages and enabled/disabled states. Keep Previous/Next distinct from Close. At 3–6 seats compare headers, trump, seat rows, painted text, hand nodes, scroll and deposited faces across AI/human handoffs. |
| Same-device comparison | Open the same saved checkpoint and home/setup menus in the APK and Chrome on one Android device. Use a compact profile, RO/EN and normal/enlarged text. Add a desktop browser profile. Capture viewport, density, browser/APK identity, text, bounds, scroll verdicts and visible game facts in Extent with inline images. |
| Verdict | Leave native acceptance open while the paired comparison is pending or any widget reports an error, even with zero assertion failures. Record the APK and test artifact identities before interpreting the result. |
