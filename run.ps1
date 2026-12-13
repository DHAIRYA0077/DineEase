# PowerShell Run Script
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "Launching DineEase – Restaurant Management System" -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan

$java = "java"
if (Test-Path "C:\Program Files\Java\jdk-26.0.1\bin\java.exe") {
    $java = "C:\Program Files\Java\jdk-26.0.1\bin\java.exe"
}

& $java -cp "bin;lib/mysql-connector-j-8.3.0.jar" Main
