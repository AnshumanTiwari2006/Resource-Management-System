@echo off
echo Compiling Java files...
javac ResourceMonitor.java DatabaseHandler.java ResourceManagerGUI.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Compilation successful!
    echo.
    echo Starting Task Manager...
    echo.
    java ResourceManagerGUI
) else (
    echo.
    echo Compilation failed! Please check the errors above.
    pause
)
