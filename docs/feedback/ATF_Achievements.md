# Realizări Whist — criterii rămase

## Pe scurt

Validarea YAML la build și compatibilitatea progresului sunt documentate în [contractul realizărilor](../game/ATF_Achievements.md). Componenta stării comune verifică acum selecția stabilă și poziția listei după reconstruirea cataloagelor localizate. Lucrările P1 rămase sunt recrearea nativă pe APK și reluarea notificărilor, urmate de calibrarea cu jucători umani.

## P1 · Restaurarea stării ecranului comun pe Android

[Contractul snapshot-ului de navigare](../game/ATF_Achievements.md#activity-owned-navigation) separă starea listei/selecției deținută de activitate de progresul persistent. Componentele Gradle acoperă limitele snapshot-ului, rezolvarea cheii stabile în rânduri RO/EN reconstruite și eliminarea cheilor expirate; componenta Bundle controlată verifică proprietarul. Aceste verificări nu certifică poziționarea nativă a listei, glifele traduse sau recrearea platformei.

- Pe un APK identificat în RO/EN, selectează un obiectiv, derulează până la un rând, recreează activitatea și verifică aceeași poziție și selecție, inclusiv după schimbarea limbii. Păstrează aceasta drept poartă de acceptanță nativă; nu duplica în E2E matricea de limite și chei independente de limbă.
- Componentele acoperă păstrarea cozii la închidere, reapariția notificării neconfirmate și refuzul unei confirmări depășite. Pe APK, recreează activitatea înainte și după confirmare și confruntă fiecare apariție cu starea cozii și progresul salvat. [Componentele notificării](../../whist-lab-app/app/src/test/java/ro/whistlab/app/achievements/WhistAchievementNoticeCoordinatorComponentTest.java)
- Activitatea redeschide scorul doar pentru aceeași partidă și aceeași mână încheiată. Componenta verifică partida veche, mâna veche și scorul absent. Proba APK observă în continuare notificarea înainte și după confirmare. [Controlul navigării](../../whist-lab-app/app/src/test/java/ro/whistlab/app/navigation/AppNavigationComponentTest.java)
- Pe API 28, detaliul EN s-a redeschis pentru același obiectiv după recreare. Rândul a trecut de la y=563 la y=613 după revenirea la mărimea inițială a textului. Ecranul salvează acum decalajul primului rând vizibil. Repetați proba de poziționare pe APK-ul reconstruit. [Componenta de derulare](../../whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/achievements/AchievementScreenRowsTest.java)
- Folosește checkpoint-urile existente pentru catalog și detaliu. Extinde proba cu recrearea activității în ambele limbi și verifică revenirea la același obiectiv, la aceeași poziție și cu etichetele vizibile corecte.

[Adaptorul Android](../../whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/presentation/WhistAchievementsScreen.java) · [Ecranul comun](../../whist-lab-app/atf-card-table-ui/README.md#realizări) · [Acceptanța Android](../../atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java)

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
