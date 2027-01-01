# Whist Web reader paging

## Overview

The compiled Whist Pages build was exercised in Microsoft Edge 159 on a standard 1280 × 720 desktop viewport at default zoom and text size. The test verified all 31 site assets against the retained build inventory.

## Evidence

| Reader | English and Romanian |
| --- | --- |
| Game Rules | All 11 sections appeared in order, one per page. |
| Achievements | All 66 entries appeared across 11 pages. |

- Previous, Next and Close had distinct localized labels and pointer targets.
- Previous was inactive on page 1 and Next on the last page. Paging backward restored the same content.
- Closing on page 2 restored the home menu and New game opened its setup. Reopening either reader returned to page 1.

- [Qualification receipt](evidence/qualification.json)
- [Shared browser menu and history adapters](../../../docs/platform/ATF_BrowserPresentation.md#shared-menu-and-history-adapters)

<a id="desktop-dismissal"></a>

## Name editor and Rankings dismissal on desktop

The JVM launcher ran in Edge at 1920 × 1080, DPR 1 and 100% text size.

| Reader | Verified |
| --- | --- |
| Your name (EN) | Cancel discards the edited value. Reopening shows the original name. |
| Rankings (RO) | Close dismisses the reader. Both openings show the same ten rows from the local response. |

Cancel, Close and Escape restored focus to the control that opened the reader. New game then opened setup, and Back returned to the home menu.

[Desktop dismissal receipt](evidence/desktop-reader-dismissal.json) · [Remaining compact Android checks](../../../docs/feedback/ATF_Platform.md#web-16-responsive-game-surface-and-menu-typography)

<a id="android-dismissal-0380"></a>

## Name editor and Rankings dismissal on Android

The signed APK and stock Chrome used one disposable user on the same Android API 28 boot at 720 × 1280, 360 dpi and default text size. Chrome loaded the Web build from the signed APK’s source commit.

| Action | Signed APK 0.38.0 | Chrome |
|---|---|---|
| EN name editor | Qualified | Qualified |
| RO Rankings | Qualified | Qualified |

- The APK’s Close and Chrome’s Cancel discarded the edited name. Reopening showed the initial value.
- Reopening showed the same 5 visible ranking rows in the APK and the same 10 listed entries in Chrome.
- New game and Back confirmed that the home menu remained usable in both languages on each client.
- Chrome returned focus to each opener after dismissal.
- [Paired receipt](evidence/signed-0380-android-dismissal.json) binds 60 originals by SHA-256, including 16 synchronized PNG/XML pairs, and records restoration of the Android profile.
