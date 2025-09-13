-- Safe database initialization script

-- Connect to default database first
\c postgres;

-- Check if database exists, create if not
SELECT 'CREATE DATABASE thundering_herd_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'thundering_herd_db')\gexec

-- Connect to the database
\c thundering_herd_db;

-- Create transactions table
CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),
    description TEXT NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED')) DEFAULT 'PENDING'
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_transactions_user_id ON transactions(user_id);
CREATE INDEX IF NOT EXISTS idx_transactions_timestamp ON transactions(timestamp);
CREATE INDEX IF NOT EXISTS idx_transactions_status ON transactions(status);
CREATE INDEX IF NOT EXISTS idx_transactions_user_timestamp ON transactions(user_id, timestamp DESC);

-- Insert sample data only if table is empty
INSERT INTO transactions (user_id, amount, type, description, status, timestamp)
SELECT * FROM (VALUES
-- User 1 transactions
(1, 1000.00, 'DEPOSIT', 'Initial deposit', 'COMPLETED', NOW() - INTERVAL '30 days'),
(1, 250.50, 'WITHDRAWAL', 'ATM withdrawal', 'COMPLETED', NOW() - INTERVAL '25 days'),
(1, 500.00, 'DEPOSIT', 'Salary deposit', 'COMPLETED', NOW() - INTERVAL '20 days'),
(1, 75.25, 'WITHDRAWAL', 'Online purchase', 'COMPLETED', NOW() - INTERVAL '15 days'),
(1, 1200.00, 'TRANSFER', 'Money transfer from savings', 'COMPLETED', NOW() - INTERVAL '10 days'),
(1, 45.00, 'WITHDRAWAL', 'Coffee shop', 'FAILED', NOW() - INTERVAL '8 days'),
(1, 300.00, 'DEPOSIT', 'Freelance payment', 'COMPLETED', NOW() - INTERVAL '5 days'),
(1, 100.00, 'WITHDRAWAL', 'Gas station', 'COMPLETED', NOW() - INTERVAL '3 days'),
(1, 50.00, 'WITHDRAWAL', 'Grocery store', 'COMPLETED', NOW() - INTERVAL '1 day'),

-- User 2 transactions
(2, 2000.00, 'DEPOSIT', 'Initial deposit', 'COMPLETED', NOW() - INTERVAL '28 days'),
(2, 150.00, 'WITHDRAWAL', 'Restaurant', 'COMPLETED', NOW() - INTERVAL '22 days'),
(2, 800.00, 'DEPOSIT', 'Bonus payment', 'COMPLETED', NOW() - INTERVAL '18 days'),
(2, 90.00, 'WITHDRAWAL', 'Utilities', 'COMPLETED', NOW() - INTERVAL '12 days'),
(2, 600.00, 'TRANSFER', 'Investment transfer', 'COMPLETED', NOW() - INTERVAL '7 days'),
(2, 200.00, 'WITHDRAWAL', 'Shopping', 'COMPLETED', NOW() - INTERVAL '4 days'),
(2, 35.50, 'WITHDRAWAL', 'Lunch', 'COMPLETED', NOW() - INTERVAL '2 days'),

-- User 3 transactions
(3, 1500.00, 'DEPOSIT', 'Salary', 'COMPLETED', NOW() - INTERVAL '25 days'),
(3, 320.00, 'WITHDRAWAL', 'Rent payment', 'COMPLETED', NOW() - INTERVAL '20 days'),
(3, 85.00, 'WITHDRAWAL', 'Internet bill', 'COMPLETED', NOW() - INTERVAL '15 days'),
(3, 450.00, 'DEPOSIT', 'Side job payment', 'COMPLETED', NOW() - INTERVAL '10 days'),
(3, 120.00, 'WITHDRAWAL', 'Phone bill', 'COMPLETED', NOW() - INTERVAL '6 days'),
(3, 65.75, 'WITHDRAWAL', 'Subscription', 'COMPLETED', NOW() - INTERVAL '3 days'),

-- User 4 transactions
(4, 3000.00, 'DEPOSIT', 'Business income', 'COMPLETED', NOW() - INTERVAL '30 days'),
(4, 500.00, 'WITHDRAWAL', 'Business expenses', 'COMPLETED', NOW() - INTERVAL '24 days'),
(4, 250.00, 'TRANSFER', 'Savings transfer', 'COMPLETED', NOW() - INTERVAL '18 days'),
(4, 180.00, 'WITHDRAWAL', 'Office supplies', 'COMPLETED', NOW() - INTERVAL '14 days'),
(4, 750.00, 'DEPOSIT', 'Client payment', 'COMPLETED', NOW() - INTERVAL '9 days'),
(4, 95.00, 'WITHDRAWAL', 'Software subscription', 'COMPLETED', NOW() - INTERVAL '5 days'),

-- User 5 transactions
(5, 2500.00, 'DEPOSIT', 'Contract payment', 'COMPLETED', NOW() - INTERVAL '26 days'),
(5, 400.00, 'WITHDRAWAL', 'Equipment purchase', 'COMPLETED', NOW() - INTERVAL '21 days'),
(5, 150.00, 'WITHDRAWAL', 'Travel expenses', 'COMPLETED', NOW() - INTERVAL '16 days'),
(5, 300.00, 'DEPOSIT', 'Refund', 'COMPLETED', NOW() - INTERVAL '11 days'),
(5, 80.00, 'WITHDRAWAL', 'Parking fees', 'COMPLETED', NOW() - INTERVAL '7 days'),
(5, 220.00, 'TRANSFER', 'Emergency fund', 'COMPLETED', NOW() - INTERVAL '3 days'),

-- Additional users for more test data
(6, 1800.00, 'DEPOSIT', 'Investment return', 'COMPLETED', NOW() - INTERVAL '29 days'),
(6, 275.50, 'WITHDRAWAL', 'Medical expenses', 'COMPLETED', NOW() - INTERVAL '23 days'),
(6, 125.00, 'WITHDRAWAL', 'Pharmacy', 'COMPLETED', NOW() - INTERVAL '17 days'),

(7, 950.00, 'DEPOSIT', 'Part-time job', 'COMPLETED', NOW() - INTERVAL '27 days'),
(7, 185.00, 'WITHDRAWAL', 'Car payment', 'COMPLETED', NOW() - INTERVAL '19 days'),
(7, 65.00, 'WITHDRAWAL', 'Gas', 'COMPLETED', NOW() - INTERVAL '13 days'),

(8, 2200.00, 'DEPOSIT', 'Freelance project', 'COMPLETED', NOW() - INTERVAL '24 days'),
(8, 350.00, 'WITHDRAWAL', 'Course fee', 'COMPLETED', NOW() - INTERVAL '16 days'),
(8, 140.00, 'WITHDRAWAL', 'Books', 'COMPLETED', NOW() - INTERVAL '8 days'),

(9, 1100.00, 'DEPOSIT', 'Scholarship', 'COMPLETED', NOW() - INTERVAL '22 days'),
(9, 245.00, 'WITHDRAWAL', 'Tuition payment', 'COMPLETED', NOW() - INTERVAL '14 days'),
(9, 55.00, 'WITHDRAWAL', 'Study materials', 'COMPLETED', NOW() - INTERVAL '6 days'),

(10, 3500.00, 'DEPOSIT', 'Consulting fee', 'COMPLETED', NOW() - INTERVAL '31 days'),
(10, 680.00, 'WITHDRAWAL', 'Tax payment', 'COMPLETED', NOW() - INTERVAL '26 days'),
(10, 420.00, 'TRANSFER', 'Retirement fund', 'COMPLETED', NOW() - INTERVAL '20 days'),
(10, 190.00, 'WITHDRAWAL', 'Professional services', 'COMPLETED', NOW() - INTERVAL '12 days'),
(10, 85.00, 'WITHDRAWAL', 'Conference ticket', 'COMPLETED', NOW() - INTERVAL '4 days')
) AS sample_data(user_id, amount, type, description, status, timestamp)
WHERE NOT EXISTS (SELECT 1 FROM transactions LIMIT 1);

