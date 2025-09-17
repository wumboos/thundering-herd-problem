import React, { useState, useEffect } from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { LoadTestResult } from '../types/Transaction';
import ApiService from '../services/ApiService';
import './LoadTestPanel.css';

interface LoadTestPanelProps {
  backendUrl: string;
}

const LoadTestPanel: React.FC<LoadTestPanelProps> = ({ backendUrl }) => {
  const [isRunning, setIsRunning] = useState(false);
  const [isBackendTestRunning, setIsBackendTestRunning] = useState(false);
  const [results, setResults] = useState<LoadTestResult[]>([]);
  const [backendTestResult, setBackendTestResult] = useState<any>(null);
  const [loadTesterHealthy, setLoadTesterHealthy] = useState<boolean | null>(null);
  const [requestCount, setRequestCount] = useState(100);
  const [userId, setUserId] = useState(1);
  const [useAsyncEndpoint, setUseAsyncEndpoint] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [itemsPerPage, setItemsPerPage] = useState(20);
  const [stats, setStats] = useState({
    avgResponseTime: 0,
    maxResponseTime: 0,
    minResponseTime: 0,
    successRate: 0,
    totalRequests: 0
  });

  // Check if this is the request coalescing backend
  const isRequestCoalescingBackend = backendUrl.includes('8082');

  // Check Load Tester Service health on component mount
  useEffect(() => {
    const checkLoadTesterHealth = async () => {
      try {
        const healthy = await ApiService.checkLoadTesterHealth();
        setLoadTesterHealthy(healthy);
      } catch (error) {
        setLoadTesterHealthy(false);
      }
    };
    checkLoadTesterHealth();
  }, []);

  // Debug effect to monitor results changes
  useEffect(() => {
    console.log('Results state changed:', {
      length: results.length,
      first: results[0],
      shouldShowResults: results.length > 0
    });
  }, [results]);

  const runLoadTest = async () => {
    setIsRunning(true);
    setResults([]);
    setBackendTestResult(null); // Clear backend test results when starting frontend test
    setCurrentPage(1); // Reset pagination when starting a new test
    setStats({
      avgResponseTime: 0,
      maxResponseTime: 0,
      minResponseTime: 0,
      successRate: 0,
      totalRequests: 0
    });
    
    try {
      // Set the backend URL for the test
      ApiService.setBackendUrl(backendUrl);
      
      // Only use async endpoint if this is the request coalescing backend AND async is enabled
      const shouldUseAsync = useAsyncEndpoint && isRequestCoalescingBackend;
      
      // Run the load test with async option if selected and supported
      const testResults = await ApiService.performLoadTest(userId, requestCount, shouldUseAsync);
      console.log('Load test results received:', testResults);
      console.log('Results array length:', testResults?.length);
      setResults(testResults);
      
      // Calculate statistics
      const successfulRequests = testResults.filter(r => r.success);
      const responseTimes = successfulRequests.map(r => r.responseTime).filter(rt => !isNaN(rt) && rt >= 0);
      
      const avgResponseTime = responseTimes.length > 0 ? 
        Math.round(responseTimes.reduce((a, b) => a + b, 0) / responseTimes.length) : 0;
      const maxResponseTime = responseTimes.length > 0 ? Math.max(...responseTimes) : 0;
      const minResponseTime = responseTimes.length > 0 ? Math.min(...responseTimes) : 0;
      const successRate = testResults.length > 0 ? 
        Math.round((successfulRequests.length / testResults.length) * 100) : 0;
      
      setStats({
        avgResponseTime,
        maxResponseTime,
        minResponseTime,
        successRate,
        totalRequests: testResults.length
      });

      console.log('Frontend load test completed:', {
        totalRequests: testResults.length,
        successfulRequests: successfulRequests.length,
        avgResponseTime,
        maxResponseTime,
        minResponseTime,
        successRate
      });

      // If using async endpoint, also fetch coalescing metrics
      if (shouldUseAsync && isRequestCoalescingBackend) {
        try {
          const summaryResponse = await ApiService.getTransactionSummaryAsync(userId);
          console.log('Coalescing metrics:', {
            coalescedRequests: summaryResponse.coalescedRequests,
            computationStrategy: summaryResponse.computationStrategy
          });
        } catch (error) {
          console.error('Failed to fetch coalescing metrics:', error);
        }
      }
    } catch (error) {
      console.error('Load test failed:', error);
      // Reset stats to default values on error
      setStats({
        avgResponseTime: 0,
        maxResponseTime: 0,
        minResponseTime: 0,
        successRate: 0,
        totalRequests: 0
      });
    } finally {
      setIsRunning(false);
    }
  };

  const runBackendLoadTest = async () => {
    setIsBackendTestRunning(true);
    setBackendTestResult(null); // Clear previous backend test results
    setResults([]); // Clear frontend test results when starting backend test
    setCurrentPage(1); // Reset pagination
    setStats({
      avgResponseTime: 0,
      maxResponseTime: 0,
      minResponseTime: 0,
      successRate: 0,
      totalRequests: 0
    });
    
    try {
      // Determine backend type from URL
      let backendType: string;
      if (backendUrl.includes('8080')) {
        backendType = 'no-cache';
      } else if (backendUrl.includes('8081')) {
        backendType = 'simple-cache';
      } else if (backendUrl.includes('8082')) {
        backendType = 'request-coalescing';
      } else {
        throw new Error('Unknown backend URL: ' + backendUrl);
      }

      console.log(`Running Load Tester Service test for ${backendType} backend`);
      
      // Use Load Tester Service to test the current backend
      const testResult = await ApiService.testBackendViaLoadTester(
        backendType, 
        Math.min(requestCount, 100), // Cap at 100 for safety
        30, // 30 second duration
        userId
      );
      
      setBackendTestResult(testResult);
      console.log('Load Tester Service test result:', testResult);
      
    } catch (error) {
      console.error('Load Tester Service test failed:', error);
      setBackendTestResult({
        error: error instanceof Error ? error.message : 'Load Tester Service test failed. Make sure the Load Tester Service is running on port 8090.',
        success: false
      });
    } finally {
      setIsBackendTestRunning(false);
    }
  };

  // Clear all results function
  const clearAllResults = () => {
    setResults([]);
    setBackendTestResult(null);
    setCurrentPage(1);
    setStats({
      avgResponseTime: 0,
      maxResponseTime: 0,
      minResponseTime: 0,
      successRate: 0,
      totalRequests: 0
    });
  };

  // Prepare chart data
  const chartData = results
    .filter(result => result && typeof result.responseTime === 'number')
    .map((result, index) => ({
      request: index + 1,
      responseTime: result.success ? Math.round(result.responseTime) : null,
      success: result.success ? 1 : 0
    }));

  // Pagination logic for detailed results
  const totalPages = Math.ceil(results.length / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const endIndex = startIndex + itemsPerPage;
  const paginatedResults = results.slice(startIndex, endIndex);

  const handlePageChange = (newPage: number) => {
    setCurrentPage(newPage);
  };

  const handleItemsPerPageChange = (newItemsPerPage: number) => {
    setItemsPerPage(newItemsPerPage);
    setCurrentPage(1); // Reset to first page when changing items per page
  };

  return (
    <div className="load-test-panel">
      <div className="load-test-header">
        <h3>Load Test Panel</h3>
        <p className="backend-url">Testing: {backendUrl}</p>
        {useAsyncEndpoint && isRequestCoalescingBackend && (
          <div className="async-endpoint-notice">
            <span className="async-badge">🚀 ASYNC MODE</span>
            <span>Testing request coalescing with non-blocking async endpoint</span>
          </div>
        )}
        {useAsyncEndpoint && !isRequestCoalescingBackend && (
          <div className="async-endpoint-warning">
            <span className="warning-badge">⚠️ WARNING</span>
            <span>Async endpoint only available on Request Coalescing backend (port 8082)</span>
          </div>
        )}
      </div>

      <div className="load-test-controls">
        <div className="control-group">
          <label htmlFor="userId">User ID:</label>
          <input
            id="userId"
            type="number"
            value={userId}
            onChange={(e) => setUserId(parseInt(e.target.value))}
            min="1"
            disabled={isRunning}
          />
        </div>
        
        <div className="control-group">
          <label htmlFor="requestCount">Number of Requests:</label>
          <input
            id="requestCount"
            type="number"
            value={requestCount}
            onChange={(e) => setRequestCount(parseInt(e.target.value))}
            min="1"
            max="1000"
            disabled={isRunning}
          />
        </div>

        {isRequestCoalescingBackend && (
          <div className="control-group">
            <label className="checkbox-label">
              <input
                type="checkbox"
                checked={useAsyncEndpoint}
                onChange={(e) => setUseAsyncEndpoint(e.target.checked)}
                disabled={isRunning}
              />
              <span>Use Async Endpoint (/async)</span>
              <small>Test true request coalescing with non-blocking async endpoint</small>
            </label>
          </div>
        )}

        {!isRequestCoalescingBackend && useAsyncEndpoint && (
          <div className="control-group">
            <div className="async-fallback-notice">
              <span className="info-badge">ℹ️ INFO</span>
              <span>Async endpoint not available on this backend. Using synchronous endpoint instead.</span>
              <button 
                type="button"
                onClick={() => setUseAsyncEndpoint(false)}
                className="reset-async-btn"
                disabled={isRunning}
              >
                Reset to Sync
              </button>
            </div>
          </div>
        )}
        
        <div className="frontend-test-note">
          <strong>Frontend Load Test:</strong> Tests multiple requests from the browser. 
          Note that browsers limit concurrent connections (typically 6-8 per domain), 
          which may not fully demonstrate request coalescing under heavy load.
        </div>
        
        <button 
          onClick={runLoadTest} 
          disabled={isRunning || isBackendTestRunning}
          className="run-test-btn"
        >
          {isRunning ? 'Running Test...' : 'Run Frontend Load Test'}
        </button>
        
        <div className="backend-test-section">
          <h4>Backend Load Test (Load Tester Service)</h4>
          <div className="load-tester-status">
            <span className={`status-indicator ${loadTesterHealthy ? 'healthy' : 'unhealthy'}`}>
              {loadTesterHealthy ? '🟢' : '🔴'}
            </span>
            <span>Load Tester Service: {loadTesterHealthy ? 'Healthy' : 'Unhealthy'}</span>
          </div>
          <p className="backend-test-description">
            Run comprehensive load test using the dedicated Load Tester Service microservice
          </p>
          {isRequestCoalescingBackend && (
            <div className="browser-limitation-warning">
              <strong>⚠️ Note:</strong> Browser-based frontend tests above may not demonstrate true request coalescing 
              due to browser connection limits (typically 6-8 concurrent connections per domain). 
              Use this backend load test or the command-line scripts for accurate coalescing validation.
            </div>
          )}
          <button 
            onClick={runBackendLoadTest} 
            disabled={isRunning || isBackendTestRunning || !loadTesterHealthy}
            className="run-test-btn backend-test-btn"
          >
            {isBackendTestRunning ? 'Running Backend Test...' : 'Run Backend Load Test'}
          </button>
        </div>
        
        {(results.length > 0 || backendTestResult) && (
          <button 
            onClick={clearAllResults}
            className="clear-results-btn"
            disabled={isRunning || isBackendTestRunning}
          >
            Clear All Results
          </button>
        )}
      </div>

      {results.length > 0 && (
        <div className="test-results">
          <div className="stats-grid">
            <div className="stat-card">
              <h4>Total Requests</h4>
              <p className="stat-value">{stats.totalRequests || 0}</p>
            </div>
            <div className="stat-card">
              <h4>Success Rate</h4>
              <p className="stat-value">{stats.successRate || 0}%</p>
            </div>
            <div className="stat-card">
              <h4>Avg Response Time</h4>
              <p className="stat-value">{stats.avgResponseTime || 0}ms</p>
            </div>
            <div className="stat-card">
              <h4>Min Response Time</h4>
              <p className="stat-value">{stats.minResponseTime || 0}ms</p>
            </div>
            <div className="stat-card">
              <h4>Max Response Time</h4>
              <p className="stat-value">{stats.maxResponseTime || 0}ms</p>
            </div>
          </div>

          <div className="chart-container">
            <h4>Response Time Over Requests</h4>
            <ResponsiveContainer width="100%" height={300}>
              <LineChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="request" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line 
                  type="monotone" 
                  dataKey="responseTime" 
                  stroke="#8884d8" 
                  strokeWidth={2}
                  dot={false}
                  connectNulls={false}
                />
              </LineChart>
            </ResponsiveContainer>
          </div>

          <div className="detailed-results">
            <div className="detailed-results-header">
              <h4>Detailed Results</h4>
              <div className="pagination-controls">
                <label htmlFor="itemsPerPage">Results per page:</label>
                <select
                  id="itemsPerPage"
                  value={itemsPerPage}
                  onChange={(e) => handleItemsPerPageChange(parseInt(e.target.value))}
                  className="items-per-page-select"
                >
                  <option value={10}>10</option>
                  <option value={20}>20</option>
                  <option value={50}>50</option>
                  <option value={100}>100</option>
                </select>
              </div>
            </div>
            
            <div className="pagination-info">
              <span>
                Showing {startIndex + 1} to {Math.min(endIndex, results.length)} of {results.length} results
                {totalPages > 1 && ` (Page ${currentPage} of ${totalPages})`}
              </span>
            </div>

            <div className="results-table">
              <div className="table-header">
                <span>Request #</span>
                <span>Status</span>
                <span>Response Time</span>
                <span>Timestamp</span>
              </div>
              {paginatedResults.map((result, index) => (
                <div key={startIndex + index} className={`table-row ${result.success ? 'success' : 'failure'}`}>
                  <span>{startIndex + index + 1}</span>
                  <span>{result.success ? 'Success' : 'Failed'}</span>
                  <span>{result.success ? `${result.responseTime}ms` : 'N/A'}</span>
                  <span>{new Date(result.timestamp).toLocaleTimeString()}</span>
                </div>
              ))}
            </div>

            {totalPages > 1 && (
              <div className="pagination">
                <button
                  onClick={() => handlePageChange(1)}
                  disabled={currentPage === 1}
                  className="pagination-btn"
                >
                  First
                </button>
                <button
                  onClick={() => handlePageChange(currentPage - 1)}
                  disabled={currentPage === 1}
                  className="pagination-btn"
                >
                  Previous
                </button>
                
                <div className="pagination-pages">
                  {Array.from({ length: Math.min(5, totalPages) }, (_, i) => {
                    let pageNum: number;
                    if (totalPages <= 5) {
                      pageNum = i + 1;
                    } else if (currentPage <= 3) {
                      pageNum = i + 1;
                    } else if (currentPage >= totalPages - 2) {
                      pageNum = totalPages - 4 + i;
                    } else {
                      pageNum = currentPage - 2 + i;
                    }
                    
                    return (
                      <button
                        key={pageNum}
                        onClick={() => handlePageChange(pageNum)}
                        className={`pagination-btn ${currentPage === pageNum ? 'active' : ''}`}
                      >
                        {pageNum}
                      </button>
                    );
                  })}
                </div>

                <button
                  onClick={() => handlePageChange(currentPage + 1)}
                  disabled={currentPage === totalPages}
                  className="pagination-btn"
                >
                  Next
                </button>
                <button
                  onClick={() => handlePageChange(totalPages)}
                  disabled={currentPage === totalPages}
                  className="pagination-btn"
                >
                  Last
                </button>
              </div>
            )}
          </div>
        </div>
      )}

      {backendTestResult && isRequestCoalescingBackend && (
        <div className="backend-test-results">
          <h4>Backend Load Test Results</h4>
          
          {backendTestResult.error ? (
            <div className="error-display">
              <h5>❌ Test Failed</h5>
              <p className="error-message">{backendTestResult.error}</p>
            </div>
          ) : (
            <>
          <div className="stats-grid">
            <div className="stat-card">
              <h5>Total Requests</h5>
              <p className="stat-value">{backendTestResult.totalRequests || 0}</p>
            </div>
            <div className="stat-card">
              <h5>Successful Requests</h5>
              <p className="stat-value">{backendTestResult.successfulRequests || 0}</p>
            </div>
            <div className="stat-card">
              <h5>Failed Requests</h5>
              <p className="stat-value">{backendTestResult.failedRequests || 0}</p>
            </div>
            <div className="stat-card">
              <h5>Database Hits</h5>
              <p className="stat-value">{backendTestResult.databaseHits || 0}</p>
            </div>
            <div className="stat-card">
              <h5>Coalesced Requests</h5>
              <p className="stat-value">{backendTestResult.coalescedRequests || 0}</p>
            </div>
            <div className="stat-card">
              <h5>Coalescing Efficiency</h5>
              <p className="stat-value efficiency-percentage">
                {backendTestResult.coalescingEfficiency != null ? backendTestResult.coalescingEfficiency.toFixed(1) : '0'}%
              </p>
            </div>
          </div>

          <div className="efficiency-explanation">
            <h5>Request Coalescing Analysis</h5>
            <p>
              <strong>Coalescing Efficiency:</strong> {backendTestResult.coalescingEfficiency != null ? backendTestResult.coalescingEfficiency.toFixed(1) : '0'}% 
              ({backendTestResult.coalescedRequests || 0} requests coalesced out of {backendTestResult.totalRequests || 0} total requests)
            </p>
            <p>
              <strong>Database Load Reduction:</strong> Only {backendTestResult.databaseHits || 0} database queries 
              executed for {backendTestResult.totalRequests || 0} concurrent requests
            </p>
            {(backendTestResult.coalescingEfficiency || 0) > 50 ? (
              <div className="efficiency-status success">
                ✅ <strong>Request coalescing is working effectively!</strong> 
                Multiple concurrent requests are being coalesced into single database operations.
              </div>
            ) : (
              <div className="efficiency-status warning">
                ⚠️ <strong>Low coalescing efficiency.</strong> 
                Check if requests are truly concurrent or if coalescing logic needs adjustment.
              </div>
            )}
          </div>

          <div className="backend-timings">
            <h5>Performance Metrics</h5>
            <div className="timing-stats">
              <div className="timing-item">
                <span className="timing-label">Average Response Time:</span>
                <span className="timing-value">{backendTestResult.averageResponseTime != null ? backendTestResult.averageResponseTime.toFixed(2) : '0'}ms</span>
              </div>
              <div className="timing-item">
                <span className="timing-label">Min Response Time:</span>
                <span className="timing-value">{backendTestResult.minResponseTime != null ? backendTestResult.minResponseTime.toFixed(2) : '0'}ms</span>
              </div>
              <div className="timing-item">
                <span className="timing-label">Max Response Time:</span>
                <span className="timing-value">{backendTestResult.maxResponseTime != null ? backendTestResult.maxResponseTime.toFixed(2) : '0'}ms</span>
              </div>
              <div className="timing-item">
                <span className="timing-label">Test Duration:</span>
                <span className="timing-value">{backendTestResult.testDurationMs != null ? backendTestResult.testDurationMs.toFixed(2) : '0'}ms</span>
              </div>
            </div>
          </div>
            </>
          )}
        </div>
      )}
    </div>
  );
};

export default LoadTestPanel;
