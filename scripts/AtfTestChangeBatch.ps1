#requires -Version 7.0

function Invoke-AtfTestChangeBatch([string]$RunRoot, [scriptblock]$ReadPlan, [scriptblock]$RunControl,
                                  [scriptblock]$CheckSnapshot) {
    $plans = @(& $ReadPlan)
    $planById = @{}
    foreach ($plan in $plans) {
        if ($null -eq $plan -or $plan.id -isnot [string] -or $plan.id -cnotmatch '^[A-Z][A-Z0-9-]{3,79}$' -or
                $plan.base -cnotmatch '^(?:[0-9a-f]{40}|[0-9a-f]{64})$' -or
                $plan.commit -cnotmatch '^(?:[0-9a-f]{40}|[0-9a-f]{64})$' -or
                $plan.diffSha256 -cnotmatch '^[0-9a-f]{64}$' -or $planById.ContainsKey($plan.id)) {
            throw 'TEST-CHANGE-BATCH-PLAN: expected distinct controls with exact Git identities'
        }
        $planById[$plan.id] = $plan
    }
    if (!$plans.Count) { throw 'TEST-CHANGE-BATCH-PLAN: expected at least one verified control' }
    $controls = @($plans | ForEach-Object { $_.id })
    $pending = Join-Path $RunRoot 'proofs.pending'
    $published = Join-Path $RunRoot 'proofs'
    if ((Test-Path -LiteralPath $pending) -or (Test-Path -LiteralPath $published)) {
        throw 'TEST-CHANGE-BATCH-OUTPUT: expected a fresh proof bundle'
    }
    New-Item -ItemType Directory -Path $pending -ErrorAction Stop | Out-Null
    $failures = [Collections.Generic.List[string]]::new()
    foreach ($id in $controls) {
        $output = Join-Path $pending $id
        $exitCode = & $RunControl $id $output
        $proof = Join-Path $output 'proof.pending.json'
        $report = Join-Path $output 'component-report.html'
        $proofReady = $false
        $reportReady = (Test-Path -LiteralPath $report -PathType Leaf) -and (Get-Item -LiteralPath $report).Length -gt 0
        if ($reportReady -and (Test-Path -LiteralPath $proof -PathType Leaf) -and (Get-Item -LiteralPath $proof).Length -gt 0) {
            try {
                $receipt = Get-Content -LiteralPath $proof -Raw -ErrorAction Stop | ConvertFrom-Json -ErrorAction Stop
                $reportHash = (Get-FileHash -LiteralPath $report -Algorithm SHA256).Hash.ToLowerInvariant()
                $identity = $receipt.identity
                $positive = @($receipt.positive)
                $negative = @($receipt.negative)
                $selectors = @($positive + $negative | ForEach-Object { $_.selector })
                $selectorPattern = '^(?:[A-Za-z_$][\w$]*\.)+[A-Za-z_$][\w$]*#[A-Za-z_$][\w$]*$'
                $checksReady = $positive.Count -gt 0 -and $negative.Count -gt 0 -and
                    @($positive | Where-Object { $_.verdict -cne 'PASS' -or $_.selector -cnotmatch $selectorPattern }).Count -eq 0 -and
                    @($negative | Where-Object { $_.verdict -cne 'PASS' -or $_.selector -cnotmatch $selectorPattern }).Count -eq 0 -and
                    @($selectors | Sort-Object -Unique).Count -eq $selectors.Count
                $expected = $planById[$id]
                $identityReady = $identity.base -ceq $expected.base -and
                    $identity.commit -ceq $expected.commit -and
                    $identity.diffSha256 -ceq $expected.diffSha256
                $proofReady = $receipt.schemaVersion -eq 1 -and $receipt.kind -ceq 'ATF_TEST_CHANGE_PROOF' -and
                    $identity.id -ceq $id -and $identityReady -and $checksReady -and
                    $receipt.reportSha256 -cmatch '^[0-9a-f]{64}$' -and $receipt.reportSha256 -ceq $reportHash
            } catch {
                $proofReady = $false
            }
        }
        if ($exitCode -isnot [int] -or $exitCode -ne 0 -or
            !$proofReady -or !$reportReady) {
            $failures.Add($id)
        }
    }
    if ($failures.Count) {
        throw "TEST-CHANGE-BATCH-CONTROL: $($failures -join ', '); inspect test-change-<ID>.log"
    }
    & $CheckSnapshot
    $finalPlans = @(& $ReadPlan)
    $initialSignature = ($plans | ForEach-Object { '{0}|{1}|{2}|{3}' -f $_.id,$_.base,$_.commit,$_.diffSha256 }) -join "`n"
    $finalSignature = ($finalPlans | ForEach-Object { '{0}|{1}|{2}|{3}' -f $_.id,$_.base,$_.commit,$_.diffSha256 }) -join "`n"
    if ($initialSignature -cne $finalSignature) {
        throw 'TEST-CHANGE-BATCH-PLAN: control identities changed during execution'
    }
    foreach ($id in $controls) {
        $output = Join-Path $pending $id
        [IO.File]::Move((Join-Path $output 'proof.pending.json'), (Join-Path $output 'proof.json'))
    }
    [IO.Directory]::Move($pending, $published)
    $published
}
