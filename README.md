# Thundering Herd Problem Demo

This project demonstrates the **Thundering Herd Problem** and its solution using caching in a transaction history application.

## 🎯 What is the Thundering Herd Problem?

The thundering herd problem occurs when multiple requests simultaneously try to access the same expensive resource (like database queries or computations). When cache expires or is empty, all requests hit the database at once, causing:

- **High database load** and potential timeouts
- **Slow response times** for all users
- **Resource contention** and system instability
- **Cascading failures** in distributed systems

## 🏗️ Project Architecture

```
📦 thundering-herd-problem
├── 🌐 frontend/                    # React TypeScript app
├── 🚫 backend-before-fix/          # Spring Boot without caching (Port 8080)
├── ✅ backend-cache-solution/      # Spring Boot with Redis cache (Port 8081)
├── ⚡ backend-request-coalescing/  # Spring Boot with request deduplication (Port 8082)
├── 🧪 load-tester-service/        # Microservice for load testing (Port 8090)
├── 🗄️ database/                   # PostgreSQL schema and sample data
├── 🐳 docker-compose.yml          # Full Docker setup
├── 🐳 docker-compose.dev.yml      # Development setup (DB + Redis only)
└── 📖 README.md                   # This file
```

## 🧪 Load Tester Service

The project includes a dedicated **Load Tester Service** (Port 8090) that provides:

- **Configurable Load Testing**: Test any HTTP endpoint with customizable parameters
- **Real-time Metrics**: Track response times, success rates, and throughput
- **Multiple Test Strategies**: Sync/async execution, rate limiting, timeout control
- **Thundering Herd Integration**: Pre-configured endpoints for testing all three backends
- **Performance Analysis**: Detailed statistics including P50, P95, P99 response times
- **Error Analysis**: Categorized error reporting and failure analysis

### Load Tester Features:
- ✅ Concurrent user simulation (1-1000 users)
- ✅ Duration-based testing (1-300 seconds)
- ✅ Rate limiting (1-1000 requests/second)
- ✅ Custom HTTP headers and request bodies
- ✅ Response time percentile analysis
- ✅ Real-time test monitoring
- ✅ Test cancellation and status tracking

## 🛠️ Technology Stack

### Frontend
- **React 18** with TypeScript
- **Recharts** for performance visualization
- **Axios** for HTTP requests
- **CSS3** for styling

### Backend
- **Spring Boot 3.2** with Java 17
- **PostgreSQL** for data persistence
- **Redis** for caching (after-fix version)
- **Redisson** for distributed locking
- **Maven** for dependency management

### Infrastructure
- **Docker & Docker Compose** for containerization
- **PostgreSQL 15** database
- **Redis 7** cache store

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- Docker & Docker Compose
- Maven 3.6+ (or use included Maven wrapper)

### Option 1: Development Setup (Recommended for testing)

1. **Start Database and Redis only:**
   ```bash
   docker-compose -f docker-compose.dev.yml up -d
   ```

2. **Start Backend (Before Fix) - Port 8080:**
   ```bash
   cd backend-before-fix
   ./mvnw spring-boot:run
   ```

3. **Start Backend (Cache Solution) - Port 8081:**
   ```bash
   cd backend-cache-solution
   ./mvnw spring-boot:run
   ```

4. **Start Backend (Request Coalescing) - Port 8082:**
   ```bash
   cd backend-request-coalescing
   ./mvnw spring-boot:run
   ```

5. **Start Load Tester Service - Port 8090:**
   ```bash
   cd load-tester-service
   ./mvnw spring-boot:run
   ```

6. **Start Frontend - Port 3000:**
   ```bash
   cd frontend
   npm install
   npm start
   ```

7. **Open your browser:**
   - Frontend: http://localhost:3000
   - Backend Before Fix: http://localhost:8080/api/health
   - Backend Cache Solution: http://localhost:8081/api/health
   - Backend Request Coalescing: http://localhost:8082/api/health
   - Load Tester Service: http://localhost:8090/api/v1/load-test/health

### Option 2: Full Docker Setup

1. **Build and start all services:**
   ```bash
   docker-compose up --build
   ```

2. **Wait for all services to be healthy** (may take 2-3 minutes)

3. **Access the application:**
   - Frontend: http://localhost:3000

### Option 3: Debug Mode Setup

1. **Start all services with debugging enabled:**
   ```bash
   # Windows
   start-debug.bat
   
   # Linux/macOS
   chmod +x start-debug.sh
   ./start-debug.sh
   ```

