# Android synchronous checkpoint timing

## Overview

Measure the production checkpoint on the Android session owner using legal Whist states. The probe separates encoding and synchronous storage from the game and its display.

## Evidence

The signed APK ran on a stock API 28 emulator in portrait. The sample includes 36 measured saves per position, with a separate first write of 144.01 ms and 12 warm-up writes.

| State | Preparation p50 / p95 | Synchronous commit p50 / p95 | Whole save p50 / p95 |
|---|---:|---:|---:|
| Opening auction | 1.37 / 75.62 ms | 27.48 / 113.69 ms | 31.23 / 154.57 ms |
| Eight-card hand in play | 1.15 / 23.85 ms | 24.12 / 140.93 ms | 24.88 / 142.70 ms |
| Final settlement | 1.43 / 13.76 ms | 24.11 / 109.82 ms | 28.38 / 110.80 ms |

- Each of the 121 saves produced distinct on-disk XML. The serialized data matched the file and production restore reproduced the original state.
- The success control saved the checkpoint before progress, ranking and replay. An injected commit refusal preserved the previous bytes and stopped the following stages. A separate I/O control verified that the error callback received the original exception.

- [Qualification receipt](evidence/qualification.json)
- [Android storage contract](../../../docs/testing/ATF_Android.md#storage-recovery)
