# Read-only validation of completed native producers; does not execute Maven or alter source.
function Test-AtfCodeQualityEvidence {
    param([string]$Stage, [string]$Run, [string]$Repository, [string]$Manifest, [string]$Java, [Collections.IDictionary]$Result)
    $ErrorActionPreference = 'Stop'
    $classpath = (Join-Path $stage 'atf-tests/target/classes') + [IO.Path]::PathSeparator + (Get-AtfJvmCompilerClasspath -ToolRoot $stage -MavenCache $repository -Governance)
    $requiredTests = [ordered]@{
        'atf.tests.governance.source.quality.StaticQualityGovernanceTest'=2
        'atf.tests.governance.source.quality.StaticQualityPolicyUnitTest'=1
        'atf.tests.governance.source.quality.NativeQualityReportComponentTest'=3
        'atf.tests.governance.source.quality.sources.MavenQualitySourcesComponentTest'=2
        'atf.tests.governance.source.quality.NativeQualityReportUnitTest'=1
        'atf.tests.governance.source.quality.ArchitectureBytecodeGovernanceTest'=2
        'atf.tests.governance.source.spacing.JavaMethodSpacingUnitTest'=6
        'atf.tests.governance.source.spacing.JavaMethodSpacingComponentTest'=3
    }
    $result.junit = @()
    foreach ($entry in $requiredTests.GetEnumerator()) {
        $junit = Join-Path $stage "atf-tests/target/surefire-reports/TEST-$($entry.Key).xml"
        [xml]$xml = Get-Content -LiteralPath $junit -Raw
        $suite = $xml.testsuite
        if ([int]$suite.tests -ne $entry.Value -or @($suite.testcase).Count -ne $entry.Value -or
                [int]$suite.failures -ne 0 -or [int]$suite.errors -ne 0 -or [int]$suite.skipped -ne 0 -or
                @($suite.testcase | Where-Object { $_.classname -cne $entry.Key }).Count) {
            throw "QUALITY-JUNIT: missing, failed, skipped or foreign cases for $($entry.Key)"
        }
        $result.junit += [ordered]@{class=$entry.Key;cases=$entry.Value;path=$junit;sha256=(Get-FileHash -LiteralPath $junit).Hash.ToLowerInvariant()}
    }
    $extent = @(Get-ChildItem -LiteralPath (Join-Path $run 'components') -Filter '*.html' -File)
    if ($extent.Count -ne 1) { throw 'QUALITY-EXTENT: expected one canonical component report' }
    $publication = Get-Content -LiteralPath ($extent[0].FullName + '.publication.json') -Raw | ConvertFrom-Json
    if ($publication.status -cne 'PASS' -or (Get-FileHash -LiteralPath $extent[0].FullName).Hash.ToLowerInvariant() -cne $publication.sha256) {
        throw 'QUALITY-EXTENT: incomplete or altered component publication'
    }
    $result.extent = [ordered]@{path=$extent[0].FullName;sha256=$publication.sha256}
    & $java '-cp' $classpath 'atf.tests.quality.cli.QualityAuditCli' 'policy' $stage > (Join-Path $run 'policy-admission.json')
    if ($LASTEXITCODE -ne 0) { throw 'QUALITY-POLICY: compiled admission rejected the configuration' }
    $policy = Get-Content -LiteralPath (Join-Path $stage 'config/atf-governance-policy.json') -Raw | ConvertFrom-Json
    $inputs = @(Get-Content -LiteralPath $manifest -Raw | ConvertFrom-Json)
    $native = Join-Path $run 'native'
    New-Item -ItemType Directory -Path $native | Out-Null
    $result.reports = @()
    foreach ($module in $policy.mavenModules) {
        $scopeRequest = Join-Path $native "$module-sources-request.json"
        [ordered]@{project=$stage;module=$module} | ConvertTo-Json | Set-Content -LiteralPath $scopeRequest -Encoding utf8
        $scopeFile = Join-Path $native "$module-source-roots.json"
        & $java '-cp' $classpath 'atf.tests.quality.cli.QualityAuditCli' 'sources' $scopeRequest > $scopeFile
        if ($LASTEXITCODE -ne 0) { throw "QUALITY-SOURCE-SCOPE: unsupported source roots for $module" }
        $scope = Get-Content -LiteralPath $scopeFile -Raw | ConvertFrom-Json
        $sources = @($inputs | Where-Object {
            $candidate = [IO.Path]::GetFullPath((Join-Path $stage $_.path))
            $_.path.EndsWith('.java') -and @($scope.roots | Where-Object {
                $candidate.StartsWith($_.path + [IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)
            }).Count -gt 0
        } | ForEach-Object { Join-Path $stage $_.path })
        foreach ($tool in @(@('checkstyle','checkstyle-result.xml'),@('pmd','pmd.xml'),@('cpd','cpd.xml'),@('spotbugs','spotbugsXml.xml'))) {
            $producer = if ($tool[0] -eq 'cpd') { 'pmd' } else { $tool[0] }
            $invocation = ($result.phases | Where-Object name -eq $producer).invocation
            $report = Join-Path $stage "$module/target/$($tool[1])"
            $request = [ordered]@{tool=$tool[0];report=$report;exitCode=$invocation.exitCode;startedEpochMillis=$invocation.startedEpochMillis
                sources=@($sources);bytecode=@((Join-Path $stage "$module/target/classes"),(Join-Path $stage "$module/target/test-classes"))}
            $requestFile = Join-Path $native "$module-$($tool[0])-request.json"
            $request | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath $requestFile -Encoding utf8
            $admission = Join-Path $native "$module-$($tool[0])-admission.json"
            & $java '-cp' $classpath 'atf.tests.quality.cli.QualityAuditCli' 'report' $requestFile > $admission
            if ($LASTEXITCODE -ne 0) { throw "QUALITY-NATIVE-REPORT: incomplete $module/$($tool[0])" }
            $copy = Join-Path $native "$module-$($tool[1])"
            Copy-Item -LiteralPath $report -Destination $copy
            $result.reports += [ordered]@{module=$module;tool=$tool[0];path=$copy;sha256=(Get-FileHash -LiteralPath $copy).Hash.ToLowerInvariant();admission=$admission}
        }
    }
    $engines = @{}
    foreach ($report in $result.reports) {
        $admitted = Get-Content -LiteralPath $report.admission -Raw | ConvertFrom-Json
        $engines[$report.tool] = $admitted.report.engineVersion
    }
    $artifacts = @(
        'com/github/spotbugs/spotbugs-maven-plugin/4.10.5.0/spotbugs-maven-plugin-4.10.5.0.jar',
        "com/github/spotbugs/spotbugs/$($engines.spotbugs)/spotbugs-$($engines.spotbugs).jar",
        'org/apache/maven/plugins/maven-pmd-plugin/3.28.0/maven-pmd-plugin-3.28.0.jar',
        "net/sourceforge/pmd/pmd-core/$($engines.pmd)/pmd-core-$($engines.pmd).jar",
        "net/sourceforge/pmd/pmd-java/$($engines.pmd)/pmd-java-$($engines.pmd).jar",
        'org/apache/maven/plugins/maven-checkstyle-plugin/3.6.0/maven-checkstyle-plugin-3.6.0.jar',
        "com/puppycrawl/tools/checkstyle/$($engines.checkstyle)/checkstyle-$($engines.checkstyle).jar",
        'com/tngtech/archunit/archunit/1.5.1/archunit-1.5.1.jar'
    )
    $result.producerArtifacts = @($artifacts | ForEach-Object {
        $artifact = Join-Path $repository $_
        Assert-AtfDirectSourcePath $artifact
        if (-not (Test-Path -LiteralPath $artifact -PathType Leaf)) { throw "QUALITY-ENGINE: missing resolved artifact $_" }
        [ordered]@{path=$_;sha256=(Get-FileHash -LiteralPath $artifact).Hash.ToLowerInvariant()}
    })

}
