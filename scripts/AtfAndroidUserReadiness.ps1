#requires -Version 7.0

function Wait-AtfAndroidUserReady([scriptblock]$Read, [scriptblock]$Unlock,
        [scriptblock]$Pause = { Start-Sleep -Milliseconds 250 },
        [scriptblock]$Now = { [DateTimeOffset]::UtcNow }, [ValidateRange(1,120)][int]$TimeoutSeconds = 90,
        [ValidateRange(0,10000)][int]$MaximumObservations = 0) {
    $deadline = if (!$MaximumObservations) { (& $Now).AddSeconds($TimeoutSeconds) }
    $observations = 0; $unlockRequested = $false
    while ($true) {
        $state = (& $Read).Trim(); $observations++
        if ($deadline -and (& $Now) -ge $deadline) { throw "ANDROID_USER_BOOT_TIMEOUT: $state" }
        if ($state -ceq 'RUNNING_UNLOCKED') {
            return [pscustomobject]@{state=$state;observations=$observations;unlockRequested=$unlockRequested}
        }
        if ($state -cnotin @('BOOTING','RUNNING_LOCKED','RUNNING_UNLOCKING')) { throw "ANDROID_USER_STATE: $state" }
        if ($MaximumObservations -and $observations -ge $MaximumObservations) {
            throw "ANDROID_USER_BOOT_UNCONFIRMED after $observations observations: $state"
        }
        if ($state -ceq 'RUNNING_LOCKED' -and !$unlockRequested) { & $Unlock | Out-Null; $unlockRequested = $true }
        & $Pause
    }
}

function Wait-AtfAndroidCondition([scriptblock]$Observe, [ValidateRange(1,10000)][int]$MaximumObservations,
        [string]$Failure, [scriptblock]$Pause = { Start-Sleep -Milliseconds 250 }) {
    for ($index = 1; $index -le $MaximumObservations; $index++) {
        if (& $Observe) { return }
        if ($index -lt $MaximumObservations) { & $Pause }
    }
    throw $Failure
}
