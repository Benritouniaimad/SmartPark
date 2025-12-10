@echo off
echo ========================================
echo Smart Parking - Reservation Service Build Fix
echo ========================================
echo.

REM Find Java installation
echo Searching for Java installation...
for /f "tokens=*" %%i in ('where javac 2^>nul') do set JAVAC_PATH=%%i

if not defined JAVAC_PATH (
    echo ERROR: Java JDK not found in PATH
    echo Please install JDK 17 and add it to your PATH
    echo.
    echo Trying common JDK locations...

    if exist "C:\Program Files\Java\jdk-17" (
        set "JAVA_HOME=C:\Program Files\Java\jdk-17"
        echo Found JDK at: !JAVA_HOME!
    ) else if exist "C:\Program Files\Eclipse Adoptium\jdk-17" (
        set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17"
        echo Found JDK at: !JAVA_HOME!
    ) else if exist "C:\Program Files\Microsoft\jdk-17" (
        set "JAVA_HOME=C:\Program Files\Microsoft\jdk-17"
        echo Found JDK at: !JAVA_HOME!
    ) else (
        echo ERROR: Could not find JDK 17 in common locations
        pause
        exit /b 1
    )
) else (
    for %%i in ("%JAVAC_PATH%") do set "JAVA_HOME=%%~dpi.."
    echo Found Java at: %JAVA_HOME%
)

echo.
echo Setting JAVA_HOME to: %JAVA_HOME%
set PATH=%JAVA_HOME%\bin;%PATH%

echo.
echo Java version:
"%JAVA_HOME%\bin\java" -version

echo.
echo ========================================
echo Step 1: Cleaning previous build...
echo ========================================
call mvnw.cmd clean

echo.
echo ========================================
echo Step 2: Generating Protobuf files...
echo ========================================
call mvnw.cmd protobuf:compile protobuf:compile-custom

echo.
echo ========================================
echo Step 3: Compiling Java sources...
echo ========================================
call mvnw.cmd compiler:compile -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ========================================
    echo Build FAILED - Trying alternative approach
    echo ========================================
    echo.
    echo Attempting to compile with IntelliJ...
    echo Please open IntelliJ IDEA and do the following:
    echo 1. File ^> Invalidate Caches / Restart
    echo 2. Build ^> Rebuild Project
    echo 3. Right-click reservation module ^> Maven ^> Reload Project
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Step 4: Packaging the application...
echo ========================================
call mvnw.cmd package -DskipTests

echo.
echo ========================================
echo BUILD SUCCESS!
echo ========================================
echo.
echo You can now run the application with:
echo   mvnw.cmd spring-boot:run
echo.
echo Or from IntelliJ by running ReservationServiceApplication
echo.
pause

