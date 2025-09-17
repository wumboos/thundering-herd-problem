package com.demo.loadtester.dto;

import jakarta.validation.constraints.*;
import java.util.Map;

public class LoadTestRequest {
    
    @NotBlank(message = "Target URL is required")
    private String targetUrl;
    
    @NotBlank(message = "HTTP method is required")
    @Pattern(regexp = "GET|POST|PUT|DELETE|PATCH", message = "HTTP method must be GET, POST, PUT, DELETE, or PATCH")
    private String httpMethod;
    
    @Min(value = 1, message = "Concurrent users must be at least 1")
    @Max(value = 1000, message = "Concurrent users cannot exceed 1000")
    private Integer concurrentUsers;
    
    @Min(value = 1, message = "Duration must be at least 1 second")
    @Max(value = 300, message = "Duration cannot exceed 300 seconds")
    private Integer durationSeconds;
    
    @Min(value = 1, message = "Timeout must be at least 1 second")
    @Max(value = 60, message = "Timeout cannot exceed 60 seconds")
    private Integer timeoutSeconds;
    
    @Min(value = 1, message = "Rate limit must be at least 1 request per second")
    @Max(value = 1000, message = "Rate limit cannot exceed 1000 requests per second")
    private Integer rateLimitPerSecond;
    
    private Map<String, String> headers;
    
    private String requestBody;
    
    private String testName;
    
    private String description;

    // Constructors
    public LoadTestRequest() {}

    public LoadTestRequest(String targetUrl, String httpMethod, Integer concurrentUsers, 
                          Integer durationSeconds, Integer timeoutSeconds, Integer rateLimitPerSecond) {
        this.targetUrl = targetUrl;
        this.httpMethod = httpMethod;
        this.concurrentUsers = concurrentUsers;
        this.durationSeconds = durationSeconds;
        this.timeoutSeconds = timeoutSeconds;
        this.rateLimitPerSecond = rateLimitPerSecond;
    }

    // Getters and Setters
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

    public Integer getConcurrentUsers() {
        return concurrentUsers;
    }

    public void setConcurrentUsers(Integer concurrentUsers) {
        this.concurrentUsers = concurrentUsers;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Integer getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(Integer timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public Integer getRateLimitPerSecond() {
        return rateLimitPerSecond;
    }

    public void setRateLimitPerSecond(Integer rateLimitPerSecond) {
        this.rateLimitPerSecond = rateLimitPerSecond;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public String getRequestBody() {
        return requestBody;
    }

    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "LoadTestRequest{" +
                "targetUrl='" + targetUrl + '\'' +
                ", httpMethod='" + httpMethod + '\'' +
                ", concurrentUsers=" + concurrentUsers +
                ", durationSeconds=" + durationSeconds +
                ", timeoutSeconds=" + timeoutSeconds +
                ", rateLimitPerSecond=" + rateLimitPerSecond +
                ", testName='" + testName + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}