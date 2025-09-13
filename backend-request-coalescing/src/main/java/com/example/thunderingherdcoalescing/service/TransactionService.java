package com.example.thunderingherdcoalescing.service;

import com.example.thunderingherdcoalescing.dto.TransactionSummary;
import com.example.thunderingherdcoalescing.entity.Transaction;
import com.example.thunderingherdcoalescing.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class TransactionService {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    // Request coalescing: Map to store ongoing computations
    private final ConcurrentHashMap<Long, CompletableFuture<TransactionSummary>> ongoingRequests = new ConcurrentHashMap<>();
    
    // Metrics for demonstration
    private final ConcurrentHashMap<Long, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, AtomicInteger> coalescedCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, AtomicInteger> databaseComputations = new ConcurrentHashMap<>();
    
    public Page<Transaction> getUserTransactions(Long userId, Pageable pageable) {
        logger.info("Fetching transactions for user: {}", userId);
        return transactionRepository.findByUserIdOrderByTimestampDesc(userId, pageable);
    }
    
    public Transaction createTransaction(Transaction transaction) {
        logger.info("Creating transaction for user: {}", transaction.getUserId());
        transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
        return transactionRepository.save(transaction);
    }
    
    /**
     * Request Coalescing Solution for Thundering Herd Problem
     * 
     * This method demonstrates request coalescing/deduplication:
     * - Multiple concurrent requests for the same userId share the same computation
     * - Only one expensive operation is performed per unique key
     * - All waiting requests receive the same result when computation completes
     * - Failed computations are cleaned up properly
     */
    public CompletableFuture<TransactionSummary> getTransactionSummary(Long userId) {
        // Increment total request count for metrics
        requestCounts.computeIfAbsent(userId, k -> new AtomicInteger(0)).incrementAndGet();
        
        // Check if there's already an ongoing request BEFORE calling computeIfAbsent
        boolean existingRequest = ongoingRequests.containsKey(userId);
        
        // Use computeIfAbsent to ensure only one computation per userId
        CompletableFuture<TransactionSummary> future = ongoingRequests.computeIfAbsent(userId, id -> {
            logger.info("Starting NEW computation for user: {} (REQUEST COALESCING)", userId);
            // Track that we started a new database computation
            databaseComputations.computeIfAbsent(userId, k -> new AtomicInteger(0)).incrementAndGet();
            
            return CompletableFuture.supplyAsync(() -> {
                try {
                    return computeTransactionSummary(userId);
                } catch (Exception e) {
                    logger.error("Error computing transaction summary for user: {}", userId, e);
                    throw new RuntimeException("Failed to compute transaction summary", e);
                }
            }).whenComplete((result, throwable) -> {
                // Clean up the ongoing request when completed (success or failure)
                ongoingRequests.remove(userId);
                
                if (throwable != null) {
                    logger.error("Computation failed for user: {}", userId, throwable);
                } else {
                    logger.info("Computation completed for user: {}, served {} total requests", 
                               userId, requestCounts.get(userId).get());
                }
            });
        });
        
        // If there was an existing request, this request was coalesced
        if (existingRequest) {
            logger.info("Request for user: {} is using EXISTING computation (COALESCED)", userId);
            coalescedCounts.computeIfAbsent(userId, k -> new AtomicInteger(0)).incrementAndGet();
        }
        
        // Enhance the result with coalescing metrics
        return future.thenApply(summary -> {
            int totalRequests = requestCounts.get(userId).get();
            int coalescedRequests = coalescedCounts.getOrDefault(userId, new AtomicInteger(0)).get();
            
            summary.setCoalescedRequests(coalescedRequests);
            summary.setComputationStrategy(coalescedRequests > 0 ? "COALESCED" : "DIRECT");
            
            logger.debug("Returning result for user: {} - Total requests: {}, Coalesced: {}", 
                        userId, totalRequests, coalescedRequests);
            
            return summary;
        });
    }
    
    /**
     * Synchronous wrapper for backward compatibility
     */
    public TransactionSummary getTransactionSummarySync(Long userId) {
        try {
            return getTransactionSummary(userId).get();
        } catch (Exception e) {
            logger.error("Error getting transaction summary for user: {}", userId, e);
            throw new RuntimeException("Failed to get transaction summary", e);
        }
    }
    
    private TransactionSummary computeTransactionSummary(Long userId) {
        logger.info("Computing transaction summary for user: {} (EXPENSIVE OPERATION)", userId);
        
        long startTime = System.currentTimeMillis();
        
        // Simulate expensive database operation
        try {
            // This sleep simulates a slow database query or complex calculation
            Thread.sleep(2000); // 2 seconds delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Thread interrupted during expensive calculation", e);
            throw new RuntimeException("Computation interrupted", e);
        }
        
        // Multiple expensive database queries
        Long totalTransactions = transactionRepository.countTransactionsByUserId(userId);
        logger.debug("Total transactions count: {}", totalTransactions);
        
        BigDecimal totalAmount = transactionRepository.sumCompletedTransactionAmountsByUserId(userId);
        logger.debug("Total amount: {}", totalAmount);
        
        Long failedTransactions = transactionRepository.countFailedTransactionsByUserId(userId);
        logger.debug("Failed transactions count: {}", failedTransactions);
        
        // Calculate derived metrics
        Double errorRate = totalTransactions > 0 ? 
            (failedTransactions.doubleValue() / totalTransactions.doubleValue()) * 100 : 0.0;
        
        // Calculate actual response time
        long endTime = System.currentTimeMillis();
        Double avgResponseTime = (double) (endTime - startTime);
        
        TransactionSummary summary = new TransactionSummary(
            totalTransactions,
            totalAmount != null ? totalAmount : BigDecimal.ZERO,
            avgResponseTime,
            errorRate,
            0, // Will be set by the calling method
            "COMPUTED"
        );
        
        logger.info("Computed transaction summary for user: {} in {}ms - Total: {}, Amount: {}, Error Rate: {}%", 
                   userId, avgResponseTime, totalTransactions, totalAmount, errorRate);
        
        return summary;
    }
    
    /**
     * Get metrics about request coalescing for monitoring
     */
    public String getCoalescingMetrics() {
        StringBuilder metrics = new StringBuilder();
        metrics.append("Request Coalescing Metrics:\n");
        
        for (Long userId : requestCounts.keySet()) {
            int total = requestCounts.get(userId).get();
            int databaseHits = databaseComputations.getOrDefault(userId, new AtomicInteger(0)).get();
            int actualCoalesced = total - databaseHits; // Actual coalesced = total - database computations
            double efficiency = total > 0 ? (double) actualCoalesced / total * 100 : 0;
            
            metrics.append(String.format("User %d: %d total requests, %d coalesced (%.1f%% efficiency)\n", 
                                        userId, total, actualCoalesced, efficiency));
        }
        
        return metrics.toString();
    }
    
    /**
     * Reset metrics (useful for testing)
     */
    public void resetMetrics() {
        requestCounts.clear();
        coalescedCounts.clear();
        databaseComputations.clear();
        ongoingRequests.clear();
        logger.info("Request coalescing metrics reset");
    }
}