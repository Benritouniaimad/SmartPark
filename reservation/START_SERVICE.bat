@echo off
echo ====================================================================
echo   RESERVATION SERVICE - STARTUP SCRIPT
echo ====================================================================
echo.
echo This script helps you start the reservation service.
echo.
echo IMPORTANT: Maven command line has Java compiler issues on your system.
echo SOLUTION: Use IntelliJ IDEA to build and run instead.
echo.
echo ====================================================================
echo   STEP-BY-STEP INSTRUCTIONS
echo ====================================================================
echo.
echo 1. Open IntelliJ IDEA
echo.
echo 2. File -^> Invalidate Caches... -^> Invalidate and Restart
echo.
echo 3. After restart, click the Maven tool window (right sidebar)
echo.
echo 4. Click "Reload All Maven Projects" (circular arrows icon)
echo.
echo 5. Build -^> Rebuild Project (or press Ctrl+F9)
echo.
echo 6. Open: ReservationServiceApplication.java
echo.
echo 7. Click the green play button ▶️ next to main() method
echo.
echo 8. Select "Run"
echo.
echo ====================================================================
echo   WHAT YOU SHOULD SEE WHEN IT WORKS
echo ====================================================================
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║              ✅ gRPC CONNECTION SUCCESSFUL!              ║
echo ╠══════════════════════════════════════════════════════════╣
echo ║  User Details Retrieved:                                 ║
echo ║  • ID: 1                                                 ║
echo ║  • Email: user@example.com                               ║
echo ║  • Name: John Doe                                        ║
echo ║  • Phone: +1234567890                                    ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo ====================================================================
echo   PREREQUISITES (Must be running FIRST)
echo ====================================================================
echo.
echo ✅ PostgreSQL database (reservation_db)
echo ✅ user-service (gRPC on port 9091)
echo ✅ discoveryservice (Eureka on port 8761)
echo.
echo ====================================================================
echo.
pause

