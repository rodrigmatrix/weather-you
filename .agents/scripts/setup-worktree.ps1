# Run inside a new worktree. Copies local build settings that git does not carry
# from the main checkout. Prints file names only, never their contents.
$ErrorActionPreference = 'Stop'

$worktree = (git rev-parse --show-toplevel)
if ($LASTEXITCODE -ne 0) { throw 'Run this inside a git worktree.' }
$commonDir = (git rev-parse --path-format=absolute --git-common-dir)
if ($LASTEXITCODE -ne 0) { throw 'Could not locate the main checkout.' }

$mainCheckout = (Resolve-Path (Split-Path $commonDir -Parent)).Path
$worktree = (Resolve-Path $worktree).Path
if ($mainCheckout -eq $worktree) {
    Write-Output 'Main checkout: nothing to copy.'
    return
}

$files = 'local.properties', 'weather-you\local.properties', 'weather-you\keystore.properties',
    'weather-you\features\locationdetails\libs\compose-charts-android-1.0.aar'
foreach ($file in $files) {
    $source = Join-Path $mainCheckout $file
    $target = Join-Path $worktree $file
    if (-not (Test-Path -LiteralPath $source)) { Write-Output "Not in main checkout, skipped: $file"; continue }
    if (Test-Path -LiteralPath $target) { Write-Output "Already present: $file"; continue }
    New-Item -ItemType Directory -Force (Split-Path $target -Parent) | Out-Null
    Copy-Item -LiteralPath $source -Destination $target
    Write-Output "Copied: $file"
}
