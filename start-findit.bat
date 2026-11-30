@echo off
title FindIt - Smart Lost ^& Found Management System
color 0B
cls
echo ======================================================================
echo             FINDIT - SMART LOST ^& FOUND MANAGEMENT SYSTEM            
echo ======================================================================
echo.

:: Locate JDK 21
set "JAVA_CMD=java"
if exist "C:\Program Files\Java\jdk-21.0.12.1\bin\java.exe" (
    set "JAVA_CMD=C:\Program Files\Java\jdk-21.0.12.1\bin\java.exe"
) else if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
)

echo [1/3] Checking MySQL database service (MySQL80)...
sc query MySQL80 2>nul | find "RUNNING" >nul
if %ERRORLEVEL% NEQ 0 (
    echo [INFO] Starting MySQL80 service...
    net start MySQL80 >nul 2>&1
)
echo [OK] MySQL Database service is running.
echo.

echo [2/3] Auto-launcher initialized.
echo       The browser will open automatically as soon as the server is ready...
start /b powershell -WindowStyle Hidden -Command "$retry=0; while ($retry -lt 30) { Start-Sleep -Seconds 2; try { $r = Invoke-WebRequest -Uri 'http://localhost:8080' -UseBasicParsing -TimeoutSec 1; if ($r.StatusCode -eq 200) { Start-Process 'http://localhost:8080'; break } } catch {}; $retry++ }"

echo.
echo [3/3] Starting Spring Boot Server ^& Web UI...
echo ======================================================================
echo Application URL : http://localhost:8080
echo API Base URL    : http://localhost:8080/api
echo Java Executable : %JAVA_CMD%
echo.
echo [Tip] Leave this console window open while using FindIt.
echo [Tip] Press Ctrl + C or close this window to stop the application.
echo ======================================================================
echo.

cd /d "%~dp0src\findit-api"

"%JAVA_CMD%" -jar "target\findit-api-0.0.1-SNAPSHOT.jar"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [INFO] Executable jar failed. Falling back to Maven wrapper...
    call .\mvnw.cmd spring-boot:run
)

pause
