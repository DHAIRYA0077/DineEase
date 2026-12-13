@echo off
setlocal enabledelayedexpansion

echo ========================================================
echo Compiling DineEase – Restaurant Management System
echo ========================================================

REM Check if bin directory exists, if not create it
if not exist "bin" mkdir bin

REM Determine javac executable
set JAVAC_CMD=javac
if exist "C:\Program Files\Java\jdk-26.0.1\bin\javac.exe" (
    set "JAVAC_CMD=C:\Program Files\Java\jdk-26.0.1\bin\javac.exe"
)

REM Find all java files in src
dir /s /b src\*.java > sources.txt

echo Compiling Java source files...
"%JAVAC_CMD%" -encoding UTF-8 -cp "lib\mysql-connector-j-8.3.0.jar;src" -d bin @sources.txt

if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] Compilation completed successfully into bin\ directory!
) else (
    echo [ERROR] Compilation failed. Please check the errors above.
)

del sources.txt
pause
