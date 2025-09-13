#!/bin/bash

echo "🚀 Starting Thundering Herd Problem Demo..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

echo "📦 Starting PostgreSQL and Redis..."
docker-compose -f docker-compose.yml up -d

echo "⏳ Waiting for database to be ready..."
sleep 10

# Wait for PostgreSQL to be ready
until docker exec thundering-herd-postgres-dev pg_isready -U postgres -d thundering_herd_db > /dev/null 2>&1; do
    echo "   Still waiting for PostgreSQL..."
    sleep 2
done

echo "✅ PostgreSQL is ready!"

# Wait for Redis to be ready
until docker exec thundering-herd-redis-dev redis-cli ping > /dev/null 2>&1; do
    echo "   Still waiting for Redis..."
    sleep 2
done

echo "✅ Redis is ready!"

echo "🎯 Database and Redis are running!"
echo ""
echo "Now you can start the backends:"
echo "  📂 Terminal 1: cd backend-before-fix && ./mvnw spring-boot:run"
echo "  📂 Terminal 2: cd backend-after-fix && ./mvnw spring-boot:run"
echo "  📂 Terminal 3: cd frontend && npm start"
echo ""
echo "🌐 Then open http://localhost:3000 in your browser"
echo ""
echo "💡 To stop services: docker-compose -f docker-compose.dev.yml down"
