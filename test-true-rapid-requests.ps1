# Test truly rapid requests using background jobs
Write-Host "Testing truly rapid requests for rate limiting..." -ForegroundColor Green

$baseUrl = "http://localhost:8081"
$endpoint = "/api/user-tier1"
$apiKey = "user1-key"

Write-Host "Making 10 truly rapid requests to $endpoint" -ForegroundColor Yellow

# Create background jobs for rapid requests
$jobs = @()
for ($i = 1; $i -le 10; $i++) {
    $job = Start-Job -ScriptBlock {
        param($url, $headers)
        try {
            $response = Invoke-WebRequest -Uri $url -Headers $headers -UseBasicParsing
            return @{
                Success = $true
                StatusCode = $response.StatusCode
                Headers = $response.Headers
                RequestNumber = $using:i
            }
        } catch {
            return @{
                Success = $false
                StatusCode = $_.Exception.Response.StatusCode
                Error = $_.Exception.Message
                RequestNumber = $using:i
            }
        }
    } -ArgumentList "$baseUrl$endpoint", @{"X-API-Key"=$apiKey}
    
    $jobs += $job
}

# Wait for all jobs to complete
Wait-Job -Job $jobs

# Get results
$results = @()
foreach ($job in $jobs) {
    $result = Receive-Job -Job $job
    $results += $result
    Remove-Job -Job $job
}

# Display results
foreach ($result in $results | Sort-Object RequestNumber) {
    if ($result.Success) {
        Write-Host "Request $($result.RequestNumber): SUCCESS ($($result.StatusCode))" -ForegroundColor Green
        
        # Check for rate limit headers
        if ($result.Headers["X-RateLimit-Limit-Second"]) {
            Write-Host "  Second Limit: $($result.Headers["X-RateLimit-Limit-Second"])" -ForegroundColor Cyan
        }
        if ($result.Headers["X-RateLimit-Limit-Minute"]) {
            Write-Host "  Minute Limit: $($result.Headers["X-RateLimit-Limit-Minute"])" -ForegroundColor Cyan
        }
    } else {
        if ($result.StatusCode -eq 429) {
            Write-Host "Request $($result.RequestNumber): RATE LIMITED (429)" -ForegroundColor Red
        } else {
            Write-Host "Request $($result.RequestNumber): ERROR ($($result.Error))" -ForegroundColor Red
        }
    }
}

Write-Host "`nTest completed!" -ForegroundColor Green
