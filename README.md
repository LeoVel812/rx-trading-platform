```markdown
# RX Trading Platform

A reactive trading platform built with Spring WebFlux and Project Reactor. The system enables customers to query portfolio information, perform trading operations, and receive real-time stock price updates.

## 📋 Table of Contents

- [Overview](#overview)
- [Project Modules](#project-modules)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Endpoints](#endpoints)
  - [Aggregator Service](#aggregator-service)
  - [Customer Service](#customer-service)
- [How to Test](#how-to-test)
- [Data Models](#data-models)

---

## 📌 Overview

**RX Trading Platform** is a reactive microservices architecture designed to handle trading operations in a non-blocking manner. It uses:

- **Spring Boot 4.0.7** with Spring WebFlux
- **Project Reactor** for reactive programming
- **R2DBC** for reactive database access
- **H2 Database** as in-memory database
- **Java 25**

---

## 🏗️ Project Modules

### 1. **Aggregator Service** (`aggregator-svc`)
The main service that acts as an API Gateway for the platform. It orchestrates calls between Customer Service and Stock Service.

- **Port:** `8080` (default)
- **Base Route:** `/rx`
- **Dependencies:** WebFlux, MockServer (testing)

**Features:**
- Retrieve customer portfolio information
- Execute trading operations
- Stream real-time stock price updates (SSE)

### 2. **Customer Service** (`customer-svc`)
Specialized service that manages customer information and trading portfolios.

- **Port:** `6060`
- **Base Route:** `/rx`
- **Dependencies:** WebFlux, R2DBC, H2 Database

**Features:**
- Manage customer information
- Maintain stock portfolios
- Process buy/sell operations
- Administer account balances

### 3. **Stock Service External** (`stock-svc-ext`)
External simulated service that provides stock price data.

- **Port:** `7070`
- **Technology:** Executable JAR (available for download)
- **Execution Mode:** Standalone or Docker

---

## 📦 Prerequisites

- **Java 25** or higher
- **Maven 3.6.0** or higher
- **Docker and Docker Compose** (optional, for Stock Service)

Verify Java version:
```bash
java -version
```

---

## 🚀 Installation

### 1. Clone or download the project

```bash
cd C:\Users\musta\workspace\interviews\rx-trading-platform
```

### 2. Build the project

From the project root (where the main `pom.xml` is located):

```bash
mvn clean install
```

This command will compile both services (aggregator-svc and customer-svc).

### 3. Download Stock Service External

Download the JAR file from:
[external-services.jar](https://github.com/vinsguru/spring-webflux-course/raw/master/01-external-services/external-services.jar)

Save it in an accessible folder, e.g.: `C:\services\`

---

## ⚙️ Configuration

### Customer Service (`customer-svc`)

**File:** `customer-svc/src/main/resources/application.properties`

```properties
server.port=6060
spring.sql.init.data-locations=classpath:sql/data.sql
```

**Pre-loaded customers in the database:**
- ID: 1, Name: LeonV, Balance: 10000
- ID: 2, Name: Pepe, Balance: 10000
- ID: 3, Name: Daniela, Balance: 10000
- ID: 4, Name: Miranda, Balance: 10000

### Aggregator Service (`aggregator-svc`)

**File:** `aggregator-svc/src/main/resources/application.properties`

```properties
customer.service.url=http://localhost:6060
stock.service.url=http://localhost:7070
```

**Change ports:** Edit `application.properties` as needed.

### Stock Service External

By default uses port `7070`. To change:

```bash
java -jar external-services.jar --server.port=8080
```

---

## 🌐 Endpoints

### Aggregator Service

**Base URL:** `http://localhost:8080/rx`

#### 1. Get Customer Portfolio Information

```http
GET /customers-portfolio/{customerId}
```

