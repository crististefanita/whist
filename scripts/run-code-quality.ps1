#requires -Version 7.0
param(
    [Parameter(Mandatory)][string]$RunRoot,
    [string]$SourceRoot = (Split-Path -Parent $PSScriptRoot),
    [Parameter(Mandatory)][string]$MavenRepository,
    [string]$Maven = 'mvn',
    [string]$JavaHome = $env:JAVA_HOME,
    [ValidateRange(256,2048)][int]$MavenHeapMb = 768,
    [ValidateRange(30,3600)][int]$PhaseTimeoutSeconds = 600
)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'AtfLauncherCapabilities.ps1')
. (Join-Path $PSScriptRoot 'AtfComponentJvm.ps1')
. (Join-Path $PSScriptRoot 'AtfStandaloneJava.ps1')
. (Join-Path $PSScriptRoot 'AtfSigningSourcePolicy.ps1')
. (Join-Path $PSScriptRoot 'AtfCodeQualityProcess.ps1')
. (Join-Path $PSScriptRoot 'AtfCodeQualityEvidence.ps1')
Assert-AtfComponentJavaEnvironment
$source = (Resolve-Path -LiteralPath $SourceRoot).ProviderPath
$run = [IO.Path]::GetFullPath($RunRoot)
$repository = [IO.Path]::GetFullPath($MavenRepository)
foreach ($external in @($run,$repository)) {
    if ($external.Equals($source,[StringComparison]::OrdinalIgnoreCase) -or
            $external.StartsWith($source + [IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)) {
        throw 'QUALITY-OUTPUT: build, cache and evidence must remain outside the checkout'
    }
    Assert-AtfDirectSourcePath $external
}
if (Test-Path -LiteralPath $run) { throw 'QUALITY-OUTPUT: use a new run directory' }
$capabilities = Assert-AtfLauncherCapabilities -JavaHome $JavaHome -Maven $Maven -RequireMaven
$mavenPath = $capabilities.executables.mvn
if (-not $mavenPath) { $mavenPath = (Get-Command $Maven -ErrorAction Stop).Source }
$mavenHome = Split-Path -Parent (Split-Path -Parent $mavenPath)
$java = $capabilities.executables.java
if (@($capabilities.capabilities | Where-Object { $_.tool -eq 'java' -and $_.major -ge 21 }).Count -ne 1) {
    throw 'QUALITY-JDK: the pinned analyzers and source grammar require JDK 21 or newer'
}
New-Item -ItemType Directory -Path $run | Out-Null
New-Item -ItemType Directory -Path $repository -Force | Out-Null
$lock = [IO.File]::Open((Join-Path $repository 'whist-quality.lock'),[IO.FileMode]::OpenOrCreate,[IO.FileAccess]::ReadWrite,[IO.FileShare]::None)
$stage = Join-Path $run 'source'
$manifest = Join-Path $run 'source-inputs.json'
$result = [ordered]@{kind='WHIST_NATIVE_CODE_QUALITY';status='RUNNING';sourceRoot=$source;stage=$stage
    sourceCommit=(& git -C $source rev-parse HEAD);sourceDirty=[bool](& git -C $source status --porcelain)
    scope='Maven reactor main/test sources and bytecode; Gradle analysis is separately qualified';phases=@()}
function Save-QualityResult { $result | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath (Join-Path $run 'quality-audit.json') -Encoding utf8 }
function Assert-QualitySnapshot {
    $actual = @(& (Join-Path $source 'scripts/Get-AtfSourceInputs.ps1') -SourceRoot $stage)
    $expected = @(Get-Content -LiteralPath $manifest -Raw | ConvertFrom-Json)
    if ((ConvertTo-Json -InputObject $actual -Depth 5 -Compress) -cne (ConvertTo-Json -InputObject $expected -Depth 5 -Compress)) {
        throw 'QUALITY-SOURCE-DRIFT: staged source changed during analysis'
    }
}
try {
    & (Join-Path $source 'scripts/Get-AtfSourceInputs.ps1') -SourceRoot $source -AsJson > $manifest
    & (Join-Path $source 'scripts/Copy-AtfSourceInputs.ps1') -SourceRoot $source -Destination $stage -InputManifest $manifest
    $result.sourceManifestSha256 = (Get-FileHash -LiteralPath $manifest).Hash.ToLowerInvariant()
    $capabilities | ConvertTo-Json -Depth 7 | Set-Content -LiteralPath (Join-Path $run 'toolchain.json') -Encoding utf8
    Save-QualityResult
    foreach ($phase in @(
        @{name='compile';goals=@('-DskipTests','install')},
        @{name='governance';goals=@('-pl','atf-tests','-am','-Dtest=StaticQualityGovernanceTest,StaticQualityPolicyUnitTest,NativeQualityReportComponentTest,NativeQualityReportUnitTest,MavenQualitySourcesComponentTest,ArchitectureBytecodeGovernanceTest,JavaMethodSpacingUnitTest,JavaMethodSpacingComponentTest','-Dsurefire.failIfNoSpecifiedTests=false',"-Datf.governance.root=$stage","-Datf.android.component.report-directory=$run/components",'-Datf.test.run.scope=suite','test')},
        @{name='checkstyle';goals=@('-Pquality-audit','generate-test-sources','org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0:checkstyle')},
        @{name='pmd';goals=@('-Pquality-audit','generate-test-sources','org.apache.maven.plugins:maven-pmd-plugin:3.28.0:pmd','org.apache.maven.plugins:maven-pmd-plugin:3.28.0:cpd')},
        @{name='spotbugs';goals=@('-Pquality-audit','com.github.spotbugs:spotbugs-maven-plugin:4.10.5.0:spotbugs')}
    )) {
        Assert-QualitySnapshot
        $receipt = Invoke-AtfCodeQualityProcess -Java $java -MavenHome $mavenHome -Stage $stage -Repository $repository `
            -Output (Join-Path $run $phase.name) -Goals $phase.goals -HeapMb $MavenHeapMb -TimeoutSeconds $PhaseTimeoutSeconds
        $result.phases += [ordered]@{name=$phase.name;invocation=$receipt}
        Save-QualityResult
        Assert-QualitySnapshot
        if ($receipt.exitCode -ne 0) { throw "QUALITY-PRODUCER: $($phase.name) failed; preserve its native logs" }
    }
    Test-AtfCodeQualityEvidence -Stage $stage -Run $run -Repository $repository -Manifest $manifest -Java $java -Result $result
    Assert-QualitySnapshot
    $result.status = 'COMPLETE_WITH_REVIEWABLE_FINDINGS'
} catch {
    $result.status = 'INCOMPLETE'
    $result.failure = $_.Exception.Message
    throw
} finally {
    Save-QualityResult
    $lock.Dispose()
}
Save-QualityResult
$result | ConvertTo-Json -Depth 10
