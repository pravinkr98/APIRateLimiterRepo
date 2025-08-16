# Simple Rate Limiting Test Script
Write-Host "Simple Rate Limiting Test" -ForegroundColor Green
Write-Host "========================" -ForegroundColor Green

$baseUrl = "http://localhost:8081"

# Test User Tier 1 (3 requests per second)
Write-Host "`nTesting User Tier 1 (3 requests per second):" -ForegroundColor Yellow
for ($i = 1; $i -le 5; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "$baseUrl/api/user-tier1" -Headers @{"X-API-Key"="user1-key"} -UseBasicParsing
        Write-Host "  Request $i`: SUCCESS (200)" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 429) {
            Write-Host "  Request $i`: RATE LIMITED (429)" -ForegroundColor Red
        } else {
            Write-Host "  Request $i`: ERROR ($($_.Exception.Message))" -ForegroundColor Red
        }
    }
    Start-Sleep -Milliseconds 200
}

Write-Host "`nTesting User Tier 2 (5 requests per second):" -ForegroundColor Yellow
for ($i = 1; $i -le 7; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "$baseUrl/api/user-tier2" -Headers @{"X-API-Key"="user2-key"} -UseBasicParsing
        Write-Host "  Request $i`: SUCCESS (200)" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 429) {
            Write-Host "  Request $i`: RATE LIMITED (429)" -ForegroundColor Red
        } else {
            Write-Host "  Request $i`: ERROR ($($_.Exception.Message))" -ForegroundColor Red
        }
    }
    Start-Sleep -Milliseconds 200
}

Write-Host "`nTesting User Tier 3 (10 requests per second):" -ForegroundColor Yellow
for ($i = 1; $i -le 12; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "$baseUrl/api/user-tier3" -Headers @{"X-API-Key"="user3-key"} -UseBasicParsing
        Write-Host "  Request $i`: SUCCESS (200)" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 429) {
            Write-Host "  Request $i`: RATE LIMITED (429)" -ForegroundColor Red
        } else {
            Write-Host "  Request $i`: ERROR ($($_.Exception.Message))" -ForegroundColor Red
        }
    }
    Start-Sleep -Milliseconds 200
}

Write-Host "`nTesting User Tier 4 (15 requests per second):" -ForegroundColor Yellow
for ($i = 1; $i -le 17; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "$baseUrl/api/user-tier4" -Headers @{"X-API-Key"="user4-key"} -UseBasicParsing
        Write-Host "  Request $i`: SUCCESS (200)" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 429) {
            Write-Host "  Request $i`: RATE LIMITED (429)" -ForegroundColor Red
        } else {
            Write-Host "  Request $i`: ERROR ($($_.Exception.Message))" -ForegroundColor Red
        }
    }
    Start-Sleep -Milliseconds 200
}

Write-Host "`nTesting User Tier 5 (20 requests per second):" -ForegroundColor Yellow
for ($i = 1; $i -le 22; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "$baseUrl/api/user-tier5" -Headers @{"X-API-Key"="user5-key"} -UseBasicParsing
        Write-Host "  Request $i`: SUCCESS (200)" -ForegroundColor Green
    } catch {
        if ($_.Exception.Response.StatusCode -eq 429) {
            Write-Host "  Request $i`: RATE LIMITED (429)" -ForegroundColor Red
        } else {
            Write-Host "  Request $i`: ERROR ($($_.Exception.Message))" -ForegroundColor Red
        }
    }
    Start-Sleep -Milliseconds 200
}

Write-Host "`nTest completed!" -ForegroundColor Green
