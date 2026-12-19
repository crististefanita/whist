# AND-02 Android qualification

## Overview

The TEST-signed Whist Lab 0.34.0 candidate was rerun on Android API 28. Five-seat qualification covers fixed seats and locked manual play during AutoGame. The remaining compact matrix, enlarged-text visibility and tall-profile actor transitions are deferred.

<a id="five-seat-localized-autogame"></a>
## Five-seat AutoGame in Romanian and English

The same TEST-signed 0.34.0 APK was verified on Android API 28. All five seat bounds stayed fixed from bidding to play in every scenario. The physical 1080×1920 PNG and both hierarchies show a single actor, AutoGame checked, and the card unavailable for manual play. [Matrix receipt](receipt-five-seat-matrix.json)

| Compact profile | Actor | Manual / waiting card (px) | XML and PNG bracket | Evidence |
|---|---|---:|---:|---|
| RO 100% | Tu | 261 / 261 | 236 ms | [PNG](evidence/five-seat-matrix/ro-100/auto-human-play.png) · [XML before](evidence/five-seat-matrix/ro-100/auto-human-play-before.xml) · [XML after](evidence/five-seat-matrix/ro-100/auto-human-play-after.xml) |
| EN 130% | You | 261 / 183 | 333 ms | [PNG](evidence/five-seat-matrix/en-130/auto-human-play.png) · [XML before](evidence/five-seat-matrix/en-130/auto-human-play-before.xml) · [XML after](evidence/five-seat-matrix/en-130/auto-human-play-after.xml) |
| RO 130% | Tu | 261 / 149 | 364 ms | [PNG](evidence/five-seat-matrix/ro-130/auto-human-play.png) · [XML before](evidence/five-seat-matrix/ro-130/auto-human-play-before.xml) · [XML after](evidence/five-seat-matrix/ro-130/auto-human-play-after.xml) |

In EN 130% and RO 130%, a short scroll exposed the AutoGame control after the bidding and play seat measurements. The table records the visible height in each hierarchy.

The AutoGame checkbox was clipped in EN 130% (37 px) and RO 130% (3 px). The XML confirms its checked state.

Simultaneous full visibility of the card and the AutoGame control stays open where the table records a clipped card.

The score had no turn badge in all three observations, and the next hand returned to manual bidding. The 81 offline component tests read 26 third-party JARs directly from the shared cache.

<a id="dense-seats-and-synchronized-autogame"></a>
## Dense seats and synchronized AutoGame

The TEST-signed 0.34.0 candidate passed the focused rerun on Android API 28 at five seats, EN and 100% text. The compact profile used 720×1280 layout coordinates at 360 dpi and a full physical raster of 1080×1920 px. [Candidate receipt](receipt-pixel-sync.json)

- In the ten-card Down & Up hand, bidding and manual play used identical bounds for all five seats. The shared action-band height now uses the measured bid-row heights. [Ten-card bidding hierarchy](evidence/pixel-sync-five-en-100/dense-manual-bid.xml) · [Ten-card play hierarchy](evidence/pixel-sync-five-en-100/dense-manual-play.xml)
- In normal play, the full PNG showed the turn badge on You while AutoGame played for the human. The two XML reads surrounding the raster agreed that AutoGame was checked, You was the sole actor and the waiting card was unavailable for manual play. [AutoGame PNG](evidence/pixel-sync-five-en-100/auto-human-play.png) · [XML before](evidence/pixel-sync-five-en-100/auto-human-play-before.xml) · [XML after](evidence/pixel-sync-five-en-100/auto-human-play-after.xml) · [Capture timing](evidence/pixel-sync-five-en-100/capture-brackets.tsv)
- Score had no turn badge. AutoGame switched off and manual bidding returned for the next hand. The offline component run passed 81 tests and loaded 26 third-party JARs directly from the shared cache. [Score](evidence/pixel-sync-five-en-100/auto-score.xml) · [Next manual bid](evidence/pixel-sync-five-en-100/returned-manual-bid.xml)

## Compact seat and AutoGame fix

These observations describe the preceding TEST candidate.

- The five-seat EN run at 720×1280 px, 360 dpi and 100% text kept all five rectangles fixed between bidding and manual play in the same hand. The first legal card was fully visible at 142×261 px. [Bidding](evidence/seat-lock-five-en-100/returned-manual-bid.png) · [Manual play](evidence/seat-lock-five-en-100/manual-play.png)
- A separate diagnostic held the human bidding turn on Android. AutoGame disabled every offered bid and the submit control. Physical taps on a choice and the submit control left the bid pending. [Locked controls](evidence/seat-lock-five-en-100/bid-lock-active.png) · [Hierarchy after the taps](evidence/seat-lock-five-en-100/bid-lock-after-taps.xml) During normal play, the hierarchy showed AutoGame checked and the human actor with a non-clickable card. The PNG from that run captured a later actor. [Play hierarchy](evidence/seat-lock-five-en-100/auto-human-play-hierarchy.xml)
- AutoGame finished the hand, displayed the score without a turn badge and returned to enabled manual bidding with AutoGame unchecked. [Score](evidence/seat-lock-five-en-100/auto-score.xml) · [Returned manual bid](evidence/seat-lock-five-en-100/returned-manual-bid.xml)
- In the ten-card Down & Up check, the title scrolled with the table so the top seats stayed fully visible. Two upper seats differed by one vertical pixel between bidding and play on that candidate. [Dense play](evidence/seat-lock-five-en-100/dense-manual-play.png)
- The final candidate compiled offline using the shared Maven cache without private third-party copies. The four-seat reference on the first candidate read 26 shared JARs directly and stopped at an Android framework restart. [Candidate receipt](receipt-seat-lock.json)

