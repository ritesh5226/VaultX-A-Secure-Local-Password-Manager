# VaultX Build Script
Write-Host "Building VaultX Desktop Application..." -ForegroundColor Cyan

$javacBin = "javac"
if (Test-Path "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe") {
    $javacBin = "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe"
}

if (-not (Test-Path "target\classes")) {
    New-Item -ItemType Directory -Path "target\classes" -Force | Out-Null
}

$sources = (Get-ChildItem -Recurse -Filter "*.java" src).FullName
& $javacBin -encoding UTF-8 -cp "lib/flatlaf-3.5.4.jar" -d "target/classes" $sources

if ($LASTEXITCODE -eq 0) {
    Write-Host "Build Succeeded! All classes compiled into target/classes" -ForegroundColor Green
} else {
    Write-Error "Build Failed with error code $LASTEXITCODE"
}