2. **Debug ports available:**
   - Backend Before Fix: Port 5005
   - Backend Cache Solution: Port 5006
   - Backend Request Coalescing: Port 5007

3. **Configure your IDE for remote debugging:**
   - General setup: [DEBUG_GUIDE.md](DEBUG_GUIDE.md)
   - VS Code specific: [VSCODE_DEBUG.md](VSCODE_DEBUG.md) ⭐ 
   - IntelliJ IDEA, Eclipse instructions in DEBUG_GUIDE.md

### Option 4: VS Code Integrated Debugging ⭐

**Recommended for VS Code users:**

1. **Open project in VS Code:** `code .`
2. **Run VS Code Task:** `Ctrl+Shift+P` → `Tasks: Run Task` → `Start Debug Services`
3. **Start Debugging:** Press `F5` and select debug configuration
4. **Set breakpoints** in Java code and debug live containers

See [VSCODE_DEBUG.md](VSCODE_DEBUG.md) for complete VS Code debugging guide.

## 🧪 Testing the Thundering Herd Problem

### Three Solution Approaches

This demo includes **three different backend implementations** to compare approaches:

1. **Before Fix (Port 8080):** No caching - demonstrates the problem
2. **Cache Solution (Port 8081):** Redis caching with distributed locking
3. **Request Coalescing (Port 8082):** Request deduplication with CompletableFuture

### Visual Demonstration

1. **Open the application** at http://localhost:3000
2. **Select your backend implementation**
3. **Run a load test** with 100 concurrent requests
4. **Compare the results** across different approaches

### Testing Request Coalescing (Port 8082)

The **Request Coalescing backend** offers two endpoints to demonstrate different concurrency behaviors:

#### Synchronous Endpoint (Blocking)
```bash
# This endpoint blocks, preventing true concurrency
curl "http://localhost:8082/api/users/1/transaction-summary"
```

#### Asynchronous Endpoint (Non-blocking) 🚀
```bash
# This endpoint enables true request coalescing
curl "http://localhost:8082/api/users/1/transaction-summary/async"
```

**💡 Frontend Tip:** When testing the Request Coalescing backend (Port 8082), check the **"Use Async Endpoint"** option in the load test panel to see true request coalescing in action!

### Expected Results

| Metric | Before Fix | Cache Solution | Request Coalescing (Async) |
|--------|------------|----------------|----------------------------|
| **Average Response Time** | 2000-2500ms | 50-100ms | 2000ms (shared computation) |
| **Database Hits** | Every request | First request only | One per coalesced group |
| **Concurrent Behavior** | All hit DB | Distributed locking | Request deduplication |
| **Coalesced Requests** | N/A | N/A | 4 out of 5 (example) |

### Manual Testing with cURL

**Test the backends directly:**

```bash
# Before Fix - Each request hits database
curl "http://localhost:8080/api/users/1/transaction-summary"

# After Fix - Cached after first request  
curl "http://localhost:8081/api/users/1/transaction-summary"
```

## 📊 Key Features

### Frontend Features
- **Backend Switcher:** Easy comparison between cached and non-cached versions
- **Real-time Load Testing:** Simulate multiple concurrent requests
- **Performance Visualization:** Charts showing response times
- **Transaction History:** View user transaction data
- **Statistics Dashboard:** Success rates, error rates, performance metrics

### Backend Features (Before Fix)
- **No Caching:** Every request hits the database
- **Simulated Expensive Operations:** 2-second delays to show the problem
- **Detailed Logging:** See every database hit in logs
- **RESTful API:** Standard endpoints for transactions and summaries

### Backend Features (After Fix)
- **Redis Caching:** Intelligent caching with TTL
- **Distributed Locking:** Prevents multiple threads from computing same data
- **Cache-aside Pattern:** Check cache first, then database
- **Optimized Performance:** Sub-100ms response times for cached data

## 🔧 Configuration

### HTTP Thread Pool Configuration

Each Spring Boot backend uses **embedded Tomcat** with the following default settings:

| Setting | Default Value | Description |
|---------|---------------|-------------|
| **Max Threads** | 200 | Maximum HTTP request threads |
| **Min Threads** | 10 | Minimum threads always alive |
| **Accept Count** | 100 | Queue size for pending requests |
| **Connection Timeout** | 20,000ms | Request timeout |

**💡 Why This Matters for Thundering Herd:**

