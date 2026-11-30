$ErrorActionPreference = "Stop"

Push-Location $PSScriptRoot
try {
    Write-Host "Compiling main sources..." -ForegroundColor Cyan
    if (Test-Path "target/classes") {
        Remove-Item -Recurse -Force "target/classes"
    }
    New-Item -ItemType Directory -Force -Path "target/classes" | Out-Null

    $srcFiles = @(Get-ChildItem -Path "src/main/java" -Recurse -Filter *.java | ForEach-Object { $_.FullName })
    javac -encoding UTF-8 -cp "lib/jsoup-1.18.3.jar;lib/flatlaf-3.8.jar" -d "target/classes" $srcFiles
    if ($LASTEXITCODE -ne 0) {
        throw "Kompilasi gagal (exit code: $LASTEXITCODE)."
    }

    Write-Host "Unpacking libraries..." -ForegroundColor Cyan
    Push-Location "target/classes"
    try {
        jar -xf "../../lib/jsoup-1.18.3.jar"
        if ($LASTEXITCODE -ne 0) { throw "Gagal mengekstrak jsoup." }
        jar -xf "../../lib/flatlaf-3.8.jar"
        if ($LASTEXITCODE -ne 0) { throw "Gagal mengekstrak flatlaf." }
        Remove-Item -Force -ErrorAction SilentlyContinue "module-info.class"
    } finally {
        Pop-Location
    }

    Write-Host "Packaging gocrawl.jar..." -ForegroundColor Cyan
    jar --create --file "gocrawl.jar" --main-class id.gocrawl.Main -C "target/classes" .
    if ($LASTEXITCODE -ne 0) {
        throw "Gagal membuat gocrawl.jar (pastikan aplikasi GoCrawl tidak sedang berjalan)."
    }

    Write-Host "gocrawl.jar successfully built!" -ForegroundColor Green
} finally {
    Pop-Location
}
