# API Rate Limiter - Web UI Testing Guide

## 🚀 Overview

This application provides a comprehensive API rate limiting solution with a web-based testing interface. The system supports 5 different user tiers with varying rate limits and provides real-time testing capabilities.

## 🌐 Web UI Access

Once the application is running, you can access the web-based testing interface at:

**http://localhost:8081/**

## 📊 User Tiers and Rate Limits

The application supports 5 different user tiers with the following rate limits:

### 👤 User Tier 1
- **3 requests per second**
- 180 requests per minute
- 3,000 requests per hour
- 30,000 requests per day
- API Key: `user1-key`

### 👥 User Tier 2
- **5 requests per second**
- 300 requests per minute
- 5,000 requests per hour
- 50,000 requests per day
- API Key: `user2-key`

### 👨‍💼 User Tier 3
- **10 requests per second**
- 600 requests per minute
- 10,000 requests per hour
- 100,000 requests per day
- API Key: `user3-key`

### 👨‍💻 User Tier 4
- **15 requests per second**
- 900 requests per minute
- 15,000 requests per hour
- 150,000 requests per day
- API Key: `user4-key`

### 👑 User Tier 5
- **20 requests per second**
- 1,200 requests per minute
- 20,000 requests per hour
- 200,000 requests per day
- API Key: `user5-key`

## 🧪 Testing with the Web UI

### Single Request Testing
1. Click the **"Single Request"** button for any user tier
2. This will make one API call to test basic functionality
3. Results will appear in the "Test Results" section below

### Burst Testing
1. Click the **"Burst Test"** button for any user tier
2. This will make multiple rapid requests (typically 2x the rate limit)
3. You should see some requests succeed and others get rate limited

### Stress Testing
1. Click the **"Stress Test"** button for any user tier
2. This will make many rapid requests to test rate limiting under load
3. Most requests should be rate limited, demonstrating the protection

## 📈 Real-Time Statistics

The UI provides real-time statistics showing:
- **Total Requests**: Total number of API calls made
- **Successful**: Number of successful (200) responses
- **Rate Limited**: Number of rate-limited (429) responses
- **Errors**: Number of error responses

## 🎯 Expected Behavior

### Normal Operation
- Single requests should always succeed (unless you've exceeded limits)
- Burst tests should show a mix of success and rate limiting
- Stress tests should show mostly rate limiting

### Rate Limiting Indicators
- **Green results**: Successful requests (HTTP 200)
- **Yellow results**: Rate limited requests (HTTP 429)
- **Red results**: Error responses (other HTTP codes)

## 🔧 API Endpoints

The following endpoints are available for testing:

- `/api/user-tier1` - User Tier 1 endpoint
- `/api/user-tier2` - User Tier 2 endpoint
- `/api/user-tier3` - User Tier 3 endpoint
- `/api/user-tier4` - User Tier 4 endpoint
- `/api/user-tier5` - User Tier 5 endpoint

## 🛠️ Technical Details

### Rate Limiting Algorithm
- Uses **sliding window** algorithm
- Implemented with Redis for distributed rate limiting
- Supports per-second, per-minute, per-hour, and per-day limits

### Client Identification
- Uses `X-API-Key` header for client identification
- Falls back to IP address if no API key is provided

### Response Headers
The API returns rate limiting information in response headers:
- `X-RateLimit-Limit-Second` - Remaining requests per second
- `X-RateLimit-Limit-Minute` - Remaining requests per minute
- `X-RateLimit-Limit-Hour` - Remaining requests per hour
- `X-RateLimit-Limit-Day` - Remaining requests per day
- `X-RateLimit-Retry-After` - Seconds to wait before retrying (when rate limited)

## 🚀 Getting Started

1. **Start the application**:
   ```bash
   ./mvnw spring-boot:run
   ```

2. **Ensure Redis is running**:
   ```bash
   docker-compose up -d redis
   ```

3. **Open the web UI**:
   Navigate to http://localhost:8081/

4. **Start testing**:
   Click the test buttons to see rate limiting in action!

## 🔍 Troubleshooting

### Application not starting
- Ensure Java 21 is installed and JAVA_HOME is set
- Check that port 8081 is not in use
- Verify Redis is running on localhost:6379

### Rate limiting not working
- Check Redis connection in application logs
- Verify the API keys are being sent correctly
- Check browser console for JavaScript errors

### UI not loading
- Ensure the application is running on port 8081
- Check browser console for errors
- Try refreshing the page

## 📝 Example Test Scenarios

### Scenario 1: Basic Rate Limiting Test
1. Click "Single Request" for User Tier 1
2. Click "Burst Test (5)" for User Tier 1
3. Observe that only 3 requests succeed, 2 are rate limited

### Scenario 2: Stress Test
1. Click "Stress Test (10)" for User Tier 1
2. Observe that most requests are rate limited
3. Check the statistics to see the distribution

### Scenario 3: Compare Tiers
1. Run burst tests on different tiers
2. Compare the success rates
3. Higher tiers should allow more requests through

## 🎉 Success Indicators

You'll know the rate limiting is working correctly when:
- ✅ Single requests succeed consistently
- ✅ Burst tests show appropriate rate limiting
- ✅ Stress tests show mostly rate limiting
- ✅ Statistics update in real-time
- ✅ Different tiers show different success rates
