# Qualification of the Web Adapter

## Overview

This register tracks same-device APK and Chrome acceptance and the checks still required for consumer adoption. [Adapter documentation](../../../atf-ui-browser/README.md) · [Shared display plan](../../testing/ATF_TestingGuide.md#ui-three-module-plan)

## Qualification on the same device

| ID | Remaining sample | Closure criterion |
|---|---|---|
| WEB-07 | Four-seat Romanian 1–8–1 on the same Android device, with enlarged text in RO/EN. | Compare settings, Achievements, Play again and reopening in the APK and Chrome. |

### Paired evidence for WEB-07 on API 28

Qualify the remaining WEB-07 sample on API 28 using the [paired APK and Chrome procedure](../../platform/ATF_BrowserPresentation.md#paired-device-evidence). Retain original captures for the functional checks with enlarged text in RO/EN.

## Shared-package adoption

| ID | Remaining work | Closure criterion |
|---|---|---|
| WEB-15 | Distribution stays deferred until Whist Web acceptance is complete. | Reconcile the archived launcher source for Rentz 0.6. Close the Whist Web display gaps before distributing a new pair. Then qualify the Rentz and Hold’em adapters against the producer bytes and verify Android artifact identity before and after the checks. |

## WEB-16 Responsive game surface and menu typography

**P1 · 90/100.** [Browser presentation](../../platform/ATF_BrowserPresentation.md) owns single-fit geometry, typography, paging and component evidence. Use the same legal checkpoint and compare the actual Android APK and Chrome renderers. [Retained Web observations](../../../artifacts/WEB/README.md)

The API 28 sample covers four-seat resumption and two score checkpoints. For the remaining acceptance, measure dense hands, setup options and paging across the profiles below. [Layout boundary and Edge evidence](../../platform/ATF_BrowserPresentation.md#layout-transport-and-wide-viewports)

**Remaining acceptance**

| Surface | Required observation |
|---|---|
| Layout and text | Record visible bounds and scroll ranges on compact and desktop profiles. Include three-player labels and dense hands. Compare intrinsic seat sizes and native heading/frame reserves. Confirm that options inherit the selected-value text role, dialogs apply text scale once, and score cells distinguish bid, tricks, hand delta and total. |
| Paging and paint | Verify the remaining history readers on desktop and reader dismissal on compact profiles in both languages. Check compact outlines and contrast. At 3–6 seats compare headers, trump, seat rows, painted text, hand nodes, scroll and deposited faces across AI/human handoffs. |
| Same-device comparison | On one Android device, use the same eight-card checkpoint to compare bidding and play, then measure Home and Setup bounds and scroll in EN and RO. Extend the pair to the compact and enlarged-text profiles and retain a desktop reference. Record the viewport, density, APK and browser identities, widget observations and inline Extent captures. |
| Verdict | Leave native acceptance open while the paired comparison is pending or any widget reports an error, even with zero assertion failures. Record the APK and test artifact identities before interpreting the result. |
