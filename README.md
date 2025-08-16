# API Rate Limiter

A Java web application that provides API request rate limiting functionality using Redis. This application demonstrates how to implement sliding window rate limiting with configurable limits for different endpoints.

## Features

- **Sliding Window Rate Limiting**: Implements a sliding window algorithm for accurate rate limiting
- **Multi-level Rate Limits**: Supports minute, hour, and day-based rate limits
- **Configurable Endpoints**: Different rate limits for different API endpoints
- **Client Identification**: Supports API key-based and IP-based client identification
- **Redis Integration**: Uses Redis for distributed rate limiting across multiple instances
- **RESTful API**: Provides various endpoints to test rate limiting functionality
- **Comprehensive Testing**: Includes integration tests with TestContainers

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Redis** (for rate limiting storage)
- **Maven** (build tool)
- **TestContainers** (for testing)
- **Lombok** (for reducing boilerplate)

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Redis server (for production) or Docker (for development)

## Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd APIRateLimiter
```

### 2. Start Redis

#### Option A: Using Docker (Recommended for Development)

```bash
docker run -d --name redis-rate-limiter -p 6379:6379 redis:7-alpine
```

#### Option B: Using Local Redis Installation

Make sure Redis is running on `localhost:6379`

### 3. Build and Run the Application

```bash
mvn clean install
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Test the Application

```bash
# Health check
curl http://localhost:8080/api/health

# Test default endpoint
curl http://localhost:8080/api/default

# Test public endpoint (higher limits)
curl http://localhost:8080/api/public

# Test premium endpoint (highest limits)
curl http://localhost:8080/api/premium
```

## Configuration

The rate limiting configuration is defined in `src/main/resources/application.yml`:

```yaml
rate-limit:
  default:
    requests-per-minute: 60
    requests-per-hour: 1000
    requests-per-day: 10000
  
  endpoints:
    /api/public:
      requests-per-minute: 120
      requests-per-hour: 2000
      requests-per-day: 20000
    /api/premium:
      requests-per-minute: 300
      requests-per-hour: 5000
      requests-per-day: 50000
```

## API Endpoints

### Health and Metrics

- `GET /api/health` - Health check (no rate limiting)
- `GET /api/metrics` - Application metrics (no rate limiting)

### Test Endpoints

- `GET /api/default` - Default endpoint with standard rate limits
- `GET /api/public` - Public endpoint with higher rate limits
- `GET /api/premium` - Premium endpoint with highest rate limits

### Data Endpoints

- `POST /api/data` - Create data (with rate limiting)
- `PUT /api/data/{id}` - Update data (with rate limiting)
- `DELETE /api/data/{id}` - Delete data (with rate limiting)

## Rate Limiting Headers

The application adds the following headers to all responses:

- `X-RateLimit-Limit-Minute` - Remaining requests per minute
- `X-RateLimit-Limit-Hour` - Remaining requests per hour
- `X-RateLimit-Limit-Day` - Remaining requests per day
- `X-RateLimit-Retry-After` - Seconds to wait before retrying (when rate limited)

## Client Identification

The application supports two methods of client identification:

1. **API Key**: Include `X-API-Key` header in requests
2. **IP Address**: Falls back to client IP address if no API key is provided

### Example with API Key

```bash
curl -H "X-API-Key: your-api-key-here" http://localhost:8080/api/default
```

## Rate Limiting Algorithm

The application implements a **sliding window** rate limiting algorithm:

1. **Time Windows**: Tracks requests in minute, hour, and day windows
2. **Redis Sorted Sets**: Uses Redis sorted sets to store request timestamps
3. **Automatic Cleanup**: Expired entries are automatically removed
4. **Distributed**: Works across multiple application instances

### How it Works

1. Each request is timestamped and stored in Redis
2. Before processing a request, expired entries are removed
3. Current count is calculated for each time window
4. If any limit is exceeded, the request is rejected
5. If allowed, the request timestamp is added to Redis

## Testing

### Run Tests

```bash
mvn test
```

The tests use TestContainers to spin up a Redis instance automatically.

### Test Rate Limiting

You can test rate limiting by making rapid requests:

```bash
# Make 100 rapid requests to see rate limiting in action
for i in {1..100}; do
  curl -w "%{http_code}\n" http://localhost:8080/api/default
  sleep 0.1
done
```

## Docker Support

### Build Docker Image

```bash
docker build -t api-rate-limiter .
```

### Run with Docker Compose

Create a `docker-compose.yml` file:

```yaml
version: '3.8'
services:
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    
  api-rate-limiter:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - redis
    environment:
      - SPRING_DATA_REDIS_HOST=redis
      - SPRING_DATA_REDIS_PORT=6379
```

Run with:

```bash
docker-compose up -d
```

## Production Deployment

### Environment Variables

Configure the following environment variables for production:

```bash
SPRING_DATA_REDIS_HOST=your-redis-host
SPRING_DATA_REDIS_PORT=6379
SPRING_DATA_REDIS_PASSWORD=your-redis-password
```

### Redis Configuration

For production Redis, consider:

- **Persistence**: Enable RDB and AOF persistence
- **Memory**: Configure appropriate memory limits
- **Security**: Use authentication and SSL
- **Clustering**: Use Redis Cluster for high availability

## Monitoring and Logging

The application includes:

- **Structured Logging**: Uses SLF4J with configurable log levels
- **Health Checks**: Built-in health endpoint
- **Metrics**: Basic application metrics
- **Rate Limit Headers**: Real-time rate limit information

## Performance Considerations

- **Redis Performance**: Use Redis pipelining for batch operations
- **Connection Pooling**: Configure appropriate Redis connection pool settings
- **Memory Usage**: Monitor Redis memory usage
- **Network Latency**: Consider Redis location relative to application servers

## Troubleshooting

### Common Issues

1. **Redis Connection Failed**
   - Ensure Redis is running and accessible
   - Check Redis host and port configuration
   - Verify network connectivity

2. **Rate Limiting Not Working**
   - Check Redis connection
   - Verify configuration in `application.yml`
   - Check application logs for errors

3. **High Memory Usage**
   - Monitor Redis memory usage
   - Consider adjusting rate limit windows
   - Implement Redis key expiration policies

### Debug Mode

Enable debug logging by adding to `application.yml`:

```yaml
logging:
  level:
    com.apiratelimiter: DEBUG
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions, please open an issue in the repository.
