import React, { useState } from 'react';
import TransactionList from './components/TransactionList';
import LoadTestPanel from './components/LoadTestPanel';
import './App.css';

function App() {
  const [selectedBackend, setSelectedBackend] = useState('before-fix');
  const [userId, setUserId] = useState(1);

  const backendUrls = {
    'before-fix': 'http://localhost:8080/api',
    'cache-solution': 'http://localhost:8081/api',
    'request-coalescing': 'http://localhost:8082/api'
  };

  return (
    <div className="App">
      <header className="App-header">
        <h1>Thundering Herd Problem Simulation</h1>
        <p>
          This application demonstrates the thundering herd problem and its solutions.
        </p>
      </header>

      <main className="App-main">
        <div className="backend-selector">
          <h2>Select Backend Implementation</h2>
          <div className="backend-options">
            <label className={`backend-option ${selectedBackend === 'before-fix' ? 'selected' : ''}`}>
              <input
                type="radio"
                value="before-fix"
                checked={selectedBackend === 'before-fix'}
                onChange={(e) => setSelectedBackend(e.target.value)}
              />
              <div className="option-content">
                <h3>Before Fix (Port 8080)</h3>
                <p>No caching - demonstrates thundering herd problem</p>
                <small>Multiple requests hit the database simultaneously</small>
              </div>
            </label>
            
            <label className={`backend-option ${selectedBackend === 'cache-solution' ? 'selected' : ''}`}>
              <input
                type="radio"
                value="cache-solution"
                checked={selectedBackend === 'cache-solution'}
                onChange={(e) => setSelectedBackend(e.target.value)}
              />
              <div className="option-content">
                <h3>Cache Solution (Port 8081)</h3>
                <p>With Redis caching - solves thundering herd problem</p>
                <small>Requests are served from cache, reducing database load</small>
              </div>
            </label>

            <label className={`backend-option ${selectedBackend === 'request-coalescing' ? 'selected' : ''}`}>
              <input
                type="radio"
                value="request-coalescing"
                checked={selectedBackend === 'request-coalescing'}
                onChange={(e) => setSelectedBackend(e.target.value)}
              />
              <div className="option-content">
                <h3>Request Coalescing (Port 8082)</h3>
                <p>Request deduplication - alternative solution to thundering herd</p>
                <small>Multiple requests share the same computation result</small>
                <div className="async-feature-note">
                  <span>💡 Tip: Use the Async endpoint option in the load test to see true request coalescing in action!</span>
                </div>
              </div>
            </label>
          </div>
        </div>

        <div className="user-selector">
          <label htmlFor="userIdSelect">User ID:</label>
          <input
            id="userIdSelect"
            type="number"
            value={userId}
            onChange={(e) => setUserId(parseInt(e.target.value))}
            min="1"
            max="10"
          />
        </div>

        <div className="demo-sections">
          <section className="section">
            <LoadTestPanel backendUrl={backendUrls[selectedBackend as keyof typeof backendUrls]} />
          </section>

          <section className="section">
            <TransactionList userId={userId} />
          </section>
        </div>

        <div className="explanation">
          <h2>About the Thundering Herd Problem</h2>
          <div className="explanation-content">
            <div className="problem-description">
              <h3>🚨 The Problem</h3>
              <p>
                The thundering herd problem occurs when multiple requests simultaneously try to access 
                the same resource (like expensive database queries). When cache expires or is empty, 
                all requests hit the database at once, causing:
              </p>
              <ul>
                <li>High database load and potential timeouts</li>
                <li>Slow response times</li>
                <li>Resource contention</li>
                <li>Potential system instability</li>
              </ul>
            </div>
            
            <div className="solution-description">
              <h3>✅ The Solution</h3>
              <p>
                We solve this by implementing smart caching strategies:
              </p>
              <ul>
                <li><strong>Redis Caching:</strong> Store frequently accessed data in Redis</li>
                <li><strong>Cache-aside Pattern:</strong> Check cache first, then database</li>
                <li><strong>Distributed Locking:</strong> Only one request computes expensive operations</li>
                <li><strong>Cache Warming:</strong> Pre-populate cache with commonly accessed data</li>
              </ul>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}

export default App;
