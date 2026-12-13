@echo off
setlocal

echo ========================================================
echo Starting DineEase – Restaurant Management System
echo ========================================================

REM Determine java executable
set JAVA_CMD=java
if exist "C:\Program Files\Java\jdk-26.0.1\bin\java.exe" (
    set "JAVA_CMD=C:\Program Files\Java\jdk-26.0.1\bin\java.exe"
)

REM Run Main application
"%JAVA_CMD%" -cp "bin;lib\mysql-connector-j-8.3.0.jar" Main

if %ERRORLEVEL% NEQ 0 (
    echo Application exited with error code %ERRORLEVEL%.
    pause
)
