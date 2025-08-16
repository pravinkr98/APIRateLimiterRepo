# Test Rate Limiting Script for PowerShell
Write-Host "Testing API Rate Limiter Application" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Green

$baseUrl = "http://localhost:8081"

# Test health endpoint
Write-Host "`n1. Testing Health Endpoint:" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/api/health" -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response: $($response.Content)" -ForegroundColor White
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

# Test public endpoint multiple times
Write-Host "`n2. Testing Public Endpoint (Multiple Requests):" -ForegroundColor Yellow
for ($i = 1; $i -le 3; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "$baseUrl/api/public" -UseBasicParsing
        Write-Host "Request $i - Status: $($response.StatusCode)" -ForegroundColor Green
        Write-Host "  Rate Limit Headers:" -ForegroundColor Cyan
        Write-Host "    Minute: $($response.Headers['X-RateLimit-Limit-Minute'])" -ForegroundColor White
        Write-Host "    Hour: $($response.Headers['X-RateLimit-Limit-Hour'])" -ForegroundColor White
        Write-Host "    Day: $($response.Headers['X-RateLimit-Limit-Day'])" -ForegroundColor White
    } catch {
        Write-Host "Request $i - Error: $($_.Exception.Message)" -ForegroundColor Red
    }
    Start-Sleep -Milliseconds 500
}

# Test premium endpoint
Write-Host "`n3. Testing Premium Endpoint:" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/api/premium" -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response: $($response.Content)" -ForegroundColor White
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

# Test metrics endpoint
Write-Host "`n4. Testing Metrics Endpoint:" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/api/metrics" -UseBasicParsing
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Response: $($response.Content)" -ForegroundColor White
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`nTest completed!" -ForegroundColor Green
