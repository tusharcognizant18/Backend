@echo off
REM Simple Test Script for Eureka Service Discovery
REM Tests the inter-service communication

echo.
echo ================================================
echo Eureka Service Discovery - Inter-Service Test
echo ================================================
echo.

echo Step 1: Check Eureka Server Status
echo.
curl http://localhost:8761/eureka/apps 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Eureka Server not running on port 8761
    echo [ACTION] Start Eureka Server: cd C:\Backend\eureka-server ^&^& .\mvnw.cmd spring-boot:run
    goto end
)
echo [SUCCESS] Eureka Server is running
echo.

echo Step 2: Check Risk Engine Service Health
echo.
curl http://localhost:8004/actuator/health 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Risk Engine Service not running on port 8004
    echo [ACTION] Start Risk Engine: cd C:\Backend\riskengine ^&^& .\mvnw.cmd spring-boot:run
    goto end
)
echo [SUCCESS] Risk Engine Service is running
echo.

echo Step 3: Check Underwriter Service Health
echo.
curl http://localhost:8008/actuator/health 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Underwriter Service not running on port 8008
    echo [ACTION] Start Underwriter: cd C:\Backend\underwriter ^&^& .\mvnw.cmd spring-boot:run
    goto end
)
echo [SUCCESS] Underwriter Service is running
echo.

echo Step 4: THE MAIN TEST - Inter-Service Call via Eureka
echo.
echo URL: http://localhost:8008/api/underwriter/check-risk-engine
echo.
echo What happens:
echo   1. Underwriter receives your request (port 8008)
echo   2. Uses Feign Client to call risk-service
echo   3. Eureka resolves "risk-service" to http://localhost:8004
echo   4. Calls: GET http://localhost:8004/api/risk/assessments/application/1
echo   5. Returns response with service communication info
echo.

curl http://localhost:8008/api/underwriter/check-risk-engine 2>nul

echo.
echo ================================================
echo Test Complete!
echo ================================================

:end

