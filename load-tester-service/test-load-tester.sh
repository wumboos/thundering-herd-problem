#!/bin/bash

# Load Tester Service Test Script
# This script demonstrates how to use the load tester service

LOAD_TESTER_URL="http://localhost:8090/api/v1/load-test"

echo "=== Load Tester Service Test Script ==="
echo ""

# Function to check if service is running
check_service() {
    echo "Checking if Load Tester Service is running..."
    curl -s -f "$LOAD_TESTER_URL/health" > /dev/null
    if [ $? -eq 0 ]; then
        echo "✅ Load Tester Service is running"
        return 0
    else
        echo "❌ Load Tester Service is not running. Please start it first."
        return 1
    fi
}

# Function to test thundering herd backends
test_thundering_herd() {
    echo ""
    echo "=== Testing Thundering Herd Backends - User Transaction Summary ==="
    
    echo ""
    echo "1. Testing No-Cache Backend (localhost:8080/api/users/1/transaction-summary)..."
    curl -X POST "$LOAD_TESTER_URL/test-no-cache?concurrentUsers=50&durationSeconds=30&userId=1" \
         -H "Content-Type: application/json" \
         -w "\nResponse Time: %{time_total}s\n" \
         | jq '.successRate, .requestsPerSecond, .averageResponseTime' 2>/dev/null || echo "Response received"
    
    echo ""
    echo "2. Testing Cache Solution Backend (localhost:8081/api/users/1/transaction-summary)..."
    curl -X POST "$LOAD_TESTER_URL/test-simple-cache?concurrentUsers=50&durationSeconds=30&userId=1" \
         -H "Content-Type: application/json" \
         -w "\nResponse Time: %{time_total}s\n" \
         | jq '.successRate, .requestsPerSecond, .averageResponseTime' 2>/dev/null || echo "Response received"
    
    echo ""
    echo "3. Testing Request Coalescing Backend (localhost:8082/api/users/1/transaction-summary)..."
    curl -X POST "$LOAD_TESTER_URL/test-request-coalescing?concurrentUsers=50&durationSeconds=30&userId=1" \
         -H "Content-Type: application/json" \
         -w "\nResponse Time: %{time_total}s\n" \
         | jq '.successRate, .requestsPerSecond, .averageResponseTime' 2>/dev/null || echo "Response received"
}

# Function to test custom load test
test_custom_load() {
    echo ""
    echo "=== Testing Custom Load Test ==="
    
    echo ""
    echo "Testing custom URL with async load test..."
    
    # Start async load test
    response=$(curl -s -X POST "$LOAD_TESTER_URL/start" \
         -H "Content-Type: application/json" \
         -d '{
           "targetUrl": "http://httpbin.org/delay/1",
           "httpMethod": "GET",
           "concurrentUsers": 10,
           "durationSeconds": 15,
           "timeoutSeconds": 5,
           "rateLimitPerSecond": 20,
           "testName": "HTTPBin Delay Test",
           "description": "Testing external service with delay"
         }')
    
    echo "Load test started: $response"
    
    echo ""
    echo "Getting active tests..."
    curl -s "$LOAD_TESTER_URL/active" | jq '.' 2>/dev/null || echo "Active tests retrieved"
}

# Function to test load endpoints
test_load_endpoints() {
    echo ""
    echo "=== Testing Backend Load Endpoints ==="
    
    echo ""
    echo "Testing No-Cache backend load endpoint..."
    curl -X POST "$LOAD_TESTER_URL/test-load-endpoint?backend=no-cache&concurrentUsers=30&durationSeconds=20" \
         -H "Content-Type: application/json" \
         -w "\nResponse Time: %{time_total}s\n" \
         | jq '.successRate, .requestsPerSecond' 2>/dev/null || echo "Response received"
    
    echo ""
    echo "Testing Request Coalescing backend load endpoint..."
    curl -X POST "$LOAD_TESTER_URL/test-load-endpoint?backend=request-coalescing&concurrentUsers=30&durationSeconds=20" \
         -H "Content-Type: application/json" \
         -w "\nResponse Time: %{time_total}s\n" \
         | jq '.successRate, .requestsPerSecond' 2>/dev/null || echo "Response received"
    
    echo ""
    echo "Testing Async Summary - Request Coalescing (Best for demonstrating coalescing)..."
    curl -X POST "$LOAD_TESTER_URL/test-async-summary?backend=request-coalescing&concurrentUsers=100&durationSeconds=30" \
         -H "Content-Type: application/json" \
         -w "\nResponse Time: %{time_total}s\n" \
         | jq '.successRate, .requestsPerSecond, .averageResponseTime' 2>/dev/null || echo "Response received"
}

