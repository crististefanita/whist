param(
    [Parameter(Mandatory)][string]$RunRoot,
    [Parameter(Mandatory)][string]$Pilot,
    [Parameter(Mandatory)][string]$Graph,
    [Parameter(Mandatory)][string[]]$Settings
)
$ErrorActionPreference='Stop'
$reports=Join-Path $RunRoot 'reports'
$pause=Get-Content -LiteralPath "$reports/langgraph-first-pause.json" -Raw|ConvertFrom-Json
$prefix=$pause.receipts[0]
if($pause.status -cne 'PAUSED' -or ($pause.executed -join ',') -cne 'admit-evidence' -or $prefix.stage -cne 'admit-evidence'){
    throw 'Expected one admitted RAG stage'
}
$log=Join-Path $Graph $prefix.outcome.log
$base=(Get-FileHash -LiteralPath $log).Hash.ToLowerInvariant()
if($base -cne $prefix.outcome.logSha256){throw 'RAG log changed before the recovery probe'}
$backup=$log+'.rag21-before-probe'
$before=@(Get-ChildItem -LiteralPath $Graph -File | ForEach-Object Name | Sort-Object)
[IO.File]::Move($log,$backup)
$watch=[Diagnostics.Stopwatch]::StartNew()
try{
    $bytes=[IO.File]::ReadAllBytes($backup)
    $bytes[0]=$bytes[0] -bxor 1
    [IO.File]::WriteAllBytes($log,$bytes)
    $altered=(Get-FileHash -LiteralPath $log).Hash.ToLowerInvariant()
    $output=& node.exe $Pilot @Settings --resume --stop-after evaluate 2>&1
    $code=$LASTEXITCODE
    $watch.Stop()
    $refusal=$output|Out-String
    if($code -ne 1 -or $refusal -notmatch 'RELEASE_RECOVERY_COMMAND_LOG_CHANGED'){
        throw "The resume control did not reject modified evidence: $refusal"
    }
}finally{
    [IO.File]::Move($backup,$log,$true)
}
$after=@(Get-ChildItem -LiteralPath $Graph -File | ForEach-Object Name | Sort-Object)
if((Compare-Object $before $after) -or (Test-Path -LiteralPath "$Graph/02-evaluate.json") -or
    (Get-FileHash -LiteralPath $log).Hash.ToLowerInvariant() -cne $base){
    throw 'The refusal created a stage effect or changed the original bytes'
}
$data=[ordered]@{
    status='PASS'; id='RAG-21'; checkpoint='after-admit-before-evaluate'
    runId=$pause.runId; verdict='REFUSED_BEFORE_PENDING_STAGE'; admissionReceiptSha256=$prefix.sha256
    originalLogSha256=$base; alteredLogSha256=$altered; restoredLogSha256=$base
    exitCode=$code; errorCode='RELEASE_RECOVERY_COMMAND_LOG_CHANGED'
    elapsedMs=$watch.ElapsedMilliseconds; filesBefore=$before; filesAfter=$after; dispatched=0
}
[IO.File]::WriteAllText("$reports/rag21-interruption-control.json",($data|ConvertTo-Json -Depth 5)+[char]10)
