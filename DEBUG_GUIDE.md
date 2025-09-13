# Debug Configuration Guide

This guide explains how to enable and use debugging for the Thundering Herd Problem demo backend services.

## 🐛 Debug Mode Overview

The project includes debugging support for all three Spring Boot backend services:

- **Backend Before Fix** (Port 8080) → Debug Port 5005
- **Backend Cache Solution** (Port 8081) → Debug Port 5006  
- **Backend Request Coalescing** (Port 8082) → Debug Port 5007

## 🚀 Starting Services in Debug Mode

### Option 1: Use the Debug Scripts

#### Windows:
```cmd
start-debug.bat
```

#### Linux/macOS:
```bash
chmod +x start-debug.sh
./start-debug.sh
```

### Option 2: Manual Docker Compose
```bash
# Stop regular services if running
docker-compose down

# Start debug services
docker-compose -f docker-compose.debug.yml up --build
```

## 🔧 IDE Configuration

### IntelliJ IDEA

1. **Create Remote Debug Configuration:**
   - Go to `Run` → `Edit Configurations...`
   - Click `+` → `Remote JVM Debug`
   - Set the following for each service:

   **Backend Before Fix:**
   - Name: `Debug Before Fix`
   - Host: `localhost`
   - Port: `5005`
   - Use module classpath: `backend-before-fix`

   **Backend Cache Solution:**
   - Name: `Debug Cache Solution`
   - Host: `localhost`
   - Port: `5006`
   - Use module classpath: `backend-cache-solution`

   **Backend Request Coalescing:**
   - Name: `Debug Request Coalescing`
   - Host: `localhost`
   - Port: `5007`
   - Use module classpath: `backend-request-coalescing`

2. **Start Debugging:**
   - Start the services using debug mode
   - Set breakpoints in your code
   - Run the debug configuration
   - The debugger will connect to the running container

### Visual Studio Code

1. **Create launch.json:**
   ```json
   {
     "version": "0.2.0",
     "configurations": [
       {
         "type": "java",
         "name": "Debug Backend Before Fix",
         "request": "attach",
         "hostName": "localhost",
         "port": 5005,
         "projectName": "backend-before-fix"
       },
       {
         "type": "java", 
         "name": "Debug Backend Cache Solution",
         "request": "attach",
         "hostName": "localhost",
         "port": 5006,
         "projectName": "backend-cache-solution"
       },
       {
         "type": "java",
         "name": "Debug Backend Request Coalescing", 
         "request": "attach",
         "hostName": "localhost",
         "port": 5007,
         "projectName": "backend-request-coalescing"
       }
     ]
   }
   ```

2. **Start Debugging:**
   - Set breakpoints in your Java files
   - Press `F5` or use the Debug panel
   - Select the appropriate debug configuration

### Eclipse

1. **Create Remote Debug Configuration:**
   - Go to `Run` → `Debug Configurations...`
   - Right-click `Remote Java Application` → `New Configuration`
   - Set the following for each service:

   **Backend Before Fix:**
   - Name: `Debug Before Fix`
   - Project: Select your backend-before-fix project
   - Connection Type: `Standard (Socket Attach)`
   - Host: `localhost`
   - Port: `5005`

   **Backend Cache Solution:**
   - Name: `Debug Cache Solution`
   - Project: Select your backend-cache-solution project
   - Connection Type: `Standard (Socket Attach)`
   - Host: `localhost`
   - Port: `5006`

   **Backend Request Coalescing:**
   - Name: `Debug Request Coalescing`
   - Project: Select your backend-request-coalescing project
   - Connection Type: `Standard (Socket Attach)`
   - Host: `localhost`
   - Port: `5007`

## 🎯 Debugging Key Areas

### TransactionService in Request Coalescing Backend

The `TransactionService` in the request coalescing backend is perfect for debugging concurrent request handling:

**Key debugging points:**
- Line 55: `requestCounts.computeIfAbsent()` - Track request metrics
- Line 58: `ongoingRequests.computeIfAbsent()` - Request coalescing logic
- Line 77: `requestCounts` - Monitor concurrent access patterns
- Line 86: `ongoingRequests.remove()` - Cleanup after completion

