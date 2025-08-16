# Test rapid requests to verify rate limiting
Write-Host "Testing rapid requests for rate limiting..." -ForegroundColor Green

$baseUrl = "http://localhost:8081"
$endpoint = "/api/user-tier1"
$apiKey = "user1-key"

Write-Host "Making 10 rapid requests to $endpoint" -ForegroundColor Yellow

for ($i = 1; $i -le 10; $i++) {
    try {
        $startTime = Get-Date
        $response = Invoke-WebRequest -Uri "$baseUrl$endpoint" -Headers @{"X-API-Key"=$apiKey} -UseBasicParsing
        $endTime = Get-Date
        $duration = ($endTime - $startTime).TotalMilliseconds
        
        Write-Host "Request $i`: SUCCESS (200) - ${duration}ms" -ForegroundColor Green
        
        # Check for rate limit headers
        if ($response.Headers["X-RateLimit-Limit-Second"]) {
            Write-Host "  Second Limit: $($response.Headers["X-RateLimit-Limit-Second"])" -ForegroundColor Cyan
        }
        if ($response.Headers["X-RateLimit-Limit-Minute"]) {
            Write-Host "  Minute Limit: $($response.Headers["X-RateLimit-Limit-Minute"])" -ForegroundColor Cyan
        }
        
    } catch {
        if ($_.Exception.Response.StatusCode -eq 429) {
            Write-Host "Request $i`: RATE LIMITED (429)" -ForegroundColor Red
        } else {
            Write-Host "Request $i`: ERROR ($($_.Exception.Message))" -ForegroundColor Red
        }
    }
    
    # Small delay between requests
    Start-Sleep -Milliseconds 50
}

Write-Host "`nTest completed!" -ForegroundColor Green
