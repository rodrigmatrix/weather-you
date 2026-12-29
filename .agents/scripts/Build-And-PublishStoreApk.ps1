param()
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'android-environment.ps1')
$storeProject = if ($env:MASS_FUSION_STORE_PROJECT) { $env:MASS_FUSION_STORE_PROJECT } else { Join-Path $env:USERPROFILE 'Documents\Projects\mass-fusion-store' }
$publishScript = Join-Path $storeProject 'scripts\Publish-StoreApk.ps1'
if (-not (Test-Path -LiteralPath $publishScript)) { throw "Mass Fusion Store publisher not found: $publishScript" }
$task=':app:assembleGooglePlayDebug'
$artifact=Join-Path $AndroidDelivery.GradleRoot 'app\build\outputs\apk\googlePlay\debug\app-googlePlay-debug.apk'
$icon=Join-Path $AndroidDelivery.GradleRoot 'app\src\main\res\mipmap-xxxhdpi\ic_launcher.png'
Push-Location -LiteralPath $AndroidDelivery.GradleRoot
try {
    & .\gradlew.bat $task --build-cache --parallel
    $code=$LASTEXITCODE
    if ($code -ne 0) { throw "Gradle failed with exit code $code." }
} finally { Pop-Location }
if (-not (Test-Path -LiteralPath $artifact)) { throw "Expected APK was not produced: $artifact" }
& $publishScript -ApkPath $artifact -AppId 'weather-you-debug' -DisplayName 'Weather You' -Channel Debug -ExpectedPackageName 'com.rodrigmatrix.weatheryou.debug' -IconPath $icon
if ($LASTEXITCODE -ne 0) { throw "Mass Fusion Store publishing failed with exit code $LASTEXITCODE." }
