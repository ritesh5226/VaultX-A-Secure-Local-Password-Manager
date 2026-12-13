@echo off
setlocal
cd /d "%~dp0"
title VaultX Launcher

echo ========================================================
echo  VaultX - Enterprise Zero-Knowledge Password Manager
echo ========================================================
echo.

:: Detect Java executable
set "JAVA_EXE=java"
if exist "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" (
    set "JAVA_EXE=C:\Program Files\Java\jdk-21.0.12\bin\java.exe"
)

:: Compile if target/classes does not exist
if not exist "target\classes\com\vaultx\VaultXApp.class" (
    echo Compiling Java source files...
    if not exist "target\classes" mkdir "target\classes"
    
    set "JAVAC_EXE=javac"
    if exist "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe" (
        set "JAVAC_EXE=C:\Program Files\Java\jdk-21.0.12\bin\javac.exe"
    )
    
    dir /s /b src\main\java\*.java > sources.txt
    "%JAVAC_EXE%" -encoding UTF-8 -cp "lib\flatlaf-3.5.4.jar" -d target\classes @sources.txt
    del sources.txt
    if errorlevel 1 (
        echo Compilation failed!
        pause
        exit /b 1
    )
    echo Compilation successful!
)

echo Starting VaultX Desktop application...
echo Demo Master Password: vaultx123
echo.
"%JAVA_EXE%" -cp "target\classes;lib\flatlaf-3.5.4.jar" com.vaultx.VaultXApp

if errorlevel 1 (
    echo Application exited with error code %errorlevel%
    pause
)

endlocal
