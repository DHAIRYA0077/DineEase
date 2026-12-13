# PowerShell Build Script
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "Compiling DineEase – Restaurant Management System" -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan

if (!(Test-Path "bin")) {
    New-Item -ItemType Directory -Path "bin" -Force | Out-Null
}

$javac = "javac"
if (Test-Path "C:\Program Files\Java\jdk-26.0.1\bin\javac.exe") {
    $javac = "C:\Program Files\Java\jdk-26.0.1\bin\javac.exe"
}

$sources = Get-ChildItem -Path "src" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
Write-Host "Compiling $($sources.Count) Java source files..." -ForegroundColor Yellow

& $javac -encoding UTF-8 -cp "lib/mysql-connector-j-8.3.0.jar;src" -d "bin" $sources

if ($LASTEXITCODE -eq 0) {
    Write-Host "[SUCCESS] All files compiled successfully into bin/" -ForegroundColor Green
} else {
    Write-Host "[ERROR] Compilation failed." -ForegroundColor Red
}
