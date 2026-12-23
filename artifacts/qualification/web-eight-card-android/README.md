# Whist Web and APK on standard Android

## Overview

Whist Lab was exercised in English and Romanian on the same Android API 28 emulator at 1080 × 1920, 440 dpi and default text size. The four-seat Romanian Whist checkpoint reaches hand 11 with eight cards at the human seat.

## Evidence

| Check | Observed result |
| --- | --- |
| APK Home and Setup | Localized controls and the player, game and AI selectors had visible bounds. Home and Setup had no vertical scroll range in this profile. |
| APK bidding and play | Both phases showed all eight checkpoint cards. Seat zero submitted bid 0 and played 7♠. The play was recorded once and left seven cards. |
| APK–Chrome | The same checkpoint bytes restored at each phase in both renderers. The report records viewport, widget bounds, scroll ranges and original inline captures. |
| Manual actions | The bid of 0 and the single play of 7♠ were observed in both renderers and languages. |

The useful viewport was 392.73 × 626.18 dp in the APK and 393.09 × 571.27 CSS px in Chrome. Both renderers kept the eight-card hand anchored at the bottom. Home and Setup had no scroll overflow in either renderer.

- [Qualification receipt](evidence/qualification.json)
- [Browser presentation](../../../docs/platform/ATF_BrowserPresentation.md)