## Published 0.34.0 native observations

| Check | Profile | Result | Evidence |
|---|---|---|---|
| Five-seat manual trick | 1080×2448 px, 440 dpi, EN, 130% text | The complete trick showed five distinct faces and no actor badge. Stable play samples showed the badge move from You to Mara, Dora and Luca. The score had no badge. | [Completed trick PNG](evidence/tall-5-en/005.png) · [Score PNG](evidence/tall-5-en/007.png) · [Sampling timeline](evidence/tall-5-en/timeline.tsv) |
| Five-seat manual trick | 1080×2448 px, 440 dpi, RO, 130% text | The complete trick showed five distinct faces at fixed seats and no turn badge. The score had no badge. Earlier actor transitions in RO remain open. | [Completed trick PNG](evidence/tall-5-ro/005.png) · [Score PNG](evidence/tall-5-ro/manual-score.png) · [Sampling timeline](evidence/tall-5-ro/timeline.tsv) |
| Three-seat manual play | 1080×2448 px, 440 dpi, EN, 130% text | The hierarchy showed You, Dinu and Toma at fixed seats. In one transition the PNG still showed the badge above You while the hierarchy marked Dinu. The complete trick showed three faces, and the score had no badge. | [Transition PNG](evidence/tall-3-en/002.png) · [Transition hierarchy](evidence/tall-3-en/002.xml) · [Completed trick PNG](evidence/tall-3-en/004.png) |
| Six-seat manual play | 1080×2448 px, 440 dpi, EN, 130% text | The last manual turn showed five cards and the badge only on You. The complete trick showed six distinct faces and no badge, and the score had no badge. Earlier actor transitions remain open. | [Before the last card](evidence/tall-6-en/001.png) · [Completed trick PNG](evidence/tall-6-en/003.png) · [Score hierarchy](evidence/tall-6-en/manual-score.xml) |
| Three-seat AutoGame controls | 720×1280 px, 360 dpi, EN, 130% text | The sampled hierarchy showed You as the active AutoGame actor and no enabled manual card. The score had no badge and manual bidding returned on the next hand. The PNG cropped the private hand, so complete visual acceptance stays open. | [Active hierarchy](evidence/compact-3-en/004.xml) · [Score hierarchy](evidence/compact-3-en/auto-score.xml) · [Returned manual bid](evidence/compact-3-en/returned-manual-bid.xml) |
| Accessible waiting card during AutoGame | 720×1280 px, 360 dpi, EN/RO, 130% text | The first manual card measured 261 px in each hierarchy. While AutoGame played for the human seat, the non-clickable card measured 117 px at three seats in EN and 49 px at three and four seats in RO. The original sampled PNGs cropped the physical display. | [Three seats EN](evidence/compact-3-en/004.xml) · [Three seats RO](evidence/compact-3-ro/006.xml) · [Four seats RO](evidence/compact-4-ro/004.xml) |
| Five-seat AutoGame collection | 720×1280 px, 360 dpi, EN/RO, 130% text | The complete tricks showed five distinct faces and no badge. Both scores had no badge. These release samples cover collection. | [EN collection PNG](evidence/compact-5-en-full/005.png) · [RO collection PNG](evidence/compact-5-ro-full/006.png) |
| Five-seat layout between bidding and play | 720×1280 px, 360 dpi, EN/RO, 130% text | All five seat rectangles moved up by 148 px in EN and 216 px in RO. Width, height and horizontal position stayed fixed. The first card available for manual play remained fully visible at 142×261 px. | [EN bidding hierarchy](evidence/compact-5-en-full/manual-bid.xml) · [EN play hierarchy](evidence/compact-5-en-full/manual-play.xml) · [RO bidding hierarchy](evidence/compact-5-ro/manual-bid.xml) · [RO play hierarchy](evidence/compact-5-ro/manual-play.xml) |
| Six-seat layout between bidding and play | 720×1280 px, 360 dpi, EN/RO, 130% text | All six seat rectangles moved up by 148 px in EN and 216 px in RO. The first manual card measured 261 px in height, and neither score showed a badge. The AutoGame transient samples did not yield stable hierarchy brackets for a visual verdict. | [Technical receipt](receipt.json) |

## Compact AutoGame matrix

Profiles use 720×1280 px at 360 dpi. Card heights are measured in the hierarchy. PNG + XML marks agreement between the full raster and a stable hierarchy bracket.

