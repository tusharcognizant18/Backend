# Payment API Test Script (PowerShell)
# Tests the fixed payment endpoints

$GatewayUrl = "http://localhost:8000"
$AuthToken = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJyYXNoaUBnbWFpbC5jb20iLCJpYXQiOjE3NzIzMDEyMzcsImV4cCI6MTc3MjM4NzYzNywidXNlcklkIjo5LCJyb2xlIjoiQ1VTVE9NRVIiLCJlbWFpbCI6InJhc2hpQGdtYWlsLmNvbSJ9.TyREU9r_aTwnO4WBWpN7venjmMJNqeiecjR0FnxoF2Q"

function Test-PaymentAPI {
    param(
        [string]$TestName,
        [string]$Method,
        [string]$Endpoint,
        [object]$Body
    )

    Write-Host ""
    Write-Host "[$TestName]" -ForegroundColor Cyan
    Write-Host "Testing: $Method $Endpoint" -ForegroundColor Yellow

    $headers = @{
        "Authorization" = $AuthToken
        "Content-Type" = "application/json"
        "Accept" = "application/json"
    }

    $uri = "$GatewayUrl$Endpoint"

    try {
        if ($Body) {
            $response = Invoke-WebRequest -Uri $uri -Method $Method -Headers $headers -Body ($Body | ConvertTo-Json)
        } else {
            $response = Invoke-WebRequest -Uri $uri -Method $Method -Headers $headers
        }

        Write-Host "✓ Status: $($response.StatusCode) OK" -ForegroundColor Green
        Write-Host "Response:" -ForegroundColor Gray
        Write-Host ($response.Content | ConvertFrom-Json | ConvertTo-Json -Depth 3) -ForegroundColor White
    }
    catch {
        $errorResponse = $_.Exception.Response
        Write-Host "✗ Status: $($errorResponse.StatusCode) $($errorResponse.ReasonPhrase)" -ForegroundColor Red

        try {
            $errorBody = [System.IO.StreamReader]::new($errorResponse.GetResponseStream()).ReadToEnd()
            Write-Host "Error Response:" -ForegroundColor Gray
            Write-Host ($errorBody | ConvertFrom-Json | ConvertTo-Json -Depth 3) -ForegroundColor White
        }
        catch {
            Write-Host $_.Exception.Message -ForegroundColor Red
        }
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Payment API Test Suite" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# Test 1: Get all payments
Test-PaymentAPI -TestName "TEST 1" -Method "GET" -Endpoint "/premiumPayments"

# Test 2: Get payment by ID
Test-PaymentAPI -TestName "TEST 2" -Method "GET" -Endpoint "/premiumPayments/PAY-1772301245168-1"

# Test 3: Pay with card
$cardPayment = @{
    paymentMethod = "card"
    paymentDate = "2026-02-28T22:57:37.000+00:00"
    paymentDetails = @{
        card = "4532123456789010"
        holder = "John Doe"
        exp = "12/28"
        cvv = "123"
    }
}
Test-PaymentAPI -TestName "TEST 3" -Method "PUT" -Endpoint "/premiumPayments/PAY-1772301245168-1" -Body $cardPayment

# Test 4: Pay with UPI
$upiPayment = @{
    paymentMethod = "upi"
    paymentDate = "2026-02-28T22:57:37.000+00:00"
    paymentDetails = @{
        upi = "user@bank"
        upiProvider = "GooglePay"
    }
}
Test-PaymentAPI -TestName "TEST 4" -Method "PUT" -Endpoint "/premiumPayments/PAY-1772301245168-1" -Body $upiPayment

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Test Suite Complete" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Write-Host ""
Write-Host "Expected Results:" -ForegroundColor Yellow
Write-Host "- Test 1 & 2: Should return 200 OK with payment data" -ForegroundColor White
Write-Host "- Test 3 & 4: Should return 200 OK with updated payment status 'PAID'" -ForegroundColor White
Write-Host ""
Write-Host "If any test returns 400 Bad Request or 500 Internal Server Error," -ForegroundColor Yellow
Write-Host "check the PAYMENT_API_FIX_SUMMARY.md for troubleshooting." -ForegroundColor Yellow
Write-Host ""

