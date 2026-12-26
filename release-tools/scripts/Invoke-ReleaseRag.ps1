#requires -Version 7.0
param(
    [string]$ProjectRoot = '',
    [Parameter(Mandatory)][string]$CandidateDirectory,
    [Parameter(Mandatory)][string]$SourceDirectory,
    [Parameter(Mandatory)][string]$PlanFile,
    [Parameter(Mandatory)][string]$VerdictFile,
    [string]$GithubRetentionFile = '',
    [string]$Maven = 'mvn',
    [ValidateSet('all','admit-evidence','evaluate','verify-verdict')][string]$Stage = 'all',
    [string]$RestoreRoot = ''
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Resolve-ReleaseToolsProject.ps1')
. (Join-Path $PSScriptRoot 'Invoke-ReleaseToolsJavaGate.ps1')
$root = Resolve-ReleaseToolsProject $ProjectRoot
$candidate = (Resolve-Path -LiteralPath $CandidateDirectory).Path
$source = (Resolve-Path -LiteralPath $SourceDirectory).Path
$plan = (Resolve-Path -LiteralPath $PlanFile).Path
$output = Assert-ReleaseToolsExternalPath $VerdictFile @($root, $candidate, $source, $plan, $GithubRetentionFile)
$outputParent = Split-Path -Parent $output
if (-not (Test-Path -LiteralPath $outputParent -PathType Container)) { throw 'RAG_VERDICT_PARENT_MISSING' }
$publishedReports = Test-Path -LiteralPath (Join-Path $candidate 'reports/compact')
if ($publishedReports -and !$RestoreRoot) { throw 'RAG_PUBLISHED_REPORT_RESTORE_ROOT_REQUIRED' }
if ($RestoreRoot) {
    $restoreParent = Assert-ReleaseToolsExternalPath $RestoreRoot @($root, $candidate, $source, $plan, $output, $GithubRetentionFile)
    if (-not (Test-Path -LiteralPath $restoreParent -PathType Container)) { throw 'RAG_RESTORE_ROOT_MISSING' }
    . (Join-Path $root 'scripts/AtfSigningSourcePolicy.ps1')
    Assert-AtfDirectSourcePath $restoreParent
    $storedManifestPath = Join-Path $candidate 'release-validation.json'
    Assert-AtfDirectSourcePath $storedManifestPath
    $storedManifestBytes = [IO.File]::ReadAllBytes($storedManifestPath)
    $storedManifestSha256 = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($storedManifestBytes)).ToLowerInvariant()
    $manifestJson = [Text.UTF8Encoding]::new($false, $true).GetString($storedManifestBytes)
    $manifest = ConvertFrom-Json -InputObject $manifestJson -AsHashtable -NoEnumerate
    $version = $null
    if ($manifest -is [Collections.IDictionary] -and $manifest['release'] -is [Collections.IDictionary]) {
        $version = $manifest['release']['versionName']
    }
    if ($version -isnot [string] -or $version -cnotmatch '\A(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)(?:\.(?:0|[1-9][0-9]*))?(?:-[0-9A-Za-z.-]*[0-9A-Za-z-])?\z') {
        throw 'RAG_REPORT_RESTORE_VERSION_INVALID'
    }

    $restoreRun = Join-Path $restoreParent ('rag-candidate-' + [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Path $restoreRun | Out-Null
    $restored = Join-Path $restoreRun $version
    try {
        $node = Get-Command node -ErrorAction Stop
        $codec = Join-Path $root 'atf-tests/tools/compact-report-store.mjs'
        $restoreMode = if ($publishedReports) { 'restore-published' } else { 'restore' }
        $result = & $node.Source $codec $restoreMode --store $candidate --output $restored
        if ($LASTEXITCODE -ne 0) { throw "RAG_REPORT_RESTORE_FAILED:$LASTEXITCODE" }
        $json = $result -join "`n"
        $receipt = $json | ConvertFrom-Json
        if ($receipt.schemaVersion -ne 1 -or $receipt.kind -cne 'ATF_COMPACT_REPORT_RESTORE' -or
            $receipt.status -cne 'PASS' -or $receipt.output -ne $restored -or
            $receipt.manifestSha256 -cnotmatch '^[a-f0-9]{64}$') {
            throw 'RAG_REPORT_RESTORE_RECEIPT_INVALID'
        }
        if ($receipt.manifestSha256 -cne $storedManifestSha256) {
            throw 'RAG_REPORT_RESTORE_MANIFEST_MISMATCH'
        }
        foreach ($directory in @($candidate, $restored)) {
            $manifestPath = Join-Path $directory 'release-validation.json'
            if ((Get-FileHash -LiteralPath $manifestPath -Algorithm SHA256).Hash.ToLowerInvariant() -cne $receipt.manifestSha256) {
                throw 'RAG_REPORT_RESTORE_MANIFEST_MISMATCH'
            }
        }
        [IO.File]::WriteAllText($restored + '.restore.json', $json + "`n")
        Write-Output $json
        $candidate = $restored
    } finally {
        if (Test-Path -LiteralPath $restoreRun -PathType Container) {
            if (@(Get-ChildItem -LiteralPath $restoreRun -Force).Count -eq 0) {
                [IO.Directory]::Delete($restoreRun)
            }
        }
    }
}
if ($Stage -in @('all','admit-evidence')) {
    Invoke-ReleaseToolsJavaGate $root @('verify-evidence', $candidate, 'release-validation.json') $Maven
}

$ragExit = 0
if ($Stage -in @('all','evaluate')) {
    $node = Get-Command node -ErrorAction Stop
    $engine = Join-Path $root 'atf-tests/tools/evaluate-release-rag.mjs'
    $arguments = @($engine, '--project-root', $root, '--candidate-dir', $candidate, '--source-root', $source,
        '--plan-file', $plan, '--output', $output)
    if ($GithubRetentionFile) { $arguments += @('--github-retention-file', (Resolve-Path -LiteralPath $GithubRetentionFile).Path) }
    & $node.Source @arguments
    $ragExit = $LASTEXITCODE
    if ($ragExit -notin @(0, 2)) { throw "RAG_ENGINE_FAILED:$ragExit" }
    if (-not (Test-Path -LiteralPath $output -PathType Leaf)) { throw 'RAG_VERDICT_MISSING' }
}

if ($Stage -in @('all','verify-verdict')) {
    Invoke-ReleaseToolsJavaGate $root @('verify-rag', $root, $candidate, $source, $output, $plan) $Maven
}
if ($ragExit -ne 0) { exit $ragExit }
