# Quick Start Guide

## Current Situation

Your system has:
- ✅ Java 8 installed (project requires Java 17)
- ✅ Docker installed (but Docker Desktop may not be running)

## Option 1: Start Docker Desktop and Build (Recommended - No Java 17 needed)

1. **Start Docker Desktop:**
   - Open Docker Desktop application
   - Wait for it to fully start (whale icon in system tray)

2. **Build and run:**
   ```powershell
   .\build-and-run.ps1
   ```
   
   Or manually:
   ```powershell
   # Build using Maven in Docker
   docker run --rm -v ${PWD}:/app -w /app maven:3.9-eclipse-temurin-17 mvn clean package -DskipTests
   
   # Start all services
   docker-compose up --build
   ```

## Option 2: Install Java 17 Locally

1. **Download Java 17:**
   - Visit: https://adoptium.net/temurin/releases/?version=17
   - Download Windows x64 installer
   - Install it

2. **Set JAVA_HOME:**
   ```powershell
   # For current session
   $env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot"
   
   # Verify
   java -version  # Should show version 17
   ```

3. **Build and run:**
   ```powershell
   mvn clean package
   java -jar target/chat-history-service-1.0.0.jar
   ```

## Option 3: Use Docker Compose (Easiest)

If Docker Desktop is running:

```powershell
# Make sure .env file exists
if (-not (Test-Path .env)) {
    Copy-Item .env.example .env
    # Edit .env and set API_KEY and DB_PASSWORD
}

# Build and start everything
docker-compose up --build
```

This will:
- Build the application using Java 17 in Docker
- Start PostgreSQL database
- Start the application
- Start pgAdmin (optional)

## Access Points

Once running:
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **pgAdmin**: http://localhost:5050

## Next Steps

1. Choose one of the options above
2. If using Docker, make sure Docker Desktop is running
3. Run the build script or commands
4. Access the Swagger UI to test the API

