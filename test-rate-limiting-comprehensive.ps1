# Comprehensive Rate Limiting Test Script
# Tests 5 different user tiers with per-second rate limiting

Write-Host "Comprehensive API Rate Limiter Test" -ForegroundColor Green
Write-Host "====================================" -ForegroundColor Green
Write-Host "Testing 5 user tiers with different per-second rate limits" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://localhost:8081"

# Define user tiers and their rate limits
$userTiers = @(
    @{ Name = "User Tier 1"; Endpoint = "/api/user-tier1"; RateLimit = 3; ApiKey = "user1-key" },
    @{ Name = "User Tier 2"; Endpoint = "/api/user-tier2"; RateLimit = 5; ApiKey = "user2-key" },
    @{ Name = "User Tier 3"; Endpoint = "/api/user-tier3"; RateLimit = 10; ApiKey = "user3-key" },
    @{ Name = "User Tier 4"; Endpoint = "/api/user-tier4"; RateLimit = 15; ApiKey = "user4-key" },
    @{ Name = "User Tier 5"; Endpoint = "/api/user-tier5"; RateLimit = 20; ApiKey = "user5-key" }
)

# Test function for a single user tier
function Test-UserTier {
    param(
        [hashtable]$UserTier,
        [int]$TestRequests
    )
    
    Write-Host "Testing $($UserTier.Name) - $($UserTier.RateLimit) requests per second" -ForegroundColor Yellow
    Write-Host "Making $TestRequests rapid requests..." -ForegroundColor White
    
    $successCount = 0
    $rateLimitedCount = 0
    $errorCount = 0
    $startTime = Get-Date
    
    for ($i = 1; $i -le $TestRequests; $i++) {
        try {
            $headers = @{
                "X-API-Key" = $UserTier.ApiKey
            }
            
            $response = Invoke-WebRequest -Uri "$baseUrl$($UserTier.Endpoint)" -Headers $headers -UseBasicParsing
            
            if ($response.StatusCode -eq 200) {
                $successCount++
                Write-Host "  Request $i`: SUCCESS (200)" -ForegroundColor Green
            } else {
                $errorCount++
                Write-Host "  Request $i`: ERROR ($($response.StatusCode))" -ForegroundColor Red
            }
        } catch {
            if ($_.Exception.Response.StatusCode -eq 429) {
                $rateLimitedCount++
                Write-Host "  Request $i`: RATE LIMITED (429)" -ForegroundColor Red
            } else {
                $errorCount++
                Write-Host "  Request $i`: ERROR ($($_.Exception.Message))" -ForegroundColor Red
            }
        }
        
        # Small delay to ensure requests are processed
        Start-Sleep -Milliseconds 50
    }
    
    $endTime = Get-Date
    $duration = ($endTime - $startTime).TotalSeconds
    
    Write-Host ""
    Write-Host "Results for $($UserTier.Name):" -ForegroundColor Cyan
    Write-Host "  Total Requests: $TestRequests" -ForegroundColor White
    Write-Host "  Successful: $successCount" -ForegroundColor Green
    Write-Host "  Rate Limited: $rateLimitedCount" -ForegroundColor Red
    Write-Host "  Errors: $errorCount" -ForegroundColor Red
    Write-Host "  Duration: $([math]::Round($duration, 2)) seconds" -ForegroundColor White
    Write-Host "  Expected Rate Limit: $($UserTier.RateLimit) requests per second" -ForegroundColor White
    
    if ($successCount -le $UserTier.RateLimit) {
        Write-Host "  ✓ Rate limiting working correctly!" -ForegroundColor Green
    } else {
        Write-Host "  ✗ Rate limiting may not be working correctly" -ForegroundColor Red
    }
    
    Write-Host ""
    return @{
        SuccessCount = $successCount
        RateLimitedCount = $rateLimitedCount
        ErrorCount = $errorCount
        Duration = $duration
    }
}

# Test each user tier
$results = @()

foreach ($userTier in $userTiers) {
    # Test with 2x the rate limit to ensure rate limiting kicks in
    $testRequests = $userTier.RateLimit * 2
    
    $result = Test-UserTier -UserTier $userTier -TestRequests $testRequests
    $results += [PSCustomObject]@{
        UserTier = $userTier.Name
        RateLimit = $userTier.RateLimit
        SuccessCount = $result.SuccessCount
        RateLimitedCount = $result.RateLimitedCount
        ErrorCount = $result.ErrorCount
        Duration = $result.Duration
    }
    
    # Wait between tests to reset rate limits
    Write-Host "Waiting 5 seconds before next test..." -ForegroundColor Gray
    Start-Sleep -Seconds 5
    Write-Host ""
}

# Summary
Write-Host "Test Summary" -ForegroundColor Green
Write-Host "============" -ForegroundColor Green
Write-Host ""

$results | Format-Table -AutoSize

Write-Host ""
Write-Host "Rate Limiting Verification:" -ForegroundColor Cyan
foreach ($result in $results) {
    if ($result.SuccessCount -le $result.RateLimit) {
        Write-Host "  ✓ $($result.UserTier): Rate limiting working correctly" -ForegroundColor Green
    } else {
        Write-Host "  ✗ $($result.UserTier): Rate limiting may need adjustment" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "Test completed!" -ForegroundColor Green
