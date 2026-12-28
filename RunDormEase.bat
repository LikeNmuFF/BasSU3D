@echo off
cd /d "%~dp0"

if not exist "%~dp0DormEase.jar" (
    call "%~dp0build.bat"
    if not "%ERRORLEVEL%"=="0" (
        pause
        exit /b %ERRORLEVEL%
    )
)

start "" javaw -jar "%~dp0DormEase.jar"
