# Native quality findings remain advisory; producer failures and incomplete input coverage are fatal.
function Invoke-AtfGradleNativeAnalysis {
    param([string]$Stage, [string]$Run, [string]$BuildRoot, [string]$Inventory, [string]$ToolClasspath,
        [string]$Java, [string]$AdmissionClasspath, [int]$HeapMb = 768, [int]$TimeoutSeconds = 600)
    $ErrorActionPreference = 'Stop'
    $native = Join-Path $Run 'native'
    New-Item -ItemType Directory -Path $native | Out-Null
    $inventoryOutput = Join-Path $native 'inventory'
    $admissionVm = @('-Xms32m', '-Xmx256m', '-XX:+UseSerialGC', '-Dfile.encoding=UTF-8', '-cp', $AdmissionClasspath)
    $admission = Invoke-AtfQualityJavaProcess -Java $Java -WorkingDirectory $native -Output $inventoryOutput `
        -Arguments ($admissionVm + @('atf.tests.quality.gradle.GradleQualityCli','inventory',$Stage,$BuildRoot,$Inventory)) `
        -TimeoutSeconds $TimeoutSeconds
    if ($admission.exitCode -ne 0) { throw 'QUALITY-GRADLE-COVERAGE: compiler inventory was rejected; see native/inventory/stderr.log' }
    $compilations = @(Get-Content -LiteralPath (Join-Path $inventoryOutput 'stdout.log') -Raw | ConvertFrom-Json -NoEnumerate)
    if ($compilations.Count -eq 1 -and $compilations[0] -is [array]) { $compilations = $compilations[0] }
    $tools = Read-AtfGradleQualityTools $ToolClasspath
    $androidRuntime = Get-AtfGradleAndroidRuntime -Java $Java -Compilations $compilations
    $reports = [Collections.Generic.List[object]]::new()
    $arguments = @{Java=$Java; AdmissionVm=$admissionVm; Native=$native; Tools=$tools; Stage=$Stage;
        HeapMb=$HeapMb; TimeoutSeconds=$TimeoutSeconds; AndroidRuntime=$androidRuntime}
    foreach ($module in ($compilations | Group-Object -Property module)) {
        $name = $module.Name.TrimStart(':')
        $sources = @($module.Group | ForEach-Object { $_.sources } | Sort-Object -Unique -CaseSensitive)
        $dependencies = @($module.Group | ForEach-Object { $_.classes; $_.dependencies } | Select-Object -Unique)
        if ($sources.Count -gt 0) {
            foreach ($tool in @('checkstyle','pmd','cpd')) {
                $reports.Add((Invoke-AtfGradleQualityTool @arguments -Tool $tool -Module $name `
                    -Sources $sources -Dependencies $dependencies))
            }
        }
        foreach ($compile in $module.Group) {
            if ($compile.sources.Count -gt 0) {
                $reports.Add((Invoke-AtfGradleQualityTool @arguments -Tool 'spotbugs' -Module $name -Compilation $compile.task `
                    -Sources $compile.sources -Bytecode $compile.classes -Dependencies $compile.dependencies))
            }
        }
    }
    return [ordered]@{
        inventorySha256=(Get-FileHash -LiteralPath $Inventory).Hash.ToLowerInvariant()
        authoredFiles=@($compilations | ForEach-Object { $_.sources } | Sort-Object -Unique -CaseSensitive).Count
        compilations=@($compilations)
        androidSpotBugsRuntime=$androidRuntime
        producerArtifacts=@($tools.Values | ForEach-Object { $_ } | Sort-Object -Unique -CaseSensitive | ForEach-Object {
            [ordered]@{path=$_;sha256=(Get-FileHash -LiteralPath $_).Hash.ToLowerInvariant()}
        })
        reports=@($reports.ToArray())
    }
}

function Test-AtfGradleAndroidClasspath([string[]]$Paths) {
    return [bool]($Paths | Where-Object { [IO.Path]::GetFileName($_) -ceq 'android.jar' } | Select-Object -First 1)
}

