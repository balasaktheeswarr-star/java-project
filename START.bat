@echo off
title SPICAS - Student Performance Intelligence System
color 0A
echo.
echo  =====================================================
echo    SPICAS - Student Performance Intelligence System
echo    Version 2.0
echo  =====================================================
echo.
set MYSQL="C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
set JAVA="C:\Program Files\Microsoft\jdk-17.0.18.8-hotspot\bin\java.exe"
set ROOT=%~dp0

echo  [1/3] Setting up database (ignore if already done)...
echo  Enter your MySQL root password when prompted:
echo.
%MYSQL% -u root -p < "%ROOT%setup_fixed.sql"
echo.

echo  [2/3] Copying resources...
robocopy "%ROOT%src\main\resources" "%ROOT%bin" /s /nfl /ndl /nc /ns /np >nul
echo  [OK] Resources ready!
echo.

echo  [3/3] Starting server...
echo.
echo  =====================================================
echo    Browser: http://localhost:8080
echo    Login  : admin / Admin@2024
echo  =====================================================
echo.
timeout /t 2 /nobreak >nul
start "" "http://localhost:8080"
%JAVA% -cp "%ROOT%bin;%ROOT%lib\mysql-connector-j-8.3.0.jar" com.spicas.Main
pause
