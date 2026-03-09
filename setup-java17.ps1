# PowerShell script to help configure Java 17 for this project

Write-Host "Java 17 Setup Helper" -ForegroundColor Green
Write-Host "====================" -ForegroundColor Green
Write-Host ""

# Check current Java version
Write-Host "Current Java version:" -ForegroundColor Yellow
java -version 2>&1 | Select-Object -First 1

Write-Host ""
Write-Host "Checking for Java 17 installations..." -ForegroundColor Yellow

# Check common Java installation locations
$javaLocations = @(
    "C:\Program Files\Java",
    "C:\Program Files (x86)\Java",
    "$env:ProgramFiles\Java",
    "$env:ProgramFiles(x86)\Java",
    "$env:LOCALAPPDATA\Programs\Java"
)

$java17Found = $false
$java17Path = ""

foreach ($location in $javaLocations) {
    if (Test-Path $location) {
        $jdkFolders = Get-ChildItem $location -Directory -ErrorAction SilentlyContinue | Where-Object { 
            $_.Name -match "jdk-17|jdk17|java-17|java17|17\." 
        }
        
        if ($jdkFolders) {
            foreach ($folder in $jdkFolders) {
                $javaExe = Join-Path $folder.FullName "bin\java.exe"
                if (Test-Path $javaExe) {
                    $version = & $javaExe -version 2>&1 | Select-Object -First 1
                    if ($version -match "17") {
                        Write-Host "Found Java 17 at: $($folder.FullName)" -ForegroundColor Green
                        $java17Found = $true
                        $java17Path = $folder.FullName
                        break
                    }
                }
            }
        }
    }
}

if (-not $java17Found) {
    Write-Host ""
    Write-Host "Java 17 not found on this system." -ForegroundColor Red
    Write-Host ""
    Write-Host "Please install Java 17 using one of these methods:" -ForegroundColor Yellow
    Write-Host "1. Download from: https://adoptium.net/temurin/releases/?version=17" -ForegroundColor Cyan
    Write-Host "2. Using Chocolatey: choco install openjdk17" -ForegroundColor Cyan
    Write-Host "3. Or use Docker: docker-compose up --build" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "See JAVA_SETUP.md for detailed instructions." -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "Setting JAVA_HOME for current session..." -ForegroundColor Yellow
$env:JAVA_HOME = $java17Path
$env:PATH = "$java17Path\bin;$env:PATH"

Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""

Write-Host "Verifying Java version..." -ForegroundColor Yellow
java -version

Write-Host ""
Write-Host "To make this permanent, run as Administrator:" -ForegroundColor Yellow
Write-Host '[System.Environment]::SetEnvironmentVariable("JAVA_HOME", "' + $java17Path + '", "Machine")' -ForegroundColor Cyan
Write-Host ""

Write-Host "You can now run: mvn clean package" -ForegroundColor Green

