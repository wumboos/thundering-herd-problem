import axios from 'axios';
import { Transaction, TransactionSummary, LoadTestResult } from '../types/Transaction';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

class ApiService {
  private axiosInstance;

  constructor() {
    this.axiosInstance = axios.create({
      baseURL: API_BASE_URL,
      timeout: 30000,
      headers: {
        'Content-Type': 'application/json',
      },
    });
  }

  // Set the backend URL (before-fix or after-fix)
  setBackendUrl(url: string) {
    this.axiosInstance.defaults.baseURL = url;
  }

  // Get user transactions
  async getUserTransactions(userId: number, page: number = 0, size: number = 20): Promise<Transaction[]> {
    const response = await this.axiosInstance.get(`/users/${userId}/transactions`, {
      params: { page, size }
    });
    return response.data;
  }

  // Get transaction summary for a user
  async getTransactionSummary(userId: number): Promise<TransactionSummary> {
    const response = await this.axiosInstance.get(`/users/${userId}/transaction-summary`);
    return response.data;
  }

  // Get transaction summary for a user (async endpoint for request coalescing)
  async getTransactionSummaryAsync(userId: number): Promise<TransactionSummary> {
    try {
      const response = await this.axiosInstance.get(`/users/${userId}/transaction-summary/async`);
      return response.data;
    } catch (error: any) {
      if (error.response?.status === 404) {
        throw new Error('Async endpoint not available on this backend. Only Request Coalescing backend (port 8082) supports async endpoints.');
      }
      throw error;
    }
  }

  // Create a new transaction
  async createTransaction(transaction: Omit<Transaction, 'id' | 'timestamp' | 'status'>): Promise<Transaction> {
    const response = await this.axiosInstance.post('/transactions', transaction);
    return response.data;
  }

  // Load test endpoint - simulate multiple concurrent requests
  async performLoadTest(userId: number, requests: number = 100, useAsyncEndpoint: boolean = false): Promise<LoadTestResult[]> {
    const results: LoadTestResult[] = [];
    const promises: Promise<void>[] = [];
    
    for (let i = 0; i < requests; i++) {
      const promise = this.makeLoadTestRequest(userId, useAsyncEndpoint)
        .then(result => { results.push(result); })
        .catch(error => { results.push({
          timestamp: new Date().toISOString(),
          responseTime: 0,
          success: false,
          errorMessage: error.message
        }); });
      promises.push(promise);
    }

    // Wait for all requests to complete
    await Promise.all(promises);
    
    return results.sort((a, b) => new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime());
  }

  private async makeLoadTestRequest(userId: number, useAsyncEndpoint: boolean = false): Promise<LoadTestResult> {
    const startTime = Date.now();
    try {
      if (useAsyncEndpoint) {
        await this.getTransactionSummaryAsync(userId);
      } else {
        await this.getTransactionSummary(userId);
      }
      const endTime = Date.now();
      return {
        timestamp: new Date().toISOString(),
        responseTime: endTime - startTime,
        success: true
      };
    } catch (error) {
      const endTime = Date.now();
      const errorMessage = error instanceof Error ? error.message : 'Unknown error';
      return {
        timestamp: new Date().toISOString(),
        responseTime: endTime - startTime,
        success: false,
        errorMessage: errorMessage
      };
    }
  }

  // Backend load test - calls the server's load test API for true concurrency
  async performBackendLoadTest(userId: number, concurrentRequests: number = 20): Promise<any> {
    const response = await this.axiosInstance.post(`/load-test/${userId}`, null, {
      params: { concurrentRequests },
      timeout: 60000 // 60 second timeout
    });
    return response.data;
  }

  // Reset metrics on the backend
  async resetMetrics(): Promise<boolean> {
    try {
      await this.axiosInstance.post('/metrics/reset');
      return true;
    } catch {
      return false;
    }
  }

  // Get coalescing metrics from the backend
  async getCoalescingMetrics(): Promise<string> {
    const response = await this.axiosInstance.get('/metrics/coalescing');
    return response.data;
  }

  // Health check
  async healthCheck(): Promise<boolean> {
    try {
      await this.axiosInstance.get('/health');
      return true;
    } catch {
      return false;
    }
  }
}

export default new ApiService();
