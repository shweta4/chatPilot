# Quick start script for Chat History Service (PowerShell)

Write-Host "Starting Chat History Service with Docker Compose..." -ForegroundColor Green

# Check if .env exists
if (-not (Test-Path .env)) {
    Write-Host "Creating .env file from .env.example..." -ForegroundColor Yellow
    Copy-Item .env.example .env
    Write-Host "Please edit .env file and set your API_KEY and DB_PASSWORD" -ForegroundColor Yellow
    exit 1
}

# Start services
docker-compose up --build

