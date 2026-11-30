@echo off
title Olympus Trials: Java Odyssey
cd /d "%~dp0"
echo Launching Olympus Trials: Java Odyssey...
call mvnw.cmd javafx:run
if errorlevel 1 (
    echo.
    echo Launch failed. Press any key to exit.
    pause >nul
)
