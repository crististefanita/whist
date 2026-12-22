# Qualification of the Web Adapter

## Overview

This register tracks the remaining APK and Chrome acceptance on the same device. [Paired APK and Chrome procedure](../../platform/ATF_BrowserPresentation.md#paired-device-evidence) · [Adapter documentation](../../../atf-ui-browser/README.md) · [Shared display plan](../../testing/ATF_TestingGuide.md#ui-three-module-plan)

## Qualification on the same device

<a id="paired-evidence-for-web-07-on-api-28"></a>

| ID | Remaining sample | Closure criterion |
|---|---|---|
| WEB-07 | Four-seat Romanian 1–8–1 on the same API 28 Android device with enlarged text in RO/EN. | Compare settings, Achievements, Play again and reopening in the APK and Chrome. Retain the original captures. |

## WEB-16 Responsive game surface and menu typography

**P1 · 90/100.** Compare the actual APK and Chrome renderers from the same legal checkpoint. [Browser presentation](../../platform/ATF_BrowserPresentation.md) · [Layout and transport verification](../../platform/ATF_BrowserPresentation.md#layout-transport-and-wide-viewports)

| Surface | Required observation |
|---|---|
| Layout and text | Record visible bounds and scroll ranges on compact and desktop profiles. Include three-player labels and dense hands. Compare intrinsic seat sizes and native heading/frame reserves. Confirm that options inherit the selected-value text role, dialogs apply text scale once, and score cells distinguish bid, tricks, hand delta and total. |
| Paging and paint | Verify reader dismissal on compact profiles in both languages. Check compact outlines and contrast. At 3–6 seats compare headers, trump, seat rows, painted text, hand nodes, scroll and deposited faces across AI/human handoffs. |
| Same-device comparison | Extend the same-device comparison to the compact and enlarged-text profiles and retain a desktop reference. Record the viewport, density, APK and browser identities, widget observations and inline Extent captures. |
| Verdict | Leave native acceptance open while the paired comparison is pending or any widget reports an error, even with zero assertion failures. Record the APK and test artifact identities before interpreting the result. |
