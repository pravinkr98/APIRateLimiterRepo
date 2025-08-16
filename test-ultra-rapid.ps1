# Test ultra-rapid requests to trigger second-level rate limiting
Write-Host "Testing ultra-rapid requests for second-level rate limiting..." -ForegroundColor Green

$baseUrl = "http://localhost:8081"
$endpoint = "/api/user-tier1"
$apiKey = "user1-key"

Write-Host "Making 10 ultra-rapid requests to $endpoint" -ForegroundColor Yellow

# Function to make a single request
function Make-Request {
    param($requestNumber)
    
    try {
        $response = Invoke-WebRequest -Uri "$baseUrl$endpoint" -Headers @{"X-API-Key"=$apiKey} -UseBasicParsing
        return @{
            RequestNumber = $requestNumber
            Success = $true
            StatusCode = $response.StatusCode
            SecondLimit = $response.Headers["X-RateLimit-Limit-Second"]
            MinuteLimit = $response.Headers["X-RateLimit-Limit-Minute"]
            Time = Get-Date -Format "HH:mm:ss.fff"
        }
    } catch {
        return @{
            RequestNumber = $requestNumber
            Success = $false
            StatusCode = $_.Exception.Response.StatusCode
            Error = $_.Exception.Message
            Time = Get-Date -Format "HH:mm:ss.fff"
        }
    }
}

# Make requests as fast as possible
$results = @()
for ($i = 1; $i -le 10; $i++) {
    $results += Make-Request -requestNumber $i
}

# Display results
foreach ($result in $results) {
    if ($result.Success) {
        Write-Host "Request $($result.RequestNumber): SUCCESS ($($result.StatusCode)) at $($result.Time)" -ForegroundColor Green
        if ($result.SecondLimit) {
            Write-Host "  Second Limit: $($result.SecondLimit)" -ForegroundColor Cyan
        } else {
            Write-Host "  Second Limit: Not present" -ForegroundColor Yellow
        }
        if ($result.MinuteLimit) {
            Write-Host "  Minute Limit: $($result.MinuteLimit)" -ForegroundColor Cyan
        }
    } else {
        if ($result.StatusCode -eq 429) {
            Write-Host "Request $($result.RequestNumber): RATE LIMITED (429) at $($result.Time)" -ForegroundColor Red
        } else {
            Write-Host "Request $($result.RequestNumber): ERROR ($($result.Error)) at $($result.Time)" -ForegroundColor Red
        }
    }
}

Write-Host "`nTest completed!" -ForegroundColor Green
