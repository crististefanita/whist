# Android adapter concurrency at the consumer

## Overview

The real Android Java adapter ran against a controlled local ADB endpoint. Both editions used explicit positive timeouts and their respective process implementations.

## Evidence

- Separate consumers overlapped commands on distinct serials and kept their captures and actions in separate output roots.
- A shared client returned concurrent text and binary results to the correct caller. An explicit process failure and cancellation each left the healthy peer free to finish.
- The focused offline Maven reactor passed 18 tests on `main` and 17 on `main_RO` for the relevant adapter and process entry points. The receipt binds the consumer observations, barriers and saved artifacts to the source edition.

- [Qualification receipt](evidence/qualification.json)
- [Android test ownership](../../../docs/testing/ATF_Android.md#test-areas)
