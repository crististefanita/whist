# Android AutoGame header contract

## Overview

This qualification uses the shared `GameTitleBar` in the signed debug APK on Android API 28. It observes the mounted AutoGame control in English and Romanian on the standard portrait profile.

## Evidence

| Mounted control | Observed result in English and Romanian |
| --- | --- |
| Initial mounting and replacement with checked or unchecked game state | The displayed state matched the supplied value. Mounting and replacement emitted zero callbacks. |
| One down/up touch on the enabled control | The control emitted one callback with the inverse value. Its replacement displayed the accepted new value with zero extra callbacks. |
| Touch on the disabled checked control | The value stayed checked and the callback count stayed at zero. |
| Header without an AutoGame action | The control was absent. |

The runner delivered the final touch events to the mounted Android control. The qualification covers the shared control contract at normal text scale.

- The normal offline Gradle display collection passed 112 cases. The eight `AutoGameHeaderComponentTest` cases had zero failures, errors or skips.

- [Qualification receipt](evidence/qualification.json)
- [Table header contract](../../../whist-lab-app/atf-card-table-ui/README.md#table-header)
