#requires -Version 7.0
param(
    [string]$RunRoot = '',
    [string]$SourceRoot = (Split-Path -Parent $PSScriptRoot),
    [string[]]$Groups = @(),
    [string]$ReuseFrom = '',
    [string]$CompilerReuseFrom = '',
    [string]$ResumeFrom = '',
    [string]$RepairFrom = '',
    [string]$RepairSourceRoot = '',
    [string]$RequiredRepairGroup = '',
    [string]$PinnedSourceInputs = '',
    [string]$AiScoreArtifactRepository = '',
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$MavenCache = (Join-Path $env:USERPROFILE '.m2/repository'),
    [string]$Maven = 'mvn',
    [string]$AndroidSdk = $(if ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { $env:ANDROID_HOME }),
    [ValidateRange(2,2147483647)][int]$InputPartCharacters = 16384,
    [string]$TestChangeControl = '',
    [switch]$AllTestChangeControls,
    [string]$TestChangeBaseRef = $env:ATF_TEST_CHANGE_BASE_REF
)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'AtfLocalPaths.ps1')
. (Join-Path $PSScriptRoot 'AtfComponentJvm.ps1')
Assert-AtfComponentJavaEnvironment
. (Join-Path $PSScriptRoot 'AtfQualificationSnapshot.ps1')
. (Join-Path $PSScriptRoot 'AtfQualificationTiming.ps1')
. (Join-Path $PSScriptRoot 'AtfComponentSelection.ps1')
. (Join-Path $PSScriptRoot 'AtfTestChangeBatch.ps1')
. (Join-Path $PSScriptRoot 'AtfTestChangeAdmission.ps1')
. (Join-Path $PSScriptRoot 'AtfComponentResume.ps1')
. (Join-Path $PSScriptRoot 'AtfComponentMaven.ps1')
. (Join-Path $PSScriptRoot 'AtfCompilerIdentity.ps1')
. (Join-Path $PSScriptRoot 'AtfComponentMavenReuse.ps1')
. (Join-Path $PSScriptRoot 'AtfLauncherCapabilities.ps1')
$sourceRoot = [IO.Path]::GetFullPath($SourceRoot)
$tempRoot = Get-AtfQualificationTempRoot $sourceRoot
if ($ResumeFrom) {
    $ResumeFrom = (Resolve-Path -LiteralPath $ResumeFrom).ProviderPath
    if (!$CompilerReuseFrom) { $CompilerReuseFrom = $ResumeFrom }
}
if ([bool]$RepairFrom -ne [bool]$RepairSourceRoot -or ($RepairFrom -and ($TestChangeControl -or $AllTestChangeControls))) {
    throw 'Component source repair requires an original attempt and its pinned source. Proof controls have independent recovery.'
}
if ($RequiredRepairGroup -and (!$RepairFrom -or $ResumeFrom)) {
    throw 'Required repair needs an original attempt and cannot be combined with same-source resume.'
}
if ($RepairFrom) {
    $RepairFrom = (Resolve-Path -LiteralPath $RepairFrom).ProviderPath
    $RepairSourceRoot = (Resolve-Path -LiteralPath $RepairSourceRoot).ProviderPath
}
$componentPrevious = if ($TestChangeControl -or $AllTestChangeControls) { '' }
    elseif ($ResumeFrom) { $ResumeFrom } else { $ReuseFrom }
