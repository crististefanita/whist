#requires -Version 7.0
function New-AtfRecoveringJournalWriter([scriptblock]$ObserveRetry = $null) {
    {
        param([string]$File, [string]$Json)
        $temporary = $File + '.writing-' + [Guid]::NewGuid().ToString('N')
        $bytes = [Text.UTF8Encoding]::new($false).GetBytes($Json)
        try {
            $stream = [IO.File]::Open($temporary,'CreateNew','Write','None')
            try {
                $stream.Write($bytes,0,$bytes.Length)
                $stream.Flush($true)
            } finally { $stream.Dispose() }

            $retryDelays = @(100,200,400,800,1600)
            for ($attempt=0; ; $attempt++) {
                try {
                    [IO.File]::Move($temporary,$File,$true)
                    break
                } catch {
                    $errorCode = $_.Exception.GetBaseException().HResult
                    $sharingFailure = $errorCode -in @(-2147024891,-2147024864,-2147024863)
                    if (![OperatingSystem]::IsWindows() -or !$sharingFailure -or $attempt -ge $retryDelays.Count) { throw }
                    if ($ObserveRetry) { $null = & $ObserveRetry $errorCode }
                    Start-Sleep -Milliseconds $retryDelays[$attempt]
                }
            }
        } finally {
            if ([IO.File]::Exists($temporary)) { [IO.File]::Delete($temporary) }
        }
    }.GetNewClosure()
}
