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

<a id="verify-retained-web-originals"></a>

## Verify retained Web originals

- Run each command from the checkout root.
- An authorized relocated copy uses `--archive-root <run-directory>` with the folder containing `result.json`.
- For legal-card feedback and AutoGame, keep `scenario.json` beside the run folder. For trump handoff and enlarged scores, keep it inside the run folder.

The audit checks the original files against the hashes, declared sizes and PNG dimensions in the receipt. The recorded measurement or qualification status stays visible in the audit result.

<a id="standard-shared-card-layout"></a>

## Standard shared-card layout

JVM launcher in Edge at 1920 × 1080, DPR 1 and 100%, with 3–6 seats in EN and RO.

| Hand | Phases | Result |
| --- | --- | --- |
| Opening one-card hand | Bidding and play | Shared geometry, fixed seats and a readable card in 16 captures. [Receipt](evidence/standard-card-layout.json) |
| First four-card hand at three seats | Pointer controls for bidding and play, then first trick collection | Fixed seat anchors, exact card-width rounding and 16 painted indices in EN and RO. The engine confirms the bid, card and collected faces. [Receipt](evidence/four-card-layout-desktop-three-seats.json) |
| First four-card hand at four and five seats | Keyboard bidding, play and one trick collection | Visible focus and named controls. Seats and card indices follow the shared geometry, and the engine confirms the keyboard bid, played card and collected trick in EN and RO. [Four seats](evidence/four-card-keyboard-desktop.json) · [Five seats](evidence/four-card-keyboard-desktop-five-seats.json) |
| First four-card hand at six seats | Bidding and play | Fixed seats, shared projection within 1 CSS px and exact card-width rounding in EN and RO. [Receipt](evidence/four-card-layout-desktop-six-seats.json) |
| First eight-card hand | Bidding, play and one trick collection | Fixed anchors and 128 readable card indices in 16 captures. Eight more captures show the collected faces confirmed by the engine. [Receipt](evidence/eight-card-layout-desktop.json) |
| Opening 17-card hand at three seats in Down & Up | Reveal, bidding and first played card | The same legal play reduces the hand from 17 to 16 in EN and RO. Header, trump and seats retain their positions. [Receipt](evidence/three-seat-17-card-handoff-desktop.json) |

[Remaining shared-card layouts](../../../docs/feedback/ATF_Platform.md#shared-card-interface)

<a id="desktop-legal-card-feedback"></a>

## Legal card feedback on desktop

The desktop JVM launcher opened the same four-seat Romanian Whist Normal hand in Edge in EN and RO at 100% text.

| Rule | Blocked tap and visible hint | Accepted tap |
| --- | --- | --- |
| Follow the led suit | After A♣ leads, J♥ is rejected and J♣ and Q♣ are highlighted. | J♣ |
| Play trump when void in the led suit | After a spade lead with no spade in hand, Q♣ is rejected and J♥ is highlighted. | J♥ |

The [qualification receipt](evidence/desktop-forced-card-feedback.json) binds the painted hints to the engine responses. Blocked taps kept the same game state and card positions. Each accepted tap played one eligible card.

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs --receipt artifacts/qualification/whist-web-acceptance/evidence/desktop-forced-card-feedback.json
```

<a id="desktop-autogame-menu-pause"></a>

## AutoGame menu pause on desktop

The [qualification receipt](evidence/desktop-autogame-menu-pause.json) covers the same four-seat Romanian Whist Normal hand in desktop Edge, in EN and RO at 100% text.

| State | Verified |
| --- | --- |
| Manual play | The label and checkbox were reachable. The control had its own space beside the title, menu and trump. |
| Menu open | AutoGame stayed checked and the hand and revision remained unchanged. |
| Menu closed | The first automatic step played an eligible card from the paused state. The hand settled with AutoGame cleared. |

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs --receipt artifacts/qualification/whist-web-acceptance/evidence/desktop-autogame-menu-pause.json
```

<a id="desktop-trump-handoff"></a>

## Trump at hand transitions on desktop

The [desktop receipt](evidence/desktop-trump-handoff.json) follows one four-seat Romanian Whist Normal game in Edge at 100% text, in EN and RO.

| Hand | Mounted trump tile |
| --- | --- |
| 10, seven cards | 9♠ is the visible turned trump. |
| 11, eight cards | NO TRUMP replaces the trump card. |
| 15, seven cards | A♥ is the new turned trump. |

The score-page Next control performed both transitions. The tile stayed inside the header and its accessible description matched the visible state.

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs --receipt artifacts/qualification/whist-web-acceptance/evidence/desktop-trump-handoff.json
```

<a id="desktop-score-text-roles"></a>

## Desktop setup and score text roles

The JVM launcher ran in Edge at 1920 × 1080, DPR 1 and 100%. Four players settled the first two hands of Romanian Whist Normal in each language.

| Surface | Verified |
| --- | --- |
| Setup | The five named selectors and their options use the same selected-value typography. |
| Score | The browser exposes separate columns for bid, tricks, hand delta and cumulative total. Across 16 rows, the rendered values match the engine. |
| Rules and history | The rules dialog uses the default body, heading and action sizes. Confirmed bids and totals agree with the score in both languages. |

[Desktop text and score receipt](evidence/desktop-score-text-roles.json) · [Remaining Web checks](../../../docs/feedback/ATF_Platform.md#web-adapter-qualification)

<a id="desktop-enlarged-score-roles"></a>

## Desktop scores at 130% text

The [desktop receipt](evidence/desktop-enlarged-score-roles.json) covers two settled hands per language in four-seat Romanian Whist Normal. Edge used the JVM launcher at 1920 × 1080 with 130% root text.

- Every player name and score column remained visible through the last total.
- All 64 displayed bids, tricks, hand points and cumulative totals matched the engine. A raster check verified the painted headings and cells.

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs --receipt artifacts/qualification/whist-web-acceptance/evidence/desktop-enlarged-score-roles.json
```

<a id="desktop-normal-contrast"></a>

## Normal desktop contrast

The [contrast receipt with the archive location](evidence/desktop-normal-contrast.json) compares computed colors with captured pixels in Edge at 100% text, in EN and RO. The score and history were sampled after the first hand of four-seat Romanian Whist Normal.

The retained external workspace owns the 18 originals for `run-02`. Authorized readers use `raw.archive` to resolve the files and match the declared SHA-256 values.

```sh
node atf-tests/tools/audit-web-contrast-archive.mjs
```

[Run the audit from the checkout root](#verify-retained-web-originals).

| Paint sample | Lowest ratio | Audit floor | Result |
| --- | ---: | ---: | --- |
| Achievements text, enabled and inactive | 8.39:1 and 4.66:1 | 4.5:1 and 3:1 | Passed |
| Achievements active paging outline | 2.71:1 | 3:1 | Open |
| Settled score summary and column headings | 4.41:1 and 4.20:1 | 4.5:1 | Open |
| History text, including missed bids and negative totals | 6.43:1 | 4.5:1 | Passed |

Fix the open Web paint roles and verify compact and enlarged-text APK and Chrome on the same Android device.
