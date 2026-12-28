@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

echo Building DormEase (Pure Java SE)...
if not exist bin mkdir bin

set "SOURCES_FILE=%TEMP%\dormease_sources.txt"
if exist "%SOURCES_FILE%" del "%SOURCES_FILE%"
for /r "src" %%F in (*.java) do (
    set "LINE=%%F"
    set "LINE=!LINE:\=/!"
    echo "!LINE!" >> "%SOURCES_FILE%"
)

javac -encoding UTF-8 -d bin @"%SOURCES_FILE%"
set "RC=%ERRORLEVEL%"
del "%SOURCES_FILE%"
if not "%RC%"=="0" (
    echo BUILD FAILED with exit code %RC%.
    exit /b %RC%
)

echo Packaging DormEase.jar...
if exist "%~dp0DormEase.jar" del "%~dp0DormEase.jar"
jar cfe DormEase.jar com.dormease.Main -C bin com
if not "%ERRORLEVEL%"=="0" (
    echo JAR PACKAGING FAILED.
    exit /b 1
)

echo Build complete: DormEase.jar
exit /b 0
