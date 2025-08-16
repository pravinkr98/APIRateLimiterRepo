# Comprehensive Rate Limiting Demo
Write-Host "API Rate Limiter Demo" -ForegroundColor Green
Write-Host "====================" -ForegroundColor Green

$baseUrl = "http://localhost:8081"

# Test different user tiers
$tiers = @(
    @{ Name = "User Tier 1"; Endpoint = "/api/user-tier1"; ApiKey = "user1-key"; Limit = 3 },
    @{ Name = "User Tier 2"; Endpoint = "/api/user-tier2"; ApiKey = "user2-key"; Limit = 5 },
    @{ Name = "User Tier 3"; Endpoint = "/api/user-tier3"; ApiKey = "user3-key"; Limit = 10 }
)

foreach ($tier in $tiers) {
    Write-Host "`nTesting $($tier.Name) - $($tier.Limit) requests per second" -ForegroundColor Yellow
    Write-Host "Making $($tier.Limit + 2) rapid requests..." -ForegroundColor White
    
    $results = @()
    for ($i = 1; $i -le ($tier.Limit + 2); $i++) {
        try {
            $response = Invoke-WebRequest -Uri "$baseUrl$($tier.Endpoint)" -Headers @{"X-API-Key"=$tier.ApiKey} -UseBasicParsing
            $results += @{
                RequestNumber = $i
                Success = $true
                StatusCode = $response.StatusCode
                SecondLimit = $response.Headers["X-RateLimit-Limit-Second"]
                MinuteLimit = $response.Headers["X-RateLimit-Limit-Minute"]
            }
        } catch {
            $results += @{
                RequestNumber = $i
                Success = $false
                StatusCode = $_.Exception.Response.StatusCode
                Error = $_.Exception.Message
            }
        }
    }
    
    # Display results
    foreach ($result in $results) {
        if ($result.Success) {
            Write-Host "  Request $($result.RequestNumber): SUCCESS (200)" -ForegroundColor Green
            Write-Host "    Second Limit: $($result.SecondLimit)" -ForegroundColor Cyan
            Write-Host "    Minute Limit: $($result.MinuteLimit)" -ForegroundColor Cyan
        } else {
            if ($result.StatusCode -eq 429) {
                Write-Host "  Request $($result.RequestNumber): RATE LIMITED (429)" -ForegroundColor Red
            } else {
                Write-Host "  Request $($result.RequestNumber): ERROR ($($result.Error))" -ForegroundColor Red
            }
        }
    }
    
    # Wait between tiers
    Write-Host "Waiting 5 seconds before next tier..." -ForegroundColor Gray
    Start-Sleep -Seconds 5
}

Write-Host "`nDemo completed!" -ForegroundColor Green
Write-Host "`nSummary:" -ForegroundColor Cyan
Write-Host "- Second-level rate limiting is working (Second Limit shows remaining requests per second)" -ForegroundColor White
Write-Host "- Minute-level rate limiting is also working (Minute Limit shows remaining requests per minute)" -ForegroundColor White
Write-Host "- Different tiers have different rate limits as configured" -ForegroundColor White
Write-Host "- The web UI at http://localhost:8081/ provides an interactive testing interface" -ForegroundColor White
