# Testing the Whist Lab on Android

## Overview

The project verifies the Whist Lab engine offline and the acceptance of its own interface.
Offline tests do not depend on the emulator; UI tests explicitly start the application
ro.whistle lab.app and act visible controls.

## Test areas

| Surface | Source | What's he checking? |
|---|---|---|
| Engine and IA | whist-lab-app/game-core and ai-lab | Rules, bids, tricks, score, persistence and repeatable assessments. |
| Adaptor Android | atf-test-android | DBD controls delimited, captures and contracts for the device. |
| UI and Extent | atf-test-android | Menu, table, bidding, cards, score, shares, assertions and captures of his own application. |

## Preparation and containment

```mermaid
flowchart LR
    CONFIG[Scenario and parameters] -->|checks| PRE[Preliminary conditions]
    PRE -->|allows| LEASE[Exclusive booking]
    LEASE -->|isolate| APP[Actions in the application]
    APP -->|capture| OBS[Status and image]
    OBS -->|checks through| CHECK[Independent oracle]
    APP -->|close with| RESTORE[Restoration and release]
```

<details>
<summary><strong>Legend: device control and result</strong></summary>

- The scenario identifies the application and initial status prior to the actions.
- Reservation and restoration protect the shared resource; post-action observation determines whether the application has accepted the operation.

</details>

## Offline checks

