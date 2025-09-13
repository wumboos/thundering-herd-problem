package com.example.thunderingherdafter.controller;

import com.example.thunderingherdafter.dto.TransactionSummary;
import com.example.thunderingherdafter.entity.Transaction;
import com.example.thunderingherdafter.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class TransactionController {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);
    
    @Autowired
    private TransactionService transactionService;
    
    @GetMapping("/users/{userId}/transactions")
    public ResponseEntity<Page<Transaction>> getUserTransactions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Request for user transactions: userId={}, page={}, size={}", userId, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Transaction> transactions = transactionService.getUserTransactions(userId, pageable);
        
        return ResponseEntity.ok(transactions);
    }
    
    @GetMapping("/users/{userId}/transaction-summary")
    public ResponseEntity<TransactionSummary> getTransactionSummary(@PathVariable Long userId) {
        logger.info("Request for transaction summary: userId={}", userId);
        
        long startTime = System.currentTimeMillis();
        TransactionSummary summary = transactionService.getTransactionSummary(userId);
        long endTime = System.currentTimeMillis();
        
        logger.info("Transaction summary served in {}ms for user: {} (WITH CACHE)", (endTime - startTime), userId);
        
        return ResponseEntity.ok(summary);
    }
    
    @PostMapping("/transactions")
    public ResponseEntity<Transaction> createTransaction(@RequestBody Transaction transaction) {
        logger.info("Creating new transaction: {}", transaction.getDescription());
        
        Transaction savedTransaction = transactionService.createTransaction(transaction);
        
        return ResponseEntity.ok(savedTransaction);
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Backend (After Fix) is running on port 8081 with Redis caching");
    }
}
