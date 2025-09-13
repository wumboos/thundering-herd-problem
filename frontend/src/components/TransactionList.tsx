import React, { useState, useEffect } from 'react';
import { Transaction } from '../types/Transaction';
import ApiService from '../services/ApiService';
import './TransactionList.css';

interface TransactionListProps {
  userId: number;
}

const TransactionList: React.FC<TransactionListProps> = ({ userId }) => {
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [page, setPage] = useState(0);

  const loadTransactions = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await ApiService.getUserTransactions(userId, page);
      console.log('API Response:', data); // Debug log
      // Ensure data is an array
      if (Array.isArray(data)) {
        setTransactions(data);
      } else if (data && typeof data === 'object' && 'content' in data && Array.isArray((data as any).content)) {
        // Handle paginated response
        setTransactions((data as any).content);
      } else {
        console.error('Unexpected response format:', data);
        setTransactions([]);
        setError('Invalid response format from server');
      }
    } catch (err) {
      console.error('API Error:', err);
      setError(err instanceof Error ? err.message : 'Failed to load transactions');
      setTransactions([]); // Ensure transactions is always an array
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadTransactions();
  }, [userId, page]);

  const formatAmount = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount);
  };

  const formatDate = (timestamp: string) => {
    return new Date(timestamp).toLocaleString();
  };

  const getTransactionTypeColor = (type: string) => {
    switch (type) {
      case 'DEPOSIT': return 'green';
      case 'WITHDRAWAL': return 'red';
      case 'TRANSFER': return 'blue';
      default: return 'gray';
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'COMPLETED': return 'green';
      case 'PENDING': return 'orange';
      case 'FAILED': return 'red';
      default: return 'gray';
    }
  };

  if (loading) {
    return <div className="loading">Loading transactions...</div>;
  }

  if (error) {
    return (
      <div className="error">
        <p>Error: {error}</p>
        <button onClick={loadTransactions}>Retry</button>
      </div>
    );
  }

  return (
    <div className="transaction-list">
      <div className="transaction-list-header">
        <h3>Transaction History</h3>
        <button onClick={loadTransactions} className="refresh-btn">
          Refresh
        </button>
      </div>
      
      {!Array.isArray(transactions) || transactions.length === 0 ? (
        <p>No transactions found.</p>
      ) : (
        <div className="transactions">
          {transactions.map(transaction => (
            <div key={transaction.id} className="transaction-item">
              <div className="transaction-main">
                <div className="transaction-info">
                  <span 
                    className="transaction-type" 
                    style={{ color: getTransactionTypeColor(transaction.type) }}
                  >
                    {transaction.type}
                  </span>
                  <span className="transaction-amount">
                    {formatAmount(transaction.amount)}
                  </span>
                </div>
                <div className="transaction-details">
                  <span className="transaction-description">
                    {transaction.description}
                  </span>
                  <span 
                    className="transaction-status"
                    style={{ color: getStatusColor(transaction.status) }}
                  >
                    {transaction.status}
                  </span>
                </div>
              </div>
              <div className="transaction-timestamp">
                {formatDate(transaction.timestamp)}
              </div>
            </div>
          ))}
        </div>
      )}
      
      <div className="pagination">
        <button 
          onClick={() => setPage(Math.max(0, page - 1))}
          disabled={page === 0}
        >
          Previous
        </button>
        <span>Page {page + 1}</span>
        <button 
          onClick={() => setPage(page + 1)}
          disabled={transactions.length < 20}
        >
          Next
        </button>
      </div>
    </div>
  );
};

export default TransactionList;
