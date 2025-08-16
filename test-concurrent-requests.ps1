# Test concurrent requests to trigger rate limiting
Write-Host "Testing concurrent requests for rate limiting..." -ForegroundColor Green

$baseUrl = "http://localhost:8081"
$endpoint = "/api/user-tier1"
$apiKey = "user1-key"

Write-Host "Making 10 concurrent requests to $endpoint" -ForegroundColor Yellow

# Create a script block for making requests
$scriptBlock = {
    param($url, $headers, $requestNumber)
    
    try {
        $startTime = Get-Date
        $response = Invoke-WebRequest -Uri $url -Headers $headers -UseBasicParsing
        $endTime = Get-Date
        $duration = ($endTime - $startTime).TotalMilliseconds
        
        return @{
            RequestNumber = $requestNumber
            Success = $true
            StatusCode = $response.StatusCode
            Duration = $duration
            SecondLimit = $response.Headers["X-RateLimit-Limit-Second"]
            MinuteLimit = $response.Headers["X-RateLimit-Limit-Minute"]
        }
    } catch {
        return @{
            RequestNumber = $requestNumber
            Success = $false
            StatusCode = $_.Exception.Response.StatusCode
            Error = $_.Exception.Message
        }
    }
}

# Start concurrent requests
$jobs = @()
for ($i = 1; $i -le 10; $i++) {
    $job = Start-Job -ScriptBlock $scriptBlock -ArgumentList "$baseUrl$endpoint", @{"X-API-Key"=$apiKey}, $i
    $jobs += $job
}

# Wait for all jobs to complete
Wait-Job -Job $jobs

# Collect results
$results = @()
foreach ($job in $jobs) {
    $result = Receive-Job -Job $job
    $results += $result
    Remove-Job -Job $job
}

# Display results sorted by request number
$results | Sort-Object RequestNumber | ForEach-Object {
    if ($_.Success) {
        Write-Host "Request $($_.RequestNumber): SUCCESS ($($_.StatusCode)) - $($_.Duration)ms" -ForegroundColor Green
        if ($_.SecondLimit) {
            Write-Host "  Second Limit: $($_.SecondLimit)" -ForegroundColor Cyan
        }
        if ($_.MinuteLimit) {
            Write-Host "  Minute Limit: $($_.MinuteLimit)" -ForegroundColor Cyan
        }
    } else {
        if ($_.StatusCode -eq 429) {
            Write-Host "Request $($_.RequestNumber): RATE LIMITED (429)" -ForegroundColor Red
        } else {
            Write-Host "Request $($_.RequestNumber): ERROR ($($_.Error))" -ForegroundColor Red
        }
    }
}

Write-Host "`nTest completed!" -ForegroundColor Green