$proofCommit = ''
if ($TestChangeControl -or $AllTestChangeControls) {
    if (($TestChangeControl -and ($AllTestChangeControls -or $TestChangeControl -cnotmatch '^[A-Z][A-Z0-9-]{3,79}$')) -or
            !$TestChangeBaseRef -or $ReuseFrom -or
            @($Groups | Where-Object { $_ -cne 'atf-tests' }).Count) {
        throw 'testChanges proof requires one ID or all controls, a Git baseline and the offline atf-tests selection without report reuse.'
    }
    $Groups = @('atf-tests')
    $proofCommit = & git --no-replace-objects -C $sourceRoot rev-parse --verify HEAD
    if ($LASTEXITCODE -ne 0 -or $proofCommit -cnotmatch '^[a-f0-9]{40}(?:[a-f0-9]{24})?$') {
        throw 'testChanges proof requires a local Git commit.'
    }
    $dirty = & git -C $sourceRoot status --porcelain=v1 --untracked-files=all
    if ($LASTEXITCODE -ne 0 -or $dirty) { throw 'testChanges proof requires a clean checkout.' }
}
$selection = Resolve-AtfComponentSelection $sourceRoot $Groups
$selectedMaven = @($selection.primaryComponents | Where-Object { $_.group -cin $selection.groups })
if ($RequiredRepairGroup -and $RequiredRepairGroup -cnotin @($selectedMaven.group)) {
    throw 'Required repair must name a selected Maven component collection.'
}
$selectedGradle = @($selection.gradleGroups | Where-Object { $_.group -cin $selection.groups })
$gradleRoot = if ($selectedGradle.Count) { Join-Path $sourceRoot 'whist-lab-app' } else { '' }
$launcherCapabilities = Assert-AtfLauncherCapabilities -JavaHome $JavaHome -Maven $Maven `
    -RequireMaven:([bool]($selectedMaven.Count)) -RequireNode -GradleRoot $gradleRoot
$evidenceRoot = if (-not [string]::IsNullOrWhiteSpace($env:WHIST_EVIDENCE_ROOT) -or -not $RunRoot) {
    Ensure-AtfEvidenceRoot $sourceRoot
} else { $null }
if (-not $RunRoot) {
    $RunRoot = Join-Path $evidenceRoot ('component-suites/' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '-' + [guid]::NewGuid().ToString('N').Substring(0,8))
}
$RunRoot = [IO.Path]::GetFullPath($RunRoot)
if ($RunRoot.Equals($sourceRoot,[StringComparison]::OrdinalIgnoreCase) -or
    $RunRoot.StartsWith($sourceRoot + [IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)) {
    throw 'Component reports must remain outside the source checkout.'
}
if (Test-Path -LiteralPath $RunRoot) { throw 'The run directory must be new.' }

function Invoke-MavenSelections($selections, $stage, $provenanceFile) {
    $java = if ($JavaHome) { Join-Path $JavaHome 'bin/java.exe' } else { (Get-Command java -ErrorAction Stop).Source }
    if (-not (Test-Path -LiteralPath $java -PathType Leaf)) { throw 'A complete project-compatible JDK is required.' }
    $command = Get-Command $Maven -ErrorAction Stop
    $workspace = Split-Path -Parent $stage
    $policy = Get-Content -LiteralPath (Join-Path $stage 'config/atf-governance-policy.json') -Raw | ConvertFrom-Json
    $compiler = Invoke-AtfQualificationPhase $timing 'components.compiler-identity' {
        Get-AtfComponentCompilerIdentity (Join-Path $RunRoot 'source-inputs.json') $java $command.Source $stage
    }
    $identity = $compiler.identity
    $reuseDecision = @{status='NOT_REQUESTED';reason='Compiler reuse was not requested or the environment is ineligible.'}
    $prepared = Invoke-AtfQualificationPhase $timing 'components.compiler-admission' {
        if ($compiler.eligible) {
            $own = Read-AtfPreparedComponentMaven $workspace $identity $policy.mavenModules
            if ($own) { $own } else {
                $compilerSource = if ($CompilerReuseFrom) { $CompilerReuseFrom } else { $ReuseFrom }
                Read-AtfBorrowedComponentMaven $compilerSource $workspace $identity $policy.mavenModules $tempRoot -Decision $reuseDecision
            }
        }
    }
    if (!$prepared -and ($CompilerReuseFrom -or $ReuseFrom)) {
        Write-AtfQualificationDecision $timing 'components.compiler-reuse' 'NOT_RUN' $reuseDecision.reason
    }
    $buildWork = if ($prepared -and $prepared.buildWorkspace) { $prepared.buildWorkspace } else { $workspace }
    $mavenTemp = Join-Path $workspace 'maven-process-temp'
    New-Item -ItemType Directory -Path $mavenTemp -Force | Out-Null
    function Invoke-AtfMavenWithWorkspaceTemp([scriptblock]$Action) {
        $savedTemp = $env:TEMP
        $savedTmp = $env:TMP
        try {
            $env:TEMP = $mavenTemp
            $env:TMP = $mavenTemp
            & $Action
        } finally {
            $env:TEMP = $savedTemp
            $env:TMP = $savedTmp
        }
    }
    Push-Location $stage
    try {
        Invoke-AtfQualificationPhase $timing 'components.preparation-snapshot' {
            Assert-AtfQualificationSnapshot $snapshot $stage $sourceRoot
        }
        $classpathFile = Join-Path $buildWork 'component-classpath.txt'
        if ($prepared) {
            $repository = $prepared.repository
            $mavenReceipt = $prepared.receipt
            if ($prepared.buildWorkspace) { Write-AtfComponentMavenReference $workspace $prepared $identity }
            foreach ($name in 'maven-cache','maven-compile') {
                Write-AtfQualificationDecision $timing "components.$name" 'REUSED' 'Verified Maven preparation and classpath.'
            }
        } else {
            $repository = Join-Path $workspace 'maven-repository'
            $retry = Test-Path -LiteralPath $repository
            if ($retry) { $repository += '-' + [guid]::NewGuid().ToString('N').Substring(0,8) }
            Invoke-AtfQualificationPhase $timing 'components.maven-cache' {
                New-Item -ItemType Directory -Path $repository | Out-Null
                if (Test-Path -LiteralPath $MavenCache -PathType Container) {
                    & robocopy $MavenCache $repository /E /XJ /R:1 /W:1 /XD atf .locks /XF *.lock *.tmp *.lastUpdated /NFL /NDL /NJH /NJS /NP *> (Join-Path $RunRoot 'copy-cache.log')
                    if ($LASTEXITCODE -gt 7) { throw 'Maven cache copying failed.' }
                }
            }
            $compileExit = Invoke-AtfQualificationPhase $timing 'components.maven-compile' {
                Invoke-AtfMavenWithWorkspaceTemp {
                    [string[]]$goals = @(if ($retry) { @('clean','install') } else { 'install' })
                    & $Maven -B -o -ntp "-Dmaven.repo.local=$repository" '-DskipTests' @goals *> (Join-Path $RunRoot 'compile.log')
                    $LASTEXITCODE
                }
            } -ExitCode
            if ($compileExit -ne 0) { throw "Compilation failed: $RunRoot/compile.log" }
            Invoke-AtfQualificationPhase $timing 'components.post-compile-snapshot' {
                Assert-AtfQualificationSnapshot $snapshot $stage $sourceRoot
            }
            Copy-Item -LiteralPath (Join-Path $RunRoot 'source-inputs.json') -Destination (Join-Path $workspace 'compiler-source-inputs.json')
            $sealCost = $null
            $outputFingerprint = Invoke-AtfQualificationPhase $timing 'components.compiler-output-seal' {
                Get-AtfComponentMavenFingerprint $workspace $repository $policy.mavenModules -Measurement ([ref]$sealCost)
            }
            Write-AtfComponentJson (Join-Path $RunRoot 'compiler-output-cost.json') $sealCost
            $mavenReceipt = [ordered]@{
                schemaVersion=2;identity=$identity;repo=(Split-Path -Leaf $repository)
                compilerFingerprint=$compiler.compilerFingerprint;toolFingerprint=$compiler.toolFingerprint
                inputManifestSha256=(Get-FileHash -LiteralPath (Join-Path $workspace 'compiler-source-inputs.json')).Hash.ToLowerInvariant()
                buildFingerprint=$outputFingerprint
                classpathSha256=$null
            }
            $receiptCost = $null
            Write-AtfComponentJson (Join-Path $workspace 'component-maven.json') $mavenReceipt -Measurement ([ref]$receiptCost)
            Write-AtfComponentJson (Join-Path $RunRoot 'compiler-receipt-initial-cost.json') $receiptCost
        }
        if ($prepared -and $prepared.classpathReady) {
            Write-AtfQualificationDecision $timing 'components.maven-classpath' 'REUSED' 'Verified classpath.'
        } else {
            if (Test-Path -LiteralPath $classpathFile) { Remove-Item -LiteralPath $classpathFile }
            $classpathExit = Invoke-AtfQualificationPhase $timing 'components.maven-classpath' {
                Invoke-AtfMavenWithWorkspaceTemp {
                    & $Maven -B -o -ntp "-Dmaven.repo.local=$repository" -pl atf-tests 'org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath' '-DincludeScope=test' "-Dmdep.outputFile=$classpathFile" *> (Join-Path $RunRoot 'classpath.log')
                    $LASTEXITCODE
                }
            } -ExitCode
            if ($classpathExit -ne 0) { throw "Classpath-ul nu a fost rezolvat: $RunRoot/classpath.log" }
            $mavenReceipt.classpathSha256 = (Get-FileHash -LiteralPath $classpathFile).Hash
            $receiptCost = $null
            Write-AtfComponentJson (Join-Path $workspace 'component-maven.json') $mavenReceipt -Measurement ([ref]$receiptCost)
            Write-AtfComponentJson (Join-Path $RunRoot 'compiler-receipt-classpath-cost.json') $receiptCost
        }
        $entries = @($policy.mavenModules | ForEach-Object { Join-Path $buildWork "project/$_/target/test-classes" })
        $entries += @($policy.mavenModules | ForEach-Object { Join-Path $buildWork "project/$_/target/classes" })
        $classpath = ($entries + @((Get-Content -LiteralPath $classpathFile -Raw).Trim())) -join [IO.Path]::PathSeparator
        $suiteTemp = Join-Path $workspace 'component-jvm-temp'
        New-Item -ItemType Directory -Path $suiteTemp -Force | Out-Null
        $suiteJvm = @(Get-AtfComponentJvmArguments -InputPartCharacters $InputPartCharacters -SourceRoot $sourceRoot `
            -TempDirectory $suiteTemp)
        if ($TestChangeControl -or $AllTestChangeControls) {
            Write-AtfComponentJson (Join-Path $workspace 'proof-compiler-context.json') $mavenReceipt
        }
        if ($AllTestChangeControls) {
            $proofRunner = 'atf.tests.execution.components.TestChangeProofExecution'
            $proofJvm = $suiteJvm + @('-cp', $classpath, $proofRunner)
            Invoke-AtfTestChangeBatch -RunRoot $RunRoot -ReadPlan {
                $planOutput = & $java @proofJvm --list $sourceRoot $TestChangeBaseRef $proofCommit 2>> (Join-Path $RunRoot 'test-change-plan.log')
                if ($LASTEXITCODE -ne 0) { throw 'testChanges selection failed. Inspect test-change-plan.log.' }
                $planRows = ($planOutput -join [Environment]::NewLine) | ConvertFrom-Json -AsHashtable
                foreach ($planRow in @($planRows)) { $planRow }
            } -RunControl {
                param($id, $output, $previous)
                Invoke-AtfQualificationPhase $timing "components.test-change.$id" {
                    $controlArguments = @($sourceRoot, $stage, $output, $provenanceFile, $TestChangeBaseRef, $id, $proofCommit)
                    if ($previous) { $controlArguments += $previous }
                    & $java @proofJvm @controlArguments *> (Join-Path $RunRoot "test-change-$id.log")
                    $LASTEXITCODE
                } -ExitCode
            } -CheckSnapshot {
                Invoke-AtfQualificationPhase $timing 'components.snapshot-recheck' {
                    Assert-AtfQualificationSnapshot $snapshot $stage $sourceRoot
                }
            } -PreviousRoot $ResumeFrom
            return
        }
        foreach ($gate in $selections) {
            $selection = if ($TestChangeControl) { $TestChangeControl } else { $gate.group }
            $destination = Join-Path $RunRoot $selection
            $arguments = if ($TestChangeControl) {
                @('atf.tests.execution.components.TestChangeProofExecution', $sourceRoot, $stage, $destination,
                    $provenanceFile, $TestChangeBaseRef, $TestChangeControl, $proofCommit)
            } else {
                @('atf.tests.execution.components.ComponentSuiteExecution', $gate.suite, $destination, $provenanceFile, $stage)
            }
            if ($TestChangeControl -and $ResumeFrom) {
                $previousControlPath = Join-Path $ResumeFrom $TestChangeControl
                try {
                    $previousControl = Get-Item -LiteralPath $previousControlPath -Force -ErrorAction Stop
                } catch [System.Management.Automation.ItemNotFoundException] {
                    $previousControl = $null
                }
                if ($previousControl) {
                    if (!$previousControl.PSIsContainer -or ($previousControl.Attributes -band [IO.FileAttributes]::ReparsePoint)) {
                        throw 'TEST-CHANGE-RESUME-ORIGINAL: the original control must be a direct directory'
                    }
                    $arguments += $previousControl.FullName
                }
            }
            if (!$TestChangeControl -and $ResumeFrom) {
                $previousSelection = Join-Path $ResumeFrom $gate.group
                if (Test-Path -LiteralPath (Join-Path $previousSelection 'invocation-checkpoint.json') -PathType Leaf) {
                    $arguments += $previousSelection
                }
            }
            if ($RepairFrom -and $arguments.Count -eq 5 -and (!$RequiredRepairGroup -or $RequiredRepairGroup -ceq $gate.group)) {
                $repairFlag = if ($RequiredRepairGroup) { '--require-repair' } else { '--repair' }
                $arguments += @($repairFlag, (Join-Path $RepairFrom $gate.group), $RepairSourceRoot,
                    (Join-Path $RunRoot 'source-inputs.json'))
            }
            Push-Location (Join-Path $stage $gate.module)
            $savedSuiteTemp = $env:TEMP
            $savedSuiteTmp = $env:TMP
            try {
                $env:TEMP = $suiteTemp
                $env:TMP = $suiteTemp
                $exit = Invoke-AtfQualificationPhase $timing ("components.run." + $gate.group) {
                    & $java @suiteJvm -cp $classpath @arguments *> (Join-Path $RunRoot ($gate.group + '.log'))
                    $LASTEXITCODE
                } -ExitCode
            } finally {
                $env:TEMP = $savedSuiteTemp
                $env:TMP = $savedSuiteTmp
                Pop-Location
            }
            $receipt = Join-Path $destination 'execution.json'
            $result = [pscustomobject]@{module=$gate.group;suite=$gate.suite;exitCode=$exit;receipt=if(Test-Path -LiteralPath $receipt){Get-Content -LiteralPath $receipt -Raw | ConvertFrom-Json}else{$null}}
            if (!$TestChangeControl) { Save-AtfComponentCheckpoint @($result) }
            $result
        }
    } finally {
        Pop-Location
        if ($prepared -and $prepared.lease) { $prepared.lease.Dispose() }
    }
}

