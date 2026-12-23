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
