# Whist on compact Android

## Overview

The signed Whist 0.35.2 APK and Chrome 101 used the same API 28 Android in portrait at 720 × 1280 and 360 dpi (320 dp), with default text scale. Both clients played the last legal card of the same four-seat checkpoint in EN and RO.

## Score and history

```mermaid
flowchart LR
    Play["Last legal card"] -->|settles| Score["Final score sheet"]
    Score -->|opens| History["History · hand 24"]
    History -->|swipes across| Total["Last total · Chrome"]
    Total -->|closes| Score
```

<details>
<summary><strong>Legend for gestures and evidence</strong></summary>

- The oracle checks bids, tricks, hand points and totals on the final score sheet.
- A vertical touch gesture reaches hand 24. Horizontal touch reveals the last total in Chrome. Close returns to the same checkpoint.
- The receipt records the compact viewport separately from the original capture dimensions.

</details>

- All five score columns fit. The final checkpoint and settlement count are unchanged after Close.
- The APK shows the final bids and totals on hand 24. They match the Chrome DOM.
- In Chrome, horizontal touch fully reveals the last total on hand 24 in both languages. The visible value matches the signed APK and the game oracle.
- [Horizontal touch receipt](evidence/compact-horizontal.json) binds the before and after PNG/XML pairs, scroll offsets, visible text and unchanged score after Close.
- [Compact receipt](evidence/compact-score-history.json) binds the APK, browser, JAR, synchronized PNG/XML and eight original images inline in Extent.
- [Normal-profile reference](../web-android-normal-diagnostics/README.md#paired-score-sheet-and-history) uses the same legal checkpoint.
- [Remaining Web acceptance](../../../docs/feedback/ATF_Platform.md#web-16-responsive-game-surface-and-menu-typography) owns the other widgets and profiles.
- The compact baseline used separate disposable users. The horizontal retest used one disposable user for both clients on the same Android. Each run restored the Owner and original display.

<a id="compact-widget-matrix"></a>

## Compact readers and table widgets

```mermaid
flowchart LR
    Parent["Home or setup"] -->|opens| Reader["Reader or settings"]
    Reader -->|closes by touch| Parent
```

<details>
<summary><strong>Legend for paired widget evidence</strong></summary>

- Each language uses the signed APK and Chrome on the same compact Android.
- The receipt records a physical PNG, the accessibility or DOM XML, and the touch control that returned to the previous screen.
- The table rows bind the legal checkpoint and the observed handoff to the two renderers.

</details>

| Widget | EN / RO |
|---|---|
| Player name | Qualified / Qualified ([EN APK and Chrome](../web-reader-paging/README.md#android-dismissal-0380)) |
| Game rules | Qualified / Qualified |
| Rankings | Qualified / Qualified ([RO APK and Chrome](../web-reader-paging/README.md#android-dismissal-0380)) |
| Achievements | Qualified / Qualified |
| Setup | Qualified / Qualified |
| Rules and schedule | Qualified / Qualified |
| Table handoff · 3 seats | Qualified / Qualified ([signed 0.38.0 and Chrome](#compact-three-seat-0380)) |
| Table handoff · 4 seats | Qualified / Qualified |
| Table handoff · 5 seats | Qualified / Qualified ([candidate APK](#compact-five-fresh)) |
| Table handoff · 6 seats | Qualified / Qualified |

- At five seats in Down and Up, the header of the signed 0.35.2 APK is entirely above the display before and after play in EN and RO. Chrome shows the header. The two clients played the same card and reached the same checkpoint. [Five-seat evidence](evidence/five-seat-header.json)
- Signed APK 0.35.2 clips the upper 62 logical pixels of the hand details and trump tile when the six-seat Long Romanian title wraps. The evidence records EN and RO before and after the played card.
- The receipt identifies both disposable users when a pair spans leases on the same Android boot, System Server and compact profile.

- [Compact widget receipt](evidence/compact-widgets.json) binds the measurements and original PNG/XML captures.

<a id="compact-header-fix"></a>

## Compact table header fix

The candidate APK keeps the title, hand details and trump outside the scrolling table. The comparison used one compact Android at 720 × 1280 and 360 dpi with default text scale, in EN and RO.

| Checkpoint | Paired observation |
|---|---|
| Down and Up, five seats | The three native header regions remain fully visible before and after the legal card. Chrome keeps its corresponding controls visible. |
| Long Romanian, six seats | The title, hand details and trump remain fully visible when the title wraps. Both clients reach the same legal handoff. |

[Header fix receipt](evidence/compact-header-fix.json) binds the locally built APK and Chrome, the original PNG/XML hashes and restoration of the Android test profile. The release 0.35.2 observations above record the original defects.

The original header fix qualification captured Chrome at six seats and used earlier Chrome frames at five. The five-seat qualification below captures both clients in a single Android session.

<a id="compact-five-fresh"></a>

## Fresh five-seat comparison

The candidate APK and Chrome used the same Down and Up checkpoint on Android API 28 at 720 × 1280, 360 dpi and 100% text scale. Both clients played the legal 2♠ in EN and RO.

The [pair receipt](evidence/compact-five-fresh.json) binds both languages and both clients to their PNG/XML captures and records restoration of the Android profile.

<a id="compact-home-0361"></a>

## Compact home · signed 0.36.1 and Chrome

The [signed 0.36.1 APK](https://github.com/crististefanita/whist/releases/tag/v0.36.1), Chrome 101 and the local Android qualification build used one API 28 Android at 720 × 1280, 440 dpi and default text scale. EN and RO were captured separately.

| Client | First viewport in EN and RO | Rules reader |
|---|---|---|
| Signed 0.36.1 | Rules showed 33 of its 132 logical Android px. | Opened after scrolling and touching the button. |
| Chrome 101 | All six actions and the dedication fit. The smallest enabled action measured 28.88 CSS px. | Opened by touch from the first viewport. |
| Local Android qualification build | All six actions and the dedication fit. Rules retained its 132 logical Android px target. | Opened by touch from the first viewport. |

- The [paired receipt](evidence/signed-0361-compact-home.json) identifies the APKs, Chrome, browser source and cached JAR. It maps the original PNG and XML pairs in the `web16-0361-menu` evidence directory by SHA-256.
- The physical PNGs are 1080 × 1920. Measurements use the logical 720 × 1280 Android profile and Chrome’s separate CSS viewport.

The [signed 0.37.0 APK and Chrome](https://github.com/crististefanita/whist/blob/a7841dfab8db8acc90aef846809abe2a51c52516/artifacts/0.37.0/reports/diagnostics/web16-compact-home.json) passed the same compact home check in EN and RO. The compact gameplay and contrast checks stay in the WEB-16 register. [Unit coverage for layout selection](../../../whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/menu/HomeMenuLayoutTest.java)

<a id="compact-three-seat-0370"></a>

## Three-seat handoff on compact Android

The published 0.37.0 APK and Chrome 101 used the same Android API 28 device at 720 × 1280 and 440 dpi with default text size. The starting deal was Down & Up with 17 cards per seat and seed `370012`.

| Client | Observation in EN and RO |
|---|---|
| Signed 0.37.0 | Resuming the saved deal exits when bidding opens. The available table width falls below 240 dp. |
| Chrome 101 | All 17 cards appear. With bid 6 selected, the hand intercepts every sampled touch on the confirmation button. |

The [paired receipt](evidence/signed-0370-three-seat.json) identifies 77 original files by SHA-256 and records the restoration of the Android profile. [Remaining WEB-16 checks](../../../docs/feedback/ATF_Platform.md#web-16-responsive-game-surface-and-menu-typography)

### The locally signed comparison

- **Handoff.** The local APK mounts the compact table and reaches the legal 3♠ handoff in both languages. The RO saved checkpoint confirms the move and the next lead.
- **Visibility.** The first viewport shows part of the fan in EN and places the faces below the fold in RO. Exposing the full fan clips the upper seats.

Chrome 101 displayed the 17-card hand with a horizontal range. The probe stopped at its scroll command before submitting the bid. The paired verdict remains open. [Local QA receipt and 99 verified originals](evidence/0370-local-qa.json)

<a id="compact-three-seat-0380"></a>

## Compact three-seat handoff · signed 0.38.0 and Chrome

Both clients used the same Android API 28 boot at 720 × 1280, 360 dpi and default text size. The qualifying captures used separate disposable Android users.

| Language | Published APK | Chrome |
|---|---|---|
| EN | Qualified | Qualified |
| RO | Qualified | Qualified |

- **Starting point.** Down & Up, three seats, 17 cards per seat and seed 370012. Chrome used the browser bundle built from the signed APK’s source commit.
- **Handoff.** Both clients accepted bid 6 and the legal 3♠. The hand went from 17 to 16 cards as J♠ and Q♠ completed the trick. Seat 2 collected it and led K♠, then the turn returned to seat 0.
- **Hand viewport.** After collection, the APK hand was scrolled past the playable spades. Chrome kept them in view.
- **Evidence.** The [pair receipt](evidence/signed-0380-three-seat.json) identifies 148 originals by SHA-256, including 12 synchronized PNG/XML pairs. It records both clients’ source and restoration of the Android profile.

<a id="native-fixed-compact-bid-grid"></a>

## Fixed bidding grid on compact Android

The local debug APK ran on Android API 28 with a 720 × 1280 logical viewport, 360 dpi and default text size.

| Seats | Cards | Fixed grid | Confirmed bid |
|---:|---:|---|---:|
| 6 | 8 | 5 + 4 | 8 |

- All legal choices were visible at first view, with Place bid centered below the fixed grid.
- The hand stayed still when all cards already fit.
- The Android framework restart interrupted the other debug cases. [Signed follow-up](#signed-0390-fixed-compact-bid-grid)
- The [QA receipt](evidence/fixed-bid-grid-qa.json) binds 7 synchronized PNG/XML pairs to the debug build and records restoration of the Android profile.
- [Gradle and Extent receipt](evidence/fixed-bid-grid-display.json) records 13 passing Display tests.

<a id="signed-0390-fixed-compact-bid-grid"></a>

## Fixed bidding grid on signed APK 0.39.0

The signed candidate at SHA-256 `0d257de209b3…` ran on the same Android API 28 emulator at 720 × 1280, 360 dpi and default text size.

| Seats | Cards | Fixed choices by row | Confirmed bid | PNG/XML pairs |
|---:|---:|---|---:|---:|
| 5 | 10 | 6 + 5 | 10 | 12 |
| 3 | 17 | 9 + 9 | 17 | 17 |

- All legal choices were visible at first view. Place bid stayed centered below the grid while the hand scrolled in either direction. The seats stayed fixed.
- The [signed receipt](evidence/signed-0390-fixed-bid-grid.json) links 29 synchronized PNG/XML pairs to the APK and the restored device sessions.
- [Native bidding layout](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/table/GameTablePanel.java)
- The [JVM source check](evidence/ui02-source-governance.json) passed after moving the shared bid-grid observer to display support.
- Release RAG verdict `READY_FOR_HUMAN_REVIEW`.

<a id="oh-hell-private-hand"></a>

## Private hand scrolling in Oh Hell

The eight-card fan sets the card width and spacing at the same viewport width. Larger hands extend horizontally in the private card area while the table stays in place.

The desktop Chromium run passed 18/18 with the real Oh Hell game. At 414 × 896, the EN and RO ten-card hands kept 63 px cards, with an 85 px scroll range and both ends reachable. The page stayed fixed. [Local QA receipt](evidence/0370-local-qa.json)

The same Android API 28 profile used the locally signed APK and Chrome 101 at 720 × 1280 and 440 dpi.

- **APK** — Eight and ten cards kept a 173 px face and 69 px advance. The last card was reachable and the table stayed fixed during horizontal scrolling.
- **Chrome** — Both hands kept 37.12 CSS px faces and 14.73 CSS px spacing. A horizontal gesture exposed the full last card of the ten-card hand and the return gesture restored the first view. Table and page anchors stayed fixed.

[Local QA receipt and capture index](evidence/0370-local-qa.json)

<a id="dense-hand-test-coverage"></a>

## Dense hand test coverage

Unit tests cover all 9–17 card counts at 240, 262, 280, 313, 353, 560 and 760 dp, at seven densities. At each width, card spacing comes from the eight-card fan. A hand that overflows can expose each full end card by scrolling its own area.

| Layer | Verification |
|---|---|
| Unit JUnit | Geometry, readable rank bands, centering and both scroll endpoints across 441 dense hand combinations. |
| Display components | Measured Android fallback and composed table layout. Chrome checks visible card identities and real horizontal wheel input in one desktop case. |
| Android device | The 8/10-card APK–Chrome comparison verifies the hand gesture and fixed table anchors. Native first-view and horizontal hand proofs cover [13 cards at four seats](#thirteen-card-all-seats), [17 cards at three seats](#seventeen-card-three-seat-android), [10 cards at five seats](#ten-card-five-seat-android) and [eight cards at six seats](#eight-card-six-seat-android). |

The Web suite passed 114/114 and the Android JVM checks passed 88/88. The app display and core component reports retain the exact remaining cases. [Extent comparison and raw evidence index](../hand-display-coverage.json)

<a id="thirteen-card-android"></a>

<a id="thirteen-card-first-fold"></a>

<a id="thirteen-card-all-seats"></a>

## Thirteen-card hand on compact Android

The signed local 0.37.0 QA APK loaded four-seat Whist Descending on the same Android API 28 emulator at 720 × 1280 and 440 dpi.

| Paired PNG and XML | Observation |
|---|---|
| First manual play turn, before input | All four seats and the full 319 px hand height are visible. |
| Horizontal scroll to the right end | The sweep reaches all 13 cards, with 10♦ fully exposed at 173 px. |
| Horizontal scroll back to the left end | 2♠ returns to the same viewport. Header, trump, table and all four seats stay fixed. |

[Local qualification and PNG/XML index](../fan13-all-seats-qualification.json)

- **Compact table.** The match keeps the same layout through bidding and play. Bid choices scroll beside the fixed confirmation button.
- **Display.** Five isolated seat geometry checks moved to [portable JUnit](../../../whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/seat/PlayerSeatMetricsTest.java). Gradle passed 101/101 on the baseline, and 97/97 Display with 38/38 portable units on the candidate. Extent shrunk by 56,054 B.
- **Baseline.** Earlier runs first required a vertical gesture and then revealed the hand before input. [Gesture baseline](../fan13-display-qualification.json) · [First-view hand baseline](../fan13-first-fold-qualification.json)

<a id="seventeen-card-three-seat-android"></a>

## Seventeen-card hand at three seats

The signed local 0.37.0 APK started a normal three-seat Descending game on the same Android API 28 emulator at 720 × 1280 and 440 dpi.

| Paired PNG and XML | Observation |
|---|---|
| Bidding | All three seats and the hand are visible. The hand viewport measures 289 px. |
| First manual play turn | All three seats and the 319 px hand height appear before any hand or table scroll. |
| Horizontal hand scroll | All 17 cards are reachable. The capture sequence verifies 7♠ → 9♦ → 7♠ with the first card index readable and the last card fully exposed. |
| Return | The starting end is restored. The header, trump, visible table and the three seats stay fixed. |

[Local qualification and PNG/XML index](../fan17-three-seat-qualification.json)

Three played-card geometry checks moved to portable JUnit. The normal Gradle flow passed 97/97 on the baseline, then 94/94 Display and 41/41 portable units. Extent shrunk by 73,407 B.

<a id="ten-card-five-seat-android"></a>

## Ten-card hand at five seats

The signed local 0.37.0 APK started a normal five-seat Descending game on the same Android API 28 emulator at 720 × 1280 and 440 dpi.

| Paired PNG and XML | Observation |
|---|---|
| Bidding | All five seats are visible. The hand viewport measures 283 px. |
| First manual play turn | All five seats and the 319 px hand height appear before any hand or table scroll. |
| Horizontal hand scroll | All ten cards are reachable. The captures follow 2♠ → 9♦ → 2♠, with the last card fully exposed at 173 px. |
| Return | The original left-edge view is restored. The header, trump, visible table and the seats stay fixed. |

[Local qualification and PNG/XML index](../fan10-five-seat-qualification.json)

Two private-hand dimension checks moved to portable JUnit. The normal Gradle flow passed 94/94 on the baseline, then 93/93 Display and 43/43 portable units. Extent shrunk by 16,057 B.

<a id="eight-card-six-seat-android"></a>

## Eight-card hand at six seats

The signed local 0.37.0 QA APK started a normal six-seat Descending game on the same Android API 28 emulator at 720 × 1280 and 440 dpi.

| Paired PNG and XML | Observation |
|---|---|
| Bidding | All six seats are visible. The hand viewport measures 308 px. |
| First manual play turn | All six seats and the 319 px hand height appear before any hand or table scroll. |
| Horizontal gestures | All eight indices fit. Swipes in both directions keep the same hand pixels. The header, trump, visible table and the seats stay fixed. |

[Local qualification and PNG/XML index](../fan8-six-seat-qualification.json)

- **Compact table.** Public cards use a single row of proportionally sized faces. Private-card dimensions and the bid confirmation target keep their existing size.
- **Display.** Two numerical table-geometry checks moved to portable JUnit. The normal Gradle flow passed 93/93 on the baseline, then 92/92 Display and 45/45 portable units. Extent shrunk by 9,342 B.

<a id="compact-six-seat-first-trick"></a>

### Bidding and the first trick

Paired PNG and XML follow the bid and first trick in a normal Descending game on the same APK and Android profile.

| Checkpoint | Observation |
|---|---|
| Bidding | The player confirmed a bid of 1. The first play frame records all six bids. |
| First manual play | Six seats and eight cards were visible. The player chose the legal 9♦. |
| First trick collected | The hand showed seven cards, and Radu was credited the only trick. The settled frame retained that count. |

[Local qualification and PNG/XML index](../fan8-six-first-trick-qualification.json)

Two standard played-card slot cases moved to portable JUnit. The normal Gradle flow passed 92/92 on the baseline, then 90/90 Display and 47/47 portable units. Extent shrunk by 54,515 B.

<a id="compact-six-seat-second-trick"></a>

### Second trick and turn handoff

A normal game at the same compact profile and default text size follows two tricks through the next manual turn. All six seats stayed in place throughout.

| Checkpoint | Action | Hand | Tricks credited |
|---|---|---:|---|
| First manual turn | All six bids recorded | 8 | 0 |
| First collection and handoff | 7♦ | 7 | Vlad received the first trick |
| Second collection and handoff | J♠ | 6 | Toma took the second trick and led A♥. The settled total stayed at 2. |

The supplementary PNGs show the six cards of the second trick, then the winner’s opening card with the previous cards gone. The paired checkpoints confirm the return to manual play.

[Local qualification and PNG/XML index](../fan8-six-second-trick-qualification.json)

The bid band and rounded opponent arc moved to portable JUnit. The normal Gradle flow passed 90/90 on the baseline, then 88/88 Display and 49/49 portable units. Extent shrunk by 188,904 B.

<a id="compact-six-seat-third-trick"></a>

### Third trick and turn handoff

A normal game on the same compact Android profile with default text size covers three consecutive collections. The six seats stayed fixed through the fourth manual turn.

| Checkpoint | Play | Hand | Tricks credited |
|---|---|---:|---|
| First manual turn | All six bids recorded | 8 | 0 |
| First collection and handoff | J♦ | 7 | Dinu received the first trick |
| Second collection and handoff | A♠ | 6 | The player received the second trick |
| Third collection and handoff | 5♦ | 5 | Teo received the third trick. The settled total stayed at 3. |

A transient PNG shows five deposits in the third trick. The paired checkpoints confirm that those cards cleared, Teo opened the fourth trick with 7♣, and play returned to the human.

[Local qualification and PNG/XML index](../fan8-six-third-trick-qualification.json)

The table containment matrix moved to portable JUnit. The normal Gradle flow passed 88/88 on the baseline, then 87/87 Display and 50/50 portable units. Extent shrunk by 16,736 B.

<a id="signed-0380-local-android"></a>

## Signed local APK 0.38.0

The exact signed candidate (version code 95, SHA-256 `6589b42cc0fd…`) ran normal Whist and Oh Hell on Android API 28 at 720 × 1280 and 440 dpi with default text size.

| Flow | Evidence |
|---|---|
| Whist Descending · six seats | All six bids and the eight-card opening hand were visible. The hand went 8 → 7 → 6 → 5. The third collection credited one winner, and the total stayed at three when play returned to the human. |
| Oh Hell · eight and ten cards | The eight-card reference had six seats and the ten-card run had five. The ten-card hand kept the face width and pitch of the eight-card reference. Hand-only scrolling followed 3♠ → 5♦ → 3♠, with the table and seats fixed. |
| Oh Hell · ten-card bidding preview | The bid confirmation was reachable. The 283 px hand viewport clipped the card bottoms. The first manual turn opened the hand viewport to 319 px. |

[Candidate receipt and indexed PNG/XML originals](../local-0380-qualification.json)

RAG admitted 386 invocations from Bidding, Display and Card Table Core on the exact candidate inputs. The full advisory is BLOCKED. The published Oh Hell download and the native APK–Chrome comparison have their own acceptance criteria.

<a id="signed-0380-oh-hell-bidding-fixed"></a>

### Full ten-card bidding hand on the rebuilt APK

The rebuilt local APK 0.38.0 (version code 95, SHA-256 542e905f529a…) was exercised on the same Android API 28 compact profile at 720 × 1280 and 440 dpi with default text size.

| Checkpoint | Observation |
|---|---|
| Bidding at five seats | The hand viewport grew from 283 to 319 px. The rendered cards show their full height, all five seats are visible and the confirmation button is reachable. |
| Playing | The hand viewport measured 319 px. The 173 px card width and 69 px pitch matched the eight-card reference. Hand scroll followed 7♠ → K♦ → 7♠ with the table and seats fixed. |

[Candidate receipt and indexed PNG/XML originals](../oh-hell-0380-bidding-fixed.json)

RAG admitted 386 component invocations for the rebuilt source. The full advisory remains BLOCKED.
