#!/bin/bash
echo "🚀 Starting Thundering Herd Problem Demo in DEBUG MODE"
echo "======================================================="
echo ""
echo "📦 Services will be available at:"
echo "   Frontend:              http://localhost:3000"
echo "   Backend Before Fix:    http://localhost:8080 (Debug: 5005)"
echo "   Backend Cache:         http://localhost:8081 (Debug: 5006)" 
echo "   Backend Coalescing:    http://localhost:8082 (Debug: 5007)"
echo "   PostgreSQL:            localhost:5432"
echo "   Redis:                 localhost:6379"
echo ""
echo "🐛 Debug ports for remote debugging:"
echo "   Backend Before Fix:    Port 5005"
echo "   Backend Cache:         Port 5006"
echo "   Backend Coalescing:    Port 5007"
echo ""
echo "⚡ Starting services..."

# Stop any existing containers first
docker-compose -f docker-compose.debug.yml down

# Build and start services
docker-compose -f docker-compose.debug.yml up --build

echo ""
echo "✅ All services started!"
echo "🔗 Open http://localhost:3000 to access the demo interface"
echo "🐛 Configure your IDE to connect to the debug ports above"