| Seats | Language | Text | Seat ΔY (px) | Manual / waiting card (px) | Human actor and lock | Collection | Score and return |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 3 | EN | 100% | −57 | 261 / — | Open | PNG + XML | No badge, manual bid |
| 3 | RO | 100% | −57 | 261 / — | Open | PNG + XML | No badge, manual bid |
| 4 | EN | 100% | −57 | 261 / — | Open | PNG + XML | No badge, manual bid |
| 4 | RO | 100% | −57 | 261 / — | Open | PNG + XML | No badge, manual bid |
| 5 | EN | 100% | 0 | 261 / 261 | [PNG + XML](#dense-seats-and-synchronized-autogame) | Open | No badge, manual bid |
| 5 | RO | 100% | 0 | 261 / 261 | [PNG + XML](#five-seat-localized-autogame) | PNG + XML | No badge, manual bid |
| 6 | EN | 100% | −61 | 261 / — | Open | PNG + XML | No badge, manual bid |
| 6 | RO | 100% | −61 | 261 / — | Open | PNG + XML | No badge, manual bid |
| 3 | EN | 130% | −144 | 261 / 117 | XML | PNG + XML | No badge, manual bid |
| 3 | RO | 130% | −212 | 261 / 49 | XML | PNG + XML | No badge, manual bid |
| 4 | EN | 130% | −144 | 261 / — | Open | PNG + XML | No badge, manual bid |
| 4 | RO | 130% | −212 | 261 / 49 | XML | XML | No badge, manual bid |
| 5 | EN | 130% | 0 | 261 / 183 | [PNG + XML](#five-seat-localized-autogame) | PNG + XML | No badge, manual bid |
| 5 | RO | 130% | 0 | 261 / 149 | [PNG + XML](#five-seat-localized-autogame) | PNG + XML | No badge, manual bid |
| 6 | EN | 130% | −148 | 261 / — | Open | Open | No badge, manual bid |
| 6 | RO | 130% | −216 | 261 / — | Open | Open | No badge, manual bid |

- At 130% text, all eight combinations returned to manual bidding after the AutoGame score. The full raster and stable hierarchy show no actor badge at collection in five combinations. The table records the human-turn captures from the TEST candidate.
- In published 0.34.0 at 100% text, 7 of 8 combinations showed no actor badge at score and returned to manual bidding. PNG and stable XML confirmed 7 collections. At five seats in RO the seats moved up by 61 px. [PNG RO](evidence/compact-5-ro-100/007.png)
- The published 0.34.0 five-seat EN run at 100% text lost the game window. The result in the row above comes from the newer TEST candidate.

## Historical display checks

| Release and profile | Observation | Evidence |
|---|---|---|
| 0.34.0, compact, five seats | At the first manual turn and after a vertical swipe, the full card face remained visible at 142×261 px in EN and RO at 130% text. | [Android receipt](../../artifacts/0.34.0/reports/diagnostics/and-02/receipt.json) |
| 0.34.0, three seats | Scrolling reached all 17 cards on the two portrait profiles, `720x1280@360` and `1080x1920@440`. | [Signed APK scenario](../../artifacts/0.34.0/reports/e2e/responsive-ui-sanity/execution.json) |
| 0.32.3, compact | All eight seat-position and return-to-control cases passed at 130% text. At five seats in EN, the private card had 142×113 px of accessible bounds in the first viewport. | [Android receipt](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) |
| 0.33.0, tall | At 1080×2448 px, 440 dpi and 130% text, all thirteen indices and the full last face were visible on entry, during bidding and during play in EN and RO. A legal tap left twelve cards. | [Android receipt](https://github.com/crististefanita/whist/blob/691c6b67253900c8509dd6133689638a104d5b8f/artifacts/0.33.0/reports/diagnostics/native-android/receipt.json) |

<a id="display-launcher-staging"></a>
## Display launcher verification

The launcher staged `card-table-names` and compiled `PlayerNames`. It passed 178 cases on `main` and 163 on `main_RO`. [Display component contract](../../docs/testing/components/ATF_DisplayComponents.md)

The offline runs read 26 third-party JARs directly from the shared cache. The external `android-display-playernames` archive retains both `WORKING_STATE.json` receipts, JUnit results and Extent reports.

## Maven reference

On API 28 at 1080×1920 px, 440 dpi, the signed four-seat Maven test passed. AutoGame played only the current hand and returned control for the next manual bid. The offline classpath read 26 third-party JARs directly from the shared cache with zero private copies.

- Android System UI stopped responding during the four-seat AutoGame test and Maven recorded an error.
- The next attempt reached manual scoring and AutoGame bidding before the host session ended.
- The disposable Android users were removed and the original user was preserved.

## Retained evidence

[The technical receipt](receipt.json) identifies the APK, the selected original files and their SHA-256 values. The complete attempts remain in the external run archive.

- The tall samples retain the hierarchy observations immediately before and after each PNG.
- The compact five-seat bidding and play screenshots retain their physical 1080×1920 raster. Compact seat and card measurements use the 720×1280 hierarchy coordinates.
