#requires -Version 7.0
param(
    [Parameter(Mandatory)][ValidateSet('Prepare','Run')][string]$Phase,
    [Parameter(Mandatory)][string]$RunRoot,
    [Parameter(Mandatory)][string]$JavaHome,
    [Parameter(Mandatory)][string]$AndroidSdk,
    [string]$BuildToolsVersion = '36.0.0',
    [string]$Serial,
    [string]$AdbServerSocket,
    [string]$LeasePath,
    [string]$ExpectedDisplayProfile = '1080x1920@440',
    [switch]$ControlledRejections,
    [string]$FixtureApk
)

$ErrorActionPreference = 'Stop'
$project = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$run = [IO.Path]::GetFullPath($RunRoot)
$rootPrefix = $project.TrimEnd('\','/') + [IO.Path]::DirectorySeparatorChar
if ($run.Equals($project,[StringComparison]::OrdinalIgnoreCase) -or $run.StartsWith($rootPrefix,[StringComparison]::OrdinalIgnoreCase)) {
    throw 'The distribution run must be outside the checkout.'
}
. (Join-Path $PSScriptRoot 'AtfAndroidUserOwnership.ps1')
Assert-AtfUserOwnershipPath $run
$sources = Join-Path $project 'atf-test-android/tools/whist-download-manager'
$manifestName = if ($ControlledRejections) { 'FixtureAndroidManifest.xml' } else { 'AndroidManifest.xml' }
$manifestSource = Join-Path $sources $manifestName
$javaSource = Join-Path $sources 'DownloadManagerProof.java'
$fixtureSource = Join-Path $sources 'ControlledDownloadMatrix.java'
$fixtureResources = Join-Path $sources 'fixture-res'
$mode = if ($ControlledRejections) { 'CONTROLLED_REJECTIONS' } else { 'PUBLISHED_TRANSFER' }
if ($FixtureApk -and (!$ControlledRejections -or $Phase -cne 'Prepare')) {
    throw 'FixtureApk is only accepted by Prepare with ControlledRejections.'
}
$probe = 'ro.atf.whist.downloadproof'
$helper = Join-Path $run 'whist-download-proof.apk'
$java = Join-Path $JavaHome 'bin/java.exe'
$sdkTools = Join-Path $AndroidSdk "build-tools/$BuildToolsVersion"

function Read-Json([string]$Path) { Get-Content -Raw -LiteralPath $Path | ConvertFrom-Json }
function Get-Sha([string]$Path) { (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant() }
function Save-Proof([string]$Name,[object]$Value) {
    $path = Join-Path $run $Name
    $stream = [IO.File]::Open($path,[IO.FileMode]::CreateNew)
    try { $bytes=[Text.Encoding]::UTF8.GetBytes(($Value | ConvertTo-Json -Depth 20) + "`n"); $stream.Write($bytes) }
    finally { $stream.Dispose() }
}
function Invoke-Tool([string]$Tool,[string[]]$Arguments,[string]$LogName) {
    $output = & $Tool @Arguments 2>&1
    $exitCode = $LASTEXITCODE
    $output | Set-Content -LiteralPath (Join-Path $run $LogName) -Encoding utf8NoBOM
    if ($exitCode -ne 0) { throw "Tool failed with exit $exitCode. See $LogName." }
}

$indexFile = Join-Path $project 'artifacts/index.json'
$version = (Read-Json $indexFile).currentVersion
if ($version -cnotmatch '^\d+\.\d+\.\d+$') { throw 'Expected a versioned Whist APK.' }
$releaseFolder = Join-Path $project "artifacts/$version"
$releaseFile = Join-Path $releaseFolder 'release-validation.json'
$receiptFile = Join-Path $releaseFolder 'reports/distribution-verification.json'
$releaseData = Read-Json $releaseFile
$release = $releaseData.release
$receipt = Read-Json $receiptFile
$assetName = "WhistLab-$version.apk"
$url = "https://github.com/crististefanita/whist/releases/download/v$version/$assetName"
$pinFile = Join-Path $project 'release-tools/.atf-signing/whist-android-test.fingerprint'
$pin = (Get-Content -Raw -LiteralPath $pinFile).Trim()
if ($releaseData.publication.state -cne 'PUBLISHED' -or $releaseData.publication.targetUrl -cne $url -or
    $release.applicationId -cne 'ro.whistlab.app' -or $release.versionName -cne $version -or $release.apkName -cne $assetName -or
    $release.certificateSha256 -cne $pin -or $pin -cnotmatch '^[a-f0-9]{64}$' -or $release.apkSha256 -cnotmatch '^[a-f0-9]{64}$' -or
    $receipt.status -cne 'PASS' -or $receipt.authenticatedDownload.url -cne $url -or $receipt.authenticatedDownload.bytes -ne $release.apkBytes -or
    $receipt.authenticatedDownload.sha256 -cne $release.apkSha256 -or $receipt.checksumAsset.url -cne "$url.sha256" -or
    $receipt.checksumAsset.sha256 -cnotmatch '^[a-f0-9]{64}$' -or $receipt.checksumAsset.bytes -le 0) { throw 'Published Whist identities disagree.' }
$identity = [ordered]@{
    applicationId=$release.applicationId;versionName=$version;versionCode=$release.versionCode
    apkUrl=$url;apkBytes=$release.apkBytes;apkSha256=$release.apkSha256;certificateSha256=$pin
    checksumUrl="$url.sha256";checksumBytes=$receipt.checksumAsset.bytes;checksumSha256=$receipt.checksumAsset.sha256
}
$inputs = [ordered]@{ index=Get-Sha $indexFile; manifest=Get-Sha $releaseFile; distribution=Get-Sha $receiptFile
    publicPin=Get-Sha $pinFile; xml=Get-Sha $manifestSource; java=Get-Sha $javaSource; launcher=Get-Sha $PSCommandPath }

if ($ControlledRejections) {
    $inputs.fixtureJava = Get-Sha $fixtureSource
    $inputs.fixtureNetwork = Get-Sha (Join-Path $fixtureResources 'xml/loopback_network.xml')
}

if ($Phase -ceq 'Prepare') {
    if ($ControlledRejections -and (!$FixtureApk -or !(Test-Path -LiteralPath $FixtureApk -PathType Leaf) -or
        (Get-Item -LiteralPath $FixtureApk).Length -ne $identity.apkBytes -or (Get-Sha $FixtureApk) -cne $identity.apkSha256)) {
        throw 'Controlled fixtures require the exact verified published APK as input.'
    }
    if (Test-Path -LiteralPath $run) { throw 'Prepare requires a fresh external RunRoot.' }
    $null = New-Item -ItemType Directory -Path "$run/build/classes","$run/build/dex"
    $androidJar = Join-Path $AndroidSdk 'platforms/android-36/android.jar'
    $classes = Join-Path $run 'build/classes'; $dex = Join-Path $run 'build/dex'
    $unsigned = Join-Path $run 'build/unsigned.apk'; $aligned = Join-Path $run 'build/aligned.apk'
    $key = Join-Path $run 'build/probe-only.jks'
    $jar = Join-Path $JavaHome 'bin/jar.exe'
    $aapt = Join-Path $sdkTools 'aapt2.exe'
    $javaSources = @($javaSource)
    if ($ControlledRejections) { $javaSources += $fixtureSource }
    Invoke-Tool (Join-Path $JavaHome 'bin/javac.exe') (@('--release','11','-encoding','UTF-8','-cp',$androidJar,'-d',$classes) + $javaSources) 'javac.log'
    $bytecode = Join-Path $run 'build/helper-classes.jar'
    Invoke-Tool $jar @('cf',$bytecode,'-C',$classes,'.') 'classes-jar.log'
    Invoke-Tool $java @('-cp',(Join-Path $sdkTools 'lib/d8.jar'),'com.android.tools.r8.D8','--min-api','28','--lib',$androidJar,'--output',$dex,$bytecode) 'd8.log'
    $link = @('link','-I',$androidJar,'--manifest',$manifestSource,'-o',$unsigned)
    if ($ControlledRejections) {
        $compiled = Join-Path $run 'build/fixture-res.zip'
        Invoke-Tool $aapt @('compile','--dir',$fixtureResources,'-o',$compiled) 'fixture-aapt.log'
        Invoke-Tool $aapt ($link + @($compiled)) 'aapt.log'
        $archive = [IO.Compression.ZipFile]::Open($unsigned,[IO.Compression.ZipArchiveMode]::Update)
        try {
            $entry = $archive.CreateEntry('assets/fixture/WhistLab.apk').Open()
            try {
                $fixture = [IO.File]::OpenRead((Resolve-Path -LiteralPath $FixtureApk).ProviderPath)
                try { $fixture.CopyTo($entry) } finally { $fixture.Dispose() }
            } finally { $entry.Dispose() }
        } finally { $archive.Dispose() }
    } else {
        Invoke-Tool $aapt $link 'aapt.log'
    }
    Invoke-Tool (Join-Path $JavaHome 'bin/jar.exe') @('uf',$unsigned,'-C',$dex,'classes.dex') 'jar.log'
    Invoke-Tool (Join-Path $sdkTools 'zipalign.exe') @('-p','4',$unsigned,$aligned) 'zipalign.log'
    # This key is generated for the disposable probe and never signs Whist.
    Invoke-Tool (Join-Path $JavaHome 'bin/keytool.exe') @('-genkeypair','-keystore',$key,'-storetype','JKS','-storepass','android',
        '-keypass','android','-alias','disposable-probe','-keyalg','RSA','-keysize','2048','-validity','5','-dname','CN=Whist validation probe') 'keytool.log'
    $apksigner = Join-Path $sdkTools 'lib/apksigner.jar'
    try {
        Invoke-Tool $java @('-jar',$apksigner,'sign','--ks',$key,'--ks-key-alias','disposable-probe','--ks-pass','pass:android',
            '--key-pass','pass:android','--v4-signing-enabled','false','--out',$helper,$aligned) 'probe-sign.log'
    } finally { Remove-Item -LiteralPath $key -ErrorAction SilentlyContinue }
    Invoke-Tool $java @('-jar',$apksigner,'verify','--verbose','--print-certs',$helper) 'probe-signature.log'
    if ($ControlledRejections) {
        $archive = [IO.Compression.ZipFile]::OpenRead($helper)
        try {
            $entry = $archive.GetEntry('assets/fixture/WhistLab.apk')
            if (!$entry -or $entry.Length -ne $identity.apkBytes) { throw 'Embedded fixture APK size or path differs.' }
            $asset = $entry.Open()
            try {
                $sha256 = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($asset)).ToLowerInvariant()
                if ($sha256 -cne $identity.apkSha256) { throw 'Embedded fixture APK digest differs.' }
            } finally { $asset.Dispose() }
        } finally { $archive.Dispose() }
    }
    Save-Proof 'prepare.json' ([ordered]@{status='READY';mode=$mode;identity=$identity;inputSha256=$inputs;helperSha256=Get-Sha $helper})
    return
}

if (!$Serial -or !$AdbServerSocket -or !$LeasePath) { throw 'Run requires an existing explicit serial, ADB server and device lease path.' }
$prepared = Read-Json (Join-Path $run 'prepare.json')
if ($prepared.status -cne 'READY' -or $prepared.mode -cne $mode -or ($prepared.identity | ConvertTo-Json -Compress) -cne ($identity | ConvertTo-Json -Compress) -or
    ($prepared.inputSha256 | ConvertTo-Json -Compress) -cne ($inputs | ConvertTo-Json -Compress) -or $prepared.helperSha256 -cne (Get-Sha $helper)) {
    throw 'Prepared distribution inputs changed.'
}
if (Test-Path -LiteralPath (Join-Path $run 'ownership.json')) { throw 'Run requires a fresh owned-user journal.' }
. (Join-Path $PSScriptRoot 'AtfDeviceLease.ps1')
. (Join-Path $PSScriptRoot 'AtfAndroidUserReadiness.ps1')
Import-Module (Join-Path $project 'atf-test-android/tools/AndroidDeviceSetup.psm1') -Force
$adb = Join-Path $AndroidSdk 'platform-tools/adb.exe'
$lease = New-AtfDeviceLease $LeasePath $Serial 'whist-native-distribution' $run
$journal = Join-Path $run 'ownership.json'
$remoteProbe = "/data/local/tmp/atf-download-proof-$lease.apk"
$pushed = $false
$cleanupPassed = $false
$primaryFailure = $null
$operation = 'device admission'

function Invoke-LeasedDevice([string[]]$Arguments,[int]$Timeout=25) {
    Get-AtfActiveDeviceLease $LeasePath $lease $Serial | Out-Null
    $response = Invoke-AtfAdbCommand -AdbExecutable $adb -Arguments (@('-s',$Serial) + $Arguments) -ServerSocket $AdbServerSocket -TimeoutSeconds $Timeout
    if ($response.ExitCode -ne 0) { throw "Leased device command failed: $($Arguments[0]) ($($response.ExitCode))." }
    $response.Output.Trim()
}
function Device-Shell([string[]]$Arguments,[int]$Timeout=25) { Invoke-LeasedDevice (@('shell') + $Arguments) $Timeout }
function Get-CurrentUser { [int](Device-Shell @('am','get-current-user')) }
function Get-Users { ConvertFrom-AtfAndroidUsers (Device-Shell @('pm','list','users')) }
function Get-PackageInventoryHash([int]$User) {
    $rows = (Device-Shell @('pm','list','packages','--user',[string]$User)) -split '\r?\n' | Sort-Object -CaseSensitive
    if (!$rows -or @($rows | Where-Object { $_ -cnotmatch '^package:[a-zA-Z0-9._]+$' }).Count) { throw 'Android package inventory unavailable.' }
    [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData([Text.Encoding]::UTF8.GetBytes(($rows -join "`n") + "`n"))).ToLowerInvariant()
}
function Test-Registered([int]$User,[string]$Package,[switch]$IncludeUninstalled) {
    $list = @('pm','list','packages','--user',[string]$User)
    if ($IncludeUninstalled) { $list += '-u' }
    ((Device-Shell ($list + $Package)) -split '\r?\n') -ccontains "package:$Package"
}

try {
    & (Join-Path $PSScriptRoot 'check-android-release-device.ps1') -AdbExecutable $adb -Serial $Serial -AdbServerSocket $AdbServerSocket `
        -LeasePath $LeasePath -LeaseId $lease -ExpectedApi 28 -ExpectedDisplayProfile $ExpectedDisplayProfile `
        -Receipt (Join-Path $run 'android-preflight.json') -ExistingTransportOnly | Out-Null
    $original = Get-CurrentUser
    $originalWhist = Test-Registered $original 'ro.whistlab.app'
    $baselineUsers = @(Get-Users | Sort-Object id)
    $baselinePackages = Get-PackageInventoryHash $original
    foreach ($baselineUser in $baselineUsers) {
        if (Test-Registered $baselineUser.id $probe -IncludeUninstalled) { throw 'The probe already has a package registration.' }
    }
    $ownership = New-AtfUserOwnership $journal $Serial $lease $run $original $originalWhist $baselineUsers
    $created = Device-Shell @('pm','create-user',$ownership.userName) 60
    if ($created -notmatch 'Success: created user id\s+(\d+)') { throw 'Disposable user creation did not report an ID.' }
    $user = [int]$Matches[1]
    Set-AtfOwnedUserId $journal $Serial $run $user | Out-Null
    $createdIdentity = @(Get-Users | Where-Object id -EQ $user)
    if ($createdIdentity.Count -ne 1 -or $createdIdentity[0].name -cne $ownership.userName -or
        (Test-Registered $user 'ro.whistlab.app') -or (Test-Registered $user $probe)) { throw 'Disposable user identity or package baseline differs.' }
    $operation = 'owned background user startup'
    Device-Shell @('locksettings','set-disabled','--user',[string]$user,'true') | Out-Null
    Device-Shell @('settings','--user',[string]$user,'put','secure','user_setup_complete','1') | Out-Null
    Device-Shell @('am','start-user',[string]$user) 90 | Out-Null
    $readiness = Wait-AtfAndroidUserReady -Read { Device-Shell @('am','get-started-user-state',[string]$user) } -Unlock {
        if ((Device-Shell @('am','unlock-user',[string]$user,'!','!')) -notmatch 'Success: user unlocked') { throw 'Cannot unlock the owned test user.' }
    }
    $operation = 'helper installation for the owned user'
    $pushed = $true
    Invoke-LeasedDevice @('push',$helper,$remoteProbe) 45 | Out-Null
    if ((Device-Shell @('sha256sum',$remoteProbe)) -notmatch ('^' + $prepared.helperSha256 + '\s')) { throw 'Helper bytes changed in staging.' }
    if ((Device-Shell @('pm','install','--user',[string]$user,$remoteProbe) 120) -notmatch '(?m)^Success\s*$' -or
        !(Test-Registered $user $probe) -or (Test-Registered $user 'ro.whistlab.app')) { throw 'Only the helper may be registered for the owned user.' }
    $installed = [regex]::Match((Device-Shell @('cmd','package','path','--user',[string]$user,$probe)),'(?m)^package:(/\S+\.apk)\s*$')
    if (!$installed.Success -or (Device-Shell @('sha256sum',$installed.Groups[1].Value)) -notmatch ('^' + $prepared.helperSha256 + '\s')) {
        throw 'Installed helper bytes do not match the prepared helper.'
    }
    $foregroundUser=Get-CurrentUser
    if ($foregroundUser -ne $original) { throw 'Original Android user must remain in the foreground.' }
    Save-Proof 'device-admission.json' ([ordered]@{testUserId=$user;originalUserId=$original;helperSha256=$prepared.helperSha256
        whistInstalledForTestUser=$false;probeAbsentForBaselineUsers=$true;foregroundUser=$foregroundUser
        originalPackageInventorySha256=$baselinePackages;userReadiness=$readiness})
    $operation = 'Android DownloadManager transfer'
    $encoded = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes(($identity | ConvertTo-Json -Compress)))
    $instrumentationClass = if ($ControlledRejections) { 'ControlledDownloadMatrix' } else { 'DownloadManagerProof' }
    $receiptKey = if ($ControlledRejections) { 'atfDownloadMatrix64' } else { 'atfDownloadProof64' }
    # Six sequential fixtures can each use a 240s admission budget, before 5 x 60s and 1 x 30s response budgets.
    $instrumentationTimeout = if ($ControlledRejections) { 1920 } else { 510 }
    Get-AtfActiveDeviceLease $LeasePath $lease $Serial | Out-Null
    $raw = Invoke-AtfAdbCommand -AdbExecutable $adb -Arguments @('-s',$Serial,'shell','am','instrument','--user',
        [string]$user,'-w','-e','identity',$encoded,"$probe/.$instrumentationClass") -ServerSocket $AdbServerSocket -TimeoutSeconds $instrumentationTimeout
    Save-Proof 'instrumentation-return.json' $raw
    $match = [regex]::Match($raw.Output,"(?m)^INSTRUMENTATION_RESULT: $receiptKey=([A-Za-z0-9+/=]+)\s*$")
    if (!$match.Success) { throw 'Android instrumentation returned no probe receipt. See instrumentation-return.json.' }
    $proof = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($match.Groups[1].Value)) | ConvertFrom-Json
    $receiptName = if ($ControlledRejections) { 'device-controlled-rejections.json' } else { 'device-transfer.json' }
    Save-Proof $receiptName $proof
    if ((Get-CurrentUser) -ne $original) { throw 'Original Android user is not in the foreground after instrumentation.' }
    if ($raw.ExitCode -ne 0 -or $proof.status -cne 'PASS' -or $raw.Output -notmatch '(?m)^INSTRUMENTATION_CODE: -1\s*$') {
        throw "Android instrumentation was not qualified. See $receiptName."
    }
    if ($ControlledRejections) {
        $cases = @('EXACT_APK','HTTP_404','TRUNCATION','INTEGRITY_MISMATCH','SIGNER_REJECTION','CONTROLLED_TIMEOUT')
        if ($proof.kind -cne 'ANDROID_DOWNLOAD_MANAGER_CONTROLLED_MATRIX' -or $proof.api -ne 28 -or
            ($proof.cases.case -join ',') -cne ($cases -join ',') -or @($proof.cases | Where-Object status -CNE PASS).Count -or
            $proof.identity.apkSha256 -cne $identity.apkSha256 -or $proof.identity.certificateSha256 -cne $identity.certificateSha256) {
            throw "Controlled rejection matrix is incomplete. See $receiptName."
        }
    } elseif ($proof.apkTransfer.receivedSha256 -cne $identity.apkSha256 -or
        $proof.checksumTransfer.receivedSha256 -cne $identity.checksumSha256) {
        throw 'Android transfer was not qualified. See device-transfer.json.'
    }
} catch {
    $primaryFailure = $_
    try { Save-Proof 'device-failure.json' ([ordered]@{status='FAILED';operation=$operation;cause=$_.Exception.Message}) }
    catch { $primaryFailure.Exception.Data['failureReceipt'] = $_.Exception.Message }
}
finally {
    $cleanupError = $null
    if ($pushed) {
        try { Device-Shell @('rm','-f',$remoteProbe) | Out-Null }
        catch { $cleanupError = $_ }
    }
    try {
        if (Test-Path -LiteralPath $journal) {
            $removed = Complete-AtfOwnedUser -Path $journal -Serial $Serial -RunRoot $run -LeaseId $lease `
                -ReadUsers { Get-Users } -ReadCurrent { Get-CurrentUser } -SwitchOriginal {
                    param($id,$testId)
                    Device-Shell @('am','switch-user',[string]$id) | Out-Null
                    Wait-AtfAndroidCondition -Observe { (Get-CurrentUser) -eq $id } -MaximumObservations 120 -Failure 'Original user not active.'
                } -RemoveUser { param($id) Device-Shell @('pm','remove-user',[string]$id) | Out-Null } `
                -ReadOriginalPackage { param($id) Test-Registered $id 'ro.whistlab.app' }
            $restoredUsers = @(Get-Users | Sort-Object id)
            $restoredPackages = Get-PackageInventoryHash $removed.originalUserId
            foreach ($restoredUser in $restoredUsers) {
                if (Test-Registered $restoredUser.id $probe -IncludeUninstalled) { throw 'Probe registration remains after owned-user cleanup.' }
            }
            if (($restoredUsers | ConvertTo-Json -Compress) -cne ($baselineUsers | ConvertTo-Json -Compress) -or
                $restoredPackages -cne $baselinePackages) { throw 'Original user or installed-package inventory differs.' }
            Save-Proof 'device-cleanup.json' ([ordered]@{status='PASS';removedUserId=$removed.testUserId;originalUserId=$removed.originalUserId
                originalWhistRegistrationPreserved=$true;probeGloballyUnregistered=$true;baselineUsersRestored=$true
                originalBeforePackageInventorySha256=$baselinePackages;originalAfterPackageInventorySha256=$restoredPackages})
        }
        $cleanupPassed = !$cleanupError
    } catch { if ($cleanupError) { $cleanupError.Exception.Data['ownedUserFailure'] = $_.Exception.Message } else { $cleanupError = $_ } }
    if ($cleanupPassed) {
        Remove-AtfDeviceLease $LeasePath $lease
        $released = Read-Json $LeasePath
        if ($released.active -or $released.leaseId -cne $lease -or $released.serial -cne $Serial) { throw 'Lease release was not confirmed.' }
        Save-Proof 'device-lease-release.json' ([ordered]@{status='PASS';active=$released.active;leaseId=$released.leaseId;observedUtc=$released.updatedAt})
    }
    if ($cleanupError) {
        if ($primaryFailure) { $primaryFailure.Exception.Data['cleanupFailure']=$cleanupError.Exception.Message }
        else { $primaryFailure=$cleanupError }
    }
}
if ($primaryFailure) { throw $primaryFailure }
