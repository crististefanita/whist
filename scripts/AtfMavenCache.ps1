#requires -Version 7.0
. (Join-Path $PSScriptRoot 'AtfFileDigest.ps1')

function Get-AtfSharedMavenCache([string]$Cache, [switch]$Required) {
    $marker = if ($Cache) { Join-Path $Cache 'atf-shared-cache.json' }
    if (!$marker -or !(Test-Path -LiteralPath $marker -PathType Leaf)) {
        if ($Required) { throw "MAVEN_SHARED_CACHE_MISSING: $Cache" }
        return
    }

    $path = [IO.Path]::TrimEndingDirectorySeparator([IO.Path]::GetFullPath($Cache))
    $identity = Get-Content -LiteralPath $marker -Raw | ConvertFrom-Json
    if (![IO.Path]::IsPathFullyQualified($Cache) -or $path.Contains(',') -or
            $identity.schemaVersion -ne 1 -or $identity.kind -cne 'ATF_MAVEN_DEPENDENCIES') {
        throw "MAVEN_SHARED_CACHE_INVALID: $Cache"
    }
    for ($entry = $marker; $entry; $entry = [IO.Path]::GetDirectoryName($entry)) {
        if ([IO.File]::GetAttributes($entry) -band [IO.FileAttributes]::ReparsePoint) {
            throw "MAVEN_SHARED_CACHE_INVALID: $Cache"
        }
    }
    $atf = Join-Path $path 'atf'
    if (Test-Path -LiteralPath $atf) {
        $namespaces = @(Get-ChildItem -LiteralPath $atf -Force)
        if ($namespaces.Count -ne 1 -or $namespaces[0].Name -cne 'api' -or !$namespaces[0].PSIsContainer) {
            throw "MAVEN_SHARED_CACHE_INVALID: $Cache"
        }
        foreach ($entry in Get-ChildItem -LiteralPath $atf -Recurse -Force) {
            if (($entry.Attributes -band [IO.FileAttributes]::ReparsePoint) -or
                    ($entry.PSIsContainer -and $entry.Name -like '*-SNAPSHOT')) {
                throw "MAVEN_SHARED_CACHE_INVALID: $Cache"
            }
        }
    }
    $path
}

function Get-AtfMavenDependencyFingerprint([string]$Cache) {
    $path = Get-AtfSharedMavenCache $Cache -Required
    $records = [Collections.Generic.List[string]]::new()
    foreach ($entry in Get-ChildItem -LiteralPath $path -Recurse -Force) {
        if ($entry.Attributes -band [IO.FileAttributes]::ReparsePoint) { throw 'MAVEN_SHARED_CACHE_INDIRECT' }
        if ($entry.PSIsContainer) { continue }
        $relative = [IO.Path]::GetRelativePath($path, $entry.FullName).Replace('\', '/')
        $records.Add($relative + ':' + (Get-AtfFileSha256 $entry.FullName))
    }
    $records.Sort([StringComparer]::Ordinal)
    $bytes = [Text.Encoding]::UTF8.GetBytes($records -join [char]10)
    [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant()
}

function Assert-AtfMavenDependencyFingerprint([string]$Cache, [string]$Expected) {
    if ($Cache -and (!$Expected -or (Get-AtfMavenDependencyFingerprint $Cache) -cne $Expected)) {
        throw 'MAVEN_SHARED_CACHE_CHANGED'
    }
}

function Resolve-AtfMavenCache([string]$Cache, [bool]$Explicit) {
    if (!$Explicit -and $env:WHIST_MAVEN_SHARED_CACHE) {
        Get-AtfSharedMavenCache $env:WHIST_MAVEN_SHARED_CACHE -Required
    } else {
        $Cache
    }
}

function New-AtfMavenRepository([string]$Cache, [string]$Repository, [string]$Log, [switch]$AllowMissingCache) {
    $shared = Get-AtfSharedMavenCache $Cache
    if ((Test-Path -LiteralPath $Repository)) { throw "MAVEN_REPOSITORY_EXISTS: $Repository" }
    if (!$AllowMissingCache -and !(Test-Path -LiteralPath $Cache -PathType Container)) {
        throw "MAVEN_CACHE_MISSING: $Cache"
    }
    $null = New-Item -ItemType Directory -Path $Repository
    if ($shared) {
        Set-Content -LiteralPath $Log -Value "Maven dependency cache (read-only tail): $shared."
        return $shared
    }
    if (Test-Path -LiteralPath $Cache -PathType Container) {
        & robocopy $Cache $Repository /E /XJ /R:1 /W:1 /XD atf .locks /XF *.lock *.tmp *.lastUpdated /NFL /NDL /NJH /NJS /NP *> $Log
        if ($LASTEXITCODE -ge 8) { throw "MAVEN_CACHE_COPY_FAILED: $Log" }
    }
}

function Get-AtfMavenRepositoryArguments([string]$Repository, [string]$SharedCache) {
    "-Dmaven.repo.local=$Repository"
    if ($SharedCache) { "-Dmaven.repo.local.tail=$SharedCache" }
}
