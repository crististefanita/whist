# Bounded, process-local Maven JVM. Arguments travel through a UTF-8 argument file.
function Invoke-AtfCodeQualityProcess {
    param([string]$Java, [string]$MavenHome, [string]$Stage, [string]$Repository, [string]$Output,
        [string[]]$Goals, [int]$HeapMb = 768, [int]$TimeoutSeconds = 600)
    $ErrorActionPreference = 'Stop'
    New-Item -ItemType Directory -Path $Output | Out-Null
    $temp = Join-Path $Output 'temp'
    New-Item -ItemType Directory -Path $temp | Out-Null
    $boot = @(Get-ChildItem -LiteralPath (Join-Path $MavenHome 'boot') -Filter 'plexus-classworlds-*.jar' -File)
    if ($boot.Count -ne 1) { throw 'QUALITY-MAVEN: expected one classworlds bootstrap' }
    $arguments = @('-Xms32m', "-Xmx${HeapMb}m", '-XX:MaxMetaspaceSize=192m', '-XX:+UseSerialGC',
        '-Dfile.encoding=UTF-8', "-Dmaven.home=$MavenHome", "-Dclassworlds.conf=$MavenHome/bin/m2.conf",
        "-Dmaven.multiModuleProjectDirectory=$Stage", "-Djava.io.tmpdir=$temp", '-cp', $boot[0].FullName,
        'org.codehaus.plexus.classworlds.launcher.Launcher', '-B', '-ntp', '-f', (Join-Path $Stage 'pom.xml'),
        "-Dmaven.repo.local=$Repository", "-Djava.io.tmpdir=$temp") + $Goals
    $quoted = foreach ($argument in $arguments) {
        if ($argument -match '[\r\n\x00]') { throw 'QUALITY-ARGUMENT: multiline arguments are not allowed' }
        '"' + $argument.Replace('\','\\').Replace('"','\"') + '"'
    }
    [IO.File]::WriteAllLines((Join-Path $Output 'maven.args'), $quoted, [Text.UTF8Encoding]::new($false))
    $start = [Diagnostics.ProcessStartInfo]::new()
    $start.FileName = $Java
    $start.WorkingDirectory = $Output
    $start.ArgumentList.Add('@maven.args')
    $start.UseShellExecute = $false
    $start.CreateNoWindow = $true
    $start.RedirectStandardOutput = $true
    $start.RedirectStandardError = $true
    $start.Environment['TEMP'] = $temp
    $start.Environment['TMP'] = $temp
    $process = [Diagnostics.Process]::new()
    $process.StartInfo = $start
    $stdout = [IO.File]::Open((Join-Path $Output 'stdout.log'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::Read)
    $stderr = [IO.File]::Open((Join-Path $Output 'stderr.log'), [IO.FileMode]::CreateNew)
    $receipt = [ordered]@{started=(Get-Date).ToUniversalTime().ToString('o'); startedEpochMillis=[DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
        java=$Java; goals=$Goals; heapMb=$HeapMb; timeoutSeconds=$TimeoutSeconds; status='RUNNING'}
    $clock = [Diagnostics.Stopwatch]::StartNew()
    $startedProcess = $false
    try {
        if (-not $process.Start()) { throw 'QUALITY-PROCESS: failed to start Maven' }
        $startedProcess = $true
        $outTask = $process.StandardOutput.BaseStream.CopyToAsync($stdout)
        $errTask = $process.StandardError.BaseStream.CopyToAsync($stderr)
        if (-not $process.WaitForExit($TimeoutSeconds * 1000)) {
            $process.Kill($true)
            $process.WaitForExit()
            [Threading.Tasks.Task]::WhenAll([Threading.Tasks.Task[]]@($outTask,$errTask)).GetAwaiter().GetResult()
            $receipt.status = 'TIMEOUT'
            throw 'QUALITY-TIMEOUT: owned Maven process exceeded its declared deadline'
        }
        [Threading.Tasks.Task]::WhenAll([Threading.Tasks.Task[]]@($outTask,$errTask)).GetAwaiter().GetResult()
        $receipt.exitCode = $process.ExitCode
        $receipt.status = if ($process.ExitCode -eq 0) { 'COMPLETED' } else { 'FAILED' }
        if ($stdout.Length -gt 67108864 -or $stderr.Length -gt 67108864) { throw 'QUALITY-LOG-BUDGET: native logs exceeded 64 MiB per stream' }
        return $receipt
    } catch {
        if ($receipt.status -eq 'RUNNING') { $receipt.status = 'FAILED' }
        $receipt.failure = $_.Exception.Message
        throw
    } finally {
        if ($startedProcess -and -not $process.HasExited) { $process.Kill($true); $process.WaitForExit() }
        $clock.Stop()
        $receipt.elapsedMs = $clock.ElapsedMilliseconds
        $receipt | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $Output 'invocation.json') -Encoding utf8
        $stdout.Dispose()
        $stderr.Dispose()
        $process.Dispose()
    }
}
