# Whist Achievements - criteria remaining

## Overview

YAML validation at build time and progress compatibility are documented in the [achievement contract](../game/ATF_Achievements.md). The common snapshot component now verifies stable selection and list position across reconstructed localized catalogs. The remaining P1 work is native APK recreation and notification resumption, followed by calibration with human players.

## P1 · Restoration of the status of the common screen on Android

The [navigation snapshot contract](../game/ATF_Achievements.md#activity-owned-navigation) separates activity-owned list/selection state from durable progress. Gradle components cover snapshot bounds, stable-key resolution against rebuilt RO/EN rows, and stale-key clearing; the controlled Bundle component covers owner composition. These checks do not certify native list placement, translated glyphs or platform recreation.

- On an identified APK in RO/EN, select an objective, scroll to a row, recreate the activity and verify the same position and selection, including a language change. Keep this as the native acceptance gate; do not duplicate the locale-independent key and bounds matrix in E2E.
- The components shall cover the retention of the tail upon closure, the reappearance of unconfirmed notification and the refusal of an outdated confirmation. On APK, recreate activity before and after confirmation and face each appearance with tail status and saved progress. [Components of notification](../../whist-lab-app/app/src/test/java/ro/whistlab/app/achievements/WhistAchievementNoticeCoordinatorComponentTest.java)
- The score route now reopens only for the same saved match and settled hand. The component checks stale match, stale hand and absent score. The APK check still observes the notification before and after acknowledgement. [Navigation control](../../whist-lab-app/app/src/test/java/ro/whistlab/app/navigation/AppNavigationComponentTest.java)
- On API 28, the EN detail reopened for the same objective after recreation. Its catalog row shifted from y=563 to y=613 when the original font scale returned. The screen now saves the first visible row's offset. Repeat native placement on the rebuilt APK. [Viewport component](../../whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/achievements/AchievementScreenRowsTest.java)
- Use existing checkpoints for catalogue and detail. Extend the sample with the recreation of activity in both languages and check for the return to the same objective, the same position and with the correct visible labels.

[Android adapter](../../whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/presentation/WhistAchievementsScreen.java) · [Shared screen](../../whist-lab-app/atf-card-table-ui/README.md#achievements) · [Acceptance of Android](../../atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java)

<details>
<summary><strong>Test change controls for score restoration</strong></summary>

```yaml
testChanges:
  - id: ACH01-VIEWPORT-OFFSET-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Reproduce loss of the partly visible achievement row offset at activity recreation.
    proof: 'gradlew.bat --offline :card-table-android:testDebugUnitTest --tests ro.cardtable.ui.achievements.AchievementScreenRowsTest'
    paths:
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/achievements/AchievementScreenRowsTest.java
  - id: ACH01-VIEWPORT-OFFSET-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Reproduce loss of the partly visible achievement row offset at activity recreation.
    proof: 'gradlew.bat --offline :card-table-android:testDebugUnitTest --tests ro.cardtable.ui.achievements.AchievementScreenRowsTest'
    paths:
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/achievements/AchievementScreenRowsTest.java
  - id: ACH01-SETTLED-HAND-EN
    status: ACTIVE
    base: 33d9470f94750e000a97b0805f4a85ac9db24623
    expires: 2027-01-12
    reason: Bind activity recreation to the original scored match and hand.
    proof: 'gradlew.bat :app:testDebugCommandsComponents --tests ro.whistlab.app.navigation.AppNavigationComponentTest.activityRecreationReopensOnlyTheSameSettledHand'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/navigation/AppNavigationComponentTest.java
      - config/atf-component-reader-seals.json
  - id: ACH01-SETTLED-HAND-RO
    status: ACTIVE
    base: d85c7437d3fbcd1b2662fb029bc524a33d55dfd0
    expires: 2027-01-12
    reason: Bind activity recreation to the original scored match and hand.
    proof: 'gradlew.bat :app:testDebugCommandsComponents --tests ro.whistlab.app.navigation.AppNavigationComponentTest.activityRecreationReopensOnlyTheSameSettledHand'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/navigation/AppNavigationComponentTest.java
      - config/atf-component-reader-seals.json
```

</details>

## P2 · Calibration of Order with Human Players

Offline simulation measures opportunities and rates for declared policies, not how natural the order feels to human players. Keep human observation separate from AI calibration and change thresholds only after a repeated signal.

- Uses RO/EN protocols and uniform criteria for understanding descriptions, difficulty and progress.
- Do not mix human results, development data and simulation holdout.
- Any change of threshold or eligibility keeps the IDs and passes through a proof of compatibility of the saved progress.

**Sources** · [Calibration model and protocol](../game/ATF_Achievements.md#verification) · [Offline suite](../../whist-lab-app/app/src/test/java/ro/whistlab/app/achievements/WhistAchievementOfflineCalibrationTest.java).
