param(
    [Parameter(Position = 0)]
    [string]$Version,
    [switch]$Check
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$RootProps = Join-Path $Root "gradle.properties"
$txt = [System.IO.File]::ReadAllText($RootProps)

if ($txt -notmatch '(?m)^mod_version\s*=\s*([^\r\n]+)') {
    Write-Error "mod_version missing in $RootProps"
    exit 1
}
$Current = $matches[1].Trim()

$Stray = @()
Get-ChildItem -Path (Join-Path $Root "versions") -Recurse -Filter "gradle.properties" | Sort-Object FullName | ForEach-Object {
    $ptxt = [System.IO.File]::ReadAllText($_.FullName)
    if ($ptxt -match '(?m)^mod_version\s*=') {
        $Stray += $_.FullName.Substring($Root.Length + 1)
    }
}

if ($Check) {
    if ($Current -notmatch '^\d+\.\d+\.\d+$') {
        Write-Host "ERROR: root mod_version '$Current' is not bare X.Y.Z"
        exit 1
    }
    if ($Stray.Count -gt 0) {
        Write-Host "ERROR: stray mod_version overrides found: $($Stray -join ', ')"
        exit 1
    }
    Write-Host "OK: mod_version is $Current (single source of truth, 0 overrides)"
    exit 0
}

if (-not $Version -or $Version -notmatch '^\d+\.\d+\.\d+$') {
    Write-Error "Usage: .\scripts\bump_version.ps1 <X.Y.Z> | -Check"
    exit 1
}

$newTxt = [regex]::Replace($txt, '(?m)^(mod_version\s*=\s*)[^\r\n]+', "`${1}$Version")
[System.IO.File]::WriteAllText($RootProps, $newTxt, [System.Text.UTF8Encoding]::new($false))

$Readme = Join-Path $Root "versions\README.md"
if (Test-Path $Readme) {
    $rtxt = [System.IO.File]::ReadAllText($Readme)
    if ($rtxt.Contains($Current)) {
        [System.IO.File]::WriteAllText($Readme, $rtxt.Replace($Current, $Version), [System.Text.UTF8Encoding]::new($false))
    }
}

Write-Host "Bumped mod_version: $Current -> $Version"
