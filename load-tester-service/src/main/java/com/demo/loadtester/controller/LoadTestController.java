package com.demo.loadtester.controller;

import com.demo.loadtester.dto.LoadTestRequest;
import com.demo.loadtester.dto.LoadTestResult;
import com.demo.loadtester.service.LoadTestService;
import com.demo.loadtester.dto.TransactionSummary;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.time.Duration;

@RestController
@RequestMapping("/api/load-test")
@CrossOrigin(origins = "*")
public class LoadTestController {

    private final LoadTestService loadTestService;
    private final WebClient webClient;
    private final ExecutorService loadTestExecutor = Executors.newFixedThreadPool(50);
    private static final Logger logger = LoggerFactory.getLogger(LoadTestController.class);

    @Autowired
    public LoadTestController(LoadTestService loadTestService, WebClient webClient) {
        this.loadTestService = loadTestService;
        this.webClient = webClient;
    }

    /**
     * Load test endpoint - for testing multiple concurrent requests
     * This demonstrates request coalescing in action with truly concurrent requests
     */
    @PostMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> loadTest(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int concurrentRequests, 
            @RequestParam String backend) {
        
        logger.info("Starting load test for user: {} with {} concurrent requests on backend: {}", userId, concurrentRequests, backend);
        
        String baseUrl;
        String testName;
        switch (backend.toLowerCase()) {
            case "no-cache":
                baseUrl = "http://localhost:8080";
                testName = "No Cache Backend - User " + userId + " Load Test";
                break;
            case "simple-cache":
                baseUrl = "http://localhost:8081";
                testName = "Cache Solution Backend - User " + userId + " Load Test";
                break;
            case "request-coalescing":
                baseUrl = "http://localhost:8082";
                testName = "Request Coalescing Backend - User " + userId + " Load Test";
                break;
            default:
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid backend: " + backend));
        }

        long startTime = System.currentTimeMillis();
        String targetUrl = baseUrl + "/api/users/" + userId + "/transaction-summary";
        
        // Limit concurrent requests to prevent thread exhaustion
        int actualConcurrentRequests = Math.min(concurrentRequests, 100);
        
        // Create multiple concurrent requests using WebClient
        List<CompletableFuture<Map<String, Object>>> futures = new ArrayList<>();
        
        for (int i = 0; i < actualConcurrentRequests; i++) {
            final int requestNum = i + 1;
            CompletableFuture<Map<String, Object>> future = CompletableFuture.supplyAsync(() -> {
                logger.debug("Load test request #{} starting for user {} on {}", requestNum, userId, targetUrl);
                
                long requestStartTime = System.currentTimeMillis();
                try {
                    // Make HTTP request to the backend
                    TransactionSummary result = webClient.get()
                            .uri(targetUrl)
                            .retrieve()
                            .bodyToMono(TransactionSummary.class)
                            .block(Duration.ofSeconds(30));
                    
                    long requestEndTime = System.currentTimeMillis();
                    long responseTime = requestEndTime - requestStartTime;
                    
                    Map<String, Object> requestResult = new HashMap<>();
                    requestResult.put("success", true);
                    requestResult.put("responseTime", responseTime);
                    requestResult.put("result", result);
                    requestResult.put("requestNumber", requestNum);
                    
                    logger.debug("Load test request #{} completed in {}ms", requestNum, responseTime);
                    return requestResult;
                    
                } catch (Exception e) {
                    long requestEndTime = System.currentTimeMillis();
                    long responseTime = requestEndTime - requestStartTime;
                    
                    logger.error("Load test request #{} failed for user {}: {}", requestNum, userId, e.getMessage());
                    
                    Map<String, Object> requestResult = new HashMap<>();
                    requestResult.put("success", false);
                    requestResult.put("responseTime", responseTime);
                    requestResult.put("error", e.getMessage());
                    requestResult.put("requestNumber", requestNum);
                    
                    return requestResult;
                }
            }, loadTestExecutor);
            futures.add(future);
        }
        
        // Wait for all requests to complete
        List<Map<String, Object>> results = new ArrayList<>();
        List<Double> responseTimes = new ArrayList<>();
        int successfulRequests = 0;
        int failedRequests = 0;
        
        for (CompletableFuture<Map<String, Object>> future : futures) {
            try {
                Map<String, Object> result = future.get(35, TimeUnit.SECONDS); // Extra timeout buffer
                results.add(result);
                
                boolean success = (Boolean) result.get("success");
                long responseTime = (Long) result.get("responseTime");
                responseTimes.add((double) responseTime);
                
                if (success) {
                    successfulRequests++;
                } else {
                    failedRequests++;
                }
                
            } catch (Exception e) {
                logger.error("Request future failed: {}", e.getMessage());
                failedRequests++;
                
                Map<String, Object> failureResult = new HashMap<>();
                failureResult.put("success", false);
                failureResult.put("responseTime", 0L);
                failureResult.put("error", "Request timeout or execution error: " + e.getMessage());
                results.add(failureResult);
            }
        }
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        
        // Calculate response time statistics
        double averageResponseTime = responseTimes.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double minResponseTime = responseTimes.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
        double maxResponseTime = responseTimes.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
        double successRate = actualConcurrentRequests > 0 ? (successfulRequests * 100.0 / actualConcurrentRequests) : 0.0;
        
        // Prepare response
        Map<String, Object> response = new HashMap<>();
        response.put("testName", testName);
        response.put("backend", backend);
        response.put("targetUrl", targetUrl);
        response.put("totalRequests", actualConcurrentRequests);
        response.put("successfulRequests", successfulRequests);
        response.put("failedRequests", failedRequests);
        response.put("successRate", successRate);
        response.put("averageResponseTime", averageResponseTime);
        response.put("minResponseTime", minResponseTime);
        response.put("maxResponseTime", maxResponseTime);
        response.put("testDurationMs", (double) totalTime);
        response.put("requestsPerSecond", totalTime > 0 ? (actualConcurrentRequests * 1000.0 / totalTime) : 0.0);
        response.put("userId", userId);
        
        // Add warning if requests were limited
        if (concurrentRequests > 100) {
            response.put("warning", "Request count was limited from " + concurrentRequests + " to 100 to prevent thread exhaustion");
        }
        
        // Add note about coalescing metrics
        if ("request-coalescing".equals(backend.toLowerCase())) {
            response.put("note", "For detailed coalescing metrics, check the backend logs or use the /api/metrics/coalescing endpoint on the backend service");
        }
        
        logger.info("Load test completed: {} concurrent requests for user {} on {} in {}ms (success rate: {:.1f}%)", 
                   actualConcurrentRequests, userId, backend, totalTime, successRate);
        
        return ResponseEntity.ok(response);
    }
}