# Function to demonstrate sync vs async testing
test_sync_async() {
    echo ""
    echo "=== Demonstrating Sync vs Async Testing ==="
    
    echo ""
    echo "1. Sync Test (waits for completion)..."
    start_time=$(date +%s)
    curl -s -X POST "$LOAD_TESTER_URL/start-sync" \
         -H "Content-Type: application/json" \
         -d '{
           "targetUrl": "http://httpbin.org/status/200",
           "httpMethod": "GET",
           "concurrentUsers": 5,
           "durationSeconds": 5,
           "testName": "Sync Test Demo"
         }' | jq '.status, .totalRequests, .successRate' 2>/dev/null || echo "Sync test completed"
    end_time=$(date +%s)
    echo "Sync test took $((end_time - start_time)) seconds total"
    
    echo ""
    echo "2. Async Test (returns immediately)..."
    start_time=$(date +%s)
    curl -s -X POST "$LOAD_TESTER_URL/start" \
         -H "Content-Type: application/json" \
         -d '{
           "targetUrl": "http://httpbin.org/status/200",
           "httpMethod": "GET",
           "concurrentUsers": 5,
           "durationSeconds": 5,
           "testName": "Async Test Demo"
         }'
    end_time=$(date +%s)
    echo ""
    echo "Async request took $((end_time - start_time)) seconds to submit"
}

# Function to test async summary for coalescing comparison
test_async_summary_comparison() {
    echo ""
    echo "=== Testing Async Summary for Coalescing Comparison ==="
    
    echo ""
    echo "1. No Cache Backend - Async Summary (should show thundering herd)..."
    curl -X POST "$LOAD_TESTER_URL/test-async-summary?backend=no-cache&concurrentUsers=100&durationSeconds=30&userId=1" \
         -H "Content-Type: application/json" \
         -w "\nResponse Time: %{time_total}s\n" \
         | jq '.testName, .successRate, .requestsPerSecond, .averageResponseTime' 2>/dev/null || echo "Response received"
    
    echo ""
    echo "2. Cache Solution Backend - Async Summary (should show cache benefits)..."
    curl -X POST "$LOAD_TESTER_URL/test-async-summary?backend=simple-cache&concurrentUsers=100&durationSeconds=30&userId=1" \
         -H "Content-Type: application/json" \
         -w "\nResponse Time: %{time_total}s\n" \
         | jq '.testName, .successRate, .requestsPerSecond, .averageResponseTime' 2>/dev/null || echo "Response received"
    
    echo ""
    echo "3. Request Coalescing Backend - Async Summary (should show best performance)..."
    curl -X POST "$LOAD_TESTER_URL/test-async-summary?backend=request-coalescing&concurrentUsers=100&durationSeconds=30&userId=1" \
         -H "Content-Type: application/json" \
         -w "\nResponse Time: %{time_total}s\n" \
         | jq '.testName, .successRate, .requestsPerSecond, .averageResponseTime' 2>/dev/null || echo "Response received"
    
    echo ""
    echo "💡 TIP: The Request Coalescing backend should show the best performance"
    echo "    because multiple concurrent requests for the same user's data are coalesced"
    echo "    into a single database computation, eliminating the thundering herd."
}

# Main execution
main() {
    if ! check_service; then
        exit 1
    fi
    
    echo ""
    echo "Choose test type:"
    echo "1. Test Thundering Herd Backends (transaction-summary)"
    echo "2. Test Custom Load Test"
    echo "3. Test Backend Load Endpoints"
    echo "4. Test Async Summary Endpoints (Best for Coalescing Demo)"
    echo "5. Demonstrate Sync vs Async"
    echo "6. Run All Tests"
    echo ""
    read -p "Enter your choice (1-6): " choice
    
    case $choice in
        1)
            test_thundering_herd
            ;;
        2)
            test_custom_load
            ;;
        3)
            test_load_endpoints
            ;;
        4)
            test_async_summary_comparison
            ;;
        5)
            test_sync_async
            ;;
        6)
            test_thundering_herd
            test_custom_load
            test_load_endpoints
            test_async_summary_comparison
            test_sync_async
            ;;
        *)
            echo "Invalid choice. Please run the script again."
            exit 1
            ;;
    esac
    
    echo ""
    echo "=== Test Complete ==="
    echo "You can check the service status at: $LOAD_TESTER_URL/health"
    echo "You can view active tests at: $LOAD_TESTER_URL/active"
}

# Run main function
main