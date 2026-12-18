$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$TestClassesDir = Join-Path $Root "build\test-classes"

& (Join-Path $PSScriptRoot "build.ps1")

if (Test-Path $TestClassesDir) { Remove-Item -Recurse -Force $TestClassesDir }
New-Item -ItemType Directory -Force -Path $TestClassesDir | Out-Null

$MainClassesDir = Join-Path $Root "build\classes"
$TestSources = Get-ChildItem -Path (Join-Path $Root "test") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -cp $MainClassesDir -d $TestClassesDir $TestSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& java -cp "$MainClassesDir;$TestClassesDir" com.college.TestRunner
exit $LASTEXITCODE
