package com.demo.loadtester.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class LoadTestResult {
    
    private String testId;
    private String testName;
    private String targetUrl;
    private String httpMethod;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long durationMs;
    
    // Test Configuration
    private int concurrentUsers;
    private int durationSeconds;
    private int timeoutSeconds;
    private int rateLimitPerSecond;
    
    // Results Summary
    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;
    private double successRate;
    private double requestsPerSecond;
    
    // Response Time Statistics
    private double averageResponseTime;
    private double minResponseTime;
    private double maxResponseTime;
    private double p50ResponseTime;
    private double p95ResponseTime;
    private double p99ResponseTime;
    
    // Error Analysis
    private Map<String, Long> errorCounts;
    private List<String> errorMessages;
    
    // Performance Metrics
    private double throughput;
    private long bytesTransferred;
    private String status; // RUNNING, COMPLETED, FAILED, CANCELLED
    
    // Detailed Results
    private List<ResponseTimeData> responseTimeHistory;

    // Constructors
    public LoadTestResult() {}

    public LoadTestResult(String testId, String testName, String targetUrl) {
        this.testId = testId;
        this.testName = testName;
        this.targetUrl = targetUrl;
        this.status = "RUNNING";
        this.startTime = LocalDateTime.now();
    }

    // Getters and Setters
    public String getTestId() {
        return testId;
    }

    public void setTestId(String testId) {
        this.testId = testId;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }

    public int getConcurrentUsers() {
        return concurrentUsers;
    }

    public void setConcurrentUsers(int concurrentUsers) {
        this.concurrentUsers = concurrentUsers;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public int getRateLimitPerSecond() {
        return rateLimitPerSecond;
    }

    public void setRateLimitPerSecond(int rateLimitPerSecond) {
        this.rateLimitPerSecond = rateLimitPerSecond;
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(long totalRequests) {
        this.totalRequests = totalRequests;
    }

    public long getSuccessfulRequests() {
        return successfulRequests;
    }

    public void setSuccessfulRequests(long successfulRequests) {
        this.successfulRequests = successfulRequests;
    }

    public long getFailedRequests() {
        return failedRequests;
    }

    public void setFailedRequests(long failedRequests) {
        this.failedRequests = failedRequests;
    }

    public double getSuccessRate() {
        return successRate;
    }

    public void setSuccessRate(double successRate) {
        this.successRate = successRate;
    }

    public double getRequestsPerSecond() {
        return requestsPerSecond;
    }

    public void setRequestsPerSecond(double requestsPerSecond) {
        this.requestsPerSecond = requestsPerSecond;
    }

    public double getAverageResponseTime() {
        return averageResponseTime;
    }

    public void setAverageResponseTime(double averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }

    public double getMinResponseTime() {
        return minResponseTime;
    }

    public void setMinResponseTime(double minResponseTime) {
        this.minResponseTime = minResponseTime;
    }

    public double getMaxResponseTime() {
        return maxResponseTime;
    }

    public void setMaxResponseTime(double maxResponseTime) {
        this.maxResponseTime = maxResponseTime;
    }

    public double getP50ResponseTime() {
        return p50ResponseTime;
    }

    public void setP50ResponseTime(double p50ResponseTime) {
        this.p50ResponseTime = p50ResponseTime;
    }

    public double getP95ResponseTime() {
        return p95ResponseTime;
    }

    public void setP95ResponseTime(double p95ResponseTime) {
        this.p95ResponseTime = p95ResponseTime;
    }

    public double getP99ResponseTime() {
        return p99ResponseTime;
    }

    public void setP99ResponseTime(double p99ResponseTime) {
        this.p99ResponseTime = p99ResponseTime;
    }

    public Map<String, Long> getErrorCounts() {
        return errorCounts;
    }

    public void setErrorCounts(Map<String, Long> errorCounts) {
        this.errorCounts = errorCounts;
    }

    public List<String> getErrorMessages() {
        return errorMessages;
    }

    public void setErrorMessages(List<String> errorMessages) {
        this.errorMessages = errorMessages;
    }

    public double getThroughput() {
        return throughput;
    }

    public void setThroughput(double throughput) {
        this.throughput = throughput;
    }

    public long getBytesTransferred() {
        return bytesTransferred;
    }

    public void setBytesTransferred(long bytesTransferred) {
        this.bytesTransferred = bytesTransferred;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ResponseTimeData> getResponseTimeHistory() {
        return responseTimeHistory;
    }

    public void setResponseTimeHistory(List<ResponseTimeData> responseTimeHistory) {
        this.responseTimeHistory = responseTimeHistory;
    }

    // Inner class for response time data points
    public static class ResponseTimeData {
        private LocalDateTime timestamp;
        private double responseTime;
        private boolean success;
        private int statusCode;
        private String errorMessage;

        public ResponseTimeData() {}

        public ResponseTimeData(LocalDateTime timestamp, double responseTime, boolean success, int statusCode) {
            this.timestamp = timestamp;
            this.responseTime = responseTime;
            this.success = success;
            this.statusCode = statusCode;
        }

        // Getters and Setters
        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        public double getResponseTime() {
            return responseTime;
        }

        public void setResponseTime(double responseTime) {
            this.responseTime = responseTime;
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public void setStatusCode(int statusCode) {
            this.statusCode = statusCode;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}