export interface Transaction {
  id: number;
  userId: number;
  amount: number;
  type: 'DEPOSIT' | 'WITHDRAWAL' | 'TRANSFER';
  description: string;
  timestamp: string;
  status: 'PENDING' | 'COMPLETED' | 'FAILED';
}

export interface TransactionSummary {
  totalTransactions: number;
  totalAmount: number;
  avgResponseTime: number;
  errorRate: number;
  coalescedRequests?: number; // For request coalescing backend
  computationStrategy?: string; // How the result was computed
}

export interface LoadTestResult {
  timestamp: string;
  responseTime: number;
  success: boolean;
  errorMessage?: string;
}
