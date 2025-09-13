# Demo Script for Testing Thundering Herd Problem

## Prerequisites
Make sure all services are running:
- Backend Before Fix: http://localhost:8080
- Backend After Fix: http://localhost:8081
- Frontend: http://localhost:3000

## Test Script 1: Basic Functionality Test

### Test Backend Before Fix
```bash
# Health check
curl http://localhost:8080/api/health

# Get transaction summary (slow, no cache)
time curl http://localhost:8080/api/users/1/transaction-summary

# Get user transactions
curl "http://localhost:8080/api/users/1/transactions?page=0&size=5"
```

### Test Backend After Fix
```bash
# Health check
curl http://localhost:8081/api/health

# Get transaction summary (first call - cache miss)
time curl http://localhost:8081/api/users/1/transaction-summary

# Get transaction summary again (second call - cache hit)
time curl http://localhost:8081/api/users/1/transaction-summary

# Get user transactions
curl "http://localhost:8081/api/users/1/transactions?page=0&size=5"
```

## Test Script 2: Load Testing with cURL

### Test Thundering Herd (Before Fix)
```bash
# Clear any existing cache
docker exec thundering-herd-redis-dev redis-cli FLUSHALL

# Run 10 concurrent requests to backend without cache
for i in {1..10}; do
  (time curl -s http://localhost:8080/api/users/1/transaction-summary > /dev/null) &
done
wait

echo "All requests completed. Check the backend logs to see database hits."
```

### Test Cached Solution (After Fix)
```bash
# Clear cache
docker exec thundering-herd-redis-dev redis-cli FLUSHALL

# Run 10 concurrent requests to backend with cache
for i in {1..10}; do
  (time curl -s http://localhost:8081/api/users/1/transaction-summary > /dev/null) &
done
wait

echo "All requests completed. Only one should have hit the database."
```

## Test Script 3: Cache Verification

### Check Redis Cache Contents
```bash
# Connect to Redis CLI
docker exec -it thundering-herd-redis-dev redis-cli

# In Redis CLI:
KEYS *
TTL transactionSummary::1
GET transactionSummary::1
```

### Monitor Database Activity
```bash
# Connect to PostgreSQL
docker exec -it thundering-herd-postgres-dev psql -U postgres -d thundering_herd_db

# In PostgreSQL:
SELECT count(*) FROM pg_stat_activity WHERE state = 'active';
```

## Test Script 4: Performance Comparison

### Create a simple benchmark
```bash
#!/bin/bash

echo "=== Performance Comparison Test ==="

# Test Before Fix (No Cache)
echo "Testing Backend Before Fix (No Cache)..."
start_time=$(date +%s%N)
for i in {1..5}; do
  curl -s http://localhost:8080/api/users/1/transaction-summary > /dev/null
done
end_time=$(date +%s%N)
duration_before=$((($end_time - $start_time)/1000000))
echo "5 requests took: ${duration_before}ms"

# Clear cache and test After Fix
echo "Testing Backend After Fix (With Cache)..."
docker exec thundering-herd-redis-dev redis-cli FLUSHALL > /dev/null
start_time=$(date +%s%N)
for i in {1..5}; do
  curl -s http://localhost:8081/api/users/1/transaction-summary > /dev/null
done
end_time=$(date +%s%N)
duration_after=$((($end_time - $start_time)/1000000))
echo "5 requests took: ${duration_after}ms"

echo "Performance improvement: $((duration_before - duration_after))ms"
echo "Speed up factor: $((duration_before / duration_after))x"
```

## Expected Results

### Before Fix (No Cache)
- Each request takes ~2 seconds
- Every request hits the database
- High CPU and database load
- Poor performance under concurrent load

### After Fix (With Cache)
- First request takes ~2 seconds (cache miss)
- Subsequent requests take <100ms (cache hit)
- Only first request hits database
- Excellent performance under concurrent load

## Visual Testing via Frontend

1. Open http://localhost:3000
2. Select "Before Fix" backend
3. Run load test with 50-100 requests
4. Note the high response times and variance
5. Switch to "After Fix" backend
6. Run the same load test
7. Observe dramatically improved performance

## Monitoring Commands

```bash
# Monitor Redis operations
docker exec thundering-herd-redis-dev redis-cli monitor

# Check PostgreSQL connections
docker exec thundering-herd-postgres-dev psql -U postgres -d thundering_herd_db -c "SELECT count(*) FROM pg_stat_activity;"

# View application logs
docker logs -f thundering-herd-backend-before  # if using Docker
docker logs -f thundering-herd-backend-after   # if using Docker
```
