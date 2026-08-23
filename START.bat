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

echo  [1/4] Setting up MySQL database...
echo  (Enter your MySQL root password when prompted)
echo.
%MYSQL% -u root -p < "%ROOT%setup_fixed.sql"
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [ERROR] Database setup failed!
    echo  Make sure MySQL is running and your password is correct.
    pause
    exit /b 1
)
echo.
echo  [OK] Database ready!
echo.

echo  [2/4] Copying resources...
robocopy "%ROOT%src\main\resources" "%ROOT%bin" /s /nfl /ndl /nc /ns /np >nul
echo  [OK] Resources ready!
echo.

echo  [3/4] Starting SPICAS server...
echo.
echo  =====================================================
echo    Open your browser at: http://localhost:8080
echo.
echo    Login credentials:
echo      Admin   : admin    / Admin@2024
echo      Advisor : advisor1 / Advisor@2024
echo      Staff   : staff1   / Staff@2024
echo      Student : stu001   / Student@2024
echo  =====================================================
echo.

echo  [4/4] Opening browser...
timeout /t 2 /nobreak >nul
start "" "http://localhost:8080"

%JAVA% -cp "%ROOT%bin;%ROOT%lib\mysql-connector-j-8.3.0.jar" com.spicas.Main
pause
