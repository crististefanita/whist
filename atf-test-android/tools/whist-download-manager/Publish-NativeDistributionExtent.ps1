#requires -Version 7.0
param(
    [Parameter(Mandatory)][string]$RunRoot,
    [Parameter(Mandatory)][string]$MavenCache,
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$Maven = 'mvn'
)

$ErrorActionPreference = 'Stop'
$project = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$run = (Resolve-Path -LiteralPath $RunRoot).ProviderPath
$relative = [IO.Path]::GetRelativePath($project, $run)
if ($relative -eq '.' -or ($relative -notmatch '^\.\.(?:[\\/]|$)' -and ![IO.Path]::IsPathRooted($relative))) {
    throw 'The report must be written outside the source checkout.'
}
. (Join-Path $project 'scripts/AtfMavenCache.ps1')
$cache = Get-AtfSharedMavenCache $MavenCache -Required
$java = Join-Path $JavaHome 'bin/java.exe'
if (!(Test-Path -LiteralPath $java -PathType Leaf)) { throw 'A Java 21 JDK is required.' }
[xml]$consumer = Get-Content -LiteralPath (Join-Path $project 'pom.xml') -Raw
$version = [string]$consumer.project.properties.'atf.reporting.version'
if ($version -notmatch '^\d+\.\d+\.\d+(?:-[A-Za-z0-9.-]+)?$') { throw 'Missing pinned Reporting version.' }
$library = Join-Path $project "lib/atf-reporting-$version"
$work = Join-Path $run ('extent-work-' + [guid]::NewGuid().ToString('N'))
$null = New-Item -ItemType Directory -Path "$work/maven-repository" -Force
$repository = @(Get-AtfMavenRepositoryArguments "$work/maven-repository" $cache)
$classpathFile = "$work/classpath.txt"
$originalJavaHome = $env:JAVA_HOME
Push-Location $project
try {
    $env:JAVA_HOME = $JavaHome
    & $Maven -o -B -ntp -f "$library.pom" @repository 'org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath' `
        '-DincludeScope=runtime' "-Dmdep.outputFile=$classpathFile" *> "$work/maven.log"
    if ($LASTEXITCODE -ne 0) { throw "Reporting classpath was not resolved. See $work/maven.log." }
    $classpath = "$library.jar" + [IO.Path]::PathSeparator + (Get-Content -LiteralPath $classpathFile -Raw).Trim()
    & $java '-cp' $classpath (Join-Path $PSScriptRoot 'NativeDistributionExtent.java') $run
    if ($LASTEXITCODE -ne 0) { throw "DownloadManager report publication failed ($LASTEXITCODE)." }
} finally {
    $env:JAVA_HOME = $originalJavaHome
    Pop-Location
}
