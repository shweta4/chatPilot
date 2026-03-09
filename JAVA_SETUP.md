# Java 17 Setup Guide

This project requires **Java 17** to build and run. The current system has Java 8 installed, which is not compatible with Spring Boot 3.2.0.

## Option 1: Install Java 17 (Recommended)

### Windows

1. **Download Java 17:**
   - Oracle JDK 17: https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html
   - OpenJDK 17: https://adoptium.net/temurin/releases/?version=17
   - Amazon Corretto 17: https://aws.amazon.com/corretto/

2. **Install Java 17:**
   - Run the installer and follow the installation wizard
   - Note the installation path (e.g., `C:\Program Files\Java\jdk-17`)

3. **Set JAVA_HOME:**
   ```powershell
   # Set JAVA_HOME for current session
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
   
   # Set JAVA_HOME permanently (run as Administrator)
   [System.Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Java\jdk-17", "Machine")
   ```

4. **Update PATH:**
   ```powershell
   # Add to PATH permanently (run as Administrator)
   $currentPath = [System.Environment]::GetEnvironmentVariable("Path", "Machine")
   [System.Environment]::SetEnvironmentVariable("Path", "$currentPath;$env:JAVA_HOME\bin", "Machine")
   ```

5. **Verify Installation:**
   ```powershell
   java -version
   # Should show: java version "17.x.x"
   ```

### Using Chocolatey (Windows)
```powershell
choco install openjdk17
refreshenv
```

### Using SDKMAN (Cross-platform)
```bash
sdk install java 17.0.9-tem
sdk use java 17.0.9-tem
```

## Option 2: Use Docker (No Local Java Installation Needed)

If you don't want to install Java 17 locally, you can build and run the project entirely in Docker:

```bash
# Build using Docker
docker-compose build

# Run the application
docker-compose up
```

The Dockerfile uses `openjdk:17-slim` which includes Java 17.

## Option 3: Configure Maven to Use Specific Java Version

If you have Java 17 installed but Maven is using Java 8:

1. **Find Java 17 installation:**
   ```powershell
   Get-ChildItem "C:\Program Files\Java" | Select-Object Name
   ```

2. **Set JAVA_HOME before running Maven:**
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
   mvn clean package
   ```

3. **Or create a `.mvn/jvm.config` file** (already created) and set JAVA_HOME in your system environment variables.

## Verify Java 17 is Active

After installation, verify:
```powershell
java -version
javac -version
mvn -version  # Should show Java 17
```

## Build the Project

Once Java 17 is configured:
```powershell
mvn clean package
```

This will create the JAR file in the `target/` directory.