function Get-AtfGradleAndroidRuntime([string]$Java, [object[]]$Compilations) {
    if (-not (Test-AtfGradleAndroidClasspath @($Compilations | ForEach-Object { $_.dependencies }))) { return $null }
    $javaHome = Split-Path -Parent (Split-Path -Parent $Java)
    $provider = Join-Path $javaHome 'lib/jrt-fs.jar'
    $image = Join-Path $javaHome 'lib/modules'
    foreach ($artifact in @($provider,$image)) {
        Assert-AtfDirectSourcePath $artifact
        if (-not (Test-Path -LiteralPath $artifact -PathType Leaf)) {
            throw "QUALITY-GRADLE-RUNTIME: SpotBugs requires the selected JDK runtime image: $artifact"
        }
    }
    return [ordered]@{provider=$provider; images=@(Get-FileHash -LiteralPath $provider,$image -Algorithm SHA256)}
}

function Read-AtfGradleQualityTools([string]$ToolClasspath) {
    $lines = @(Get-Content -LiteralPath $ToolClasspath)
    if ($lines.Count -lt 2 -or $lines[0] -cne "tool`tpath") { throw 'QUALITY-GRADLE-ENGINE: invalid classpath inventory' }
    $tools = [ordered]@{checkstyle=[Collections.Generic.List[string]]::new();pmd=[Collections.Generic.List[string]]::new();
        spotbugs=[Collections.Generic.List[string]]::new()}
    foreach ($row in $lines[1..($lines.Count - 1)]) {
        $columns = $row.Split("`t")
        if ($columns.Count -ne 2 -or $tools.Keys -cnotcontains $columns[0] -or
                -not [IO.Path]::IsPathFullyQualified($columns[1]) -or $columns[1] -cnotlike '*.jar' -or
                -not (Test-Path -LiteralPath $columns[1] -PathType Leaf) -or $tools[$columns[0]].Contains($columns[1])) {
            throw 'QUALITY-GRADLE-ENGINE: invalid or repeated runtime artifact'
        }
        Assert-AtfDirectSourcePath $columns[1]
        $tools[$columns[0]].Add($columns[1])
    }
    $identity = [ordered]@{checkstyle=@('checkstyle-14.5.0.jar');pmd=@('pmd-cli-7.17.0.jar','pmd-java-7.17.0.jar');
        spotbugs=@('spotbugs-4.10.5.jar')}
    foreach ($entry in $identity.GetEnumerator()) {
        $filenames = @($tools[$entry.Key] | ForEach-Object { [IO.Path]::GetFileName($_) })
        foreach ($filename in $entry.Value) {
            if (@($filenames | Where-Object { $_ -ceq $filename }).Count -ne 1) {
                throw "QUALITY-GRADLE-ENGINE: missing pinned runtime $filename"
            }
        }
    }
    return $tools
}

