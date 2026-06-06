@echo off
chcp 65001 >nul
echo ========================================
echo   TwoT Fitness Desktop - JavaFX App
echo ========================================
echo.

set JAVAFX_PATH=lib\javafx-sdk-21.0.2\lib
set JDBC_JAR=lib\jdbc\mssql-jdbc-12.6.1.jre11.jar
set CP=%JAVAFX_PATH%\javafx.base.jar;%JAVAFX_PATH%\javafx.controls.jar;%JAVAFX_PATH%\javafx.fxml.jar;%JAVAFX_PATH%\javafx.graphics.jar;%JDBC_JAR%

echo [INFO] Compiling...
if not exist "out" mkdir out

setlocal enabledelayedexpansion
set SOURCES=
for /f "delims=" %%i in ('dir /s /b src\main\java\*.java ^| findstr /v "module-info"') do set SOURCES=!SOURCES! "%%i"

javac -cp "%CP%" -encoding UTF-8 -d out !SOURCES!

if !ERRORLEVEL! neq 0 (
    echo [ERROR] Compile that bai!
    pause
    exit /b 1
)
endlocal

xcopy /s /y /q src\main\resources\* out\ >nul 2>&1

echo [INFO] Running TwoT Fitness...
java --enable-native-access=javafx.graphics --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "out;%JDBC_JAR%" com.gympro.GymProApp
pause
