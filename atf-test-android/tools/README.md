# Uneltele infrastructurii Android

## Pe scurt

Uneltele aparțin infrastructurii Android. Modulul PowerShell verifică transportul ADB, iar uneltele Python consumă date capturate explicit. Replay-ul verifică regulile; predarea leagă descriptorul de rezultate și menține pointerele externe pe scop.

## Responsabilități

| Sursă | Contract |
|---|---|
| [AndroidDeviceSetup.psm1](AndroidDeviceSetup.psm1) | Rularea comenzilor ADB, conectarea transportului și observarea boot-ului, API-ului și afișajului efectiv. [Preflight Android](../../docs/testing/execution/ATF_QualificationExecution.md#preflight-android) |
| [whist_ui_replay.py](whist_ui_replay.py) | Proiecția observației publice și verificarea independentă a regulilor și scorului. |
| [whist_ui_handoff.py](whist_ui_handoff.py) | Republicarea offline, integritatea descriptorului și acceptarea pe scop. |
| [test_whist_ui_handoff.py](test_whist_ui_handoff.py) | Refuzul coruperii și păstrarea acceptanței la eșecuri ori republicări vechi. |

<a id="whist-native-distribution"></a>

## Proba de distribuție nativă Whist

[Proba DownloadManager](whist-download-manager/DownloadManagerProof.java) · [Manifestul probei](whist-download-manager/AndroidManifest.xml) · [Lansatorul](../../scripts/run-whist-native-distribution.ps1)

- Pe Windows, folosiți PowerShell 7, un JDK, Android SDK Platform 36 și Build Tools 36.0.0. Compilarea folosește fișierele SDK direct din instalare.
- Alegeți un director nou de rezultate în afara checkout-ului și calea rezervării comune pentru dispozitivul Android API 28.
- `Prepare` leagă [versiunea publicată](../../artifacts/README.md) de sursele probei și construiește pachetul temporar. `Run` instalează proba într-un utilizator dedicat și verifică APK-ul și fișierul SHA-256 primite prin DownloadManager.

```powershell
$probe = @{
    RunRoot    = $runRoot
    JavaHome   = $javaHome
    AndroidSdk = $androidSdk
}
./scripts/run-whist-native-distribution.ps1 -Phase Prepare @probe
./scripts/run-whist-native-distribution.ps1 -Phase Run @probe `
    -Serial $serial -AdbServerSocket $adbServerSocket -LeasePath $leasePath
```

Păstrați `prepare.json`, `device-transfer.json`, `device-cleanup.json` și `device-lease-release.json` din rularea externă. [Contractul și dovezile transferului](../../docs/platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence)

## Verificare

| Suprafață | Probă potrivită | Limită |
|---|---|---|
| Transport PowerShell | Parsarea modulului și, separat, conectarea prin `Connect-AtfAndroidDevice`. | Parsarea nu exercită timeout-ul, erorile procesului sau disponibilitatea dispozitivului. |
| Replay și predare | [Contractele Python](test_whist_ui_handoff.py), cu directoare și înregistrări controlate. | Verifică datele capturate și republicarea, fără interacțiuni Android noi. |
| Clientul Java ADB | [AdbClientContractTest](../src/test/java/atf/android/AdbClientContractTest.java), cu executor controlat. | Califică acel client; modulul PowerShell are implementare distinctă. |

Din rădăcina proiectului, cu un interpretor Python 3 real disponibil:

```powershell
python -m unittest discover -s atf-test-android/tools -p test_whist_ui_handoff.py
```

Importurile Python se rezolvă între fișierele aceluiași director. Rezultatele și pointerele sunt externe proiectului; o republicare păstrează identitatea execuției originale.

Conectarea ADB poate schimba transportul; se execută în fluxul Android care deține rezervarea și configurația. [Calificarea lansatoarelor](../../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) păstrează condițiile verificării prealabile și ale diagnosticului, separat de probele Python.

[Predarea rezultatelor](../../docs/testing/reporting/ATF_Handoff.md) · [Auditul publicării](../../docs/testing/reporting/ATF_Audit.md) · [Modulul Android](../README.md)
