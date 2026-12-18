$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$BuildDir = Join-Path $Root "build"
$ClassesDir = Join-Path $BuildDir "classes"
$JarPath = Join-Path $BuildDir "college-course-registration.jar"

if (Test-Path $ClassesDir) { Remove-Item -Recurse -Force $ClassesDir }
New-Item -ItemType Directory -Force -Path $ClassesDir | Out-Null

$Sources = Get-ChildItem -Path (Join-Path $Root "src") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -d $ClassesDir $Sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& jar --create --file $JarPath --main-class com.college.main.Main -C $ClassesDir .
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Build succeeded: $JarPath"
