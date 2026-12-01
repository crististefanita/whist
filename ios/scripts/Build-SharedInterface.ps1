#requires -Version 7.0
param([Parameter(Mandatory)][string]$WorkRoot, [string]$Destination = (Join-Path $WorkRoot 'SharedInterface'),
      [string]$PythonExecutable = 'python', [switch]$TryPagesReuse)
$ErrorActionPreference='Stop'
$root=(Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '../..')).ProviderPath
$work=[IO.Path]::GetFullPath($WorkRoot)
if($work.Equals($root,[StringComparison]::OrdinalIgnoreCase) -or $work.StartsWith($root+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){throw 'Use external UI staging'}
$null=New-Item -ItemType Directory -Force -Path $work
$manifestTool=Join-Path $PSScriptRoot 'shared-interface.mjs'
function Manifest([string[]]$Arguments) {
    $text=& node $manifestTool @Arguments
    if($LASTEXITCODE){throw 'Shared-interface admission failed'}
    $text | ConvertFrom-Json
}
$current=Manifest @('fingerprint',$root)
$reused=$false
if($TryPagesReuse -and $env:GITHUB_TOKEN){
    $headers=@{Authorization="Bearer $env:GITHUB_TOKEN";Accept='application/vnd.github+json';'User-Agent'='whist-ios-ui'}
    $api='https://api.github.com/repos/crististefanita/whist'
    $runs=Invoke-RestMethod -Headers $headers -Uri "$api/actions/workflows/whist-pages.yml/runs?status=success&branch=main&per_page=5"
    foreach($run in $runs.workflow_runs){
        & git -C $root cat-file -e ($run.head_sha+'^{commit}') 2>$null
        if($LASTEXITCODE){
            $fetchArgs=@('-C',$root,'fetch','--quiet')
            if((& git -C $root rev-parse --is-shallow-repository) -eq 'true'){$fetchArgs+='--depth=1'}
            $fetchArgs+=@('origin',$run.head_sha)
            & git @fetchArgs
            if($LASTEXITCODE){continue}
        }
        $reference=Manifest @('fingerprint-ref',$root,$run.head_sha)
        if($reference.inputFingerprint -ne $current.inputFingerprint){continue}
        $assets=Invoke-RestMethod -Headers $headers -Uri "$api/actions/runs/$($run.id)/artifacts"
        $artifact=$assets.artifacts | Where-Object { $_.name -eq 'github-pages' -and !$_.expired } | Select-Object -First 1
        if(!$artifact){continue}
        $zip=Join-Path $work 'pages.zip'
        Invoke-WebRequest -Headers $headers -Uri "$api/actions/artifacts/$($artifact.id)/zip" -OutFile $zip
        & $PythonExecutable -B (Join-Path $PSScriptRoot 'unpack-pages.py') $zip $Destination
        if($LASTEXITCODE){throw 'Qualified Pages artifact extraction failed'}
        $origin=@{kind='qualified-pages-artifact';runId=$run.id;sourceCommit=$run.head_sha;artifactId=$artifact.id;
            artifactSha256=(Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash.ToLowerInvariant()}
        $reused=$true
        break
    }
}
if(!$reused){
    $catalogue=Join-Path $work 'catalogue'
    $init=Join-Path $work 'catalogue.gradle'
    @'
gradle.beforeProject { project ->
    def name = project.path == ':' ? 'root' : project.path.replace(':', '_')
    project.layout.buildDirectory.set(new File(gradle.startParameter.projectProperties['whist.pages.catalogue'], name))
}
'@ | Set-Content -LiteralPath $init -Encoding utf8
    $gradleArgs=@('--no-daemon','--max-workers=2','-p',(Join-Path $root 'whist-lab-app'),
        '--project-cache-dir',(Join-Path $work 'gradle-cache'),"-Pwhist.pages.catalogue=$catalogue",'-I',$init,
        '-Pcardui.only=whist',':whist-presentation:generateWhistAchievementCatalog')
    & (Join-Path $root 'whist-lab-app/gradlew.bat') @gradleArgs | Out-Host
    if($LASTEXITCODE){throw 'Shared catalogue generation failed'}
    $dependencies=Join-Path $work 'dependencies'
    $mavenArgs=@('-B','-ntp','-f',(Join-Path $root 'atf-ui-browser/pages/teavm-dependencies.xml'),
        'org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy','-Dartifact=org.json:json:20240205',"-DoutputDirectory=$dependencies")
    & mvn @mavenArgs | Out-Host
    if($LASTEXITCODE){throw 'Shared JSON dependency resolution failed'}
    $buildArgs=@{WorkRoot=$work;CatalogSource=(Join-Path $catalogue '_whist-presentation/generated/sources/whistAchievements/java');
        JsonLibrary=(Join-Path $dependencies 'json-20240205.jar')}
    $site=& (Join-Path $root 'atf-ui-browser/Build-WhistPages.ps1') @buildArgs
    $null=New-Item -ItemType Directory -Force -Path $Destination
    Get-ChildItem -LiteralPath $site -File | Copy-Item -Destination $Destination
    $origin=@{kind='local-build'}
}
$prepared=Manifest @('prepare-local',$Destination)
$origin.excludedDeploymentMarkers=@($prepared.excludedDeploymentMarkers)
$originFile=Join-Path $work 'ui-origin.json'
$origin | ConvertTo-Json | Set-Content -LiteralPath $originFile -Encoding utf8
$null=Manifest @('seal',$root,$Destination,$originFile)
$verified=Manifest @('verify',$root,$Destination)
Write-Host ("Shared UI admitted; reuse="+$reused+"; input="+$verified.inputFingerprint)
$Destination
