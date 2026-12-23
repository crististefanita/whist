# Whist Web high scores paging

## Overview

The compiled Whist Pages build was exercised in a standard desktop Chromium profile in English and Romanian. The worker returned 13 rows for the selected profile, with 10 marked examples and three results from its completed three-seat match.

## Evidence

| Action | Observed result |
| --- | --- |
| Top 20 | All 13 rows matched the worker's order across three pages. |
| Top 10 | The first ten rows appeared in the same order across two pages. |
| Paging controls | Previous and Next stayed inactive at their respective boundaries. Close returned to the home menu. |
| Reopen | The dialog reopened with the Top 10 selection. |

- [Qualification receipt](evidence/qualification.json)
- [Shared browser menu and history adapters](../../../docs/platform/ATF_BrowserPresentation.md#shared-menu-and-history-adapters)
