@echo off
REM Payment API Test Script
REM Tests the fixed payment endpoints

setlocal enabledelayedexpansion

set GATEWAY_URL=http://localhost:8000
set AUTH_TOKEN=Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJyYXNoaUBnbWFpbC5jb20iLCJpYXQiOjE3NzIzMDEyMzcsImV4cCI6MTc3MjM4NzYzNywidXNlcklkIjo5LCJyb2xlIjoiQ1VTVE9NRVIiLCJlbWFpbCI6InJhc2hpQGdtYWlsLmNvbSJ9.TyREU9r_aTwnO4WBWpN7venjmMJNqeiecjR0FnxoF2Q

echo.
echo ========================================
echo Payment API Test Suite
echo ========================================
echo.

REM Test 1: Get all payments
echo [TEST 1] GET /premiumPayments
echo Testing retrieval of all premium payments...
curl -X GET "%GATEWAY_URL%/premiumPayments" ^
  -H "Authorization: %AUTH_TOKEN%" ^
  -H "Accept: application/json"
echo.
echo.

REM Test 2: Get payment by ID
echo [TEST 2] GET /premiumPayments/PAY-1772301245168-1
echo Testing retrieval of specific payment...
curl -X GET "%GATEWAY_URL%/premiumPayments/PAY-1772301245168-1" ^
  -H "Authorization: %AUTH_TOKEN%" ^
  -H "Accept: application/json"
echo.
echo.

REM Test 3: Pay with card
echo [TEST 3] PUT /premiumPayments/PAY-1772301245168-1 (Card Payment)
echo Testing card payment...
curl -X PUT "%GATEWAY_URL%/premiumPayments/PAY-1772301245168-1" ^
  -H "Content-Type: application/json" ^
  -H "Authorization: %AUTH_TOKEN%" ^
  -d "{^
    \"paymentMethod\": \"card\",^
    \"paymentDate\": \"2026-02-28T22:57:37.000+00:00\",^
    \"paymentDetails\": {^
      \"card\": \"4532123456789010\",^
      \"holder\": \"John Doe\",^
      \"exp\": \"12/28\",^
      \"cvv\": \"123\"^
    }^
  }"
echo.
echo.

REM Test 4: Pay with UPI
echo [TEST 4] PUT /premiumPayments/PAY-1772301245168-1 (UPI Payment)
echo Testing UPI payment...
curl -X PUT "%GATEWAY_URL%/premiumPayments/PAY-1772301245168-1" ^
  -H "Content-Type: application/json" ^
  -H "Authorization: %AUTH_TOKEN%" ^
  -d "{^
    \"paymentMethod\": \"upi\",^
    \"paymentDate\": \"2026-02-28T22:57:37.000+00:00\",^
    \"paymentDetails\": {^
      \"upi\": \"user@bank\",^
      \"upiProvider\": \"GooglePay\"^
    }^
  }"
echo.
echo.

echo ========================================
echo Test Suite Complete
echo ========================================
echo.
echo Expected Results:
echo - Test 1 & 2: Should return 200 OK with payment data
echo - Test 3 & 4: Should return 200 OK with updated payment status "PAID"
echo.
echo If any test returns 400 Bad Request or 500 Internal Server Error,
echo check the PAYMENT_API_FIX_SUMMARY.md for troubleshooting.
echo.

