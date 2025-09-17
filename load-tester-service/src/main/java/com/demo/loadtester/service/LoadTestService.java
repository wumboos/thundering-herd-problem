package com.demo.loadtester.service;

import com.demo.loadtester.dto.LoadTestRequest;
import com.demo.loadtester.dto.LoadTestResult;
import com.demo.loadtester.config.LoadTesterProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class LoadTestService {

    private final WebClient webClient;
    private final LoadTesterProperties properties;
    private final ThreadPoolTaskExecutor executor;
    private final Map<String, LoadTestResult> activeTests = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<Void>> testFutures = new ConcurrentHashMap<>();

    @Autowired
    public LoadTestService(WebClient webClient, LoadTesterProperties properties, ThreadPoolTaskExecutor executor) {
        this.webClient = webClient;
        this.properties = properties;
        this.executor = executor;
    }

    @Async
    public CompletableFuture<LoadTestResult> executeLoadTest(LoadTestRequest request) {
        String testId = UUID.randomUUID().toString();
        
        // Apply defaults if not provided
        applyDefaults(request);
        
        // Create initial result
        LoadTestResult result = new LoadTestResult(testId, request.getTestName(), request.getTargetUrl());
        result.setHttpMethod(request.getHttpMethod());
        result.setConcurrentUsers(request.getConcurrentUsers());
        result.setDurationSeconds(request.getDurationSeconds());
        result.setTimeoutSeconds(request.getTimeoutSeconds());
        result.setRateLimitPerSecond(request.getRateLimitPerSecond());
        
        activeTests.put(testId, result);
        
        CompletableFuture<LoadTestResult> future = CompletableFuture.supplyAsync(() -> {
            try {
                return runLoadTest(request, result);
            } catch (Exception e) {
                result.setStatus("FAILED");
                result.setErrorMessages(Arrays.asList("Load test failed: " + e.getMessage()));
                result.setEndTime(LocalDateTime.now());
                return result;
            } finally {
                activeTests.remove(testId);
                testFutures.remove(testId);
            }
        }, executor);
        
        testFutures.put(testId, future.thenApply(r -> null));
        return future;
    }

    private LoadTestResult runLoadTest(LoadTestRequest request, LoadTestResult result) {
        long startTime = System.currentTimeMillis();
        result.setStartTime(LocalDateTime.now());
        
        // Metrics tracking
        AtomicLong totalRequests = new AtomicLong(0);
        AtomicLong successfulRequests = new AtomicLong(0);
        AtomicLong failedRequests = new AtomicLong(0);
        List<Double> responseTimes = Collections.synchronizedList(new ArrayList<>());
        Map<String, AtomicLong> errorCounts = new ConcurrentHashMap<>();
        List<String> errorMessages = Collections.synchronizedList(new ArrayList<>());
        List<LoadTestResult.ResponseTimeData> responseTimeHistory = Collections.synchronizedList(new ArrayList<>());
        
        // Rate limiting
        Semaphore rateLimiter = new Semaphore(request.getRateLimitPerSecond());
        ScheduledExecutorService rateLimitRefresh = Executors.newScheduledThreadPool(1);
        rateLimitRefresh.scheduleAtFixedRate(() -> {
            rateLimiter.release(Math.min(request.getRateLimitPerSecond(), 
                request.getRateLimitPerSecond() - rateLimiter.availablePermits()));
        }, 1, 1, TimeUnit.SECONDS);
        
        try {
            // Create flux of requests
            Flux<Integer> requestFlux = Flux.fromStream(
                IntStream.range(0, request.getConcurrentUsers()).boxed()
            ).repeat()
            .take(Duration.ofSeconds(request.getDurationSeconds()))
            .parallel(request.getConcurrentUsers())
            .runOn(Schedulers.boundedElastic())
            .sequential();
            
            // Execute requests
            requestFlux.flatMap(i -> {
                return Mono.fromCallable(() -> {
                    try {
                        rateLimiter.acquire();
                        return executeRequest(request, totalRequests, successfulRequests, failedRequests, 
                                            responseTimes, errorCounts, errorMessages, responseTimeHistory);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                });
            }).blockLast(Duration.ofSeconds(request.getDurationSeconds() + 10));
            
        } finally {
            rateLimitRefresh.shutdown();
        }
        
        // Calculate final metrics
        long endTime = System.currentTimeMillis();
        result.setEndTime(LocalDateTime.now());
        result.setDurationMs(endTime - startTime);
        
        result.setTotalRequests(totalRequests.get());
        result.setSuccessfulRequests(successfulRequests.get());
        result.setFailedRequests(failedRequests.get());
        result.setSuccessRate(totalRequests.get() > 0 ? 
            (double) successfulRequests.get() / totalRequests.get() * 100 : 0);
        result.setRequestsPerSecond(totalRequests.get() > 0 ? 
            (double) totalRequests.get() / (result.getDurationMs() / 1000.0) : 0);
        
        if (!responseTimes.isEmpty()) {
            Collections.sort(responseTimes);
            result.setAverageResponseTime(responseTimes.stream().mapToDouble(Double::doubleValue).average().orElse(0));
            result.setMinResponseTime(responseTimes.get(0));
            result.setMaxResponseTime(responseTimes.get(responseTimes.size() - 1));
            result.setP50ResponseTime(getPercentile(responseTimes, 50));
            result.setP95ResponseTime(getPercentile(responseTimes, 95));
            result.setP99ResponseTime(getPercentile(responseTimes, 99));
        }
        
        result.setErrorCounts(errorCounts.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().get())));
        result.setErrorMessages(errorMessages.stream().distinct().collect(Collectors.toList()));
        result.setResponseTimeHistory(responseTimeHistory);
        result.setThroughput(result.getRequestsPerSecond());
        result.setStatus("COMPLETED");
        
        return result;
    }

    private Void executeRequest(LoadTestRequest request, AtomicLong totalRequests, AtomicLong successfulRequests,
                               AtomicLong failedRequests, List<Double> responseTimes, 
                               Map<String, AtomicLong> errorCounts, List<String> errorMessages,
                               List<LoadTestResult.ResponseTimeData> responseTimeHistory) {
        
        long requestStart = System.currentTimeMillis();
        totalRequests.incrementAndGet();
        
        try {
            WebClient.RequestHeadersSpec<?> requestSpec = webClient
                .method(org.springframework.http.HttpMethod.valueOf(request.getHttpMethod()))
                .uri(request.getTargetUrl());
            
            // Add headers if provided
            if (request.getHeaders() != null) {
                requestSpec = requestSpec.headers(headers -> {
                    request.getHeaders().forEach(headers::add);
                });
            }
            
            // Add body if provided
            if (request.getRequestBody() != null && !request.getRequestBody().trim().isEmpty()) {
                requestSpec = ((WebClient.RequestBodySpec) requestSpec).bodyValue(request.getRequestBody());
            }
            
            String response = requestSpec
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(request.getTimeoutSeconds()))
                .block();
            
            long responseTime = System.currentTimeMillis() - requestStart;
            successfulRequests.incrementAndGet();
            responseTimes.add((double) responseTime);
            
            responseTimeHistory.add(new LoadTestResult.ResponseTimeData(
                LocalDateTime.now(), responseTime, true, 200));
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - requestStart;
            failedRequests.incrementAndGet();
            
            String errorKey = e.getClass().getSimpleName();
            errorCounts.computeIfAbsent(errorKey, k -> new AtomicLong(0)).incrementAndGet();
            errorMessages.add(e.getMessage());
            
            responseTimeHistory.add(new LoadTestResult.ResponseTimeData(
                LocalDateTime.now(), responseTime, false, 0));
        }
        
        return null;
    }

    private double getPercentile(List<Double> sortedList, int percentile) {
        if (sortedList.isEmpty()) return 0;
        int index = (int) Math.ceil(percentile / 100.0 * sortedList.size()) - 1;
        return sortedList.get(Math.max(0, Math.min(index, sortedList.size() - 1)));
    }

    private void applyDefaults(LoadTestRequest request) {
        if (request.getConcurrentUsers() == null) {
            request.setConcurrentUsers(properties.getDefault().getConcurrentUsers());
        }
        if (request.getDurationSeconds() == null) {
            request.setDurationSeconds(properties.getDefault().getDurationSeconds());
        }
        if (request.getTimeoutSeconds() == null) {
            request.setTimeoutSeconds(properties.getDefault().getTimeoutSeconds());
        }
        if (request.getRateLimitPerSecond() == null) {
            request.setRateLimitPerSecond(properties.getDefault().getRateLimitPerSecond());
        }
        if (request.getTestName() == null || request.getTestName().trim().isEmpty()) {
            request.setTestName("Load Test - " + LocalDateTime.now());
        }
    }

    public LoadTestResult getTestResult(String testId) {
        return activeTests.get(testId);
    }

    public List<LoadTestResult> getActiveTests() {
        return new ArrayList<>(activeTests.values());
    }

    public boolean cancelTest(String testId) {
        CompletableFuture<Void> future = testFutures.get(testId);
        if (future != null) {
            boolean cancelled = future.cancel(true);
            if (cancelled) {
                LoadTestResult result = activeTests.get(testId);
                if (result != null) {
                    result.setStatus("CANCELLED");
                    result.setEndTime(LocalDateTime.now());
                }
                activeTests.remove(testId);
                testFutures.remove(testId);
            }
            return cancelled;
        }
        return false;
    }
}