- **Before Fix (Port 8080):** All 200 threads can hit database simultaneously
- **Cache Solution (Port 8081):** Threads wait for distributed lock, but don't block thread pool  
- **Request Coalescing (Port 8082):** Multiple threads share same CompletableFuture computation

### Custom Thread Pool Configuration (Optional)

To customize thread settings, add to `application.properties`:

```properties
# Tomcat thread pool settings
server.tomcat.threads.max=100          # Reduce max threads
server.tomcat.threads.min-spare=10     # Minimum spare threads
server.tomcat.accept-count=50          # Request queue size
server.tomcat.connection-timeout=30000 # 30 second timeout

# Alternative: Use reactive web stack
spring.webflux.threads.max=50          # For reactive applications
```

### Database Configuration
```properties
# Both backends use same database
spring.datasource.url=jdbc:postgresql://localhost:5432/thundering_herd_db
spring.datasource.username=postgres
spring.datasource.password=password
```

### Cache Configuration (After Fix Only)
```properties
# Redis settings
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.cache.redis.time-to-live=300000  # 5 minutes
```

### Environment Variables for Docker
```yaml
# Backend Before Fix
SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/thundering_herd_db

# Backend After Fix
SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/thundering_herd_db
SPRING_DATA_REDIS_HOST: redis
```

## 📈 Performance Monitoring

### Application Metrics
- **Response Time Tracking:** Built into load testing
- **Cache Hit/Miss Ratios:** Available via Redis CLI
- **Database Connection Pool:** Monitor via Spring Actuator
- **Error Rates:** Tracked and displayed in frontend

### Monitoring Commands
```bash
# Redis cache stats
docker exec -it thundering-herd-redis-dev redis-cli info stats

# PostgreSQL active connections
docker exec -it thundering-herd-postgres-dev psql -U postgres -d thundering_herd_db -c "SELECT count(*) FROM pg_stat_activity;"

# Backend health checks
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health

# Thread pool monitoring via Spring Actuator
curl http://localhost:8080/actuator/metrics/tomcat.threads.busy
curl http://localhost:8081/actuator/metrics/tomcat.threads.busy
curl http://localhost:8082/actuator/metrics/tomcat.threads.busy

# JVM thread monitoring
curl http://localhost:8080/actuator/metrics/jvm.threads.live
```

### Thread Pool Behavior Under Load

**🔍 Understanding Thread Usage:**

1. **Before Fix (No Caching):**
   - 100 concurrent requests = 100 busy HTTP threads
   - All threads block waiting for database (2+ seconds each)
   - **Problem:** Thread pool exhaustion under high load

2. **Cache Solution (Redis):**
   - First request: 1 thread computes + stores in cache
   - Remaining 99 threads: Quick cache hits (~1ms each)
   - **Result:** Efficient thread utilization

3. **Request Coalescing:**
   - 100 concurrent requests = 100 HTTP threads initially
   - **Sync endpoint:** Threads block on `.get()` - similar to no caching
   - **Async endpoint:** Threads return immediately, computation shared
   - **Result:** True non-blocking behavior

## 🐛 Troubleshooting

### Common Issues

1. **Port Already in Use:**
   ```bash
   # Find and kill processes using ports
   netstat -tulpn | grep :8080
   netstat -tulpn | grep :8081
   netstat -tulpn | grep :3000
   ```

2. **Database Connection Failed:**
   ```bash
   # Check if PostgreSQL is running
   docker ps | grep postgres
   
   # Check database logs
   docker logs thundering-herd-postgres-dev
   ```

3. **Redis Connection Failed:**
   ```bash
   # Check if Redis is running
   docker ps | grep redis
   
   # Test Redis connection
   docker exec -it thundering-herd-redis-dev redis-cli ping
   ```

4. **Backend Won't Start:**
   ```bash
   # Check Java version
   java --version
   
   # Check Maven version (using wrapper)
   ./mvnw --version
   
   # Clean and rebuild
   ./mvnw clean package
   ```

### Logs Location
- **Backend Before Fix:** Check console output or `backend-before-fix/logs/`
- **Backend After Fix:** Check console output or `backend-after-fix/logs/`
- **Frontend:** Browser developer console
- **Docker:** `docker logs <container-name>`

## 🧪 Using the Load Tester Service

The Load Tester Service provides comprehensive load testing capabilities for all backends:

### Quick Start Testing