function Invoke-AtfGradleQualityTool {
    param([string]$Java, [string[]]$AdmissionVm, [string]$Native, [Collections.IDictionary]$Tools, [string]$Stage,
        [int]$HeapMb, [int]$TimeoutSeconds, [string]$Tool, [string]$Module, [string]$Compilation,
        [string[]]$Sources, [string[]]$Bytecode = @(), [string[]]$Dependencies, [Collections.IDictionary]$AndroidRuntime)
    $label = "$Module-$Tool"
    if ($Compilation) { $label += "-$Compilation" }
    $report = Join-Path $Native "$label.xml"
    $sourceList = Join-Path $Native "$label-sources.txt"
    $encoding = [Text.UTF8Encoding]::new($false)
    [IO.File]::WriteAllLines($sourceList, $Sources, $encoding)
    $engine = if ($Tool -ceq 'cpd') { 'pmd' } else { $Tool }
    $engineVm = @('-Xms32m',"-Xmx${HeapMb}m",'-XX:+UseSerialGC','-Dfile.encoding=UTF-8','-cp',
        ($Tools[$engine] -join [IO.Path]::PathSeparator))
    $pmdCli = 'net.sourceforge.pmd.cli.PmdCli'
    $pmdInputs = @('--format','xml','--report-file',$report,'--file-list',$sourceList,'--no-fail-on-violation')
    $toolArgs = switch -CaseSensitive ($Tool) {
        'checkstyle' {
            @('com.puppycrawl.tools.checkstyle.Main','-c',(Join-Path $Stage 'config/quality/checkstyle.xml'),'-f','xml','-o',$report) + $Sources
        }
        'pmd' {
            @($pmdCli,'check','--rulesets',(Join-Path $Stage 'config/quality/pmd.xml'),'--use-version','java-21','--no-cache',
                '--show-suppressed','--threads','1','--no-progress','--aux-classpath',($Dependencies -join [IO.Path]::PathSeparator)) + $pmdInputs
        }
        'cpd' { @($pmdCli,'cpd','--language','java','--minimum-tokens','100') + $pmdInputs }
        'spotbugs' {
            $aux = Join-Path $Native "$label-aux.txt"
            $auxPaths = @($Dependencies | Where-Object { $Bytecode -cnotcontains $_ })
            # android.jar provides Object, so SpotBugs skips implicit JRT discovery. Retain the Android precedence.
            if (Test-AtfGradleAndroidClasspath $auxPaths) {
                if (-not $AndroidRuntime) { throw 'QUALITY-GRADLE-RUNTIME: the Android analysis runtime was not admitted' }
                if ($auxPaths -cnotcontains $AndroidRuntime.provider) { $auxPaths += $AndroidRuntime.provider }
            }
            [IO.File]::WriteAllLines($aux, [string[]]$auxPaths, $encoding)
            @('edu.umd.cs.findbugs.LaunchAppropriateUI','-textui','-effort:max','-low','-xml:withMessages','-output',$report,
                '-auxclasspathFromFile',$aux) + $Bytecode
        }
    }
    $producer = Invoke-AtfQualityJavaProcess -Java $Java -WorkingDirectory $Native -Output (Join-Path $Native $label) `
        -Arguments ($engineVm + $toolArgs) -TimeoutSeconds $TimeoutSeconds
    if ($Tool -ceq 'checkstyle') {
        Assert-AtfCheckstyleExitCode -Report $report -ExitCode $producer.exitCode
    } elseif ($producer.exitCode -ne 0) {
        throw "QUALITY-GRADLE-PRODUCER: $label failed; see its native process logs"
    }
    $request = Join-Path $Native "$label-request.json"
    [ordered]@{tool=$Tool;report=$report;exitCode=0;startedEpochMillis=$producer.startedEpochMillis;
        sources=$Sources;bytecode=$Bytecode} | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath $request -Encoding utf8
    $assessment = Join-Path $Native "$label-admission"
    $receipt = Invoke-AtfQualityJavaProcess -Java $Java -WorkingDirectory $Native -Output $assessment `
        -Arguments ($AdmissionVm + @('atf.tests.quality.cli.QualityAuditCli','report',$request)) -TimeoutSeconds $TimeoutSeconds
    if ($receipt.exitCode -ne 0) { throw "QUALITY-GRADLE-REPORT: incomplete $label; see its admission stderr.log" }
    $admitted = Join-Path $assessment 'stdout.log'
    $summary = (Get-Content -LiteralPath $admitted -Raw | ConvertFrom-Json).report
    $expectedVersion = @{checkstyle='14.5.0';pmd='7.17.0';cpd='7.17.0';spotbugs='4.10.5'}[$Tool]
    if ($summary.engineVersion -cne $expectedVersion) { throw "QUALITY-GRADLE-ENGINE: unexpected native engine for $label" }
    return [ordered]@{module=$Module;compilation=$Compilation;tool=$Tool;engine=$summary.engineVersion;
        sources=$Sources.Count;findings=$summary.findings.Count;suppressed=$summary.suppressed;originalExitCode=$producer.exitCode;
        path=$report;sha256=(Get-FileHash -LiteralPath $report).Hash.ToLowerInvariant();admission=$admitted}
}

function Assert-AtfCheckstyleExitCode([string]$Report, [int]$ExitCode) {
    if (-not (Test-Path -LiteralPath $Report -PathType Leaf)) { throw 'QUALITY-GRADLE-PRODUCER: Checkstyle emitted no report' }
    $settings = [Xml.XmlReaderSettings]::new()
    $settings.DtdProcessing = [Xml.DtdProcessing]::Prohibit
    $settings.MaxCharactersInDocument = 67108864
    $reader = [Xml.XmlReader]::Create($Report, $settings)
    try {
        $document = [Xml.XmlDocument]::new()
        $document.Load($reader)
        $count = $document.SelectNodes('/checkstyle/file/error[@severity="error"]').Count
        $expectedExit = [Math]::Min($count, 255)
        if ($ExitCode -ne $expectedExit) { throw 'QUALITY-GRADLE-PRODUCER: Checkstyle exit differs from the native finding count' }
    } finally { $reader.Dispose() }
}
