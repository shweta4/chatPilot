# Build and Run Script for Chat History Service
# This script checks for Java 17 or Docker and builds/runs accordingly

Write-Host "Chat History Service - Build and Run" -ForegroundColor Green
Write-Host "====================================" -ForegroundColor Green
Write-Host ""

# Check Java version
Write-Host "Checking Java version..." -ForegroundColor Yellow
$javaVersion = java -version 2>&1 | Select-String -Pattern "version" | Select-Object -First 1
Write-Host "Current: $javaVersion" -ForegroundColor Cyan

if ($javaVersion -match '"1[7-9]|"2[0-9]') {
    Write-Host "Java 17+ detected! Building with Maven..." -ForegroundColor Green
    Write-Host ""
    
    # Build
    Write-Host "Running: mvn clean package" -ForegroundColor Yellow
    mvn clean package
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "Build successful! JAR file created in target/" -ForegroundColor Green
        Write-Host ""
        Write-Host "To run the application:" -ForegroundColor Yellow
        Write-Host "1. Make sure PostgreSQL is running" -ForegroundColor Cyan
        Write-Host "2. Set environment variables (or use .env file)" -ForegroundColor Cyan
        Write-Host "3. Run: java -jar target/chat-history-service-1.0.0.jar" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "Or use Docker Compose:" -ForegroundColor Yellow
        Write-Host "docker-compose up" -ForegroundColor Cyan
    } else {
        Write-Host "Build failed!" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "Java 17+ not found. Checking Docker..." -ForegroundColor Yellow
    Write-Host ""
    
    # Check Docker
    try {
        $dockerVersion = docker --version 2>&1
        Write-Host "Docker found: $dockerVersion" -ForegroundColor Cyan
        
        # Check if Docker daemon is running
        docker ps 2>&1 | Out-Null
        if ($LASTEXITCODE -eq 0) {
            Write-Host "Docker daemon is running!" -ForegroundColor Green
            Write-Host ""
            Write-Host "Building with Docker..." -ForegroundColor Yellow
            
            # Build using Docker
            docker run --rm -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-17 mvn clean package -DskipTests
            
            if ($LASTEXITCODE -eq 0) {
                Write-Host ""
                Write-Host "Build successful! Starting services with Docker Compose..." -ForegroundColor Green
                Write-Host ""
                
                # Check if .env exists
                if (-not (Test-Path .env)) {
                    Write-Host "Creating .env file from .env.example..." -ForegroundColor Yellow
                    Copy-Item .env.example .env
                    Write-Host "Please edit .env and set your API_KEY and DB_PASSWORD" -ForegroundColor Yellow
                    Write-Host ""
                }
                
                Write-Host "Starting services..." -ForegroundColor Yellow
                docker-compose up --build
            } else {
                Write-Host "Docker build failed!" -ForegroundColor Red
                exit 1
            }
        } else {
            Write-Host "Docker daemon is not running!" -ForegroundColor Red
            Write-Host ""
            Write-Host "Please start Docker Desktop and try again." -ForegroundColor Yellow
            Write-Host "Or install Java 17 from: https://adoptium.net/temurin/releases/?version=17" -ForegroundColor Yellow
            exit 1
        }
    } catch {
        Write-Host "Docker not found!" -ForegroundColor Red
        Write-Host ""
        Write-Host "You need either:" -ForegroundColor Yellow
        Write-Host "1. Java 17+ installed (download from https://adoptium.net/temurin/releases/?version=17)" -ForegroundColor Cyan
        Write-Host "2. Docker Desktop installed and running" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "See JAVA_SETUP.md for detailed instructions." -ForegroundColor Yellow
        exit 1
    }
}

