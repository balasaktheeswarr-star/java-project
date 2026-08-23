@echo off
echo ============================================
echo   SPICAS — Build and Run Script
echo ============================================

REM Copy static resources into bin/
echo Copying static resources...
xcopy /s /q src\main\resources\* bin\ 2>nul

REM Run the application
echo Starting SPICAS...
java -cp "bin;lib\mysql-connector-j-8.3.0.jar" com.spicas.Main
pause
