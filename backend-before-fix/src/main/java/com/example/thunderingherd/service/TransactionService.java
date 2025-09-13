package com.example.thunderingherd.service;

import com.example.thunderingherd.dto.TransactionSummary;
import com.example.thunderingherd.entity.Transaction;
import com.example.thunderingherd.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class TransactionService {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);
    
    @Autowired
    private TransactionRepository transactionRepository;
    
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
     * This method demonstrates the thundering herd problem.
     * Multiple concurrent requests will all hit the database simultaneously
     * to calculate the same expensive transaction summary.
     */
    public TransactionSummary getTransactionSummary(Long userId) {
        logger.info("Computing transaction summary for user: {} (NO CACHE - THUNDERING HERD!)", userId);
        
        // Simulate expensive database operation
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
        Double avgResponseTime = 150.0 + (Math.random() * 100); // Random between 150-250ms
        
        TransactionSummary summary = new TransactionSummary(
            totalTransactions,
            totalAmount != null ? totalAmount : BigDecimal.ZERO,
            avgResponseTime,
            errorRate
        );
        
        logger.info("Computed transaction summary for user: {} - Total: {}, Amount: {}, Error Rate: {}%", 
                   userId, totalTransactions, totalAmount, errorRate);
        
        return summary;
    }
}
