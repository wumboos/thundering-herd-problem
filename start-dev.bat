@echo off
echo 🚀 Starting Thundering Herd Problem Demo...

REM Check if Docker is running
docker info >nul 2>&1
if errorlevel 1 (
    echo ❌ Docker is not running. Please start Docker first.
    exit /b 1
)

echo 📦 Starting PostgreSQL and Redis...
docker-compose -f docker-compose.yml up -d

echo ⏳ Waiting for database to be ready...
timeout /t 10 /nobreak >nul

REM Wait for PostgreSQL to be ready
:wait_postgres
docker exec thundering-herd-postgres-dev pg_isready -U postgres -d thundering_herd_db >nul 2>&1
if errorlevel 1 (
    echo    Still waiting for PostgreSQL...
    timeout /t 2 /nobreak >nul
    goto wait_postgres
)

echo ✅ PostgreSQL is ready!

REM Wait for Redis to be ready
:wait_redis
docker exec thundering-herd-redis-dev redis-cli ping >nul 2>&1
if errorlevel 1 (
    echo    Still waiting for Redis...
    timeout /t 2 /nobreak >nul
    goto wait_redis
)

echo ✅ Redis is ready!

echo 🎯 Database and Redis are running!
echo.
echo Now you can start the backends:
echo   📂 Terminal 1: cd backend-before-fix ^&^& ./mvnw spring-boot:run
echo   📂 Terminal 2: cd backend-after-fix ^&^& ./mvnw spring-boot:run
echo   📂 Terminal 3: cd frontend ^&^& npm start
echo.
echo 🌐 Then open http://localhost:3000 in your browser
echo.
echo 💡 To stop services: docker-compose -f docker-compose.dev.yml down
