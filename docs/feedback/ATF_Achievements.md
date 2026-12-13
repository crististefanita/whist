# Realizări Whist — criterii rămase

## Pe scurt

Whist 0.30.0 închide ACH-01 pe Android API 28. Calibrarea cu jucători rămâne deschisă la P2.

## Dovezi native

| Observație | Rezultat |
| --- | --- |
| Selecție și derulare EN | Același obiectiv după recreare. Rândul y830 → y830. |
| Selecție și derulare RO | Același obiectiv după recreare. Rândul y797 → y797. |
| Scor salvat și notificare în așteptare | Aceeași notificare a reapărut după recreare. |
| Confirmare și recreare | Aceeași mână a revenit cu coada de notificări goală și progresul păstrat. |

[Dovezile APK-ului semnat](https://github.com/crististefanita/whist/blob/7abc74d8dc66aac7c2a7dfeb9f27243abc9ebaaf/release/0.30.0/reports/diagnostics/controlled-android/index.json) · [Navigare și persistență](../game/ATF_Achievements.md#activity-owned-navigation)

<details>
<summary><strong>Controale de test pentru restaurarea scorului</strong></summary>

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

## P2 · Calibrarea ordinii cu jucători umani

Simularea offline măsoară ocaziile și ratele pentru politicile declarate, nu cât de naturală este ordinea pentru jucătorii umani. Păstrează separat observarea umană de calibrarea AI și schimbă pragurile numai după un semnal repetat.

- Folosește protocoale RO/EN și criterii uniforme pentru înțelegerea descrierilor, dificultate și progres.
- Nu amesteca rezultate umane, date de dezvoltare și holdout-ul simulării.
- Orice schimbare de prag sau eligibilitate păstrează ID-urile și trece printr-o probă de compatibilitate a progresului salvat.

**Surse:** [modelul și protocolul de calibrare](../game/ATF_Achievements.md#verificare), [suita offline](../../whist-lab-app/app/src/test/java/ro/whistlab/app/achievements/WhistAchievementOfflineCalibrationTest.java).
