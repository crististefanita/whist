# Android infrastructure tools

## Overview

Tools belong to Android infrastructure. PowerShell module checks ADB transport, and Python tools consume explicitly captured data. The player checks the rules; the teaching links the results descriptor and keeps external pointers on purpose.

## Responsibilities

| Source | Contract |
|---|---|
| [AndroidDeviceSetup.psm1](AndroidDeviceSetup.psm1) | Running ADB commands, connecting the transport and observing the boot, API and actual display. [Preflight Android](../../docs/testing/execution/ATF_QualificationExecution.md#preflight-android) |
| [whist_ui_replay.py](whist_ui_replay.py) | Projections of public observation and independent verification of rules and score. |
| [whist_ui_handoff.py](whist_ui_handoff.py) | The overflow republishment, the integrity of the descriptor and acceptance on purpose. |
| [test_whist_ui_handoff.py](test_whist_ui_handoff.py) | Refusing corruption and keeping acceptance to failures or old republics. |

<a id="whist-native-distribution"></a>

## Whist native distribution probe

[DownloadManager probe](whist-download-manager/DownloadManagerProof.java) · [Probe manifest](whist-download-manager/AndroidManifest.xml) · [Launcher](../../scripts/run-whist-native-distribution.ps1)

- On Windows, use PowerShell 7, a JDK, Android SDK Platform 36 and Build Tools 36.0.0. The build reuses the SDK files in place.
- Choose a fresh result directory outside the checkout and the shared lease path for the intended Android API 28 device.
- `Prepare` binds the current [published release](../../artifacts/README.md) to the helper sources and builds the disposable probe.
- `Run` starts and unlocks the owned user in the background before installing the helper. The original user stays in the foreground. The helper opens completed downloads through DownloadManager and verifies each closed copy in its private cache.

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

### Controlled refusals

- The [control matrix](whist-download-manager/ControlledDownloadMatrix.java) serves responses over loopback on the leased device. It records request admission before timing the fixture response.
- `Prepare` verifies the exact published APK supplied to `-FixtureApk`. Use a fresh run directory for the matrix.

```powershell
$matrix = $probe.Clone()
$matrix.RunRoot = $matrixRunRoot
./scripts/run-whist-native-distribution.ps1 -Phase Prepare -ControlledRejections -FixtureApk $publishedApk @matrix
./scripts/run-whist-native-distribution.ps1 -Phase Run -ControlledRejections @matrix `
    -Serial $serial -AdbServerSocket $adbServerSocket -LeasePath $leasePath
```

### Extent audit

Publish `downloadmanager-extent.html` from the external run directory. For the matrix, pass `$matrixRunRoot`.
The report retains the original device outcome and receipt digest.

```powershell
./atf-test-android/tools/whist-download-manager/Publish-NativeDistributionExtent.ps1 `
    -RunRoot $runRoot -JavaHome $javaHome -MavenCache $mavenCache
```

Keep `prepare.json`, the observed device receipt, `device-cleanup.json` and `device-lease-release.json` from the external run.
[Transfer contract and evidence](../../docs/platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence)

## Verification

| Surface | Profit test | Limit |
|---|---|---|
| Transport PowerShell | Parsing the module and, separately, connecting by `Connect-AtfAndroidDevice`. | Parsing does not exercise the timeout, process errors or device availability. |
| Replay and handoff | [Contracts Python](test_whist_ui_handoff.py), with directories and records controlled. | Check the captured data and republish without new Android interactions. |
| Client Java ADB | [AdbClientContractTest](../src/test/java/atf/android/AdbClientContractTest.java), with a controlled executor. | Qualify that client; PowerShell module has separate implementation. |

From the root of the project, with a real available Python 3 interpreter:

```powershell
python -m unittest discover -s atf-test-android/tools -p test_whist_ui_handoff.py
```

Python imports resolve between files of the same directory. Results and pointers remain external; republishing preserves original execution identity.

The ADB connection can change the transport; it runs within the Android workflow that owns device reservation and configuration. [Qualification of launchers](../../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) keeps the conditions of the prior check and diagnosis separate from the Python samples.

[Result handoff](../../docs/testing/reporting/ATF_Handoff.md) · [Publication audit](../../docs/testing/reporting/ATF_Audit.md) · [Module Android](../README.md)
