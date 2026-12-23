# Android trick collection at three to six seats

## Overview

The signed debug APK passed eight cases on the Android API 28 emulator in standard portrait with default text scale and system animations enabled. Each seat count from three through six used a legal single-card hand in the real match screen. The human played the final card with normal collection in one case and explicit cancellation during motion in the other.

## Evidence

- Normal collection finished before the final score appeared at every seat count.
- Cancellation restored card transforms and clipping flags at every seat count. Further animation callbacks left the restored state intact.
- The attached views yielded 19 sampled frames over 87 card faces. Every visible face stayed inside the table bounds in the sampled frames. Twenty PNGs from the native app screen capture motion, restored state or score.

- [Qualification receipt](evidence/qualification.json)
- [Focused Android acceptance](../../../docs/testing/ATF_Android.md#focused-android-acceptance)
