# VS Code Remote Debug Setup

This guide explains how to use the VS Code debug configurations for the Thundering Herd Problem demo.

## 🎯 Quick Start

1. **Open the project in VS Code:**
   ```bash
   code .
   ```

2. **Install Required Extensions:**
   - Extension Pack for Java (Microsoft)
   - Docker (Microsoft)
   - YAML (Red Hat)

3. **Start Debug Services using VS Code Task:**
   - Press `Ctrl+Shift+P` (or `Cmd+Shift+P` on Mac)
   - Type: `Tasks: Run Task`
   - Select: `Start Debug Services`
   - Wait for containers to start (2-3 minutes)

4. **Start Debugging:**
   - Press `F5` or go to Run and Debug panel
   - Select one of the debug configurations:
     - 🐛 Debug Backend Before Fix
     - 🐛 Debug Backend Cache Solution  
     - 🐛 Debug Backend Request Coalescing
     - 🔥 Debug All Three Backends (compound configuration)

## 🚀 Available VS Code Tasks

### Build & Deploy Tasks
- **Start Debug Services** - Builds and starts all containers in debug mode
- **Stop Debug Services** - Stops all debug containers
- **Rebuild and Restart Debug Services** - Force rebuilds all services

### Monitoring Tasks  
- **Show Debug Services Status** - Shows Docker container status
- **View Debug Logs - Before Fix** - Live logs for backend-before-fix
- **View Debug Logs - Cache Solution** - Live logs for backend-cache-solution
- **View Debug Logs - Request Coalescing** - Live logs for backend-request-coalescing

### Testing Tasks
- **Test Debug Connection - Before Fix** - Tests if port 5005 is accessible
- **Test Debug Connection - Cache Solution** - Tests if port 5006 is accessible  
- **Test Debug Connection - Request Coalescing** - Tests if port 5007 is accessible
- **Open Frontend** - Opens http://localhost:3000 in browser

## 🐛 Debug Configurations

### Individual Service Debugging
Each backend service has its own debug configuration:

| Configuration | Service | Debug Port | Application Port |
|---------------|---------|------------|------------------|
| 🐛 Debug Backend Before Fix | backend-before-fix | 5005 | 8080 |
| 🐛 Debug Backend Cache Solution | backend-cache-solution | 5006 | 8081 |
| 🐛 Debug Backend Request Coalescing | backend-request-coalescing | 5007 | 8082 |

### Compound Debugging
- **🔥 Debug All Three Backends** - Attaches debugger to all three services simultaneously

## 🎯 Debugging Workflow

### 1. Start Services
```bash
# Using VS Code Task (Recommended)
Ctrl+Shift+P → Tasks: Run Task → Start Debug Services

# Or manually
docker-compose -f docker-compose.debug.yml up --build -d
```

### 2. Wait for Services to be Ready
Monitor the task output or check container status:
```bash
# Using VS Code Task
Ctrl+Shift+P → Tasks: Run Task → Show Debug Services Status

# Or check logs
Ctrl+Shift+P → Tasks: Run Task → View Debug Logs - Request Coalescing
```

### 3. Set Breakpoints
Navigate to the Java files you want to debug and set breakpoints:

**Key files for debugging:**
- `backend-request-coalescing/src/main/java/com/example/thunderingherdcoalescing/service/TransactionService.java`
- `backend-cache-solution/src/main/java/com/example/thunderingherdafter/service/TransactionService.java`
- `backend-before-fix/src/main/java/com/example/thunderingherd/service/TransactionService.java`

**Strategic breakpoint locations:**
```java
// Request Coalescing - Line ~58
CompletableFuture<TransactionSummary> future = ongoingRequests.computeIfAbsent(userId, id -> {

// Request Coalescing - Line ~77  
requestCounts.computeIfAbsent(userId, k -> new AtomicInteger(0)).incrementAndGet();

// Cache Solution - Cache miss/hit logic
@Cacheable("transactionSummaries")
public TransactionSummary getTransactionSummary(Long userId) {

// Before Fix - Every request hits database
public TransactionSummary getTransactionSummary(Long userId) {
```

### 4. Start Debugging
- Press `F5` or use the Run and Debug panel
- Select your desired debug configuration
- The debugger will attach to the running container

### 5. Trigger Requests
Use the frontend at http://localhost:3000 to trigger requests and hit your breakpoints:
- Select the backend you're debugging
- Use the Load Test feature to send concurrent requests
- Observe how different solutions handle the thundering herd problem

## 🔧 Advanced Debugging Scenarios

### Scenario 1: Request Coalescing Analysis
**Objective:** Understand how concurrent requests are merged

