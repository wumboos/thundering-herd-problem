# Load Tester Service

A microservice for load testing other services with comprehensive metrics and reporting.

## Features

- **Configurable Load Testing**: Customize concurrent users, duration, rate limiting, and timeouts
- **Multiple HTTP Methods**: Support for GET, POST, PUT, DELETE, PATCH requests
- **Real-time Metrics**: Track response times, success rates, error rates, and throughput
- **Asynchronous Execution**: Non-blocking load test execution with status monitoring
- **Rate Limiting**: Built-in rate limiting to prevent overwhelming target services
- **Error Analysis**: Detailed error categorization and reporting
- **Response Time Analysis**: Percentile-based response time analysis (P50, P95, P99)
- **Thundering Herd Testing**: Pre-configured endpoints for testing the thundering herd demo backends

## API Endpoints

### Core Load Testing

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/load-test/start` | POST | Start an asynchronous load test |
| `/api/v1/load-test/start-sync` | POST | Start a synchronous load test (waits for completion) |
| `/api/v1/load-test/status/{testId}` | GET | Get the status/results of a running or completed test |
| `/api/v1/load-test/active` | GET | List all currently active tests |
| `/api/v1/load-test/cancel/{testId}` | DELETE | Cancel a running test |
| `/api/v1/load-test/health` | GET | Service health check |

### Thundering Herd Demo Testing

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/load-test/test-no-cache` | POST | Test the no-cache backend |
| `/api/v1/load-test/test-simple-cache` | POST | Test the simple cache backend |
| `/api/v1/load-test/test-request-coalescing` | POST | Test the request coalescing backend |
| `/api/v1/load-test/test-load-endpoint` | POST | Test backend load endpoints |

## Load Test Request Format

```json
{
  "targetUrl": "http://localhost:8081/api/transactions/1",
  "httpMethod": "GET",
  "concurrentUsers": 10,
  "durationSeconds": 30,
  "timeoutSeconds": 30,
  "rateLimitPerSecond": 100,
  "headers": {
    "Content-Type": "application/json",
    "Authorization": "Bearer token"
  },
  "requestBody": "{\"key\": \"value\"}",
  "testName": "My Load Test",
  "description": "Testing the API performance"
}
```

### Required Fields
- `targetUrl`: The URL to test
- `httpMethod`: HTTP method (GET, POST, PUT, DELETE, PATCH)

### Optional Fields
- `concurrentUsers`: Number of concurrent users (default: 10, max: 1000)
- `durationSeconds`: Test duration in seconds (default: 30, max: 300)
- `timeoutSeconds`: Request timeout in seconds (default: 30, max: 60)
- `rateLimitPerSecond`: Max requests per second (default: 100, max: 1000)
- `headers`: Custom HTTP headers
- `requestBody`: Request body for POST/PUT requests
- `testName`: Human-readable test name
- `description`: Test description

## Load Test Result Format

```json
{
  "testId": "uuid-string",
  "testName": "My Load Test",
  "targetUrl": "http://localhost:8081/api/transactions/1",
  "httpMethod": "GET",
  "startTime": "2024-01-01T10:00:00",
  "endTime": "2024-01-01T10:00:30",
  "durationMs": 30000,
  "concurrentUsers": 10,
  "durationSeconds": 30,
  "timeoutSeconds": 30,
  "rateLimitPerSecond": 100,
  "totalRequests": 1000,
  "successfulRequests": 980,
  "failedRequests": 20,
  "successRate": 98.0,
  "requestsPerSecond": 33.33,
  "averageResponseTime": 150.5,
  "minResponseTime": 50.0,
  "maxResponseTime": 500.0,
  "p50ResponseTime": 140.0,
  "p95ResponseTime": 300.0,
  "p99ResponseTime": 450.0,
  "errorCounts": {
    "TimeoutException": 15,
    "ConnectException": 5
  },
  "errorMessages": ["Connection timeout", "Connection refused"],
  "throughput": 33.33,
  "bytesTransferred": 1048576,
  "status": "COMPLETED",
  "responseTimeHistory": [...]
}
```

## Configuration

The service can be configured via `application.yml`:

```yaml
load-tester:
  default:
    concurrent-users: 10
    duration-seconds: 30
    timeout-seconds: 30
    rate-limit-per-second: 100
  max:
    concurrent-users: 1000
    duration-seconds: 300
    rate-limit-per-second: 1000
```

## Building and Running

### Local Development

```bash
# Build the project
mvn clean package

# Run the service
java -jar target/load-tester-service-1.0.0.jar
```

### Docker

```bash
# Build Docker image
docker build -t load-tester-service .

# Run container
docker run -p 8090:8090 load-tester-service
```

### Docker Compose Integration

Add to your `docker-compose.yml`:

```yaml
services:
  load-tester-service:
    build: ./load-tester-service
    ports:
      - "8090:8090"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
    networks:
      - app-network
```

## Usage Examples

### Basic Load Test

```bash
curl -X POST http://localhost:8090/api/v1/load-test/start \
  -H "Content-Type: application/json" \
  -d '{
    "targetUrl": "http://localhost:8081/api/transactions/1",
    "httpMethod": "GET",
    "concurrentUsers": 50,
    "durationSeconds": 60
  }'
```

### Test Thundering Herd Backends

```bash
# Test no-cache backend
curl -X POST "http://localhost:8090/api/v1/load-test/test-no-cache?concurrentUsers=100&durationSeconds=30"

# Test simple cache backend
curl -X POST "http://localhost:8090/api/v1/load-test/test-simple-cache?concurrentUsers=100&durationSeconds=30"

# Test request coalescing backend
curl -X POST "http://localhost:8090/api/v1/load-test/test-request-coalescing?concurrentUsers=100&durationSeconds=30"
```

### Monitor Test Status

```bash
# Get active tests
curl http://localhost:8090/api/v1/load-test/active

# Check specific test status
curl http://localhost:8090/api/v1/load-test/status/{testId}
```

## Architecture

The service is built with:
- **Spring Boot 3.2**: Core framework
- **Spring WebFlux**: Reactive HTTP client for load testing
- **Reactor**: Reactive programming for concurrent request handling
- **ThreadPoolTaskExecutor**: Configurable thread pool for parallel execution
- **Micrometer**: Metrics collection and monitoring
- **Bean Validation**: Request validation

## Performance Considerations

- **Thread Pool**: Configured with 50 core threads, 200 max threads
- **Rate Limiting**: Semaphore-based rate limiting per test
- **Memory Management**: Configurable max in-memory buffer size (1MB)
- **Connection Pooling**: WebClient uses connection pooling by default
- **Timeout Handling**: Configurable timeouts prevent resource leaks

## Integration with Thundering Herd Demo

This service is designed to work with the thundering herd demonstration:

- **Backend Integration**: Pre-configured endpoints for all three backends
- **Metrics Comparison**: Compare performance across different caching strategies
- **Load Endpoint Testing**: Test the `/load-test` endpoints of each backend
- **Cross-Service Testing**: Test other microservices in your architecture

The service runs on port 8090 and integrates seamlessly with the existing thundering herd demo running on ports 8081-8083.