#requires -Version 7.0
param(
    [Parameter(Mandatory)][string]$RunRoot,
    [Parameter(Mandatory)][string]$Node,
    [Parameter(Mandatory)][string]$Worker
)

$ErrorActionPreference = 'Stop'
if (!$IsWindows) { throw 'RELEASE_RECOVERY_WINDOWS_REQUIRED' }
Add-Type -Path (Join-Path $PSScriptRoot 'release-recovery-job.cs')
$root = Get-Item -LiteralPath $RunRoot -Force
if (!$root.PSIsContainer -or ($root.Attributes -band [IO.FileAttributes]::ReparsePoint)) {
    throw 'RELEASE_RECOVERY_INDIRECT_RUN_ROOT'
}
$lock = Join-Path $root.FullName 'execution.lock'
$owner = [ReleaseRecoveryJob]::WaitForOwnerExit()
$timer = [Diagnostics.Stopwatch]::StartNew()
$lease = $null
while (!$lease -and !$owner.IsCompleted) {
    if ((Test-Path -LiteralPath $lock) -and ((Get-Item -LiteralPath $lock -Force).Attributes -band [IO.FileAttributes]::ReparsePoint)) {
        throw 'RELEASE_RECOVERY_INDIRECT_LEASE'
    }
    try { $lease = [IO.File]::Open($lock, 'OpenOrCreate', 'ReadWrite', 'None') }
    catch [IO.IOException] {
        if ($timer.ElapsedMilliseconds -ge 10000) { throw 'RELEASE_RECOVERY_BUSY' }
        Start-Sleep -Milliseconds 100
    }
}
if (!$lease) { throw 'RELEASE_RECOVERY_OWNER_EXITED' }

$job = $null
$workerProcess = $null
try {
    $rootBytes = [Text.Encoding]::UTF8.GetBytes($root.FullName.ToUpperInvariant())
    $jobName = 'Global\Whist.ReleaseRecovery.' + [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($rootBytes))
    $job = [ReleaseRecoveryJob]::Join($jobName)
    if ($owner.IsCompleted) { throw 'RELEASE_RECOVERY_OWNER_EXITED' }

    $start = [Diagnostics.ProcessStartInfo]::new($Node)
    $start.UseShellExecute = $false
    $start.WorkingDirectory = $root.FullName
    $start.ArgumentList.Add($Worker)
    $start.Environment['WHIST_RELEASE_RECOVERY_SUPERVISOR_PID'] = [string]$PID
    $workerProcess = [Diagnostics.Process]::Start($start)
    while (!$workerProcess.WaitForExit(100)) {
        if ($owner.IsCompleted) { $job.Terminate() }
    }
    $exitCode = $workerProcess.ExitCode
    $job.Complete()
    # Keep the lease until this supervisor terminates, even after normal worker exit.
    [Environment]::Exit($exitCode)
} catch {
    [Console]::Error.WriteLine($_.Exception.Message)
    [Environment]::Exit(1)
} finally {
    if ($workerProcess) { $workerProcess.Dispose() }
    try { if ($job) { $job.Dispose() } }
    finally { $lease.Dispose() }
}
