# Whist Web score history on desktop

## Overview

The compiled Whist Pages build restored the same completed four-seat match in English and Romanian. The standard desktop profile used Chromium 131 at 1280 × 720, with default zoom and text size.

## Evidence

| Check | Observed result |
| --- | --- |
| Final score | Player, bid, tricks, hand points and total matched the last hand in the checkpoint. |
| Score history | All 24 hands appeared in order. Across 96 player entries, the displayed bids and totals matched the checkpoint, together with hand points and contract outcomes in the accessible descriptions. |
| Scrolling and closing | The wheel reached row 24. Closing the history from that position restored the same final score. |
| Restore | Main menu and Resume game reopened the same final score. The checkpoint checksum stayed identical throughout. |

## History during play

- The table menu opened Score history during the final hand. All 23 completed hands and 92 player entries matched the checkpoint. The active hand showed its bids, with points and totals pending.
- Scrolling reached the active row. Closing the history restored the same trick and checkpoint. The last legal card produced the same final scores in both languages.

- [Final score qualification](evidence/qualification.json)
- [Live-play qualification](evidence/live-play.json)
- [Shared browser menu and history adapters](../../../docs/platform/ATF_BrowserPresentation.md#shared-menu-and-history-adapters)
