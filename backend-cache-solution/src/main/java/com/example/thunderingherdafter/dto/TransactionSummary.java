package com.example.thunderingherdafter.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class TransactionSummary implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Long totalTransactions;
    private BigDecimal totalAmount;
    private Double avgResponseTime;
    private Double errorRate;
    
    public TransactionSummary() {}
    
    public TransactionSummary(Long totalTransactions, BigDecimal totalAmount, Double avgResponseTime, Double errorRate) {
        this.totalTransactions = totalTransactions;
        this.totalAmount = totalAmount;
        this.avgResponseTime = avgResponseTime;
        this.errorRate = errorRate;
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
}
