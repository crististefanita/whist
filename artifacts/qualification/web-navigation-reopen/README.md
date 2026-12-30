# Whist navigation on Android and Chrome

## Overview

The signed debug APK and Chrome 101 opened the same completed four-seat Romanian 1–8–1 checkpoint on one Android API 28 emulator. Both clients used standard portrait, default text scale and Romanian and English interface settings.

## Evidence

| Action | Observed result |
| --- | --- |
| Open setup and switch language | Localized controls updated and the saved match kept its identity. |
| Open Achievements | The localized catalogue was visible in both clients. |
| Resume the final score and choose Play again | The final checkpoint opened. Play again created a new match with the same rules. |
| Reopen | The APK reopened its Activity and Chrome opened a new document. Each restored its saved match identity. |

- [Qualification receipt](evidence/qualification.json)
- [Paired APK and Chrome procedure](../../../docs/platform/ATF_BrowserPresentation.md#paired-device-evidence)

<a id="desktop-enlarged-navigation"></a>

## Desktop reference at 130% text

The [desktop receipt](evidence/desktop-enlarged-navigation.json) covers four-seat Romanian Whist 1–8–1 on the Pages adapter in Edge, with Normal difficulty and EN and RO interfaces.

| Action | Observed result |
| --- | --- |
| Open settings and Achievements | Localized controls stayed reachable. Closing Achievements returned control to the menu. |
| Resume the final score and choose Play again | After 24 hands, the action started a new match with the same rules. |
| Reload the page and resume | A fresh document restored the exact saved checkpoint, with the same four seats and first card. |

The enlarged-text APK and Chrome comparison remains open on the same Android device.