[Collections](execution/ATF_Collections.md) hold the JVM controls and preconditions. The check of the adapter without device is described in [Module Android](../../atf-test-android/README.md#verification-without-device).

[AI validation](../../scripts/run-whist-ai-validation.ps1) runs offline policy experiments. Its optional Android check covers the menu and resume. Strategic evaluation and the observed native transition retain their own verdicts.

## Storage recovery

Checkpoint loading distinguishes absence from corruption. Invalid JSON, a wrong preference type or unreadable XML raises an explicit read error and retains the stored bytes.

- The application explains preservation in the selected language; opening or closing the menu must not erase the failed checkpoint.
- Ranking errors likewise preserve the original file instead of replacing it with sample entries.

| Layer | Responsibility |
|---|---|
| JVM components | Empty and invalid preference documents, typed provider errors, original causes, Unicode values and localized messages. |
| Native components | Actual `SharedPreferences` and `AtomicFile`: committed backups, interrupted writes, a fresh process, exact state and identity recovery, corrupt bytes and the application's RO/EN error notification. |
| Host restoration | Exclusive device lease, isolated Android user, original package hash, user teardown and restoration of the original APK binary. |

Build the instrumentation APK with `-Patf.nativeRunner=ro.whistlab.app.persistence.nativecomponent.StorageRecoveryInstrumentation`; the default remains the history component runner. Run [the native storage launcher](../../scripts/run-native-storage-components.ps1) with a new external `RunRoot`, `ApkPath`, `TestApkPath` and `OriginalApkPath`. The original APK must match the installed binary before preparation; Android shares package code across users, so removing the temporary user alone is insufficient restoration.

[The phase plan](../../config/native-storage-components.json) defines the ordered case inventory. Each phase records its actual inputs, expected and observed values; the receipt verifier rejects omissions, foreign phases and contradictory verdicts.

- Components have no screenshots.
- The source-validation APK and native results remain separate from published release qualification, display acceptance and checkpoint latency.

## Whist Lab E2E

| Runner | Mechanism |
|---|---|
| [Sanity responsive](../../scripts/run-whist-responsive-sanity.ps1) | Check display on each profile; game flow is optional and only runs on the first profile. |
| [Signed APK sanity](../../release/README.md) | Essential platform transitions, including a manual hand and an AutoGame hand when that flow is selected. |

Use an existing legal checkpoint to reach closing scores or final standings. Keep rules, scoring and recovery matrices in offline units and components. Previously recorded full matches can be audited offline with their original provenance.

On Windows, give the launcher a `RunRoot` in the external evidence directory of Whist. It contains the work files and temporary files, test APKs, installation receipts and profile or match exports. Versioned fixtures are part of the test inputs.

[Responsive display contract](reporting/ATF_Display.md) defines the profile boundaries and execution configuration.

Product E2Es selects the displayed items semantically, checks after
action the transition observed and keeps the capture of the same state. An ADB tap
successfully alone does not certify acceptance of the move. Test result, acceptance
the visual and objective of the match remain distinct verdicts.

## Profile, history, leaderboards and series

[Dedicated scenario](../../atf-test-android/src/test/java/atf/android/e2e/records/WhistRecordsE2eTest.java) separates data preparation from Android actions. The menu configures the name and series; the cards actually played on the interface trigger the closure of the hand or the game. Expected streak points and the last trick shall be calculated prior to the action.

| Declared precondition | Verified interaction |
|---|---|
| Isolated local profile | Opening dialogue, saving through Android control and name displayed after re-launch. The record scenario shall maintain the native reset and the names of the opponents. |
| Component profile | Delayed cancellation and callback, name incompatible with table, rejected writing, retest, reset and reload from simulated storage. [The check](../../whist-lab-app/app/src/test/java/ro/whistlab/app/profile/PlayerProfileEditComponentTest.java) |
| Unicode component input | Typing and pasting of 10 and 11 non-BMP letters, text selected and NFC form. The mock reproduces Android ranges; APK sample checks focus and selection in system keyboard. [The check](../../whist-lab-app/app/src/test/java/ro/whistlab/app/profile/PlayerNameInputComponentTest.java) |
| Full history prepared by JVM engine | First and last row, all columns, bids and scores, scrolling in RO/EN. |
| Prepared turn at every seat | Full label above the correct player, bidding and game, increased text and inactive human controls as AI bid. |
| Streak counters at the limit of the five hands | Selection ± 5 / ± 10 on the menu, closing by cards played in Android and re-launching without repeated payment. |
| Match prepared to the last human card | Interface closure, recalculation Top 20 with human and AI, Top 10/20 and isolation between configurations. |

Data prepared by diagnostic fixtures or replicas are excluded from the user's ranking. Verification of controls, observation of the entire cell and restoration of files have distinct criteria:

| Control | Mechanism |
|---|---|
| Initial data | Archiving before isolation; the hash of each restored file is faced before reopening the application. |
| Parameters | `whist.records.runRoot` identifies the installation and reservation metadata; `atf.android.artifacts` delimits the output. |
| Preconditions | [Components of fixtures](../../atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java) is run without device. |
| Readability | Distinct JUnit case for tables, selectable without repeating names and series; the fully observed cell becomes a scrolling landmark. A clipped node does not confirm legibility. |
| Reservation | [Session contract](../../atf-test-android/src/test/java/atf/android/e2e/records/RecordsRunContract.java) checks the owner before each transport order. |
| APK | `setup-install.json` keeps `installedPath`, observed `installedApkSha256` hash and requested `requestedApkSha256` hash; lack or inconsistency stops context before Android commands. |
| Comparison | The whole JSON has a compact canon print; each position of the ranking has a separate comparison and complete diagnostic data. |

These scenarios do not qualify for an entire game played through the interface and neither does the recovery of corrupt files.

The `historyPresentationAcrossDeclaredPortraitProfiles` selection brings together the table, active actions and history in one stage, on the profiles of `atf.android.sanity.profiles`. It requires the identified installation, private archive and reservation of `whist.records.runRoot`; numerical hand formatting, separators and header alignment are confronted with the native observation.

- **Captures:** phases use explicit names for profile and text scale. Repeats of the same profile have separate directories, keeping the original images of each checkpoint.
- **Diagnosis:** calculation of AI bids and advance of AI cards stop separately, only in a debug APK. The frozen state checks the display and the actor; quality and speed of the decision have separate acceptance.

## History legend sanity check

The `WhistRecordsE2eTest#historyLegendWrapsWithinTheDialogAndStaysFixedWhileColumnsScroll` selection checks the fixed legend in RO/EN at text scales 1.0 and 1.5 on the compact profile, plus reproduction of EN at 1,3 on the high profile. Use the same precondition of 24 hands played by the JVM engine on an identified APK.

[LegendProfiles](../../atf-test-android/src/test/java/atf/android/e2e/records/legend/LegendProfiles.java) holds the typed plan.

- **Selection:** property `whist.history.legend.cases` may restrict running, e.g. `720x1280@360:1.5:RO`.
- **Format:** `WIDTHxHEIGHT@DPI:SCALE:EN|RO`, separated by comma; maximum eight unique cases, scales 1,0–1,5.
- **Refuses:** invalid configuration is rejected prior to the construction of Android context.

- Each navigation or scroll has fresh observation; the report retains the original actions, comparisons and PNG.
- The oracle checks the legend's property outside the columns, the line wrapping and the frame stability after scrolling. The actual movement of columns shall be observed in text 1,5.
- The full register remains unchanged. The PNG review confirms the division and end of the explanation; the test does not require a full match played through the UI.
- The validation of the plan, the duplicates, limits and interpretation of XML qualify for components. The restricted sanity check keeps the native font, the actual scrolling and the PNG; they are not replaced by simulated rendering.
- Restoration distinguishes the lack of setting `font_scale` of a numerical value: absence required `settings delete`and the existing value is kept exactly. [Model restoration](../../atf-test-android/src/main/java/atf/android/evidence/FontScaleRestoration.java) refuse unknown values; literal text `null` it is not written as a numerical scale.

## Retention of results

For a live test, identify the device, check the exclusive availability of
emulator and use the dedicated runner. No test disabled or skipped
is the acceptance of the UI. Raw runs and captures shall be kept in the external directory
configured; [release package](../../release/README.md) retain in project
only relevant evidence, grouped by the delivered version.

If the renderer or fallback fails to comply with the common contract, record
problem by [Reporting feedback](../feedback/README.md). Here I stay
the game-specific expectations and consumer verification.
