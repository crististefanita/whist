# Platform feedback

## Overview

Open Android and Web acceptance lives here. [Platform guides](../platform/README.md) describe the delivery and presentation contracts.

- [Remaining Android display and interface qualification](ATF_Android.md)
- [Shared card interface](#shared-card-interface)
- [Deferred iOS parity](ATF_iOS.md)
- [Qualification of the Web Adapter](#web-adapter-qualification)

<a id="shared-card-interface"></a>

## Shared card interface

- **UIX01 · UIX02.** Compare anchors, rounding and card readability on the remaining native and Web layouts in Whist. Desktop Web covers bidding and play in the opening one-card hand and the first eight-card hand at 3–6 seats, plus one collected trick per eight-card scenario. At four and five seats, it also covers keyboard bidding and play through one collected trick in the first four-card hand. The samples cover EN and RO. [Qualification](../../artifacts/qualification/whist-web-acceptance/README.md#standard-shared-card-layout) · [Shared display checks](../testing/components/ATF_DisplayComponents.md)
- **Shared AutoGame control.** In Whist, check touch targets and spacing on compact APKs and with enlarged text in both languages. [Header contract](../../whist-lab-app/atf-card-table-ui/README.md#table-header)

[Library contract](../../whist-lab-app/atf-card-table-ui/README.md) · [Display matrix](../testing/components/ATF_DisplayComponents.md) · [Web package qualification](../../atf-ui-browser/README.md#package-for-adapters)

<a id="web-adapter-qualification"></a>

## Qualification of the Web Adapter

[Paired APK and Chrome procedure](../platform/ATF_BrowserPresentation.md#paired-device-evidence) · [Adapter documentation](../../atf-ui-browser/README.md) · [Shared display plan](../testing/ATF_TestingStrategy.md#ui-three-module-plan)

### Qualification on the same device

<a id="paired-evidence-for-web-07-on-api-28"></a>

| ID | Remaining sample | Closure criterion |
|---|---|---|
| WEB-07 | Four-seat Romanian 1–8–1 on the same API 28 Android device with enlarged text in RO/EN. | Compare settings, Achievements, Play again and reopening in the APK and Chrome. Retain the original captures. |

### WEB-16 Responsive game surface and menu typography

**P1 · 90/100.** Compare the actual APK and Chrome renderers from the same legal checkpoint. [Browser presentation](../platform/ATF_BrowserPresentation.md) · [Layout and transport verification](../platform/ATF_BrowserPresentation.md#layout-transport-and-wide-viewports)

The standard desktop Web reference covers setup selection roles, scoring rules and score values at four seats in EN and RO. [Desktop qualification](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-score-text-roles)

The signed Whist 0.35.2 APK and Chrome 101 agree on the score sheet at four seats in EN and RO on the same standard Android profile. Both open score history and report the same bids and totals for hand 24. After the viewport fix, touch scrolling reveals the final row in Chrome 101 and Close returns to the same score sheet. [Paired qualification](../../artifacts/qualification/web-android-normal-diagnostics/README.md#paired-score-sheet-and-history)

- The same profile covers hand 11 with eight cards, bid 0 and the single play of 7♣ in both languages. [Eight-card retest](../../artifacts/qualification/web-eight-card-android/README.md#eight-card-0352-retest)
- On compact Android (720 × 1280 at 360 dpi), the APK and Chrome show the final score sheet. Vertical touch reaches hand 24. Horizontal touch reveals the last total in Chrome, and Close restores the same score in EN and RO. [Compact qualification](../../artifacts/qualification/web-compact-android/README.md)
- The compact retest qualifies touch dismissal in both languages for game rules, achievements, setup, rules and schedule. [Widget matrix](../../artifacts/qualification/web-compact-android/README.md#compact-widget-matrix)
- The table samples use legal dense hands and one human card followed by the AI handoff. The receipt records the seat counts that qualified.
- Before play, the identical three-seat checkpoint shows the same readable player names in the APK and Chrome. The 17-card hand reveal and handoff still need a paired result.
- Fix the offscreen APK header at five seats in Down and Up. The before/after game states already agree. [Five-seat evidence](../../artifacts/qualification/web-compact-android/evidence/five-seat-header.json)
- Signed APK 0.35.2 clips the upper 62 logical pixels of the hand details and trump tile when the six-seat Long Romanian title wraps. The evidence records EN and RO before and after the played card.
- The receipt identifies both disposable users when a pair spans leases on the same Android boot, System Server and compact profile.

| Surface | Required observation |
|---|---|
| Layout and text | Record visible bounds and scroll ranges on compact and desktop profiles. Include three-player labels and dense hands. Compare intrinsic seat sizes and native heading/frame reserves. Extend the option inheritance, dialog text scale and distinct score-value checks to the remaining surfaces and paired profiles. |
| Paging and paint | Verify the remaining compact reader dismissal in both languages (player name (EN), rankings (RO)). Check compact outlines and contrast. At 3–6 seats compare headers, trump, seat rows, painted text, hand nodes, scroll and deposited faces across AI/human handoffs. |
| Same-device comparison | Extend the same-device comparison to the remaining compact surfaces and the enlarged-text profile. Retain a desktop reference for those surfaces. Record the viewport, density, APK and browser identities, widget observations and inline Extent captures. |
| Verdict | Leave native acceptance open while the paired comparison is pending or any widget reports an error, even with zero assertion failures. Record the APK and test artifact identities before interpreting the result. |

[Parent index](README.md).
