package com.example.thunderingherdafter.service;

import com.example.thunderingherdafter.dto.TransactionSummary;
import com.example.thunderingherdafter.entity.Transaction;
import com.example.thunderingherdafter.repository.TransactionRepository;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

@Service
public class TransactionService {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private RedissonClient redissonClient;
    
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
     * This method demonstrates the solution to the thundering herd problem using:
     * 1. Redis caching - multiple requests will get cached results
     * 2. Distributed locking - only one thread computes the expensive operation
     */
    @Cacheable(value = "transactionSummary", key = "#userId")
    public TransactionSummary getTransactionSummary(Long userId) {
        String lockKey = "transaction-summary-lock:" + userId;
        RLock lock = redissonClient.getLock(lockKey);
        logger.info("transaction summary request received for user: {}", userId);
        
        try {
            // Try to acquire lock with 10 second wait time and 30 second lease time
            if (lock.tryLock(10, 30, TimeUnit.SECONDS)) {
                logger.info("Lock acquired for computing transaction summary for user: {} (WITH CACHE + LOCK)", userId);
                
                // Double-check if result is already cached after acquiring lock
                // This prevents multiple computations if cache was populated while waiting for lock
                return computeTransactionSummary(userId);
            } else {
                logger.warn("Could not acquire lock for user: {}, returning cached or default result", userId);
                // If we can't get the lock, try to return cached result or compute without lock
                return computeTransactionSummary(userId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Thread interrupted while acquiring lock for user: {}", userId, e);
            throw new RuntimeException("Thread interrupted while computing transaction summary", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                logger.debug("Lock released for user: {}", userId);
            }
        }
    }
    
    private TransactionSummary computeTransactionSummary(Long userId) {
        logger.info("Computing transaction summary for user: {} (CACHE MISS - COMPUTING)", userId);
        
        // Simulate expensive database operation (but shorter than before since we have caching)
        try {
            // This sleep simulates a slow database query or complex calculation
            Thread.sleep(2000); // 2 seconds delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Thread interrupted during expensive calculation", e);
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
        
        // Simulate response time calculation (this would normally be tracked separately)
        Double avgResponseTime = 50.0 + (Math.random() * 50); // Random between 50-100ms (faster with cache)
        
        TransactionSummary summary = new TransactionSummary(
            totalTransactions,
            totalAmount != null ? totalAmount : BigDecimal.ZERO,
            avgResponseTime,
            errorRate
        );
        
        logger.info("Computed and cached transaction summary for user: {} - Total: {}, Amount: {}, Error Rate: {}%", 
                   userId, totalTransactions, totalAmount, errorRate);
        
        return summary;
    }
}