1. Set breakpoints in `TransactionService.getTransactionSummary()`:
   - Line where `ongoingRequests.computeIfAbsent()` is called
   - Line where request counting happens
   - Line where cleanup occurs in `whenComplete()`

2. Start debugging the Request Coalescing backend
3. Use frontend to send 10+ concurrent requests for User ID 1
4. Step through the code to see:
   - First request creates new CompletableFuture
   - Subsequent requests get the existing future
   - All requests wait for the same computation

### Scenario 2: Cache Behavior Analysis  
**Objective:** Observe cache hit/miss patterns

1. Set breakpoints in Cache Solution backend:
   - Method entry point with `@Cacheable` annotation
   - Database query execution
   - Cache eviction/expiry handling

2. Send first request → observe cache miss
3. Send second request → observe cache hit (no database call)
4. Wait for cache TTL expiry → observe cache miss again

### Scenario 3: Performance Comparison
**Objective:** Compare execution paths between solutions

1. Set similar breakpoints in all three backends
2. Use compound debug configuration to debug all services
3. Send identical requests to all three endpoints
4. Compare:
   - Number of database calls
   - Response time differences  
   - Resource utilization patterns

## 🛠️ Troubleshooting Debug Issues

### Debug Connection Failed
**Problem:** VS Code can't connect to debug port
**Solutions:**
1. Verify containers are running: `Ctrl+Shift+P → Tasks: Run Task → Show Debug Services Status`
2. Test debug port: `Ctrl+Shift+P → Tasks: Run Task → Test Debug Connection - [Service]`
3. Check container logs: `Ctrl+Shift+P → Tasks: Run Task → View Debug Logs - [Service]`
4. Restart services: `Ctrl+Shift+P → Tasks: Run Task → Rebuild and Restart Debug Services`

### Breakpoints Not Hitting
**Problem:** Breakpoints are ignored
**Solutions:**
1. Ensure Java source code matches the compiled code in container
2. Verify the debug configuration is attached to correct port
3. Check if the code path is actually executed (set logs/prints)
4. Try setting breakpoints on method entry points first

### Source Code Mismatch
**Problem:** Debugger shows different code than expected
**Solutions:**
1. Rebuild containers: `Ctrl+Shift+P → Tasks: Run Task → Rebuild and Restart Debug Services`
2. Check that you're debugging the correct service
3. Verify VS Code is opening the correct Java files

### Performance Issues
**Problem:** Debugging is slow or unresponsive
**Solutions:**
1. Debug one service at a time instead of using compound configuration
2. Remove breakpoints from hot code paths
3. Use conditional breakpoints for specific scenarios
4. Monitor Docker resource usage

## 📊 Debugging Tips & Best Practices

### 1. Strategic Breakpoint Placement
- **Entry Points:** Method signatures with business logic
- **Decision Points:** If/else branches, loops
- **Resource Access:** Database calls, cache operations
- **Error Handling:** Exception catch blocks
- **Concurrent Operations:** Thread synchronization points

### 2. Using Conditional Breakpoints
Right-click on breakpoint → "Edit Breakpoint" → Add condition:
```java
// Break only for specific user
userId == 1

// Break only on cache miss
!cacheManager.getCache("transactionSummaries").get(userId).isPresent()

// Break only on high request count
requestCounts.get(userId).get() > 5
```

### 3. Watching Variables
Add to Watch panel:
- `ongoingRequests.size()` - Track concurrent operations
- `requestCounts.get(userId)` - Monitor request metrics
- `cacheManager.getCacheNames()` - View active caches

### 4. Evaluating Expressions
Use Debug Console to run code:
```java
// Check current cache size
cacheManager.getCache("transactionSummaries").getNativeCache().size()

// Get all ongoing requests
ongoingRequests.keySet()

// Force cache eviction
cacheManager.getCache("transactionSummaries").evict(1L)
```

## 🎓 Learning Objectives

After using VS Code debugging, you should understand:

1. **How Java remote debugging works** with Docker containers
2. **Request coalescing implementation** details
3. **Cache behavior** and performance impact
4. **Concurrent programming patterns** in Spring Boot
5. **VS Code debugging features** for Java applications

## 🔗 Related Files

- [DEBUG_GUIDE.md](DEBUG_GUIDE.md) - Comprehensive debugging guide
- [.vscode/tasks.json](.vscode/tasks.json) - VS Code task definitions
- [.vscode/launch.json](.vscode/launch.json) - Debug configurations
- [.vscode/settings.json](.vscode/settings.json) - Java extension settings
- [docker-compose.debug.yml](docker-compose.debug.yml) - Debug-enabled services

---

**Happy Debugging! 🐛**