1. **Test all backends with one command:**
   ```bash
   cd load-tester-service
   ./test-load-tester.sh  # Linux/Mac
   # or
   test-load-tester.bat   # Windows
   ```

2. **Test specific backends:**
   ```bash
   # Test no-cache backend (demonstrates thundering herd)
   curl -X POST "http://localhost:8090/api/v1/load-test/test-no-cache?concurrentUsers=100&durationSeconds=30"
   
   # Test cache solution backend (shows improvement)
   curl -X POST "http://localhost:8090/api/v1/load-test/test-simple-cache?concurrentUsers=100&durationSeconds=30"
   
   # Test request coalescing backend (best performance)
   curl -X POST "http://localhost:8090/api/v1/load-test/test-request-coalescing?concurrentUsers=100&durationSeconds=30"
   ```

### Custom Load Testing

```bash
# Custom load test with detailed configuration
curl -X POST "http://localhost:8090/api/v1/load-test/start" \
  -H "Content-Type: application/json" \
  -d '{
    "targetUrl": "http://localhost:8081/api/transactions/1",
    "httpMethod": "GET",
    "concurrentUsers": 50,
    "durationSeconds": 60,
    "timeoutSeconds": 30,
    "rateLimitPerSecond": 100,
    "testName": "Cache Solution Load Test",
    "description": "Testing cache performance under load"
  }'
```

### Monitoring and Analysis

```bash
# Check active tests
curl "http://localhost:8090/api/v1/load-test/active"

# Get test results (replace {testId} with actual test ID)
curl "http://localhost:8090/api/v1/load-test/status/{testId}"

# Cancel running test
curl -X DELETE "http://localhost:8090/api/v1/load-test/cancel/{testId}"
```

### Load Tester Features

- **Performance Metrics:** Response times, throughput, success rates
- **Percentile Analysis:** P50, P95, P99 response time analysis
- **Error Analysis:** Detailed error categorization and reporting
- **Rate Limiting:** Configurable request rate to prevent overwhelming
- **Async/Sync Testing:** Choose between immediate or blocking execution
- **Real-time Monitoring:** Track test progress and results

### Expected Results

| Backend | Concurrent Users | Success Rate | Avg Response Time | Database Hits |
|---------|------------------|--------------|-------------------|---------------|
| No Cache (8080) | 100 | ~60-80% | 2000-5000ms | ~100 (thundering herd) |
| Cache Solution (8081) | 100 | ~95-99% | 50-200ms | ~1-2 (cache miss only) |
| Request Coalescing (8082) | 100 | ~95-99% | 100-300ms | ~1 (single computation) |

## 🎓 Learning Objectives

After using this demo, you should understand:

1. **What causes the thundering herd problem**
2. **How caching solves the problem**
3. **The importance of distributed locking**
4. **Cache-aside pattern implementation**
5. **Performance impact of proper caching**
6. **Trade-offs between consistency and performance**

## 🚀 Extending the Project

### Possible Enhancements
- **Cache Warming:** Pre-populate cache with frequently accessed data
- **Circuit Breaker:** Handle cache failures gracefully
- **Multiple Cache Levels:** L1 (in-memory) + L2 (Redis) caching
- **Cache Invalidation:** Smart cache updates on data changes
- **Metrics Dashboard:** Grafana + Prometheus monitoring
- **Load Balancer:** Multiple backend instances
- **Database Sharding:** Horizontal scaling

### Additional Cache Strategies
- **Write-through Cache:** Write to cache and database simultaneously
- **Write-behind Cache:** Asynchronous database writes
- **Cache Refresh Ahead:** Proactive cache refresh before expiry

## 📚 Additional Resources

- [Spring Boot Caching Guide](https://spring.io/guides/gs/caching/)
- [Redis Documentation](https://redis.io/documentation)
- [Redisson Documentation](https://redisson.org/)
- [Thundering Herd Problem Explained](https://en.wikipedia.org/wiki/Thundering_herd_problem)
- [Cache Patterns and Best Practices](https://docs.aws.amazon.com/whitepapers/latest/database-caching-strategies-using-redis/caching-patterns.html)

## 📞 Support

If you encounter any issues or have questions:

1. **Check the troubleshooting section** above
2. **Review Docker and application logs** for error messages
3. **Verify all prerequisites** are installed correctly
4. **Ensure all ports are available** (3000, 5432, 6379, 8080, 8081)

---

**Happy Learning! 🎉**

This project demonstrates a real-world performance problem and its solution. Understanding caching strategies is crucial for building scalable applications.
