$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$JarPath = Join-Path $Root "build\college-course-registration.jar"

if (-not (Test-Path $JarPath)) {
    & (Join-Path $PSScriptRoot "build.ps1")
}

Push-Location $Root
try {
    & java -jar $JarPath
} finally {
    Pop-Location
}
