@echo off
title SmartDeposit Launcher
echo ===================================================
echo     Launching SmartDeposit v2.0 (JavaFX 21 + SQLite)
echo ===================================================
echo.
java -cp "out/production/Lab-6;lib/*" com.deposits.main.Launcher
if %ERRORLEVEL% neq 0 (
    echo.
    echo [ERROR] Application crashed or Java is not installed properly.
    pause
)
