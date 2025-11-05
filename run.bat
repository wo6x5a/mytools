@echo off
echo Starting Image Watermark Application...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Java is not installed or not in PATH.
    echo Please install Java 11 or higher and try again.
    pause
    exit /b 1
)

REM Set JAVA_HOME if not already set
if "%JAVA_HOME%"=="" (
    echo JAVA_HOME is not set. Attempting to detect Java location...
    for /f "tokens=*" %%i in ('where java') do set JAVA_EXE=%%i
    for %%i in ("%JAVA_EXE%") do set JAVA_BIN=%%~dpi
    for %%i in ("%JAVA_BIN:~0,-5%") do set JAVA_HOME=%%~fi
    echo Detected JAVA_HOME: %JAVA_HOME%
    echo.
)

REM Check if Maven wrapper exists
if exist "mvnw.cmd" (
    echo Using Maven Wrapper...
    call mvnw.cmd spring-boot:run
    goto :end
)

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Maven is not installed or not in PATH.
    echo.
    echo Please either:
    echo 1. Install Maven 3.6+ and add it to PATH
    echo 2. Or download and place mvnw.cmd in this directory
    echo.
    echo You can download Maven from: https://maven.apache.org/download.cgi
    pause
    exit /b 1
) else (
    echo Maven found. Starting the application...
    call mvn spring-boot:run
)

:end
pause