# Wallet Service

A high-performance wallet service built with Spring Boot 3, PostgreSQL, and Docker that handles wallet deposits and withdrawals with support for high concurrency (1000 RPS per wallet).

## Features

- ✅ REST API for wallet operations (deposit/withdraw)
- ✅ Balance inquiry endpoint
- ✅ PostgreSQL database with Liquibase migrations
- ✅ Optimized for high concurrency (1000+ RPS per wallet)
- ✅ Pessimistic locking with retry mechanism
- ✅ Comprehensive error handling (no 50X errors)
- ✅ Docker containerization
- ✅ Docker Compose orchestration
- ✅ Configurable without rebuilding containers
- ✅ Full test coverage

## Technology Stack

- **Java 17**
- **Spring Boot 3.x**
- **PostgreSQL 15**
- **Liquibase** for database migrations
- **Docker & Docker Compose**
- **Maven** for build management

## API Endpoints

### 1. Process Wallet Operation
**POST** `/api/v1/wallet`

Request:
```json
{
  "valletId": "550e8400-e29b-41d4-a716-446655440000",
  "operationType": "DEPOSIT",
  "amount": 1000
}
```

Response:
```json
{
  "valletId": "550e8400-e29b-41d4-a716-446655440000",
  "balance": 1000.00
}
```

**Operation Types:**
- `DEPOSIT` - Add funds to wallet
- `WITHDRAW` - Remove funds from wallet

### 2. Get Wallet Balance
**GET** `/api/v1/wallets/{walletId}`

Response:
```json
{
  "valletId": "550e8400-e29b-41d4-a716-446655440000",
  "balance": 1000.00
}
```

### 3. Create Wallet (Helper Endpoint)
**POST** `/api/v1/wallets`

Request:
```json
{
  "valletId": "550e8400-e29b-41d4-a716-446655440000"
}
```

## Error Handling

The API returns consistent error responses for all error scenarios:

### Wallet Not Found (404)
```json
{
  "timestamp": "2025-12-24T18:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Wallet not found with id: 550e8400-e29b-41d4-a716-446655440000",
  "path": "/api/v1/wallets/550e8400-e29b-41d4-a716-446655440000"
}
```

### Insufficient Funds (400)
```json
{
  "timestamp": "2025-12-24T18:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Insufficient funds",
  "path": "/api/v1/wallet"
}
```

### Invalid JSON (400)
```json
{
  "timestamp": "2025-12-24T18:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid JSON format",
  "path": "/api/v1/wallet"
}
```

### Validation Errors (400)
```json
{
  "timestamp": "2025-12-24T18:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request: {amount=Amount must be greater than 0}",
  "path": "/api/v1/wallet"
}
```

## Running the Application

### Prerequisites
- Docker
- Docker Compose

### Quick Start

1. **Clone the repository**

2. **Create environment file**
```bash
cp .env.example .env
```

3. **Start the application**
```bash
docker-compose up -d
```

The application will be available at `http://localhost:8080`

4. **Check logs**
```bash
docker-compose logs -f wallet-service
```

5. **Stop the application**
```bash
docker-compose down
```

### Configuration

All configuration can be changed via environment variables without rebuilding containers. Edit the `.env` file:

```env
# Database
POSTGRES_DB=walletdb
POSTGRES_USER=walletuser
POSTGRES_PASSWORD=walletpass
POSTGRES_PORT=5432

# Application
APP_PORT=8080
SERVER_MAX_THREADS=200
DATABASE_POOL_SIZE=20

# Logging
LOG_LEVEL=INFO
```

## High Concurrency Design

The application is designed to handle 1000+ RPS per wallet using:

1. **Pessimistic Locking**: Database-level locks prevent concurrent modifications
2. **Retry Mechanism**: Automatic retry with exponential backoff for failed operations
3. **Connection Pooling**: Optimized Hikari connection pool configuration
4. **Optimistic Locking**: Version-based concurrency control as fallback
5. **Transaction Isolation**: READ_COMMITTED isolation level for performance

## Testing

### Run all tests
```bash
./mvnw test
```

### Run specific test class
```bash
./mvnw test -Dtest=WalletControllerTest
```

### Test Coverage
- Controller tests (WalletControllerTest)
- Service tests (WalletServiceTest)
- Integration tests (WalletIntegrationTest)

## Testing the API

### Create a wallet
```bash
curl -X POST http://localhost:8080/api/v1/wallets \
  -H "Content-Type: application/json" \
  -d '{"valletId": "550e8400-e29b-41d4-a716-446655440000"}'
```

### Deposit money
```bash
curl -X POST http://localhost:8080/api/v1/wallet \
  -H "Content-Type: application/json" \
  -d '{
    "valletId": "550e8400-e29b-41d4-a716-446655440000",
    "operationType": "DEPOSIT",
    "amount": 1000
  }'
```

### Withdraw money
```bash
curl -X POST http://localhost:8080/api/v1/wallet \
  -H "Content-Type: application/json" \
  -d '{
    "valletId": "550e8400-e29b-41d4-a716-446655440000",
    "operationType": "WITHDRAW",
    "amount": 500
  }'
```

### Check balance
```bash
curl http://localhost:8080/api/v1/wallets/550e8400-e29b-41d4-a716-446655440000
```

## Database Migrations

Liquibase automatically runs migrations on startup. Migration files are located in:
```
src/main/resources/db/changelog/
```

## Architecture

```
┌─────────────────┐
│   Controller    │  - REST endpoints
│                 │  - Request validation
└────────┬────────┘
         │
┌────────▼────────┐
│    Service      │  - Business logic
│                 │  - Transaction management
│                 │  - Retry mechanism
└────────┬────────┘
         │
┌────────▼────────┐
│   Repository    │  - Pessimistic locking
│                 │  - Database operations
└────────┬────────┘
         │
┌────────▼────────┐
│   PostgreSQL    │  - Data persistence
└─────────────────┘
```

## Performance Tuning

For higher throughput, adjust these environment variables:

```env
# Increase thread pool
SERVER_MAX_THREADS=500

# Increase connection pool
DATABASE_POOL_SIZE=50
DATABASE_MIN_IDLE=10

# JVM tuning for higher load
JAVA_OPTS=-Xmx1g -Xms512m -XX:+UseG1GC
```

## Development

### Build without Docker
```bash
./mvnw clean package
```

### Run locally
```bash
./mvnw spring-boot:run
```

### Run with custom profile
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=test
```

## License

This project is created for demonstration purposes.
