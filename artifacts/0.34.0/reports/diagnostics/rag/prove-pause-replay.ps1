param(
    [Parameter(Mandatory)][string]$RunRoot,
    [Parameter(Mandatory)][string]$Pilot,
    [Parameter(Mandatory)][string]$Graph,
    [Parameter(Mandatory)][string[]]$Settings,
    [Parameter(Mandatory)][ValidateSet('admit-evidence','evaluate')][string]$Stage
)
$ErrorActionPreference='Stop'
$reports=Join-Path $RunRoot 'reports'
$label=if($Stage -ceq 'admit-evidence'){'first'}else{'second'}
$before=Get-Content -LiteralPath "$reports/langgraph-$label-pause.json" -Raw|ConvertFrom-Json
$files=@(Get-ChildItem -LiteralPath $Graph -File | Where-Object Name -Match '^\d\d-.+\.json$' | Sort-Object Name)
$hashes=@($files | ForEach-Object {$_.Name+':'+(Get-FileHash -LiteralPath $_.FullName).Hash})
$output=& node.exe $Pilot @Settings --resume --stop-after $Stage
$code=$LASTEXITCODE
if($code -ne 75){throw "The sealed $Stage pause could not be replayed"}
$after=$output|ConvertFrom-Json
$afterFiles=@(Get-ChildItem -LiteralPath $Graph -File | Where-Object Name -Match '^\d\d-.+\.json$' | Sort-Object Name)
$afterHashes=@($afterFiles|ForEach-Object {$_.Name+':'+(Get-FileHash -LiteralPath $_.FullName).Hash})
if($after.status -cne 'PAUSED' -or $after.runId -cne $before.runId -or $after.executed.Count -ne 0 -or
   $after.verdict -cne $before.verdict -or
   ($after.reused -join ',') -cne ($before.receipts.stage -join ',') -or
   ($after.receipts.sha256 -join ',') -cne ($before.receipts.sha256 -join ',') -or
   (Compare-Object $hashes $afterHashes)){
    throw "The replay changed the accepted $Stage prefix"
}
$receipt=[ordered]@{
  status='PASS';stage=$Stage;runId=$after.runId;verdict=$after.verdict
  reused=$after.reused;dispatched=$after.executed.Count;receiptHashes=@($after.receipts | ForEach-Object {$_.sha256});files=$afterHashes
}
[IO.File]::WriteAllText("$reports/rag21-$label-replay.json",($receipt|ConvertTo-Json -Depth 6)+[char]10)
if($label -ceq 'second'){
    $first=Get-Content -LiteralPath "$reports/rag21-first-replay.json" -Raw|ConvertFrom-Json
    $first.receiptHashes=@($first.receiptHashes)
    if($first.runId -cne $receipt.runId -or $first.receiptHashes[0] -cne $receipt.receiptHashes[0]){
        throw 'The pause replays do not share the same first receipt'
    }
    $result=[ordered]@{status='PASS';id='RAG-21';runId=$receipt.runId;dispatched=0;observations=@($first,$receipt)}
    [IO.File]::WriteAllText("$reports/rag21-pause-replay.json",($result|ConvertTo-Json -Depth 7)+[char]10)
}
