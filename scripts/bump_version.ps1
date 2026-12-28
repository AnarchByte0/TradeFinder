param(
    [Parameter(Position = 0)]
    [string]$Version,
    [switch]$Check
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$Props = @((Join-Path $Root "gradle.properties")) + (Get-ChildItem -Path (Join-Path $Root "versions") -Recurse -Filter "gradle.properties" | Sort-Object FullName | ForEach-Object { $_.FullName })

$Found = @{}
foreach ($p in $Props) {
    $txt = [System.IO.File]::ReadAllText($p)
    if ($txt -match '(?m)^mod_version\s*=\s*(\d+\.\d+\.\d+)([^\r\n]*)') {
        $Found[$p] = $matches[1].Trim()
    } else {
        Write-Error "mod_version missing in $p"
        exit 1
    }
}

$Unique = @($Found.Values | Sort-Object -Unique)
if ($Check) {
    if ($Unique.Count -ne 1) {
        Write-Host "ERROR: Mismatched base versions: $($Unique -join ', ')"
        exit 1
    }
    Write-Host "OK: all $($Props.Count) gradle.properties share base version $($Unique[0])"
    exit 0
}

if (-not $Version -or $Version -notmatch '^\d+\.\d+\.\d+$') {
    Write-Error "Usage: .\scripts\bump_version.ps1 <X.Y.Z> | -Check"
    exit 1
}

$OldVer = if ($Unique.Count -eq 1) { $Unique[0] } else { $null }
foreach ($p in $Props) {
    $txt = [System.IO.File]::ReadAllText($p)
    $newTxt = [regex]::Replace($txt, '(?m)^(mod_version\s*=\s*)\d+\.\d+\.\d+([^\r\n]*)', "`${1}$Version`${2}")
    if ($newTxt -ne $txt) {
        [System.IO.File]::WriteAllText($p, $newTxt, [System.Text.UTF8Encoding]::new($false))
    }
}

$Readme = Join-Path $Root "versions\README.md"
if ((Test-Path $Readme) -and $OldVer) {
    $rtxt = [System.IO.File]::ReadAllText($Readme)
    if ($rtxt.Contains($OldVer)) {
        [System.IO.File]::WriteAllText($Readme, $rtxt.Replace($OldVer, $Version), [System.Text.UTF8Encoding]::new($false))
    }
}

Write-Host "Bumped $($Props.Count) gradle.properties ($(if ($OldVer) { $OldVer } else { 'mixed' }) -> $Version, suffixes preserved)"
