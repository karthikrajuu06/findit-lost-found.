@echo off
title FindIt - Smart Lost ^& Found Management System
color 0B
cls
echo ======================================================================
echo             FINDIT - SMART LOST ^& FOUND MANAGEMENT SYSTEM            
echo ======================================================================
echo.
echo [1/3] Checking MySQL database service...
sc query MySQL80 2>nul | find "RUNNING" >nul
if %ERRORLEVEL% NEQ 0 (
    sc query MySQL 2>nul | find "RUNNING" >nul
    if %ERRORLEVEL% NEQ 0 (
        echo [INFO] Attempting to start MySQL service...
        net start MySQL80 >nul 2>&1 || net start MySQL >nul 2>&1
    )
)
echo [OK] Database service check completed.
echo.

echo [2/3] Launching browser window...
start "" cmd /c "timeout /t 5 /nobreak >nul && start http://localhost:8080"

echo [3/3] Starting Spring Boot Server & Embedded Web UI...
echo ======================================================================
echo Application URL : http://localhost:8080
echo API Base URL    : http://localhost:8080/api
echo.
echo [Tip] Leave this console window open while using the application.
echo [Tip] Press Ctrl + C or close this window to stop the application.
echo ======================================================================
echo.

cd /d "%~dp0src\findit-api"

if exist "target\findit-api-0.0.1-SNAPSHOT.jar" (
    java -jar "target\findit-api-0.0.1-SNAPSHOT.jar"
) else (
    call .\mvnw.cmd spring-boot:run
)

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Application stopped with an error. Falling back to Maven run...
    call .\mvnw.cmd spring-boot:run
)

pause
