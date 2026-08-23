@echo off
echo ============================================
echo   SPICAS — Full Build Script (No Maven)
echo ============================================

REM Step 1: Create output directories
if not exist bin mkdir bin
if not exist lib mkdir lib

REM Step 2: Check for MySQL connector JAR
if not exist "lib\mysql-connector-j-8.3.0.jar" (
    echo Downloading MySQL connector JAR...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar' -OutFile 'lib\mysql-connector-j-8.3.0.jar'"
)

REM Step 3: Compile all Java files
echo Compiling Java source files...
for /r src\main\java %%f in (*.java) do echo %%f >> sources.txt
javac -cp "lib\mysql-connector-j-8.3.0.jar" -d bin --release 11 @sources.txt
del sources.txt

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed. Check errors above.
    pause
    exit /b 1
)
echo [OK] Compilation successful!

REM Step 4: Copy resources
echo Copying resources...
xcopy /s /q src\main\resources\* bin\ 2>nul

echo.
echo ============================================
echo   Build complete! Run with: run.bat
echo ============================================
pause
