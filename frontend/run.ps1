# VaultX Launcher Script (PowerShell)
Set-Location $PSScriptRoot

Write-Host "========================================================" -ForegroundColor Cyan
Write-Host " VaultX - Enterprise Zero-Knowledge Password Manager" -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan
Write-Host ""

$javaBin = "java"
$javacBin = "javac"
if (Test-Path "C:\Program Files\Java\jdk-21.0.12\bin\java.exe") {
    $javaBin = "C:\Program Files\Java\jdk-21.0.12\bin\java.exe"
    $javacBin = "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe"
}

if (-not (Test-Path "target\classes\com\vaultx\VaultXApp.class")) {
    Write-Host "Compiling Java source files..." -ForegroundColor Yellow
    if (-not (Test-Path "target\classes")) { New-Item -ItemType Directory -Path "target\classes" -Force | Out-Null }
    $sources = (Get-ChildItem -Recurse -Filter "*.java" src).FullName
    & $javacBin -encoding UTF-8 -cp "lib/flatlaf-3.5.4.jar" -d "target/classes" $sources
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Compilation failed."
        exit $LASTEXITCODE
    }
    Write-Host "Compilation complete." -ForegroundColor Green
}

Write-Host "Launching VaultX Desktop Frontend..." -ForegroundColor Green
Write-Host "Demo Master Password: vaultx123" -ForegroundColor Magenta
Write-Host ""

& $javaBin -cp "target/classes;lib/flatlaf-3.5.4.jar" com.vaultx.VaultXApp
