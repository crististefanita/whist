# Rentz · Android table order and one legal play

## Overview

The published, signed Rentz 0.36.6 APK ran the opening Tricks hand at a four-seat table. The witness used the standard Android API 28 profile at 1080 × 1920 and 440 dpi, with the English interface and Auto play unchecked.

## Clockwise seat order

```mermaid
flowchart LR
    Y["You · Bottom"] -->|precedes| I["Ion · Left"]
    I -->|precedes| L["Luca · Top"]
    L -->|precedes| R["Lia · Right"]
    R -->|returns to| Y
```

<details>
<summary><strong>Legend — table anchors and turn</strong></summary>

- The arrows follow the observed physical order clockwise from the human seat at the bottom.
- Starting the trick moved the PLAYING marker from You to Ion while the four named anchors held their positions.
- The proof binds the before and after PNGs to the single touchscreen tap and a later frame without further human input.

</details>

## Legal move

| Observation | Before the tap | Immediately after |
| --- | --- | --- |
| Human hand | 8 cards, including 9♠ | 7 cards, with 9♠ removed |
| Trick | Empty | 9♠ is the only card on the table |
| Active seat | You at the bottom | Ion at the left |

- The later frame retained the same seats and seven human cards.
- The stock hierarchy tool reported a missing root node. During setup, the System UI responded after the standard Wait action.
- The device returned to its original Owner profile after the temporary user was removed.

- [Native table evidence](evidence/qualification.json)
- [Shared UI verification requirements](../../whist-lab-app/atf-card-table-ui/README.md#native-table-verification)
- [Remaining consumer acceptance](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions)

<a id="rentz-native-header-autogame"></a>

## Shared header and AutoGame in Rentz

The signed Rentz 0.36.6 APK mounted the shared header and AutoGame control on Android API 28 at four seats with the standard display and font scale.

```mermaid
flowchart LR
    H["Saved first hand"] -->|opens| EN["English table"]
    EN -->|checks| EC["English AutoGame checked"]
    EC -->|unchecks| EN
    EN -->|resumes in RO| RO["Romanian table"]
    RO -->|checks| RC["Romanian AutoGame checked"]
    RC -->|settles| S["Settled hand review"]
```

<details>
<summary><strong>Legend — mounted controls and evidence</strong></summary>

- EN PNG and XML confirm both changes while Hand 1/32 and Tricks remain visible.
- RO resumes the same hand with localized progress, contract and AutoGame labels. The checked state is visible in PNG. The next XML capture records settlement.
- The settled review retains progress and contract and removes the control.

</details>

- [Signed Rentz header and AutoGame receipt](evidence/header-autogame.json)

### Romanian AutoGame wiring

- Seven checks on the signed Rentz 0.36.6 APK trace the unchecked callback. It restores the start description, stops AutoGame, cancels pending human delegation and redraws the table. [Binary wiring receipt](evidence/header-autogame-ro-wiring.json)
- Native acceptance still requires the manual RO transition while the same hand is active. [Remaining UIX06 criteria](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions)

<a id="rentz-ro-autogame-manual-off-attempt"></a>

### Romanian manual unchecking attempt

```mermaid
flowchart LR
    A["First trial"] -->|stops at| P["Language selector"]
    B["Corrected retry"] -->|returns to| H["Owner before gameplay"]
    P -->|releases test profile| R["Verified restoration"]
    H -->|releases test profile| R
```

<details>
<summary><strong>Legend — standard Android attempts</strong></summary>

- The language selector stopped the first trial. The retry left the test profile before locale selection.
- Both disposable profiles were removed and the original Owner state was verified.
- Manual unchecking during a live Romanian hand remains open.

</details>

- [Native attempt and restoration receipt](evidence/header-autogame-ro-attempt.json)

<a id="rentz-ro-android-readiness"></a>

### Android readiness and the Rentz RO retry

One SystemUI Wait action cleared the dialog. The authorized Android API 28 emulator passed the 65-second readiness check and opened the signed Rentz 0.36.6 APK in a disposable profile.

```mermaid
flowchart LR
    W["SystemUI Wait"] -->|clears the dialog| A["Stable launcher for 65 seconds"]
    A -->|admits four-seat RO run| H["Active hand 1/32 in RO"]
    H -->|records the first check touch| T["Native UI observation"]
    T -->|loses the Rentz foreground| B["Manual uncheck blocked"]
```

<details>
<summary><strong>Legend — native Rentz RO retry</strong></summary>

- PNG and XML show `Mâna 1/32`, `Levate` and the unchecked `Joc automat` control before the tap.
- Android UiAutomation reported `null root node` after the first tap. The foreground moved to Android app details, and the foreground guard prevented the manual uncheck.
- Teardown removed the disposable profile and verified restoration of the previous Owner state.

</details>

The retry remains `BLOCKED` for same-hand manual unchecking.

- [Readiness and native retry receipt](evidence/rentz-ro-device-readiness.json)

<a id="rentz-ro-foreground-qualification"></a>

## Foreground after the AutoGame check touch

ActivityManager attributed the earlier App Info launch for Google Play Services to Messaging in the disposable Android profile. Profile setup now quiets Messaging there with the other background packages.

```mermaid
flowchart LR
    M["Earlier Messaging request"] -->|opened| A["App Info for Google Play Services"]
    D["Owned disposable profile"] -->|quiets Messaging| R["Rentz RO reaches the opening hand"]
    R -->|receives guarded check input| T["Stock checkbox touch"]
    T -->|keeps Rentz in foreground| F["Same activity at 0.17 s and 0.52 s"]
    F -->|later native frame shows| S["Hand settlement"]
```

<details>
<summary><strong>Legend — isolation and focus evidence</strong></summary>

- The first retry stopped at a separate App Info request from Nexus Launcher before Rentz launch. The second reached the active hand and encountered a null accessibility root before the tap.
- The focused retry used the signed Rentz 0.36.6 APK at four seats on the standard Android API 28 profile. The activity window, resumed activity, owned user and app process matched at both observations.
- The earliest PNG after the touch still showed the checkbox unchecked. A later PNG showed hand settlement, and the guard withheld a second tap.

</details>

ActivityManager recorded zero App Info launches or resumes in the focused retry. Teardown restored the original Owner inventory and released the lease.

The visible checked state and the manual off transition with the required XML on the same active hand remain open.

- [Foreground and restoration receipt](evidence/rentz-ro-foreground-qualification.json)