**Useful breakpoints:**
```java
// Set breakpoints at these locations:
CompletableFuture<TransactionSummary> future = ongoingRequests.computeIfAbsent(userId, id -> {
    logger.info("Starting NEW computation for user: {} (REQUEST COALESCING)", userId); // <- HERE
    
    return CompletableFuture.supplyAsync(() -> {
        try {
            return computeTransactionSummary(userId); // <- HERE
        } catch (Exception e) {
            logger.error("Error computing transaction summary for user: {}", userId, e);
            throw new RuntimeException("Failed to compute transaction summary", e);
        }
    }).whenComplete((result, throwable) -> {
        ongoingRequests.remove(userId); // <- HERE
        // ... rest of cleanup
    });
});
```

### Cache Solution Backend

Debug Redis caching behavior:
- Cache hit/miss scenarios
- Distributed locking with Redisson
- Cache eviction policies

### Before Fix Backend

Debug the thundering herd problem:
- Multiple concurrent requests
- Database load impact
- Performance degradation

## 🔥 Debugging Scenarios

### Scenario 1: Request Coalescing
1. Set breakpoint in `TransactionService.getTransactionSummary()` at line 58
2. Use the frontend to send 10 concurrent requests for the same user
3. Observe that only one computation starts while others are coalesced

### Scenario 2: Cache Behavior  
1. Set breakpoint in cache solution's `TransactionService`
2. Send first request → observe cache miss and database call
3. Send second request → observe cache hit (no database call)

### Scenario 3: Thundering Herd Problem
1. Set breakpoint in before-fix backend's expensive computation
2. Send 20 concurrent requests
3. Observe all 20 requests hitting the database simultaneously

## 📊 Monitoring Debug Sessions

### Log Levels
Debug mode enables detailed logging. Monitor logs for:

```bash
# Watch logs from specific service
docker logs -f thundering-herd-backend-coalescing-debug

# Watch all logs
docker-compose -f docker-compose.debug.yml logs -f
```

### Key Log Messages
- `"Starting NEW computation"` - New expensive operation
- `"Request for user: {} is using EXISTING computation (COALESCED)"` - Request was coalesced
- `"Computation completed"` - Expensive operation finished

## 🛠️ Troubleshooting

### Debug Connection Issues

**Problem:** Can't connect debugger
**Solution:** 
- Verify services are running: `docker ps`
- Check port availability: `netstat -an | findstr 5005`
- Ensure firewall allows debug ports

**Problem:** Breakpoints not hitting
**Solution:**
- Verify source code matches container code
- Check if IDE is using correct debug configuration
- Ensure breakpoints are in executed code paths

### Performance Impact

**Note:** Debug mode adds overhead:
- JVM debug agent consumes memory and CPU
- Breakpoints pause execution
- Use debug mode only for development

## 🔄 Switching Between Modes

### From Regular to Debug Mode:
```bash
docker-compose down
docker-compose -f docker-compose.debug.yml up --build
```

### From Debug to Regular Mode:
```bash
docker-compose -f docker-compose.debug.yml down
docker-compose up --build
```

## ⚡ Quick Reference

| Service | Application Port | Debug Port | Container Name |
|---------|------------------|------------|----------------|
| Before Fix | 8080 | 5005 | thundering-herd-backend-before-debug |
| Cache Solution | 8081 | 5006 | thundering-herd-backend-cache-debug |
| Request Coalescing | 8082 | 5007 | thundering-herd-backend-coalescing-debug |

## 🎓 Best Practices

1. **Set Strategic Breakpoints:** Focus on key decision points in the code
2. **Use Conditional Breakpoints:** For specific user IDs or scenarios
3. **Monitor Thread Safety:** Watch concurrent access to shared resources
4. **Trace Request Flow:** Follow requests from controller → service → repository
5. **Compare Behaviors:** Debug different solutions side-by-side