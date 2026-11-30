# PowerShell Test Runner for GoCrawl
$ErrorActionPreference = "Stop"

Push-Location $PSScriptRoot
try {
    Write-Host "Compiling GoCrawl main sources..." -ForegroundColor Cyan
    if (Test-Path "target/test-classes") {
        Remove-Item -Recurse -Force "target/test-classes"
    }
    New-Item -ItemType Directory -Force -Path "target/classes" | Out-Null
    Remove-Item -Force -ErrorAction SilentlyContinue "target/classes/module-info.class"

    $mainSources = @(Get-ChildItem -Path "src/main/java" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
    javac -encoding UTF-8 -cp "lib/jsoup-1.18.3.jar;lib/flatlaf-3.8.jar" -d "target/classes" $mainSources
    if ($LASTEXITCODE -ne 0) {
        throw "Kompilasi source utama gagal (exit code: $LASTEXITCODE)."
    }

    Write-Host "Compiling test sources..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Force -Path "target/test-classes" | Out-Null
    $testSources = @(Get-ChildItem -Path "src/test/java" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
    javac -encoding UTF-8 -cp "lib/jsoup-1.18.3.jar;lib/flatlaf-3.8.jar;target/classes" -d "target/test-classes" $testSources
    if ($LASTEXITCODE -ne 0) {
        throw "Kompilasi test gagal (exit code: $LASTEXITCODE)."
    }

    Write-Host "Executing AllTests..." -ForegroundColor Green
    java -cp "lib/jsoup-1.18.3.jar;lib/flatlaf-3.8.jar;target/classes;target/test-classes" id.gocrawl.AllTests
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
} finally {
    Pop-Location
}
