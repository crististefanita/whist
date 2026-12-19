$ErrorActionPreference='Stop'
$r=(Resolve-Path -LiteralPath 'C:/work/3/whist/rag-0340').Path
$lease='C:/work/3/whist/android-ui-lease.json'
. 'C:/work/3/whist/feedback-live-en/scripts/AtfDeviceLease.ps1'
$adb=(Get-Command adb.exe).Source
$processed=[Collections.Generic.HashSet[string]]::new()
$until=[DateTimeOffset]::UtcNow.AddMinutes(38)
while([DateTimeOffset]::UtcNow -lt $until -and !(Test-Path -LiteralPath "$r/native-release-ready.json")){
    Start-Sleep -Seconds 2
    try { $active=Get-Content -LiteralPath $lease -Raw|ConvertFrom-Json } catch { continue }
    if($active.active -ne $true -or $active.owner -cne 'Whist signed release E2E' -or
       (Split-Path -Parent $active.run) -cne $r -or (Split-Path -Leaf $active.run) -notmatch '^e2e-'){continue}
    if($processed.Contains($active.leaseId)){continue}
    $readyPath=Join-Path $active.run 'data-isolation-ready.json'
    if(!(Test-Path -LiteralPath $readyPath -PathType Leaf)){continue}
    try {
        $ready=Get-Content -LiteralPath $readyPath -Raw|ConvertFrom-Json
        $claimed=Get-Content -LiteralPath (Join-Path $active.run 'device-lease.json') -Raw|ConvertFrom-Json
        $setup=Get-Content -LiteralPath (Join-Path $active.run 'setup-release.json') -Raw|ConvertFrom-Json
    } catch { continue }
    if($claimed.leaseId -cne $active.leaseId -or $claimed.serial -cne $active.serial -or
       $ready.status -cne 'READY' -or !$ready.createdByRun -or
       $setup.dataMode -cne 'DISPOSABLE_SECONDARY_USER' -or $setup.testUserId -ne $ready.testUserId -or
       $setup.dataIsolationReceiptSha256 -ine (Get-FileHash -LiteralPath $readyPath).Hash -or
       [int]$ready.testUserId -lt 10 -or $ready.testUserId -eq $ready.originalUserId){continue}
    $transport=@('-H','192.168.56.1','-P','5038','-s',$active.serial)
    $user=[string]$ready.testUserId
    $controls=@()
    foreach($package in 'com.google.android.apps.messaging','com.android.messaging'){
        Get-AtfActiveDeviceLease $lease $active.leaseId $active.serial|Out-Null
        $installed=& $adb @transport shell pm path --user $user $package 2>$null
        if($LASTEXITCODE -or $installed -notlike 'package:*'){continue}
        $before=(& $adb @transport shell cmd appops get --user $user $package POST_NOTIFICATION|Out-String).Trim()
        Get-AtfActiveDeviceLease $lease $active.leaseId $active.serial|Out-Null
        & $adb @transport shell cmd appops set --user $user $package POST_NOTIFICATION ignore|Out-Null
        if($LASTEXITCODE){throw "Cannot isolate notifications in disposable user $user"}
        Get-AtfActiveDeviceLease $lease $active.leaseId $active.serial|Out-Null
        & $adb @transport shell am force-stop --user $user $package|Out-Null
        if($LASTEXITCODE){throw "Cannot clear the existing Messages notification in disposable user $user"}
        $after=(& $adb @transport shell cmd appops get --user $user $package POST_NOTIFICATION|Out-String).Trim()
        $controls+=@([ordered]@{package=$package;before=$before;after=$after})
    }
    $processed.Add($active.leaseId)|Out-Null
    $result=[ordered]@{status='PASS';leaseId=$active.leaseId;androidUser=$ready.testUserId;
      originalUser=$ready.originalUserId;scope='DISPOSABLE_SECONDARY_USER';controls=$controls;observedUtc=[DateTimeOffset]::UtcNow.ToString('o')}
    [IO.File]::WriteAllText((Join-Path $active.run 'notification-isolation.json'),($result|ConvertTo-Json -Depth 6)+[char]10)
}
