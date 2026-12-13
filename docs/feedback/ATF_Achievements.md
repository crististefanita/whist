# Whist Achievements - criteria remaining

## Overview

Whist 0.30.0 closes ACH-01 on Android API 28. Human calibration remains open under P2.

## Native evidence

| Observation | Result |
| --- | --- |
| EN objective selection and scroll | Same objective after recreation. Row y830 → y830. |
| RO objective selection and scroll | Same objective after recreation. Row y797 → y797. |
| Settled score and pending notice | The same notice reappeared after recreation. |
| Acknowledgement and recreation | The same hand returned with an empty notification queue and retained progress. |

[Signed APK evidence](https://github.com/crististefanita/whist/blob/7abc74d8dc66aac7c2a7dfeb9f27243abc9ebaaf/release/0.30.0/reports/diagnostics/controlled-android/index.json) · [Navigation and persistence](../game/ATF_Achievements.md#activity-owned-navigation)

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