**Parameters:**
- `customerId` (path): Customer ID (1-4)

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "LeonV",
  "balance": 10000,
  "holdings": [
    {
      "ticker": "AAPL",
      "quantity": 10
    },
    {
      "ticker": "MSFT",
      "quantity": 5
    }
  ]
}
```

**Response Codes:**
- `200 OK` - Customer found
- `404 NOT FOUND` - Customer does not exist

---

#### 2. Execute Trading Operation

```http
POST /customers-portfolio/{customerId}/trade
Content-Type: application/json
```

**Parameters:**
- `customerId` (path): Customer ID (1-4)

**Request Body (JSON):**
```json
{
  "ticker": "AAPL",
  "action": "BUY",
  "quantity": 10
}
```

**Fields:**
- `ticker`: Stock symbol (e.g., AAPL, MSFT, GOOG)
- `action`: `BUY` or `SELL`
- `quantity`: Number of shares to buy/sell

**Response (200 OK):**
```json
{
  "customerId": 1,
  "ticker": "AAPL",
  "price": 150,
  "quantity": 10,
  "action": "BUY",
  "totalPrice": 1500,
  "balance": 8500
}
```

**Response Codes:**
- `200 OK` - Operation executed
- `400 BAD REQUEST` - Invalid data
- `404 NOT FOUND` - Customer does not exist

---

#### 3. Stock Price Updates Stream (SSE)

```http
GET /stock/price-stream
Accept: text/event-stream
```

**Description:** Transmits real-time price updates using Server-Sent Events.

**Response (Stream):**
```
data: {"ticker":"AAPL","price":150,"time":"2026-07-27T10:30:00"}
data: {"ticker":"MSFT","price":320,"time":"2026-07-27T10:30:01"}
data: {"ticker":"GOOG","price":140,"time":"2026-07-27T10:30:02"}
```

**Note:** The stream is infinite and continuously provides updates.

---

### Customer Service

**Base URL:** `http://localhost:6060/rx`

#### 1. Get Customer Information

```http
GET /customers/{customerId}
```

**Parameters:**
- `customerId` (path): Customer ID (1-4)

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "LeonV",
  "balance": 10000,
  "holdings": [
    {
      "ticker": "AAPL",
      "quantity": 10
    }
  ]
}
```

---

#### 2. Execute Trading Operation

```http
POST /customers/{customerId}/trade
Content-Type: application/json
```

**Request Body:**
```json
{
  "ticker": "AAPL",
  "price": 150,
  "quantity": 10,
  "action": "BUY"
}
```

**Fields:**
- `ticker`: Stock symbol
- `price`: Current stock price
- `quantity`: Quantity to buy/sell
- `action`: `BUY` or `SELL`

**Response (200 OK):**
```json
{
  "customerId": 1,
  "ticker": "AAPL",
  "price": 150,
  "quantity": 10,
  "action": "BUY",
  "totalPrice": 1500,
  "balance": 8500
}
```

---

## 🧪 How to Test

### Step 1: Start all services

Open **three separate terminals:**

**Terminal 1 - Stock Service (External):**
```bash
java -jar C:\services\external-services.jar
```

**Terminal 2 - Customer Service:**
```bash
cd C:\Users\musta\workspace\interviews\rx-trading-platform
mvn -pl customer-svc spring-boot:run
```

Or manual build:
```bash
cd customer-svc
mvn clean install
mvn spring-boot:run
```

**Terminal 3 - Aggregator Service:**
```bash
cd C:\Users\musta\workspace\interviews\rx-trading-platform
mvn -pl aggregator-svc spring-boot:run
```

Or manual build:
```bash
cd aggregator-svc
mvn clean install
mvn spring-boot:run
```

Verify that all services are running:
- Stock Service: `http://localhost:7070`
- Customer Service: `http://localhost:6060`
- Aggregator Service: `http://localhost:8080`

### Step 2: Test with cURL or Postman

#### Test 1: Get Customer Information

```bash
curl -X GET http://localhost:8080/rx/customers-portfolio/1
```

#### Test 2: Price Stream

```bash
curl -X GET http://localhost:8080/rx/stock/price-stream
```

(Press Ctrl+C to stop the stream)

#### Test 3: Execute a Buy Order

```bash
curl -X POST http://localhost:8080/rx/customers-portfolio/1/trade \
  -H "Content-Type: application/json" \
  -d '{"ticker":"AAPL","action":"BUY","quantity":5}'
```

#### Test 4: Execute a Sell Order

```bash
curl -X POST http://localhost:8080/rx/customers-portfolio/1/trade \
  -H "Content-Type: application/json" \
  -d '{"ticker":"AAPL","action":"SELL","quantity":3}'
```