function Read-AtfGradleResults($Selections, [string]$Journal) {
    $checkpoint = Get-Content -LiteralPath $Journal -Raw | ConvertFrom-Json
    foreach ($item in $Selections) {
        $row = $checkpoint.results | Where-Object module -ceq $item.group
        $report = Join-Path $RunRoot "$($item.group)/component-report.html"
        if ($row -and (Test-Path -LiteralPath $report -PathType Leaf) -and
            (Get-FileHash -LiteralPath $report).Hash.ToLowerInvariant() -ceq $row.receipt.reportSha256) {
            $row
        } else {
            [pscustomobject]@{module=$item.group;suite=$item.selection;exitCode=1;receipt=$null}
        }
    }
}

New-Item -ItemType Directory -Path $RunRoot | Out-Null
$launcherCapabilities | ConvertTo-Json -Depth 7 | Set-Content -LiteralPath (Join-Path $RunRoot 'launcher-capabilities.json') -Encoding utf8
$timing = New-AtfQualificationTiming 'components' (Join-Path $RunRoot 'timing.json')
function Assert-ComponentTestChangeAdmission([string]$Receipt) {
    Invoke-AtfTestChangeAdmission -SourceRoot $sourceRoot -BaseRef $TestChangeBaseRef -TempRoot $tempRoot `
        -JavaHome $JavaHome -MavenCache $MavenCache -ReceiptFile (Join-Path $RunRoot $Receipt) `
        -GenerateProofs:([bool]($TestChangeControl -or $AllTestChangeControls)) -Control $TestChangeControl
}
Invoke-AtfQualificationPhase $timing 'components.test-change-admission' {
    Assert-ComponentTestChangeAdmission 'test-change-admission.json'
}
Invoke-AtfQualificationPhase $timing 'components.metadata-preflight' {
    Assert-AtfQualificationMetadata $sourceRoot $RunRoot $tempRoot $JavaHome $MavenCache
}
$work = if ($ResumeFrom) { Get-AtfResumeComponentWorkspace $ResumeFrom $tempRoot } else {
    (New-Item -ItemType Directory -Path (Join-Path $tempRoot ('whist-component-suites-' + [guid]::NewGuid().ToString('N')))).FullName
}
$workspaceLock = Open-AtfQualificationWorkspace $work
try {
    $stage = Join-Path $work 'project'
    if ($ResumeFrom) {
        $snapshot = Invoke-AtfQualificationPhase $timing 'components.resume-validation' {
            Restore-AtfComponentSnapshot $ResumeFrom $work $sourceRoot $PinnedSourceInputs
        }
        [IO.File]::WriteAllText((Join-Path $RunRoot 'source-inputs.json'),$snapshot.source)
        [IO.File]::WriteAllText((Join-Path $RunRoot 'release-inputs.json'),$snapshot.release)
        Write-AtfQualificationDecision $timing 'components.snapshot-preflight' 'REUSED' 'Verified live and staged snapshot.'
        if ($selection.includeReleasePayload -and !$snapshot.includeReleasePayload) {
            throw 'COMPONENT_RESUME_RELEASE_SNAPSHOT_REQUIRED'
        }
    } else {
        New-Item -ItemType Directory -Path $stage | Out-Null
        $snapshot = Invoke-AtfQualificationPhase $timing 'components.snapshot-preflight' {
            New-AtfQualificationSnapshot $sourceRoot $stage $RunRoot $PinnedSourceInputs $timing $selection.includeReleasePayload
        }
    }
    Invoke-AtfQualificationPhase $timing 'components.selection-recheck' {
        Assert-AtfComponentSelectionSnapshot $stage $selection
    }
    Invoke-AtfQualificationPhase $timing 'components.metadata-recheck' {
        $metadataRoot = if ($snapshot.includeReleasePayload) { $stage } else { $sourceRoot }
        Assert-AtfMetadataSnapshot $metadataRoot $RunRoot
    }
    Invoke-AtfQualificationPhase $timing 'components.test-change-recheck' {
        Assert-ComponentTestChangeAdmission 'test-change-admission-recheck.json'
    }
    $primaryComponents = $selection.primaryComponents
    $gradleGroups = $selection.gradleGroups
    $selectedGroups = $selection.groups
    $handoffGroups = @($primaryComponents.group) + @($gradleGroups.group)

    $fingerprint = Get-AtfInputFingerprint $snapshot.source
    $releaseFingerprint = Get-AtfInputFingerprint $snapshot.release
    $qualificationContext = Get-AtfQualifiedCatalogContext $snapshot
    $libraries = @($snapshot.source | ConvertFrom-Json | Where-Object {$_.path -like 'lib/*.jar'})
    $provenance = [ordered]@{schemaVersion=2;qualificationContext=$qualificationContext;kind='live-source-components';apkQualification=$false;androidExecution=$false;observedUtc=[DateTime]::UtcNow.ToString('o');sourceFingerprint=$fingerprint;inputCount=$snapshot.inputCount;inputManifest='source-inputs.json';inputPartCharacters=$InputPartCharacters;libraries=$libraries
        releaseFingerprint=$releaseFingerprint;releaseInputManifest='release-inputs.json';includeReleasePayload=$snapshot.includeReleasePayload}
    if ($componentPrevious) { $provenance.componentReuseAttempt = [Guid]::NewGuid().ToString('D') }
    $provenanceReceipt = Join-Path $RunRoot 'source-provenance.json'
    $provenance | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath $provenanceReceipt -Encoding utf8
    $provenanceFingerprint = (Get-FileHash -LiteralPath $provenanceReceipt -Algorithm SHA256).Hash.ToLowerInvariant()
    Write-AtfComponentWorkspace $RunRoot $work $snapshot
    $completedComponents = [Collections.Generic.List[object]]::new()
    $checkpointFile = Join-Path $RunRoot 'component-checkpoint.json'
    $boundReuse = $null
    $reused = @()
    function Save-AtfComponentCheckpoint([object[]]$Rows) {
        foreach ($row in $Rows) { $completedComponents.Add($row) }

        # Accepted only by ResumeFrom after revalidating both inventories and every reused report.
        $checkpoint = [ordered]@{
            schemaVersion=2;qualificationContext=$qualificationContext;kind='live-source-components';apkQualification=$false
            sourceFingerprint=$fingerprint;provenanceReceiptSha256=$provenanceFingerprint;inputManifest='source-inputs.json'
            sourceStable=$true;inputCount=$snapshot.inputCount;releaseFingerprint=$releaseFingerprint;releaseInputManifest='release-inputs.json'
            includeReleasePayload=$snapshot.includeReleasePayload
            status=if (@($completedComponents | Where-Object exitCode -ne 0).Count) {'FAIL'} else {'PASS'}
            results=$completedComponents.ToArray()
        }
        if ($boundReuse) {
            $checkpoint.componentReusePlanSha256 = $boundReuse.sha256
            $checkpoint.reusedGroups = @($reused | ForEach-Object {$_.group})
        }
        Write-AtfComponentJson $checkpointFile $checkpoint
    }
    if ($componentPrevious) {
        $reuseTool = Join-Path $stage 'atf-tests/tools/prepare-component-reuse.mjs'
        $boundReuse = Invoke-AtfQualificationPhase $timing 'components.reuse-check' {
            $recovery = @(if ($ResumeFrom) { '--resume' })
            if ($ResumeFrom -and $ReuseFrom) { $recovery += @('--fallback', [IO.Path]::GetFullPath($ReuseFrom)) }
            $expected = & node $reuseTool $RunRoot ([IO.Path]::GetFullPath($componentPrevious)) @recovery @('--source-root',$stage) @handoffGroups
            if ($LASTEXITCODE -ne 0) { throw 'Previous evidence verification failed.' }
            $file = Join-Path $RunRoot 'component-reuse.json'
            $bytes = [IO.File]::ReadAllBytes($file)
            $sha256 = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant()
            if ($expected -isnot [string] -or $sha256 -cne $expected) { throw 'COMPONENT_REUSE_PLAN_CHECKSUM' }
            $plan = [Text.Encoding]::UTF8.GetString($bytes) | ConvertFrom-Json
            if ($plan.schemaVersion -ne 3 -or $plan.attempt.id -cne $provenance.componentReuseAttempt `
                    -or $plan.attempt.provenanceSha256 -cne $provenanceFingerprint) { throw 'COMPONENT_REUSE_ATTEMPT_BINDING' }
            @{path=$file;sha256=$sha256;decisions=$plan.decisions}
        }
        $reused = @($boundReuse.decisions | Where-Object {$_.decision -in @('MATCH','REUSE')})
    }
    # Persist the bound plan before Maven setup or the first selected suite can be interrupted.
    if (!$TestChangeControl -and !$AllTestChangeControls) { Save-AtfComponentCheckpoint @() }
    foreach ($group in $reused) {
        Write-AtfQualificationDecision $timing ("components.run." + $group.group) 'REUSED' $group.decision
    }
    $groupsToRun = @($selectedGroups | Where-Object {$_ -cnotin @($reused.group)})
    if ($RequiredRepairGroup -and $RequiredRepairGroup -cnotin $groupsToRun) {
        throw 'Required repair unexpectedly matched an existing collection.'
    }
    $mavenSelections = @($primaryComponents | Where-Object {$_.group -cin $groupsToRun})
    $gradleSelections = @($gradleGroups | Where-Object {$_.group -cin $groupsToRun})

    $gradleBatch = $null
    $results = @()
    if ($groupsToRun.Count) {
        $provenanceFile = Join-Path $work 'execution-provenance.json'
        Copy-Item -LiteralPath $provenanceReceipt -Destination $provenanceFile

        $savedTiming = $env:ATF_RELEASE_STAGE_TIMING_ROOT
        $savedJavaHome = $env:JAVA_HOME
        $savedAndroidHome = $env:ANDROID_HOME
        $savedAndroidSdkRoot = $env:ANDROID_SDK_ROOT
        $savedEvidenceRoot = $env:WHIST_EVIDENCE_ROOT
        $savedFixtureDiagnostics = $env:WHIST_FIXTURE_DIAGNOSTICS
        try {
            $env:ATF_RELEASE_STAGE_TIMING_ROOT = $RunRoot
            if ($JavaHome) { $env:JAVA_HOME = $JavaHome }
            $fixtureDiagnosticsRoot = Join-Path $RunRoot 'fixture-diagnostics'
            New-Item -ItemType Directory -Path $fixtureDiagnosticsRoot -Force | Out-Null
            $env:WHIST_EVIDENCE_ROOT = $RunRoot
            $env:WHIST_FIXTURE_DIAGNOSTICS = $fixtureDiagnosticsRoot
            if ($mavenSelections.Count) {
                if (@($mavenSelections | Where-Object group -ceq 'atf-tests-android').Count) {
                    $AndroidSdk = Get-AtfAndroidSdkRoot $AndroidSdk
                    $androidJar = Join-Path $AndroidSdk 'platforms/android-36/android.jar'
                    if (-not (Test-Path -LiteralPath $androidJar -PathType Leaf)) {
                        throw 'Android API 36 is required by the Android component fixture selection.'
                    }
                    $env:ANDROID_HOME = [IO.Path]::GetFullPath($AndroidSdk)
                    $env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
                }
                if ($AllTestChangeControls) {
                    $proofRoot = Invoke-MavenSelections $mavenSelections $stage $provenanceFile
                    Write-Output "PASS: $proofRoot"
                    return
                }
                $results += @(Invoke-MavenSelections $mavenSelections $stage $provenanceFile)
            }
            if ($gradleSelections.Count) {
                $coreOnly = $gradleSelections.Count -eq 1 -and $gradleSelections[0].group -ceq 'whist-lab-app-card-table-core'
                $aiOnly = $gradleSelections.Count -eq 1 -and $gradleSelections[0].group -ceq 'whist-lab-app-ai'
                if (-not ($coreOnly -or $aiOnly)) {
                    $AndroidSdk = Get-AtfAndroidSdkRoot $AndroidSdk
                    $env:ANDROID_HOME = [IO.Path]::GetFullPath($AndroidSdk)
                    $env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
                    if (-not (Test-Path -LiteralPath (Join-Path $AndroidSdk 'platforms/android-36/android.jar') -PathType Leaf)) {
                        throw 'Android SDK platform 36 is required for application Gradle selections.'
                    }
                }
                $gradle = Join-Path $stage 'whist-lab-app/gradlew.bat'
                $tasks = @($gradleSelections.path)
                $checkpointPlan = Join-Path $RunRoot 'gradle-checkpoint-plan.json'
                $taskBindings = [ordered]@{}
                foreach ($item in $gradleSelections) {
                    $taskBindings[$item.path] = @{group=$item.group;selection=$item.selection}
                }
                Write-AtfComponentJson $checkpointPlan @{tasks=$taskBindings}
                Save-AtfComponentCheckpoint @()
                $arguments = @('--no-daemon', '--offline', '--console=plain', '--continue', '--no-parallel') + $tasks +
                    @("-Pwhist.auditOutput=$RunRoot", "-Pwhist.auditSource=$fingerprint", "-Pwhist.auditCheckpoint=$checkpointPlan")
                if ($tasks.Count -eq 1 -and $tasks[0] -ceq $uiTask) { $arguments += '-Pcardui.only=component' }
                if ($coreOnly) { $arguments += '-Pcardui.only=core' }
                if ($tasks -ccontains ':ai-lab:test') { $arguments += '-Pwhist.independentScoreComponent=true' }
                if ($aiOnly) { $arguments += @('-p', (Join-Path $stage 'whist-lab-app/algorithm-build')) }
                if ($AiScoreArtifactRepository -and $aiOnly) {
                    $artifacts = (Resolve-Path -LiteralPath $AiScoreArtifactRepository).ProviderPath
                    $arguments += "-Pwhist.ai.artifactRepository=$artifacts"
                }
                $log = Join-Path $RunRoot 'gradle-components.log'
                Push-Location (Join-Path $stage 'whist-lab-app')
                try {
                    $clock = [Diagnostics.Stopwatch]::StartNew()
                    $exit = Invoke-AtfQualificationPhase $timing 'components.gradle-batch' {
                        & $gradle @arguments *> $log
                        $LASTEXITCODE
                    } -ExitCode
                    $clock.Stop()
                } finally { Pop-Location }
                $gradleBatch = [ordered]@{tasks=$tasks;exitCode=$exit;elapsedSeconds=[Math]::Round($clock.Elapsed.TotalSeconds,3);log='gradle-components.log'}
                $batchResults = @(Invoke-AtfQualificationPhase $timing 'components.gradle-extent-evidence' {
                    Read-AtfGradleResults $gradleSelections $checkpointFile
                })
                if ($exit -ne 0 -and @($batchResults | Where-Object exitCode -ne 0).Count -eq 0) {
                    throw "Gradle failed outside validated selections. Resume from the checkpoint and inspect $log."
                }
                $results += $batchResults
            }
        } finally {
            $env:ATF_RELEASE_STAGE_TIMING_ROOT = $savedTiming
            $env:JAVA_HOME = $savedJavaHome
            $env:ANDROID_HOME = $savedAndroidHome
            $env:ANDROID_SDK_ROOT = $savedAndroidSdkRoot
            $env:WHIST_EVIDENCE_ROOT = $savedEvidenceRoot
            $env:WHIST_FIXTURE_DIAGNOSTICS = $savedFixtureDiagnostics
        }
    }

    $snapshotDifferences = @(Invoke-AtfQualificationPhase $timing 'components.snapshot-recheck' {
        Get-AtfSnapshotDifferences $snapshot $stage $sourceRoot -CaptureRoot $RunRoot | ForEach-Object {
            ConvertTo-AtfPortableDiagnostic $_ $sourceRoot $stage $work $RunRoot
        }
    })
    $stable = $snapshotDifferences.Count -eq 0
    $selectedReuse = @($reused | Where-Object { $_.group -cin $selectedGroups })
    $passed = $stable -and ($results.Count + $selectedReuse.Count) -eq $selectedGroups.Count -and @($results | Where-Object {$_.exitCode -ne 0}).Count -eq 0
    if ($TestChangeControl) {
        $directory = Join-Path $RunRoot $TestChangeControl
        if (!$passed) { throw "Proof $TestChangeControl failed; inspect $RunRoot/atf-tests.log and timing.json." }
        Move-Item -LiteralPath (Join-Path $directory 'proof.pending.json') -Destination (Join-Path $directory 'proof.json')
        Write-Output "PASS: $directory/proof.json"
        return
    }
    $androidComponentsReceipt = if ($results.Count) { 'source-component-run.json' } elseif ($reused.Count) {
        'snapshots/' + $reused[0].componentEvidenceOrigin + '/source-component-run.json'
    }
    $run = [ordered]@{
        schemaVersion=2;qualificationContext=$qualificationContext;kind='live-source-components';apkQualification=$false
        sourceFingerprint=$fingerprint;provenanceReceiptSha256=$provenanceFingerprint;inputManifest='source-inputs.json'
        sourceStable=$stable;status=if($passed){'PASS'}else{'FAIL'};stage='isolated-staging-copy';inputCount=$snapshot.inputCount
        releaseFingerprint=$releaseFingerprint;releaseInputManifest='release-inputs.json';includeReleasePayload=$snapshot.includeReleasePayload;snapshotDifferences=$snapshotDifferences
        results=$results;reusedGroups=@($reused | ForEach-Object {$_.group});gradleBatch=$gradleBatch
        androidComponentsReceipt=$androidComponentsReceipt
    }
    if ($boundReuse) {
        if ((Get-FileHash -LiteralPath $boundReuse.path -Algorithm SHA256).Hash.ToLowerInvariant() -cne $boundReuse.sha256) {
            throw 'COMPONENT_REUSE_PLAN_CHECKSUM'
        }
        $run.componentReusePlanSha256 = $boundReuse.sha256
    }
    $sourceCheck = Join-Path $RunRoot 'source-snapshot-check.json'
    if (Test-Path -LiteralPath $sourceCheck -PathType Leaf) {
        $run.sourceCheckReceipt = 'source-snapshot-check.json'
        $run.sourceCheckReceiptSha256 = (Get-FileHash -LiteralPath $sourceCheck -Algorithm SHA256).Hash.ToLowerInvariant()
    }
    Write-AtfComponentJson (Join-Path $RunRoot 'source-component-run.json') $run
    $lines = @('# Component reports for the pinned source','','## Overview','','Each newly executed selection has its own Extent report and execution receipt. These results qualify the pinned source; APK qualification and native Android flows have separate evidence.','','| Selection | Execution | Report | Metadata |','|---|---|---|---|')
    foreach ($group in ($selectedGroups + @($reused.group) | Select-Object -Unique)) {
        $origin = $reused | Where-Object {$_.group -ceq $group}
        $mode = if ($origin) { $origin.decision } else { 'RUN' }
        $reportPath = $group + '/component-report.html'
        $receiptPath = $group + '/execution.json'
        $lines += "| $group | $mode | [Extent]($reportPath) | [Execution]($receiptPath) |"
    }
    $lines += @('','The source manifest, provenance and aggregate receipt bind each new execution to the pinned source fingerprint. The reuse plan records each selection decision and its original evidence directory. JUnit XML files remain temporary inputs to the audited report.')
    $lines | Set-Content -LiteralPath (Join-Path $RunRoot 'README.md') -Encoding utf8
    foreach ($logFile in Get-ChildItem -LiteralPath $RunRoot -File -Filter '*.log') {
        $content = [IO.File]::ReadAllText($logFile.FullName)
        $portable = ConvertTo-AtfPortableDiagnostic $content $sourceRoot $stage $work $RunRoot
        [IO.File]::WriteAllText($logFile.FullName, $portable, [Text.UTF8Encoding]::new($false))
    }
    if (-not $passed) { throw "Execution, HTML coverage or source stability failed. Inspect $RunRoot/source-component-run.json and $stage." }
    Write-Output "PASS: $RunRoot/README.md"
} finally { $workspaceLock.Dispose() }
