# AND-02 Android qualification

## Overview

The Android API 28 observations identify the signed Whist Lab 0.34.0 APK. AND-02 stays open pending the remaining tall-profile observations and the compact AutoGame matrix.

## Native observations

| Check | Profile | Result | Evidence |
|---|---|---|---|
| Five-seat manual trick | 1080×2448 px, 440 dpi, EN, 130% text | The complete trick showed five distinct faces and no actor badge. Stable play samples showed the badge move from You to Mara, Dora and Luca. The score had no badge. | [Completed trick PNG](evidence/tall-5-en/005.png) · [Score PNG](evidence/tall-5-en/007.png) · [Sampling timeline](evidence/tall-5-en/timeline.tsv) |
| Three-seat manual play | 1080×2448 px, 440 dpi, EN, 130% text | The hierarchy showed You, Dinu and Toma at fixed seats. In one transition the PNG still showed the badge above You while the hierarchy marked Dinu. The complete trick showed three faces, and the score had no badge. | [Transition PNG](evidence/tall-3-en/002.png) · [Transition hierarchy](evidence/tall-3-en/002.xml) · [Completed trick PNG](evidence/tall-3-en/004.png) |
| Three-seat AutoGame controls | 720×1280 px, 360 dpi, EN, 130% text | The sampled hierarchy showed You as the active AutoGame actor and no enabled manual card. The score had no badge and manual bidding returned on the next hand. The PNG cropped the private hand, so complete visual acceptance stays open. | [Active hierarchy](evidence/compact-3-en/004.xml) · [Score hierarchy](evidence/compact-3-en/auto-score.xml) · [Returned manual bid](evidence/compact-3-en/returned-manual-bid.xml) |
| Five-seat layout between bidding and play | 720×1280 px, 360 dpi, RO, 130% text | All five seat rectangles moved 216 px up with unchanged width, height and horizontal position. The first manual card remained fully visible at 142×261 px. | [Bidding PNG](evidence/compact-5-ro/manual-bid.png) · [Bidding hierarchy](evidence/compact-5-ro/manual-bid.xml) · [Play PNG](evidence/compact-5-ro/manual-play.png) · [Play hierarchy](evidence/compact-5-ro/manual-play.xml) |

## Maven reference

The offline Maven classpath read 26 third-party JARs directly from the shared cache and wrote zero private copies. The cache fingerprint stayed the same.

Android System UI stopped responding during the selected four-seat AutoGame test. The test recorded an error and yielded no verdict on the application behavior.

## Retained evidence

[The technical receipt](receipt.json) identifies the APK, the selected original files and their SHA-256 values. The complete attempts remain in the external run archive.

- The tall samples retain the hierarchy observations immediately before and after each PNG.
- The compact screenshots retain their physical 1080×1920 raster. Compact seat and card measurements use the 720×1280 hierarchy coordinates.
