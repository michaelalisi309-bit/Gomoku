@echo off
REM Gomoku Game - Build and Run Script for Windows
REM This script helps compile, test, and run the Gomoku game

echo ========================================
echo    Gomoku Game - Build Script
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven from https://maven.apache.org/download.cgi
    echo.
    pause
    exit /b 1
)

echo Maven found!
echo.

REM Show menu
:MENU
echo.
echo Select an option:
echo 1. Clean and compile project
echo 2. Run all tests
echo 3. Package JAR file
echo 4. Run the game
echo 5. Generate JavaDoc
echo 6. Full build (clean, compile, test, package)
echo 7. Exit
echo.

set /p choice="Enter your choice (1-7): "

if "%choice%"=="1" goto COMPILE
if "%choice%"=="2" goto TEST
if "%choice%"=="3" goto PACKAGE
if "%choice%"=="4" goto RUN
if "%choice%"=="5" goto JAVADOC
if "%choice%"=="6" goto FULLBUILD
if "%choice%"=="7" goto END

echo Invalid choice. Please try again.
goto MENU

:COMPILE
echo.
echo ========================================
echo Compiling project...
echo ========================================
call mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    goto MENU
)
echo.
echo Compilation successful!
pause
goto MENU

:TEST
echo.
echo ========================================
echo Running tests...
echo ========================================
call mvn test
if %ERRORLEVEL% NEQ 0 (
    echo Tests failed!
    pause
    goto MENU
)
echo.
echo All tests passed!
pause
goto MENU

:PACKAGE
echo.
echo ========================================
echo Packaging JAR file...
echo ========================================
call mvn package
if %ERRORLEVEL% NEQ 0 (
    echo Packaging failed!
    pause
    goto MENU
)
echo.
echo JAR file created: target\gomoku-game-1.0.0.jar
pause
goto MENU

:RUN
echo.
echo ========================================
echo Running Gomoku Game...
echo ========================================
echo.

REM Check if JAR exists, if not build it
if not exist "target\gomoku-game-1.0.0.jar" (
    echo JAR file not found. Building project first...
    call mvn package -DskipTests
    if %ERRORLEVEL% NEQ 0 (
        echo Build failed!
        pause
        goto MENU
    )
)

java -jar target\gomoku-game-1.0.0.jar
goto MENU

:JAVADOC
echo.
echo ========================================
echo Generating JavaDoc...
echo ========================================
call mvn javadoc:javadoc
if %ERRORLEVEL% NEQ 0 (
    echo JavaDoc generation failed!
    pause
    goto MENU
)
echo.
echo JavaDoc generated in: target\site\apidocs\index.html
echo Opening JavaDoc in browser...
start target\site\apidocs\index.html
pause
goto MENU

:FULLBUILD
echo.
echo ========================================
echo Full build: clean, compile, test, package
echo ========================================
call mvn clean package
if %ERRORLEVEL% NEQ 0 (
    echo Build failed!
    pause
    goto MENU
)
echo.
echo Full build successful!
echo JAR file: target\gomoku-game-1.0.0.jar
pause
goto MENU

:END
echo.
echo Goodbye!
exit /b 0
