@echo off
REM Load Tester Service Test Script for Windows
REM This script demonstrates how to use the load tester service

set LOAD_TESTER_URL=http://localhost:8090/api/v1/load-test

echo === Load Tester Service Test Script ===
echo.

REM Check if service is running
echo Checking if Load Tester Service is running...
curl -s -f "%LOAD_TESTER_URL%/health" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Load Tester Service is running
) else (
    echo ❌ Load Tester Service is not running. Please start it first.
    pause
    exit /b 1
)

echo.
echo Choose test type:
echo 1. Test Thundering Herd Backends (transaction-summary)
echo 2. Test Custom Load Test  
echo 3. Test Backend Load Endpoints
echo 4. Test Async Summary Endpoints (Best for Coalescing Demo)
echo 5. Demonstrate Sync vs Async
echo 6. Run All Tests
echo.
set /p choice="Enter your choice (1-6): "

if "%choice%"=="1" goto test_thundering_herd
if "%choice%"=="2" goto test_custom_load
if "%choice%"=="3" goto test_load_endpoints
if "%choice%"=="4" goto test_async_summary
if "%choice%"=="5" goto test_sync_async
if "%choice%"=="6" goto test_all
echo Invalid choice. Please run the script again.
pause
exit /b 1

:test_thundering_herd
echo.
echo === Testing Thundering Herd Backends - Transaction Summary ===
echo.
echo 1. Testing No-Cache Backend (localhost:8080/transaction-summary)...
curl -X POST "%LOAD_TESTER_URL%/test-no-cache?concurrentUsers=50&durationSeconds=30" -H "Content-Type: application/json"
echo.
echo 2. Testing Cache Solution Backend (localhost:8081/transaction-summary)...
curl -X POST "%LOAD_TESTER_URL%/test-simple-cache?concurrentUsers=50&durationSeconds=30" -H "Content-Type: application/json"
echo.
echo 3. Testing Request Coalescing Backend (localhost:8082/transaction-summary)...
curl -X POST "%LOAD_TESTER_URL%/test-request-coalescing?concurrentUsers=50&durationSeconds=30" -H "Content-Type: application/json"
if "%choice%"=="1" goto end
goto test_custom_load

:test_custom_load
echo.
echo === Testing Custom Load Test ===
echo.
echo Testing custom URL with async load test...
curl -X POST "%LOAD_TESTER_URL%/start" -H "Content-Type: application/json" -d "{\"targetUrl\": \"http://httpbin.org/delay/1\", \"httpMethod\": \"GET\", \"concurrentUsers\": 10, \"durationSeconds\": 15, \"timeoutSeconds\": 5, \"rateLimitPerSecond\": 20, \"testName\": \"HTTPBin Delay Test\", \"description\": \"Testing external service with delay\"}"
echo.
echo Getting active tests...
curl -s "%LOAD_TESTER_URL%/active"
if "%choice%"=="2" goto end
goto test_load_endpoints

:test_load_endpoints
echo.
echo === Testing Backend Load Endpoints ===
echo.
echo Testing No-Cache backend load endpoint...
curl -X POST "%LOAD_TESTER_URL%/test-load-endpoint?backend=no-cache&concurrentUsers=30&durationSeconds=20" -H "Content-Type: application/json"
echo.
echo Testing Request Coalescing backend load endpoint...
curl -X POST "%LOAD_TESTER_URL%/test-load-endpoint?backend=request-coalescing&concurrentUsers=30&durationSeconds=20" -H "Content-Type: application/json"
if "%choice%"=="3" goto end
goto test_sync_async

:test_sync_async
echo.
echo === Demonstrating Sync vs Async Testing ===
echo.
echo 1. Sync Test (waits for completion)...
curl -X POST "%LOAD_TESTER_URL%/start-sync" -H "Content-Type: application/json" -d "{\"targetUrl\": \"http://httpbin.org/status/200\", \"httpMethod\": \"GET\", \"concurrentUsers\": 5, \"durationSeconds\": 5, \"testName\": \"Sync Test Demo\"}"
echo.
echo 2. Async Test (returns immediately)...
curl -X POST "%LOAD_TESTER_URL%/start" -H "Content-Type: application/json" -d "{\"targetUrl\": \"http://httpbin.org/status/200\", \"httpMethod\": \"GET\", \"concurrentUsers\": 5, \"durationSeconds\": 5, \"testName\": \"Async Test Demo\"}"
if "%choice%"=="5" goto end

:test_async_summary
echo.
echo === Testing Async Summary for Coalescing Comparison ===
echo.
echo 1. No Cache Backend - Async Summary (should show thundering herd)...
curl -X POST "%LOAD_TESTER_URL%/test-async-summary?backend=no-cache&concurrentUsers=100&durationSeconds=30&userId=1" -H "Content-Type: application/json"
echo.
echo 2. Cache Solution Backend - Async Summary (should show cache benefits)...
curl -X POST "%LOAD_TESTER_URL%/test-async-summary?backend=simple-cache&concurrentUsers=100&durationSeconds=30&userId=1" -H "Content-Type: application/json"
echo.
echo 3. Request Coalescing Backend - Async Summary (should show best performance)...
curl -X POST "%LOAD_TESTER_URL%/test-async-summary?backend=request-coalescing&concurrentUsers=100&durationSeconds=30&userId=1" -H "Content-Type: application/json"
echo.
echo TIP: The Request Coalescing backend should show the best performance
echo      because multiple concurrent requests for the same user's data are coalesced into a single computation
if "%choice%"=="4" goto end

:test_all
goto test_thundering_herd

:end
echo.
echo === Test Complete ===
echo You can check the service status at: %LOAD_TESTER_URL%/health
echo You can view active tests at: %LOAD_TESTER_URL%/active
pause