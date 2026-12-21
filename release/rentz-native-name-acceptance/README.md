# Rentz · Native name edit on Android

## Overview

The signed Rentz 0.36.6 APK was used to type a name with the standard Android keyboard, save it and read it back in a new app process. The APK matches the published manifest, and the tagged consumer pins the shared UI AAR 0.3.

## From edit to readback

The diagram follows native input and two readback paths in an isolated Android user.

```mermaid
flowchart LR
    DIALOG["Rentz name dialog"] -->|focuses| FIELD["Native editor"]
    FIELD -->|opens| IME["Soft keyboard"]
    IME -->|key taps| TYPED["Entered text visible"]
    TYPED -->|saves| STATE["Saved player caption"]
    STATE -->|reopens dialog| VIEW["Same name shown"]
    STATE -->|persists through| COLD["Forced app stop"]
    COLD -->|new process| VIEW
```

<details>
<summary><strong>Legend — input, save and restart</strong></summary>

- Taps on the visible stock keyboard enter text in the native editor. Saving updates the player caption.
- After the old PID disappears, a fresh process displays the saved name in the dialog.
- The accented-name observation follows the separate accessibility edit path.

</details>

## Evidence

| Check | Observed result |
| --- | --- |
| Published APK | Rentz 0.36.6, `ro.rentzlab.app`, with SHA-256 and signer verified against the publication record. |
| Ordinary profile | Android API 28, 1080 × 1920 at 440 dpi, with an isolated user and the app’s default English interface. |
| Edit and reopen | The probe saved `Ștefan` and the visible native editor displayed it when reopened. The original wrapper stopped at the post-save autofocus check. |
| Soft keyboard | Stock LatinIME received `A`, `n`, `a` through visible key taps. The blank editor showed `Ana` after the three taps and again after saving and reopening. |
| Cold app restart | PID `27606` disappeared after force-stop. The new PID `29317` showed `Ana` in the saved caption and reopened dialog. The PNG and Android XML show the same value. |
| Device restoration | The cleanup receipt confirms the original Owner, package inventory and display profile. The isolated user was removed and the lease released. |

The stock trace covers ordinary Latin input in Rentz. The earlier Unicode edit remains a separate observation.

- [Native qualification receipt](evidence/cold-restart-and-keyboard.json)
- [Original edit and readback receipt](evidence/qualification.json)
- [Shared Android UI contract](../../whist-lab-app/atf-card-table-ui/README.md)
- [Active consumer checks](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions)
