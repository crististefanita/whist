#requires -Version 7.0
param(
    [string]$ProjectRoot = '',
    [Parameter(Mandatory)][ValidateSet('prepare-compact', 'publish', 'verify-rotation')][string]$Mode,
    [Parameter(Mandatory)][string]$QualifiedCandidate,
    [Parameter(Mandatory)][string]$VerdictFile,
    [string]$ExternalJournalDirectory,
    [string]$CompactOutputDirectory
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Resolve-ReleaseToolsProject.ps1')
$root = Resolve-ReleaseToolsProject $ProjectRoot
$candidate = (Resolve-Path -LiteralPath $QualifiedCandidate).Path
$verdict = (Resolve-Path -LiteralPath $VerdictFile).Path
if ($Mode -eq 'prepare-compact') {
    if (-not $CompactOutputDirectory -or $ExternalJournalDirectory) { throw 'GITHUB_COMPACT_OUTPUT_REQUIRED' }
    $target = Assert-ReleaseToolsExternalPath $CompactOutputDirectory @($root, $candidate, $verdict)
} else {
    if (-not $ExternalJournalDirectory -or $CompactOutputDirectory) { throw 'GITHUB_JOURNAL_DIRECTORY_REQUIRED' }
    $target = Assert-ReleaseToolsExternalPath $ExternalJournalDirectory @($root, $candidate, $verdict)
    if (-not (Test-Path -LiteralPath $target -PathType Container)) { throw 'GITHUB_JOURNAL_DIRECTORY_MISSING' }
}
& (Get-Command node -ErrorAction Stop).Source (Join-Path $root 'atf-tests/tools/publish-github-release.mjs') `
    $Mode $root $candidate $verdict $target
if ($LASTEXITCODE -ne 0) { throw "GITHUB_PUBLICATION_FAILED:$LASTEXITCODE" }
