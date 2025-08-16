#!/bin/bash

# Test script for API Rate Limiter
# This script demonstrates the rate limiting functionality

BASE_URL="http://localhost:8080"
API_KEY="test-api-key-123"

echo "🚀 Testing API Rate Limiter"
echo "=========================="

# Function to make a request and show response
make_request() {
    local endpoint=$1
    local method=${2:-GET}
    local data=${3:-""}
    
    echo -n "Testing $method $endpoint... "
    
    if [ "$method" = "POST" ] || [ "$method" = "PUT" ]; then
        response=$(curl -s -w "%{http_code}" -X $method \
            -H "Content-Type: application/json" \
            -H "X-API-Key: $API_KEY" \
            -d "$data" \
            "$BASE_URL$endpoint")
    else
        response=$(curl -s -w "%{http_code}" -X $method \
            -H "X-API-Key: $API_KEY" \
            "$BASE_URL$endpoint")
    fi
    
    # Extract status code (last 3 characters)
    status_code=${response: -3}
    # Extract response body (everything except last 3 characters)
    response_body=${response%???}
    
    if [ "$status_code" = "200" ]; then
        echo "✅ Success"
        echo "   Status: $status_code"
        echo "   Response: $response_body"
    elif [ "$status_code" = "429" ]; then
        echo "⏰ Rate Limited"
        echo "   Status: $status_code"
        echo "   Response: $response_body"
    else
        echo "❌ Error"
        echo "   Status: $status_code"
        echo "   Response: $response_body"
    fi
    echo ""
}

# Test health endpoint (no rate limiting)
echo "1. Testing health endpoint (no rate limiting):"
make_request "/api/health"
sleep 1

# Test default endpoint
echo "2. Testing default endpoint:"
make_request "/api/default"
sleep 1

# Test public endpoint (higher limits)
echo "3. Testing public endpoint (higher limits):"
make_request "/api/public"
sleep 1

# Test premium endpoint (highest limits)
echo "4. Testing premium endpoint (highest limits):"
make_request "/api/premium"
sleep 1

# Test POST endpoint
echo "5. Testing POST endpoint:"
make_request "/api/data" "POST" '{"name":"Test User","email":"test@example.com"}'
sleep 1

# Test PUT endpoint
echo "6. Testing PUT endpoint:"
make_request "/api/data/123" "PUT" '{"name":"Updated User","email":"updated@example.com"}'
sleep 1

# Test DELETE endpoint
echo "7. Testing DELETE endpoint:"
make_request "/api/data/123" "DELETE"
sleep 1

# Test rate limiting by making rapid requests
echo "8. Testing rate limiting with rapid requests:"
echo "   Making 10 rapid requests to /api/default..."
for i in {1..10}; do
    echo -n "   Request $i: "
    response=$(curl -s -w "%{http_code}" -H "X-API-Key: $API_KEY" "$BASE_URL/api/default")
    status_code=${response: -3}
    if [ "$status_code" = "200" ]; then
        echo "✅ Success"
    elif [ "$status_code" = "429" ]; then
        echo "⏰ Rate Limited"
    else
        echo "❌ Error ($status_code)"
    fi
    sleep 0.1
done

echo ""
echo "🎉 Rate limiting test completed!"
echo ""
echo "To see rate limiting in action, run this script multiple times quickly."
echo "You should see some requests return 429 (Too Many Requests) status codes."
