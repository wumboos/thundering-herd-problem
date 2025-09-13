package com.example.thunderingherdcoalescing.dto;

import java.math.BigDecimal;

public class TransactionSummary {
    private Long totalTransactions;
    private BigDecimal totalAmount;
    private Double avgResponseTime;
    private Double errorRate;
    private Integer coalescedRequests; // Number of requests that were coalesced
    private String computationStrategy; // How this result was computed
    
    public TransactionSummary() {}
    
    public TransactionSummary(Long totalTransactions, BigDecimal totalAmount, Double avgResponseTime, Double errorRate) {
        this.totalTransactions = totalTransactions;
        this.totalAmount = totalAmount;
        this.avgResponseTime = avgResponseTime;
        this.errorRate = errorRate;
        this.coalescedRequests = 0;
        this.computationStrategy = "DIRECT";
    }
    
    public TransactionSummary(Long totalTransactions, BigDecimal totalAmount, Double avgResponseTime, 
                             Double errorRate, Integer coalescedRequests, String computationStrategy) {
        this.totalTransactions = totalTransactions;
        this.totalAmount = totalAmount;
        this.avgResponseTime = avgResponseTime;
        this.errorRate = errorRate;
        this.coalescedRequests = coalescedRequests;
        this.computationStrategy = computationStrategy;
    }
    
    // Getters and Setters
    public Long getTotalTransactions() {
        return totalTransactions;
    }
    
    public void setTotalTransactions(Long totalTransactions) {
        this.totalTransactions = totalTransactions;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public Double getAvgResponseTime() {
        return avgResponseTime;
    }
    
    public void setAvgResponseTime(Double avgResponseTime) {
        this.avgResponseTime = avgResponseTime;
    }
    
    public Double getErrorRate() {
        return errorRate;
    }
    
    public void setErrorRate(Double errorRate) {
        this.errorRate = errorRate;
    }
    
    public Integer getCoalescedRequests() {
        return coalescedRequests;
    }
    
    public void setCoalescedRequests(Integer coalescedRequests) {
        this.coalescedRequests = coalescedRequests;
    }
    
    public String getComputationStrategy() {
        return computationStrategy;
    }
    
    public void setComputationStrategy(String computationStrategy) {
        this.computationStrategy = computationStrategy;
    }
}