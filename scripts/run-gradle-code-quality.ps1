#requires -Version 7.0
param(
    [Parameter(Mandatory)][string]$RunRoot,
    [Parameter(Mandatory)][string]$GradleUserHome,
    [Parameter(Mandatory)][string]$MavenRepository,
    [Parameter(Mandatory)][string]$AndroidSdk,
    [string]$SourceRoot = (Split-Path -Parent $PSScriptRoot),
    [string]$JavaHome = $env:JAVA_HOME,
    [switch]$Offline,
    [ValidateRange(60,3600)][int]$PhaseTimeoutSeconds = 600
)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'AtfStandaloneJava.ps1')
. (Join-Path $PSScriptRoot 'AtfComponentJvm.ps1')
. (Join-Path $PSScriptRoot 'AtfSigningSourcePolicy.ps1')
. (Join-Path $PSScriptRoot 'AtfCodeQualityProcess.ps1')
Assert-AtfComponentJavaEnvironment

$source = (Resolve-Path -LiteralPath $SourceRoot).ProviderPath
$run = [IO.Path]::GetFullPath($RunRoot)
$gradleCache = [IO.Path]::GetFullPath($GradleUserHome)
$mavenCache = [IO.Path]::GetFullPath($MavenRepository)
$sdk = (Resolve-Path -LiteralPath $AndroidSdk).ProviderPath
foreach ($external in @($run, $gradleCache, $mavenCache, $sdk)) {
    if ($external.Equals($source, [StringComparison]::OrdinalIgnoreCase) -or
            $external.StartsWith($source + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
        throw 'QUALITY-OUTPUT: build, cache and SDK must be outside the checkout'
    }
    Assert-AtfDirectSourcePath $external
}
if (Test-Path -LiteralPath $run) { throw 'QUALITY-OUTPUT: use a new run directory' }
if (-not (Test-Path -LiteralPath (Join-Path $sdk 'platforms') -PathType Container)) {
    throw 'QUALITY-SDK: choose an installed Android SDK with the target platforms'
}
$toolchain = Assert-AtfLauncherCapabilities -JavaHome $JavaHome -GradleRoot (Join-Path $source 'whist-lab-app')
if (@($toolchain.capabilities | Where-Object { $_.tool -eq 'java' -and $_.major -ge 21 }).Count -ne 1) {
    throw 'QUALITY-JDK: the quality readers require JDK 21 or newer'
}
$java = $toolchain.executables.java
$javac = $toolchain.executables.javac
$jdkRoot = Split-Path -Parent (Split-Path -Parent $java)
$dependencyClasspath = Get-AtfJvmCompilerClasspath -ToolRoot $source -MavenCache $mavenCache -Governance
New-Item -ItemType Directory -Path $run | Out-Null
$stage = Join-Path $run 'source'
$manifest = Join-Path $run 'source-inputs.json'
$inventory = Join-Path $run 'gradle-compile-inputs.tsv'
$tools = Join-Path $run 'gradle-analyzer-classpath.tsv'
$buildRoot = Join-Path $run 'gradle-build'
$result = [ordered]@{
    kind='WHIST_GRADLE_CODE_QUALITY'; status='RUNNING'; sourceCommit=(& git -C $source rev-parse HEAD)
    sourceDirty=[bool](& git -C $source status --porcelain); scope='Gradle Java sources and compiled variants'
}
function Save-GradleQualityResult {
    $result | ConvertTo-Json -Depth 12 | Set-Content -LiteralPath (Join-Path $run 'quality-audit.json') -Encoding utf8
}
function Assert-GradleQualitySnapshot {
    $actual = @(& (Join-Path $PSScriptRoot 'Get-AtfSourceInputs.ps1') -SourceRoot $stage)
    $expected = @(Get-Content -LiteralPath $manifest -Raw | ConvertFrom-Json)
    if ((ConvertTo-Json -InputObject $actual -Depth 5 -Compress) -cne (ConvertTo-Json -InputObject $expected -Depth 5 -Compress)) {
        throw 'QUALITY-SOURCE-DRIFT: staged source changed during analysis'
    }
}

try {
    & (Join-Path $PSScriptRoot 'Get-AtfSourceInputs.ps1') -SourceRoot $source -AsJson > $manifest
    & (Join-Path $PSScriptRoot 'Copy-AtfSourceInputs.ps1') -SourceRoot $source -Destination $stage -InputManifest $manifest
    . (Join-Path $stage 'scripts/AtfGradleNativeAnalysis.ps1')
    $result.sourceManifestSha256 = (Get-FileHash -LiteralPath $manifest).Hash.ToLowerInvariant()
    $toolchain | ConvertTo-Json -Depth 7 | Set-Content -LiteralPath (Join-Path $run 'toolchain.json') -Encoding utf8
    Save-GradleQualityResult

    $gradleRoot = Join-Path $stage 'whist-lab-app'
    $wrapper = Join-Path $gradleRoot 'gradle/wrapper/gradle-wrapper.jar'
    $envForGradle = @{JAVA_HOME=$jdkRoot; ANDROID_HOME=$sdk; ANDROID_SDK_ROOT=$sdk; GRADLE_USER_HOME=$gradleCache}
    $gradleArgs = @('-Xmx128m', '-cp', $wrapper, 'org.gradle.wrapper.GradleWrapperMain',
        '--project-dir', $gradleRoot, '--gradle-user-home', $gradleCache,
        '--project-cache-dir', (Join-Path $run 'project-cache'), '--console=plain', '--no-daemon',
        '--no-configuration-cache', '--max-workers=2',
        '--init-script', (Join-Path $gradleRoot 'gradle/quality-inventory.init.gradle'),
        '--init-script', (Join-Path $gradleRoot 'gradle/quality-tool-classpaths.init.gradle'),
        "-PatfQualityInventory=$inventory", "-PatfQualityBuildRoot=$buildRoot", "-PatfQualityToolClasspath=$tools",
        'atfQualityInventory', 'atfQualityToolClasspath')
    if ($Offline) { $gradleArgs += '--offline' }
    $result.gradle = Invoke-AtfQualityJavaProcess -Java $java -Arguments $gradleArgs -Output (Join-Path $run 'gradle') `
        -WorkingDirectory $gradleRoot -Environment $envForGradle -TimeoutSeconds $PhaseTimeoutSeconds
    if ($result.gradle.exitCode -ne 0) { throw 'QUALITY-GRADLE: compile inventory or analyzer classpath failed; inspect gradle/stdout.log and stderr.log' }
    Assert-GradleQualitySnapshot

    $readerOutput = Join-Path $run 'reader-classes'
    New-Item -ItemType Directory -Path $readerOutput | Out-Null
    $readerSource = Join-Path $stage 'atf-tests/src/main/java'
    & $javac '-encoding' 'UTF-8' '--release' '21' '-proc:none' '-classpath' $dependencyClasspath `
        '-sourcepath' $readerSource '-d' $readerOutput `
        (Join-Path $readerSource 'atf/tests/quality/gradle/GradleQualityCli.java') `
        (Join-Path $readerSource 'atf/tests/quality/cli/QualityAuditCli.java')
    if ($LASTEXITCODE -ne 0) { throw 'QUALITY-GRADLE-READER: cannot compile the governed readers' }
    $classpath = $readerOutput + [IO.Path]::PathSeparator + $dependencyClasspath
    $result.analysis = Invoke-AtfGradleNativeAnalysis -Stage $stage -Run $run -Inventory $inventory `
        -BuildRoot $buildRoot -ToolClasspath $tools -Java $java -AdmissionClasspath $classpath -TimeoutSeconds $PhaseTimeoutSeconds
    Assert-GradleQualitySnapshot
    $result.status = 'COMPLETE_WITH_REVIEWABLE_FINDINGS'
} catch {
    $result.status = 'INCOMPLETE'
    $result.failure = $_.Exception.Message
    throw
} finally {
    Save-GradleQualityResult
}
$result | ConvertTo-Json -Depth 12