-- Create function for expensive operations (used to simulate thundering herd problem)
CREATE OR REPLACE FUNCTION simulate_expensive_operation(operation_duration INTEGER DEFAULT 2)
RETURNS TEXT AS $$
BEGIN
    -- Simulate expensive database operation with configurable duration
    PERFORM pg_sleep(operation_duration);
    RETURN CONCAT('Expensive operation completed in ', operation_duration, ' seconds');
END;
$$ LANGUAGE plpgsql;

-- Create function to get user transaction summary (expensive operation)
CREATE OR REPLACE FUNCTION get_user_transaction_summary(p_user_id BIGINT)
RETURNS TABLE(
    user_id BIGINT,
    total_deposits DECIMAL(15,2),
    total_withdrawals DECIMAL(15,2),
    total_transfers DECIMAL(15,2),
    transaction_count BIGINT,
    last_transaction_date TIMESTAMP
) AS $$
BEGIN
    -- Simulate expensive calculation
    PERFORM pg_sleep(2);
    
    RETURN QUERY
    SELECT 
        p_user_id,
        COALESCE(SUM(CASE WHEN t.type = 'DEPOSIT' THEN t.amount ELSE 0 END), 0) as total_deposits,
        COALESCE(SUM(CASE WHEN t.type = 'WITHDRAWAL' THEN t.amount ELSE 0 END), 0) as total_withdrawals,
        COALESCE(SUM(CASE WHEN t.type = 'TRANSFER' THEN t.amount ELSE 0 END), 0) as total_transfers,
        COUNT(*) as transaction_count,
        MAX(t.timestamp) as last_transaction_date
    FROM transactions t
    WHERE t.user_id = p_user_id AND t.status = 'COMPLETED';
END;
$$ LANGUAGE plpgsql;
