# Bounded, process-local quality JVMs. Arguments travel through a UTF-8 argument file.
function Invoke-AtfCodeQualityProcess {
    param([string]$Java, [string]$MavenHome, [string]$Stage, [string]$Repository, [string]$Output,
        [string[]]$Goals, [int]$HeapMb = 768, [int]$TimeoutSeconds = 600)
    $ErrorActionPreference = 'Stop'
    $boot = @(Get-ChildItem -LiteralPath (Join-Path $MavenHome 'boot') -Filter 'plexus-classworlds-*.jar' -File)
    if ($boot.Count -ne 1) { throw 'QUALITY-MAVEN: expected one classworlds bootstrap' }
    $arguments = @('-Xms32m', "-Xmx${HeapMb}m", '-XX:MaxMetaspaceSize=192m', '-XX:+UseSerialGC',
        '-Dfile.encoding=UTF-8', "-Dmaven.home=$MavenHome", "-Dclassworlds.conf=$MavenHome/bin/m2.conf",
        "-Dmaven.multiModuleProjectDirectory=$Stage", '-cp', $boot[0].FullName,
        'org.codehaus.plexus.classworlds.launcher.Launcher', '-B', '-ntp', '-f', (Join-Path $Stage 'pom.xml'),
        "-Dmaven.repo.local=$Repository") + $Goals
    Invoke-AtfQualityJavaProcess -Java $Java -Arguments $arguments -Output $Output -WorkingDirectory $Output `
        -TimeoutSeconds $TimeoutSeconds -Details ([ordered]@{goals=$Goals;heapMb=$HeapMb}) -ArgumentFile 'maven.args'
}

function Invoke-AtfQualityJavaProcess {
    param([string]$Java, [string[]]$Arguments, [string]$Output, [string]$WorkingDirectory,
        [hashtable]$Environment = @{}, [int]$TimeoutSeconds = 600,
        [Collections.IDictionary]$Details = [ordered]@{}, [string]$ArgumentFile = 'java.args')
    $ErrorActionPreference = 'Stop'
    New-Item -ItemType Directory -Path $Output | Out-Null
    $temp = Join-Path $Output 'temp'
    New-Item -ItemType Directory -Path $temp | Out-Null
    $quoted = foreach ($argument in (@("-Djava.io.tmpdir=$temp") + $Arguments)) {
        if ($argument -match '[\r\n\x00]') { throw 'QUALITY-ARGUMENT: multiline arguments are not allowed' }
        '"' + $argument.Replace('\','\\').Replace('"','\"') + '"'
    }
    $argumentPath = Join-Path $Output $ArgumentFile
    [IO.File]::WriteAllLines($argumentPath, $quoted, [Text.UTF8Encoding]::new($false))
    $start = [Diagnostics.ProcessStartInfo]::new()
    $start.FileName = $Java
    $start.WorkingDirectory = $WorkingDirectory
    $start.ArgumentList.Add('@' + $argumentPath)
    $start.UseShellExecute = $false
    $start.CreateNoWindow = $true
    $start.RedirectStandardOutput = $true
    $start.RedirectStandardError = $true
    foreach ($pair in $Environment.GetEnumerator()) { $start.Environment[$pair.Key] = $pair.Value }
    $start.Environment['TEMP'] = $temp
    $start.Environment['TMP'] = $temp
    $process = [Diagnostics.Process]::new()
    $process.StartInfo = $start
    $stdout = [IO.File]::Open((Join-Path $Output 'stdout.log'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::Read)
    $stderr = [IO.File]::Open((Join-Path $Output 'stderr.log'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::Read)
    $receipt = [ordered]@{started=(Get-Date).ToUniversalTime().ToString('o'); startedEpochMillis=[DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
        java=$Java; argumentFile=$ArgumentFile; timeoutSeconds=$TimeoutSeconds; status='RUNNING'}
    foreach ($pair in $Details.GetEnumerator()) { $receipt.Add($pair.Key, $pair.Value) }
    $clock = [Diagnostics.Stopwatch]::StartNew()
    $startedProcess = $false
    try {
        if (-not $process.Start()) { throw 'QUALITY-PROCESS: failed to start the producer JVM' }
        $startedProcess = $true
        $outTask = $process.StandardOutput.BaseStream.CopyToAsync($stdout)
        $errTask = $process.StandardError.BaseStream.CopyToAsync($stderr)
        if (-not $process.WaitForExit($TimeoutSeconds * 1000)) {
            $process.Kill($true)
            $process.WaitForExit()
            [Threading.Tasks.Task]::WhenAll([Threading.Tasks.Task[]]@($outTask,$errTask)).GetAwaiter().GetResult()
            $receipt.status = 'TIMEOUT'
            throw 'QUALITY-TIMEOUT: the producer JVM exceeded its declared deadline'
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
