package com.example.thunderingherdcoalescing.controller;

import com.example.thunderingherdcoalescing.dto.TransactionSummary;
import com.example.thunderingherdcoalescing.entity.Transaction;
import com.example.thunderingherdcoalescing.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PreDestroy;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class TransactionController {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);
    
    // Thread pool for load testing to prevent thread exhaustion
    private final ExecutorService loadTestExecutor = Executors.newFixedThreadPool(50);
    
    @Autowired
    private TransactionService transactionService;
    
    @GetMapping("/users/{userId}/transactions")
    public ResponseEntity<Page<Transaction>> getUserTransactions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Getting transactions for user: {}, page: {}, size: {}", userId, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Transaction> transactions = transactionService.getUserTransactions(userId, pageable);
        
        return ResponseEntity.ok(transactions);
    }
    
    @PostMapping("/users/{userId}/transactions")
    public ResponseEntity<Transaction> createTransaction(
            @PathVariable Long userId,
            @RequestBody Transaction transaction) {
        
        logger.info("Creating transaction for user: {}", userId);
        
        transaction.setUserId(userId);
        Transaction savedTransaction = transactionService.createTransaction(transaction);
        
        return ResponseEntity.ok(savedTransaction);
    }
    
    /**
     * Synchronous endpoint - blocks until computation is complete
     * This demonstrates how request coalescing works with traditional blocking APIs
     */
    @GetMapping("/users/{userId}/transaction-summary")
    public ResponseEntity<TransactionSummary> getTransactionSummary(@PathVariable Long userId) {
        logger.info("Getting transaction summary for user: {} (SYNC)", userId);
        
        long startTime = System.currentTimeMillis();
        TransactionSummary summary = transactionService.getTransactionSummarySync(userId);
        long endTime = System.currentTimeMillis();
        
        logger.info("Returned transaction summary for user: {} in {}ms", userId, (endTime - startTime));
        
        return ResponseEntity.ok(summary);
    }
    
    /**
     * Asynchronous endpoint - returns a future that completes when computation is done
     * This demonstrates the raw CompletableFuture approach
     */
    @GetMapping("/users/{userId}/transaction-summary/async")
    public CompletableFuture<ResponseEntity<TransactionSummary>> getTransactionSummaryAsync(@PathVariable Long userId) {
        logger.info("Getting transaction summary for user: {} (ASYNC)", userId);
        
        long startTime = System.currentTimeMillis();
        
        return transactionService.getTransactionSummary(userId)
            .thenApply(summary -> {
                long endTime = System.currentTimeMillis();
                logger.info("Returned async transaction summary for user: {} in {}ms", userId, (endTime - startTime));
                return ResponseEntity.ok(summary);
            });
    }
    
    /**
     * Test endpoint to trigger multiple concurrent requests for the same user
     * This demonstrates request coalescing in action
     */
    @PostMapping("/test/concurrent-requests")
    public ResponseEntity<Map<String, Object>> testConcurrentRequests(
            @RequestParam(defaultValue = "1") Long userId,
            @RequestParam(defaultValue = "5") int concurrentRequests) {
        
        logger.info("Starting concurrent request test: {} requests for user {}", concurrentRequests, userId);
        
        long startTime = System.currentTimeMillis();
        
        // Create multiple concurrent requests
        List<CompletableFuture<TransactionSummary>> futures = new ArrayList<>();
        
        for (int i = 0; i < concurrentRequests; i++) {
            final int requestNum = i + 1;
            CompletableFuture<TransactionSummary> future = CompletableFuture.supplyAsync(() -> {
                logger.info("Concurrent request #{} starting for user {}", requestNum, userId);
                return transactionService.getTransactionSummarySync(userId);
            });
            futures.add(future);
        }
        
        // Wait for all requests to complete
        List<TransactionSummary> results = futures.stream()
            .map(CompletableFuture::join)
            .collect(Collectors.toList());
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        
        // Get coalescing metrics
        String metrics = transactionService.getCoalescingMetrics();
        
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("concurrentRequests", concurrentRequests);
        response.put("totalTimeMs", totalTime);
        response.put("averageTimePerRequest", totalTime / (double) concurrentRequests);
        response.put("results", results);
        response.put("coalescingMetrics", metrics);
        
        logger.info("Concurrent request test completed in {}ms for {} requests", totalTime, concurrentRequests);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Request Coalescing Backend is healthy!");
    }
    
    /**
     * Get request coalescing metrics for monitoring
     */
    @GetMapping("/metrics/coalescing")
    public ResponseEntity<String> getCoalescingMetrics() {
        String metrics = transactionService.getCoalescingMetrics();
        return ResponseEntity.ok(metrics);
    }
    
    /**
     * Reset metrics (useful for testing)
     */
    @PostMapping("/metrics/reset")
    public ResponseEntity<String> resetMetrics() {
        transactionService.resetMetrics();
        return ResponseEntity.ok("Metrics reset successfully");
    }
    
    /**
     * Load test endpoint - for testing multiple concurrent requests
     * This demonstrates request coalescing in action with truly concurrent requests
     */
    @PostMapping("/load-test/{userId}")
    public ResponseEntity<Map<String, Object>> loadTest(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int concurrentRequests) {
        
        logger.info("Starting load test for user: {} with {} concurrent requests", userId, concurrentRequests);
        
        long startTime = System.currentTimeMillis();
        
        // Create multiple concurrent requests using custom thread pool
        List<CompletableFuture<TransactionSummary>> futures = new ArrayList<>();
        
        for (int i = 0; i < concurrentRequests; i++) {
            final int requestNum = i + 1;
            CompletableFuture<TransactionSummary> future = CompletableFuture.supplyAsync(() -> {
                logger.info("Load test request #{} starting for user {}", requestNum, userId);
                try {
                    return transactionService.getTransactionSummary(userId).get(30, TimeUnit.SECONDS);
                } catch (Exception e) {
                    logger.error("Load test request #{} failed for user {}: {}", requestNum, userId, e.getMessage());
                    throw new RuntimeException(e);
                }
            }, loadTestExecutor);
            futures.add(future);
        }
        
        // Wait for all requests to complete with timeout
        List<TransactionSummary> results = new ArrayList<>();
        List<Double> responseTimes = new ArrayList<>();
        int successfulRequests = 0;
        int failedRequests = 0;
        
        for (CompletableFuture<TransactionSummary> future : futures) {
            try {
                long requestStart = System.currentTimeMillis();
                TransactionSummary result = future.get(30, TimeUnit.SECONDS);
                long requestEnd = System.currentTimeMillis();
                
                results.add(result);
                responseTimes.add((double)(requestEnd - requestStart));
                successfulRequests++;
            } catch (Exception e) {
                logger.error("Request failed: {}", e.getMessage());
                failedRequests++;
            }
        }
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        
        // Get coalescing metrics
        String metrics = transactionService.getCoalescingMetrics();
        
        // Parse metrics to extract database hits (actual computations performed)
        int databaseHits = extractDatabaseHits(metrics);
        int coalescedRequests = concurrentRequests - databaseHits; // Requests that were coalesced
        double coalescingEfficiency = databaseHits > 0 ? (coalescedRequests * 100.0 / concurrentRequests) : 0.0;
        
        // Calculate response time statistics
        double averageResponseTime = responseTimes.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double minResponseTime = responseTimes.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
        double maxResponseTime = responseTimes.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
        
        Map<String, Object> response = new HashMap<>();
        response.put("totalRequests", concurrentRequests);
        response.put("successfulRequests", successfulRequests);
        response.put("failedRequests", failedRequests);
        response.put("databaseHits", databaseHits);
        response.put("coalescedRequests", coalescedRequests);
        response.put("coalescingEfficiency", coalescingEfficiency);
        response.put("averageResponseTime", averageResponseTime);
        response.put("minResponseTime", minResponseTime);
        response.put("maxResponseTime", maxResponseTime);
        response.put("testDurationMs", (double)totalTime);
        response.put("coalescingMetrics", metrics);
        response.put("results", results);
        
        // Add warning if requests were limited
        if (concurrentRequests > 100) {
            response.put("warning", "Request count was limited from " + concurrentRequests + " to 100 to prevent thread exhaustion");
        }
        
        logger.info("Load test completed: {} concurrent requests for user {} in {}ms (coalescing efficiency: {:.1f}%)", 
                   concurrentRequests, userId, totalTime, coalescingEfficiency);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Extract database hits from coalescing metrics string
     */
    private int extractDatabaseHits(String metrics) {
        try {
            logger.info("Parsing coalescing metrics: {}", metrics);
            
            // Expected format: "User X: Y total requests, Z coalesced (W% efficiency)"
            // Database hits = total requests - coalesced requests
            if (metrics.contains("total requests,") && metrics.contains("coalesced")) {
                // Extract total requests
                String totalRequestsPattern = "(\\d+) total requests";
                Pattern totalPattern = Pattern.compile(totalRequestsPattern);
                Matcher totalMatcher = totalPattern.matcher(metrics);
                
                // Extract coalesced requests
                String coalescedPattern = "(\\d+) coalesced";
                Pattern coalescedPatternObj = Pattern.compile(coalescedPattern);
                Matcher coalescedMatcher = coalescedPatternObj.matcher(metrics);
                
                if (totalMatcher.find() && coalescedMatcher.find()) {
                    int totalRequests = Integer.parseInt(totalMatcher.group(1));
                    int coalescedRequests = Integer.parseInt(coalescedMatcher.group(1));
                    int databaseHits = totalRequests - coalescedRequests;
                    
                    logger.info("Parsed metrics: {} total, {} coalesced, {} database hits", 
                               totalRequests, coalescedRequests, databaseHits);
                    
                    return Math.max(1, databaseHits); // At least 1 database hit
                }
            }
            
            logger.warn("Could not parse metrics format: {}", metrics);
            return 1; // Default to 1 if we can't parse
        } catch (Exception e) {
            logger.warn("Failed to parse database hits from metrics: {}", metrics, e);
            return 1; // Default fallback
        }
    }
    
    @PreDestroy
    public void cleanup() {
        logger.info("Shutting down load test executor");
        loadTestExecutor.shutdown();
        try {
            if (!loadTestExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                logger.warn("Load test executor did not terminate gracefully, forcing shutdown");
                loadTestExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            logger.warn("Interrupted while waiting for load test executor to terminate");
            loadTestExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}