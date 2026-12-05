@echo off
setlocal EnableExtensions
cd /d "%~dp0"

REM Minecraft 1.21.11 uses Java 21. Require a JDK, not only a JRE.
where java >nul 2>nul
if errorlevel 1 (
    echo ERROR: Java 21 JDK was not found in PATH.
    echo Install a 64-bit JDK 21 and add its bin folder to PATH.
    pause
    exit /b 1
)
where javac >nul 2>nul
if errorlevel 1 (
    echo ERROR: javac was not found. Install a full JDK 21, not a JRE.
    pause
    exit /b 1
)

set "GRADLE_VERSION=9.7.1"
set "GRADLE_SHA256=acd53f1edaf02f1a8ff99879f8a34b302661a057d9b063ae9e35b552f804d20a"
set "GRADLE_DIR=%~dp0.gradle-dist\gradle-%GRADLE_VERSION%"
set "GRADLE_EXE=%GRADLE_DIR%\bin\gradle.bat"
set "GRADLE_ZIP=%~dp0.gradle-dist\gradle-%GRADLE_VERSION%-bin.zip"

if not exist "%GRADLE_EXE%" goto download_gradle
goto build_project

:download_gradle
echo Downloading Gradle %GRADLE_VERSION%...
if not exist ".gradle-dist" mkdir ".gradle-dist"
if exist "%GRADLE_DIR%" rmdir /s /q "%GRADLE_DIR%"
powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -UseBasicParsing -Uri 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%GRADLE_ZIP%'"
if errorlevel 1 (
    echo ERROR: Gradle download failed. Check your internet connection.
    pause
    exit /b 1
)

REM Verify the official SHA-256 before extracting the Gradle distribution.
powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "$actual=(Get-FileHash -LiteralPath '%GRADLE_ZIP%' -Algorithm SHA256).Hash.ToLower(); if ($actual -ne '%GRADLE_SHA256%') { Write-Error ('Gradle checksum mismatch: ' + $actual); exit 1 }; Expand-Archive -LiteralPath '%GRADLE_ZIP%' -DestinationPath '%~dp0.gradle-dist' -Force"
if errorlevel 1 (
    echo ERROR: Gradle archive is corrupt or failed checksum verification.
    del /q "%GRADLE_ZIP%" 2>nul
    pause
    exit /b 1
)
del /q "%GRADLE_ZIP%" 2>nul
if not exist "%GRADLE_EXE%" (
    echo ERROR: Gradle was extracted incorrectly.
    pause
    exit /b 1
)

:build_project
echo.
echo Using Gradle %GRADLE_VERSION%:
call "%GRADLE_EXE%" --version
if errorlevel 1 (
    echo ERROR: Gradle could not start. Delete the .gradle-dist folder and run build.bat again.
    pause
    exit /b 1
)

REM Stop stale daemons and use a single worker for a predictable local build.
call "%GRADLE_EXE%" --stop >nul 2>nul
call "%GRADLE_EXE%" --no-daemon --max-workers=1 build
if errorlevel 1 (
    echo.
    echo BUILD FAILED.
    echo If the error mentions SystemApplicationClassLoaderWorker, delete:
    echo   %~dp0.gradle-dist
    echo Then run build.bat again to download a clean Gradle distribution.
    pause
    exit /b 1
)

echo.
echo BUILD SUCCESSFUL.
echo Output:
dir /b "build\libs\*.jar"
pause
