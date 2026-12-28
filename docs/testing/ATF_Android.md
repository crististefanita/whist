# Testing Whist Lab on Android

## Overview

The JVM verifies the game rules and controlled state transitions. Native checks exercise the installed `ro.whistlab.app` on an identified Android device and observe the resulting state.

## Test areas

| Surface | Owner | Evidence |
|---|---|---|
| Engine and AI | `whist-lab-app/game-core` and `ai-lab` | Rules, bids, tricks, scores, persistence and repeatable strategy evaluations. |
| Android adapter | `atf-test-android` | ADB commands, device ownership, capture and restoration. |
| Installed application | The selected Android scenario | Visible controls, observed transitions, independent comparisons and the recorded device profile. |

[Test Kit](../../lib/README.TestKit.md#purpose-and-integration) owns the shared primitives and their controlled checks. Android-adapter concurrency is qualified by the consumer running the adapter.

The consumer qualification exercised two overlapping ADB flows with distinct serials and output roots. Cases used an explicit positive timeout in both editions. [Adapter concurrency qualification](../../artifacts/qualification/android-adapter-concurrency/README.md)

## Preparation and containment

```mermaid
flowchart LR
    CONFIG["Scenario and device route"] -->|preflight| LEASE["Exclusive lease"]
    APK["Requested APK and SHA-256"] -->|bind| INSTALL["Verified installation"]
    LEASE -->|admit| INSTALL
    INSTALL -->|run| ACTION["Action on a visible control"]
    ACTION -->|observe| TRACE["State, timing and capture"]
    EXPECTED["Independent expectation"] -->|compare| TRACE
    ACTION -->|finish| CLEANUP["Restore and release"]
```

<details>
<summary><strong>Legend — when a flow can establish acceptance</strong></summary>

- The preflight identifies the ADB route, device and scenario. Installation evidence ties the action path to the exact APK.
- The oracle compares the expected and observed state. Transport success establishes only that ADB accepted the command.
- Restore the owned changes and verify cleanup before releasing the device.
- When a signed scenario is interrupted at startup, retain the original hierarchy and identify the foreground window before assigning the failure. [Disposable-user recovery](execution/ATF_QualificationExecution.md#disposable-user-recovery)

</details>

## Offline checks

- [Component collections](execution/ATF_Collections.md) own JVM controls and preconditions.
- [Device-free adapter checks](../../atf-test-android/README.md#verification-without-device) cover Android infrastructure contracts.
- [AI validation](../../scripts/run-whist-ai-validation.ps1) runs offline policy experiments. The optional Android check observes the menu and resume transition, with its own verdict.

## Storage recovery

```mermaid
flowchart LR
    JVM["JVM input contracts"] -->|provide| CASES["Ordered storage cases"]
    HOST["Lease and verified original APK"] -->|prepare| USER["Disposable Android user"]
    USER -->|run| NATIVE["Real Android stores"]
    CASES -->|select| NATIVE
    NATIVE -->|record| RECEIPT["Phase receipt"]
    NATIVE -->|restore| ORIGINAL["Original binary and device state"]
```

<details>
<summary><strong>Legend — storage cases and restoration</strong></summary>

- The JVM separates an absent checkpoint from invalid JSON, a wrong preference type or unreadable XML. The app preserves corrupt bytes and reports the error in the selected language. Ranking errors also preserve the original file.
- The native runner exercises `SharedPreferences` and `AtomicFile`, including interrupted writes, a fresh process, exact recovery and RO/EN error messages.
- Android shares package code across users. Verify the original installed APK before preparation, then remove the owned user and restore the original APK.
- The phase receipt records inputs, expected values and actual results. The verifier rejects missing or foreign phases and contradictory verdicts.

</details>

| Input | Configuration |
|---|---|
| Instrumentation runner | Build with `-Patf.nativeRunner=ro.whistlab.app.persistence.nativecomponent.StorageRecoveryInstrumentation`. The default runner checks history components. |
| Native launcher | Supply a new external `RunRoot`, `ApkPath`, `TestApkPath` and `OriginalApkPath`. [Launcher](../../scripts/run-native-storage-components.ps1) |
| Phase inventory | Use the checked-in order and case IDs. [Storage phase plan](../../config/native-storage-components.json) |
| Evidence boundary | Native storage components keep data comparisons and phase receipts. Release qualification, rendered display and checkpoint latency have separate evidence. |
| Checkpoint timing | The native probe separates preparation, synchronous commit and total save time on the Android session owner. [Checkpoint timing evidence](../../artifacts/qualification/android-checkpoint-latency/README.md) |
| Native recovery on the signed APK | The four ordered phases verified all 19 cases on Android API 28. They covered interrupted writes, byte-exact recovery across processes and retained damaged data with error messages in both languages. [Storage recovery qualification](../../artifacts/qualification/android-storage-recovery/README.md) |

The [debug replay export](../../whist-lab-app/app/src/debug/java/ro/whistlab/app/fixtures/OriginalMatchReplay.java) writes a pending file beside the observation, then replaces the observation atomically with `Os.rename`. This Android file API is available at minSdk 24.

## Whist Lab E2E

| Runner | Selection |
|---|---|
| [Responsive sanity](../../scripts/run-whist-responsive-sanity.ps1) | Checks display on the selected profiles. The optional game flow runs only on the first profile. |
| [Signed APK sanity](../../artifacts/README.md) | Checks essential app transitions, including a manual hand and an AutoGame hand when selected. |
| [Responsive display contract](reporting/ATF_Display.md) | Defines profile boundaries and configuration for display evidence. |

- Select a legal checkpoint to reach closing scores or final standings. Rules, scoring and recovery matrices stay in offline checks. Audit historical matches with their original provenance.
- Point the Windows launcher at a new external `RunRoot` for install receipts, temporary APKs, profiles and match exports. Keep versioned fixtures with the inputs.
- Select visible controls semantically. Evaluate each state after the action, and capture that same state. Keep test verdict, visual review and match result distinct.
- Measure lease waiting, profile preparation, ADB commands, scenario execution and restoration separately.
- Check the original for each retained Extent capture. Resume flows without admitted evidence for the same APK, snapshot and profile. [Resumption criteria](execution/ATF_QualificationExecution.md#work-profiles-for-resumption)

<a id="focused-android-acceptance"></a>

## Focused Android acceptance

| Observation | Evidence |
|---|---|
| Table actor | Keep the seat hierarchy and screenshot together. The seat description carries the turn marker when the compact layout has no separate badge node. |
| Fixed seats | Compare exact seat rectangles between bidding and play. Record card bounds and the APK, locale, font scale and viewport. |
| AutoGame | Record control state through bidding and play, a stable checkpoint during a pause, the first move on resume, the score and the return to manual bidding. [Native lifecycle qualification](../../artifacts/qualification/android-autogame-lifecycle/README.md) |
| Unicode names | Record native input and paste, selection, the tenth code point, rejection of the eleventh and the name after restarting the activity. |
| Trick collection at 3–6 seats | The signed debug APK was checked at each seat count for card bounds, clipping, restoration after cancellation and normal collection before the final score. [Native collection qualification](../../artifacts/qualification/android-collection-seat-matrix/README.md) |

A check covers its recorded profile, locale and seat count. Keep the failed attempt and retry only its unresolved observation.

[Android feedback](../feedback/ATF_Platform.md#android-native-qualification) · [Shared UI feedback](../feedback/ATF_Platform.md#shared-card-interface) · [Release evidence](../../artifacts/README.md)

## Profile, history, leaderboards and series

The [records scenario](../../atf-test-android/src/test/java/atf/android/e2e/records/WhistRecordsE2eTest.java) calculates expectations before applying the Android action.

| Starting state | Comparison |
|---|---|
| Isolated player profile | Save the name through the dialog and verify it after relaunch. Check the reset and opponent names in the records scenario. |
| Simulated profile storage | Verify cancellation, delayed callbacks, a name conflict, rejected writes, retry, reset and reload. [Profile component](../../whist-lab-app/app/src/test/java/ro/whistlab/app/profile/PlayerProfileEditComponentTest.java) |
| Unicode input | Exercise typing and pasting ten and eleven non-BMP characters, selection and NFC in the input component. Native observation covers focus and system keyboard selection. [Input component](../../whist-lab-app/app/src/test/java/ro/whistlab/app/profile/PlayerNameInputComponentTest.java) |
| History or seat prepared by the engine | Compare first and last rows, full cells, bids, totals, seat labels, enlarged text and disabled human controls while the AI bids. |
| Streak or final human card prepared | Select ±5 or ±10, close by playing cards in Android and verify that relaunch preserves the recorded score. Check Top 20 entries for the human and AI players, Top 10/20 limits and configuration isolation. |

<details>
<summary><strong>Legend — evidence ownership in the records scenario</strong></summary>

- `whist.records.runRoot` binds installation and lease metadata. `atf.android.artifacts` identifies the result directory. [Fixture components](../../atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java)
- `setup-install.json` binds `installedPath`, `installedApkSha256` and `requestedApkSha256`. The [session contract](../../atf-test-android/src/test/java/atf/android/e2e/records/RecordsRunContract.java) validates ownership before each transport command.
- Compare the restored files by hash before reopening the app. Diagnostic fixture entries stay outside the user's ranking.
- Judge the entire observed cell and each leaderboard position. The JSON snapshot has a canonical fingerprint. Corrupt-file recovery and full-match replay have their own checks.

</details>

- `historyPresentationAcrossDeclaredPortraitProfiles` binds play, active actions and history in one trace on `atf.android.sanity.profiles`. Compare hand number formatting, separators and header alignment. Freeze AI bidding and card advancement separately on the debug build when diagnosing the display.
- Name captures by profile and text scale. Preserve separate capture directories for repeat observations.

## History legend sanity check

| Control | Contract |
|---|---|
| Default plan | `historyLegendWrapsWithinTheDialogAndStaysFixedWhileColumnsScroll` uses a 24-hand engine fixture and an identified APK. It checks RO/EN at 1.0 and 1.5 on the compact profile, and EN at 1.3 on the high profile. [Typed profiles](../../atf-test-android/src/test/java/atf/android/e2e/records/legend/LegendProfiles.java) |
| Override | `whist.history.legend.cases` accepts up to eight unique comma-separated cases in `WIDTHxHEIGHT@DPI:SCALE:EN\|RO` form, with scales 1.0–1.5. Reject invalid plans before Android context creation. |
| Native oracle | Observe wrapping, the fixed legend frame, movement of columns at text scale 1.5 and unchanged history. Retain the action, comparison and PNG for each scroll or navigation. |
| Offline boundary | Components cover plan validation and XML interpretation. Rendered fonts, scrolling and the PNG belong to native observation. |

Restore the prior `font_scale` value exactly. Use `settings delete` when the setting was absent. [Restoration model](../../atf-test-android/src/main/java/atf/android/evidence/FontScaleRestoration.java)

## Retention of results

- Use the device serial, exclusive lease and dedicated runner for native work. Only an executed, passing check qualifies the selected behavior.
- Start at the current version in the [release catalog](../../artifacts/README.md). Open its Android E2E index and read the flow, APK hash, API, display profile and execution receipt together.
- Store raw runs externally and retain only the selected evidence in the dossier. Report shared rendering issues in [reporting feedback](../feedback/README.md).
