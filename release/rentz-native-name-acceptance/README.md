# Rentz · Native name edit on Android

## Overview

This records ordinary name entry, saving and immediate reopening on the signed Rentz 0.36.6 APK. The APK matches the published manifest, and the tagged consumer pins the shared UI AAR 0.3.

## From edit to readback

The native observation follows the visible value in a disposable Android user on the standard profile.

```mermaid
flowchart LR
    DIALOG["Rentz name dialog"] -->|focuses| FIELD["Native editor"]
    FIELD -->|edits| NAME["Name with diacritics"]
    NAME -->|saves| STATE["Saved player caption"]
    STATE -->|reopens dialog| VIEW["Same name shown"]
```

<details>
<summary><strong>Legend — native edit and readback</strong></summary>

- The probe works in the verified published APK, observing the editor through Android accessibility.
- The saved name is checked in the player caption and in the value displayed when the dialog reopens.
- Restoration receipts bind the disposable test session to the original device and Owner configuration.

</details>

## Evidence

| Check | Observed result |
| --- | --- |
| Published APK | Rentz 0.36.6, `ro.rentzlab.app`, with SHA-256 and signer verified against the publication record. |
| Ordinary profile | Android API 28, 1080 × 1920 at 440 dpi, with an isolated user and the app’s default English interface. |
| Edit and reopen | The probe saved `Ștefan` and the visible native editor displayed it when reopened. The original wrapper stopped at the post-save autofocus check. |
| Device restoration | Cleanup and the separate package-service recovery confirmed the original Owner, package inventory and display configuration. |

Cold restart and the complete soft-keyboard path remain open.

- [Observation receipt](evidence/qualification.json)
- [Shared Android UI contract](../../whist-lab-app/atf-card-table-ui/README.md)
- [Active consumer checks](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions)
