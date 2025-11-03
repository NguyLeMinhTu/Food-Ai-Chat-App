@echo off
REM Script to help setup and test Groq API configuration for Android app

setlocal enabledelayedexpansion

echo.
echo ============================================
echo Groq API Configuration Helper for FoodAI Chat
echo ============================================
echo.

:menu
echo.
echo Options:
echo 1. Generate curl test command (you provide API key)
echo 2. Clear app data/SharedPreferences (requires adb)
echo 3. View app logs (requires adb)
echo 4. Check if adb is available
echo 5. Exit
echo.

set /p choice="Enter your choice (1-5): "

if "%choice%"=="1" goto generate_curl
if "%choice%"=="2" goto clear_data
if "%choice%"=="3" goto view_logs
if "%choice%"=="4" goto check_adb
if "%choice%"=="5" goto exit_script

echo Invalid choice. Please try again.
goto menu

:generate_curl
echo.
echo ============================================
echo Groq API - curl Test Command
echo ============================================
echo.
set /p api_key="Enter your Groq API key (starts with gsk_): "

if "%api_key%"=="" (
    echo Error: API key cannot be empty.
    goto menu
)

echo.
echo Copy and paste the following command in cmd.exe:
echo.
echo curl -v -X POST https://api.groq.com/openai/v1/chat/completions ^
echo   -H "Content-Type: application/json" ^
echo   -H "Authorization: Bearer %api_key%" ^
echo   -d "{\"model\":\"llama3-8b-8192\",\"messages\":[{\"role\":\"user\",\"content\":\"Hello, Groq!\"}]}"
echo.
echo If you get 200 OK with JSON response, your key works!
echo If you get 401, check if the key is correct.
echo If you get HTML response (404), the endpoint is wrong.
echo.
goto menu

:clear_data
echo.
echo ============================================
echo Clear App Data (requires adb and running device/emulator)
echo ============================================
echo.
adb devices >nul 2>&1
if errorlevel 1 (
    echo Error: adb not found or no device connected.
    echo Please ensure Android SDK is installed and device/emulator is running.
    goto menu
)

echo Clearing app data for com.example.foodaichat...
adb shell pm clear com.example.foodaichat
if errorlevel 0 (
    echo Successfully cleared app data!
    echo The app will now use default API_URL and model from build.gradle.kts
) else (
    echo Failed to clear app data. Check if device is connected.
)
goto menu

:view_logs
echo.
echo ============================================
echo View AIService Logs (requires adb)
echo ============================================
echo.
adb devices >nul 2>&1
if errorlevel 1 (
    echo Error: adb not found or no device connected.
    goto menu
)

echo Showing recent logs from AIService...
echo Press Ctrl+C to stop.
echo.
adb logcat AIService:V *:S
goto menu

:check_adb
echo.
echo ============================================
echo Check ADB Availability
echo ============================================
echo.
adb devices >nul 2>&1
if errorlevel 1 (
    echo ERROR: adb is NOT available or no device connected.
    echo.
    echo Solutions:
    echo 1. Install Android SDK (includes adb)
    echo 2. Add Android SDK platform-tools to PATH
    echo 3. Connect an Android device or emulator
) else (
    echo ADB is available. Connected devices:
    adb devices
)
goto menu

:exit_script
echo Exiting...
endlocal
exit /b 0

