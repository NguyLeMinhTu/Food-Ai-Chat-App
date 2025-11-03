@echo off
REM Script to help configure local.properties for Groq API

setlocal enabledelayedexpansion

echo.
echo ================================================
echo Groq API Configuration Setup for FoodAI Chat
echo ================================================
echo.

set "local_props=c:\Users\Admin\foodaichat\local.properties"

echo.
echo This script will help you add Groq API configuration to local.properties
echo.

:get_api_key
set /p api_key="Enter your Groq API key (starts with gsk_): "

if "%api_key%"=="" (
    echo Error: API key cannot be empty.
    goto get_api_key
)

REM Validate basic format (should start with gsk_)
echo.!api_key! | findstr /r "^gsk_" >nul
if errorlevel 1 (
    echo Warning: Your key does not start with 'gsk_'. Make sure you copied it correctly from https://console.groq.com/keys
    set /p confirm="Continue anyway? (yes/no): "
    if /i "!confirm!"=="no" goto get_api_key
)

echo.
echo ================================================
echo Configuration to be added:
echo ================================================
echo.
echo AI_API_KEY=%api_key%
echo API_URL=https://api.groq.com/openai/v1/chat/completions
echo AI_MODEL=llama-3.2-70b-text-preview
echo.

set /p confirm="Confirm? (yes/no): "
if /i "!confirm!"=="no" (
    echo Cancelled.
    goto end
)

REM Backup original if it exists
if exist "%local_props%" (
    echo Backing up original local.properties...
    copy "%local_props%" "%local_props%.backup"
)

REM Update or create local.properties
echo.
echo Updating %local_props%...
echo.

REM Remove existing entries if they exist (this is a simple approach)
if exist "%local_props%" (
    findstr /v /i "AI_API_KEY\|API_URL\|AI_MODEL" "%local_props%" > "%local_props%.tmp"
    move /Y "%local_props%.tmp" "%local_props%" >nul
)

REM Add our configuration
echo. >> "%local_props%"
echo. >> "%local_props%"
echo # Groq API Configuration >> "%local_props%"
echo # Updated by setup script >> "%local_props%"
echo AI_API_KEY=%api_key% >> "%local_props%"
echo API_URL=https://api.groq.com/openai/v1/chat/completions >> "%local_props%"
echo AI_MODEL=llama-3.2-70b-text-preview >> "%local_props%"

echo.
echo ================================================
echo Configuration added successfully!
echo ================================================
echo.
echo Next steps:
echo 1. Run: cd c:\Users\Admin\foodaichat
echo 2. Run: .\gradlew clean build
echo 3. Install app: .\gradlew installDebug
echo 4. Clear app data: adb shell pm clear com.example.foodaichat
echo 5. Run app and check logs: adb logcat AIService:V *:S
echo.
echo Current local.properties content:
echo ================================================
type "%local_props%"

:end
endlocal
pause
exit /b 0

