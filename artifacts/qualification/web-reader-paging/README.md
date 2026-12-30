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
