#requires -Version 7.0
param(
    [Parameter(Mandatory)][string]$EvidenceRoot,
    [Parameter(Mandatory)][string]$MavenClasspathFile
)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath $EvidenceRoot).ProviderPath
$owner = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '../..')).ProviderPath
[xml]$pom = Get-Content -LiteralPath (Join-Path $owner 'pom.xml') -Raw
$version = $pom.project.properties.'atf.reporting.version'
if ([string]::IsNullOrWhiteSpace($version)) { throw 'The project POM does not declare atf.reporting.version.' }
$jar = Join-Path $owner "lib/atf-reporting-$($version.Trim()).jar"
if (!(Test-Path -LiteralPath $jar -PathType Leaf)) { throw "Required Browser Extent Reporting JAR is missing: $jar" }
$dependencies = (Get-Content -LiteralPath $MavenClasspathFile -Raw).Trim()
$classpath = @($jar,$dependencies) -join [IO.Path]::PathSeparator
$classes = Join-Path $root '_publisher-classes'
New-Item -ItemType Directory -Path $classes -ErrorAction Stop | Out-Null
$publisherSources = @(
    (Join-Path $PSScriptRoot 'BrowserExtent.java')
    (Join-Path $owner 'atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserFlowBudget.java')
    (Join-Path $owner 'atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShape.java')
    (Join-Path $owner 'atf-test-android/src/main/java/atf/android/evidence/flow/UiSanityPlan.java')
)
& javac -proc:none -encoding UTF-8 -cp $classpath -d $classes @publisherSources
if ($LASTEXITCODE -ne 0) { throw 'Browser Extent publisher compilation failed.' }
& java -cp (@($classes,$classpath) -join [IO.Path]::PathSeparator) ro.cardtable.testing.browser.reporting.BrowserExtent $root (Join-Path $root 'extent-browser.html')
if ($LASTEXITCODE -ne 0) { throw 'Browser Extent publication failed.' }