#### Test 5: Verify Updated Balance

```bash
curl -X GET http://localhost:8080/rx/customers-portfolio/1
```

### Step 3: Use Postman (Alternative)

1. Download and install [Postman](https://www.postman.com/downloads/)
2. Import or create collections for each endpoint
3. Use the URLs and JSON bodies provided above

**Example Postman Collection:**

| Method | URL | Body |
|--------|-----|------|
| GET | `http://localhost:8080/rx/customers-portfolio/1` | - |
| POST | `http://localhost:8080/rx/customers-portfolio/1/trade` | `{"ticker":"AAPL","action":"BUY","quantity":5}` |
| GET | `http://localhost:8080/rx/stock/price-stream` | - |

---

## 📊 Data Models

### TradeRequest

Trading operation request sent to Aggregator Service.

```java
public record TradeRequest(
    Ticker ticker,        // Stock symbol (AAPL, MSFT, etc.)
    TradeAction action,   // BUY or SELL
    Integer quantity      // Number of shares
)
```

### StockTradeResponse

Response from an executed trading operation.

```java
public record StockTradeResponse(
    Integer customerId,   // Customer ID
    Ticker ticker,        // Stock symbol
    Integer price,        // Unit price
    Integer quantity,     // Quantity transacted
    TradeAction action,   // BUY or SELL
    Integer totalPrice,   // price × quantity
    Integer balance       // New account balance
)
```

### CustomerInformation

Complete customer information and portfolio.

```java
public record CustomerInformation(
    Integer id,           // Customer ID
    String name,          // Customer name
    Integer balance,      // Available balance
    List<Holding> holdings // List of owned stocks
)
```

### Holding

Position in a stock.

```java
public record Holding(
    Ticker ticker,        // Stock symbol
    Integer quantity      // Quantity owned
)
```

### PriceUpdate

Real-time price update from the stream.

```java
public record PriceUpdate(
    Ticker ticker,        // Stock symbol
    Integer price,        // Current price
    LocalDateTime time    // Update timestamp
)
```

---

## 🧬 Architecture Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    Client / Postman                         │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
    ┌────────────────────────────┐
    │  Aggregator Service        │
    │  (Port: 8080)              │
    │                            │
    │  - Portfolio Info          │
    │  - Trade Orchestration     │
    │  - Price Stream            │
    └────────────┬───────────────┘
                 │
        ┌────────┴────────┐
        │                 │
        ▼                 ▼
    ┌──────────────┐  ┌──────────────┐
    │ Customer Svc │  │ Stock Svc    │
    │ (Port: 6060) │  │ (Port: 7070) │
    │              │  │              │
    │ - Customers  │  │ - Prices     │
    │ - Trades     │  │ - Streams    │
    │ - H2 DB      │  │ - External   │
    └──────────────┘  └──────────────┘
```

---

## 📝 Important Notes

1. **Port Configuration:** Make sure there are no port conflicts. If you change ports, update:
    - `application.properties` in Customer Service
    - `application.properties` in Aggregator Service
    - Stock Service startup command

2. **H2 Database:** Automatically initialized with test data from `data.sql`

3. **Reactivity:** The entire project uses Project Reactor and Spring WebFlux for non-blocking operations

4. **Testing:** Includes integration tests using MockServer (see files in `src/test/`)

5. **Java 25:** Uses modern Java features such as records

---

## 🐛 Troubleshooting

### Error: "Connection refused" on 6060 or 7070
- Verify that Customer Service and Stock Service are running
- Check the ports in `application.properties`

### Error: "Database error"
- Ensure H2 is properly configured
- Delete cache files and recompile: `mvn clean install`

### Error: "Validation failed"
- Check the JSON format being sent
- Validate that required fields are present

---

## 📚 References

- [Spring WebFlux Documentation](https://docs.spring.io/spring-framework/reference/web/webflux.html)
- [Project Reactor](https://projectreactor.io/)
- [R2DBC](https://r2dbc.io/)
- [Spring Boot 4.0.7](https://spring.io/projects/spring-boot)

---

**Last Updated:** July 27, 2026

**Project Version:** 1.0-SNAPSHOT

```