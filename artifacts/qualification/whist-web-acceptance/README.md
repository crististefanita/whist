# Whist Web acceptance on the standard profile

## Overview

The Whist source was exercised through the local JVM launcher and the TeaVM Pages build. Both ran Romanian Whist Normal at four seats in English, with Microsoft Edge at 1280 × 720, DPR 1 and 100% zoom.

```mermaid
flowchart LR
    SOURCE[Whist source revision] -->|runs on| JVM[JVM browser server]
    SOURCE -->|compiles with TeaVM into| PAGES[Static Pages site]
    JVM -->|executes| GAME[Four-seat Whist session]
    PAGES -->|executes| GAME
    PAGES -->|publishes| LIVE[Anonymous public session]
```

<details>
<summary><strong>Legend — executable paths and evidence</strong></summary>

- Both local routes settled one manual hand and one AutoGame hand. History showed the confirmed bids and totals for all four seats.
- Closing history and resuming from the main menu retained the second hand. After a reload, the JVM route continued directly and Pages restored it through Resume game.
- The local Pages build matched the anonymous deployment byte for byte across all 28 manifest entries. The public browser run settled its first hand after a legal bid and card.

</details>

## Evidence

| Check | Result |
| --- | --- |
| JVM and TeaVM | Two settled hands per route. Each returned to manual play for Hand 3. |
| Pages contracts | Six navigation checks and seven compiled adapter checks passed. The browser loaded the worker and engine and sent zero game API requests. |
| Public Pages | A fresh anonymous browser loaded the deployed build, showed four settled score rows and recorded a local checkpoint. |

- [Whist Web acceptance receipt](evidence/qualification.json)
- [Browser execution paths](../../../atf-ui-browser/README.md#web-execution-paths)
- [Existing desktop score history](../web-score-history-desktop/README.md)

<a id="standard-shared-card-layout"></a>

## Standard shared-card layout

| Profile | Scenarios | Result |
| --- | --- | --- |
| JVM launcher · Edge · 1920 × 1080 · DPR 1 · 100% | 3, 4, 5 and 6 seats in EN and RO. Bidding and play in the opening one-card hand. | Shared geometry matched the displayed seats. Anchors remained fixed across both phases. The full rank and suit were visible in all 16 captures. |

[Layout qualification receipt](evidence/standard-card-layout.json) · [Remaining shared-card layouts](../../../docs/feedback/ATF_Platform.md#shared-card-interface)
