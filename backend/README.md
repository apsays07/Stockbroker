# RiseUp Stock Brokerage - Spring Boot Backend

[![CI Build Status](https://github.com/sprasad2005/stockbrokeproj/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/sprasad2005/stockbrokeproj/actions/workflows/backend-ci.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=sprasad2005_stockbrokeproj&metric=alert_status)](https://sonarcloud.io/dashboard?id=sprasad2005_stockbrokeproj)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=sprasad2005_stockbrokeproj&metric=coverage)](https://sonarcloud.io/dashboard?id=sprasad2005_stockbrokeproj)
[![Docker Pulls](https://img.shields.io/docker/pulls/shivam0405/riseup-backend)](https://hub.docker.com/r/shivam0405/riseup-backend)
[![License](https://img.shields.io/badge/License-Proprietary-blue.svg)](LICENSE)

The backend of the **RiseUp** minimal trading terminal is a robust, secure, and highly performant corporate-grade service built using **Spring Boot 3.2.5** and **Java 17**. It handles real-time stock and option transactions, user wallets, portfolio statistics, IPO subscriptions, custom watchlists, and live market data.

---

## 🛠️ Technology Stack

- **Framework**: Spring Boot 3.2.5
- **Language**: Java 17 (OpenJDK)
- **Database**: PostgreSQL (relational database storage)
- **Migrations**: Flyway Migration Support (automatic SQL schema updates)
- **Security**: Spring Security & JWT (JSON Web Token for authentication and session management)
- **Real-Time Data**: Spring WebSocket & STOMP (live ticks and price action feeds)
- **Documentation**: OpenAPI 3 & Swagger UI (auto-generated REST documentation)
- **Developer Tools**: Lombok (boilerplate removal) & MapStruct (highly efficient type-safe DTO/Entity mappings)
- **Monitoring**: Spring Actuator (system metrics and health probes)

---

## 📂 Core Component Architecture

The business logic is organized into clean, domain-driven modules inside the `com.riseup.backend` package:

### 1. 🔐 Security & User Session
- **`auth`**: Handles user login, registration, JWT issuance, and token refresh mechanisms.
- **`security`**: Security configurations, filters (like `JwtAuthenticationFilter`), and cors setup.
- **`audit`**: Automated transaction auditing logs (tracking critical user operations, order placements, and wallet transactions).

### 2. 📈 Core Trading Engine
- **`orders`**: Handles market, limit, and MTF order placement, validation (verifying margin and holdings availability), and order execution flows.
- **`trades`**: Manages final trade matching logs, trade books, and execution confirmations.
- **`marketdata`**: Simulates and broadcasts real-time ticks, stock price feeds, and daily index moves (NIFTY, SENSEX, etc.).

### 3. 💼 Portfolio & Asset Management
- **`portfolio`**: Calculates user holdings, average buy prices, current visual asset value, and overall daily returns.
- **`wallet`**: Handles financial ledger transactions, wallet deposits/withdrawals, and transaction histories.
- **`watchlist`**: Standardizes custom watchlists, allowing users to bookmark and track favorite market tickers.
- **`ipo`**: Manages mainboard and SME IPO listings, user bids, allotment configurations, and subscriptions.

### 4. 🔔 Alerts & Support Systems
- **`notifications`**: Integrates user price alerts, threshold notifications, and trade match email triggers.
- **`dashboard`**: Powers aggregates for the primary terminal UI (movers lists, index tickers, news aggregates, and sectors feeds).
- **`reports`**: Generates trade books, P&L reports, and capital gains statements.
- **`monitoring`**: Provides system metrics, JVM diagnostics, and DB connection pooling metrics.

---

## 🗄️ Database Schema & Entities

All database entities extend **`BaseEntity`** to inherit standard audit metadata (`createdAt`, `updatedAt`, `version`). The core schema is structured into the following domains:

### 1. User Authentication (`auth` module)
- **`User`** (`users` table):
  - `id` (UUID, PK)
  - `email` (String, unique, index) - primary login credential.
  - `passwordHash` (String) - bcrypt hashed password.
  - `firstName` / `lastName` / `phone` (Strings)
  - `enabled` / `isActive` / `deleted` (Booleans)
  - *Relations*: Many-to-Many with `Role`, One-to-One with `Wallet`, One-to-Many with `Watchlist`, `Holding`, `Order`, `IPOSubscription`, `Notification`, and `AuditLog`.
- **`Role`** (`roles` table):
  - `id` (Long, PK)
  - `name` (String, unique) - role identifiers (e.g. `ROLE_USER`, `ROLE_ADMIN`).
- **`RefreshToken`** (`refresh_tokens` table):
  - `id` (UUID, PK)
  - `token` (String, unique) - secure UUID string for session refreshment.
  - `expiryDate` (Instant) - expiration date.

### 2. Audit Trail (`audit` module)
- **`AuditLog`** (`audit_logs` table):
  - `id` (UUID, PK)
  - `actionType` (Enum: `LOGIN_SUCCESS`, `ORDER_PLACED`, `WALLET_DEPOSIT`, etc.)
  - `description` (String) - details about the action performed.
  - `ipAddress` (String) - source IP address of the client.

### 3. Portfolio & Wallet Transactions (`portfolio` & `wallet` modules)
- **`Wallet`** (`wallets` table):
  - `id` (UUID, PK)
  - `balance` (BigDecimal, defaults to 0.0) - user cash balance for trading.
- **`WalletTransaction`** (`wallet_transactions` table):
  - `id` (UUID, PK)
  - `amount` (BigDecimal) - transaction amount.
  - `type` (Enum: `DEPOSIT`, `WITHDRAW`, `STOCK_BUY`, `STOCK_SELL`, `CHARGES`)
  - `status` (Enum: `PENDING`, `SUCCESS`, `FAILED`)
- **`Holding`** (`portfolio_holdings` table):
  - `id` (UUID, PK)
  - `stock` (Many-to-One with `Stock`)
  - `quantity` (Integer) - number of shares held.
  - `averagePrice` (BigDecimal) - weighted average purchase price.

### 4. Watchlist Management (`watchlist` module)
- **`Watchlist`** (`watchlists` table):
  - `id` (UUID, PK)
  - `name` (String) - custom name (e.g. "My Tech Stocks").
  - *Relations*: Many-to-Many with `Stock` (joined on `watchlist_stocks` table).

### 5. Core Trading Engine (`orders` & `trades` modules)
- **`Order`** (`orders` table):
  - `id` (UUID, PK)
  - `stock` (Many-to-One with `Stock`)
  - `quantity` (Integer) - transaction size.
  - `price` (BigDecimal) - target price (limit) or execution price.
  - `orderType` (Enum: `MARKET`, `LIMIT`, `SL`, `SL_M`)
  - `transactionType` (Enum: `BUY`, `SELL`)
  - `status` (Enum: `PENDING`, `COMPLETED`, `CANCELLED`, `REJECTED`)
  - `orderTime` (Instant)
- **`Trade`** (`trades` table):
  - `id` (UUID, PK)
  - `order` (Many-to-One with `Order`)
  - `buyUser` / `sellUser` (Many-to-One with `User` respectively)
  - `price` (BigDecimal) - final execution price.
  - `quantity` (Integer) - transaction size.
  - `timestamp` (Instant)

### 6. Market Data (`marketdata` module)
- **`Stock`** (`stocks` table):
  - `id` (UUID, PK)
  - `symbol` (String, unique, index) - market symbol (e.g., `TCS`, `RELIANCE`).
  - `name` (String) - full company name.
  - `exchange` (String, defaults to `NSE`)
  - `basePrice` (BigDecimal) - reference close price.
  - `isActive` (Boolean)
- **`StockPriceHistory`** (`stock_price_history` table):
  - `id` (UUID, PK)
  - `stock` (Many-to-One with `Stock`)
  - `price` (BigDecimal) - recorded price value.
  - `timestamp` (Instant) - snap time.

### 7. IPO Bids & Subscription (`ipo` module)
- **`IPO`** (`ipos` table):
  - `id` (UUID, PK)
  - `companyName` (String) - IPO issuer name.
  - `symbol` (String, unique) - listing ticker.
  - `issueSize` (BigDecimal) - total issue sizing.
  - `priceBand` (String) - bid pricing range (e.g. `120-125`).
  - `openDate` / `closeDate` (Instant) - IPO subscription timeframe.
  - `status` (Enum: `UPCOMING`, `OPEN`, `CLOSED`, `ALLOTTED`)
- **`IPOSubscription`** (`ipo_subscriptions` table):
  - `id` (UUID, PK)
  - `ipo` (Many-to-One with `IPO`)
  - `quantity` (Integer) - bid quantity (lots).
  - `bidPrice` (BigDecimal) - target bidding price.
  - `paymentStatus` (Enum: `PENDING`, `BLOCKED`, `REFUNDED`, `DEBITED`)

### 8. Custom Price Alerts & Messages (`notifications` module)
- **`PriceAlert`** (`price_alerts` table):
  - `id` (UUID, PK)
  - `stock` (Many-to-One with `Stock`)
  - `targetPrice` (BigDecimal) - target price threshold.
  - `isTriggered` (Boolean) - true if alert conditions have fired.
  - `alertType` (Enum: `ABOVE`, `BELOW`)
- **`Notification`** (`notifications` table):
  - `id` (UUID, PK)
  - `message` (String) - body content.
  - `isRead` (Boolean) - true if read by the client user.
  - `timestamp` (Instant)

---

## ⚙️ Setup & Configuration

### 1. Prerequisites
- **Java**: JDK 17 installed
- **Maven**: Maven 3.8+ installed
- **Database**: A running PostgreSQL instance

### 2. Database Connection Settings
Define your database properties inside the `backend/src/main/resources/application.properties` (or custom active profiles like `application-dev.properties`):

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/riseup_db
spring.datasource.username=your_postgres_username
spring.datasource.password=your_postgres_password
spring.datasource.driver-class-name=org.postgresql.Driver

# Flyway configuration
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
```

### 3. Build the Application
Compile the codebase, run unit tests, and packages the target executable jar file:
```bash
mvn clean install
```

### 4. Run the Server
Launch the Spring Boot server (running on port `8080` by default):
```bash
mvn spring-boot:run
```

---

## 🔌 API Documentation

### REST API Contracts (Swagger UI)
Once the server is running, you can explore the complete interactive OpenAPI/Swagger REST documentation at:
- **URL**: `http://localhost:8080/swagger-ui/index.html`

### Live WebSockets (STOMP Endpoints)
The real-time market data socket connects on:
- **WS Endpoint**: `ws://localhost:8080/ws-marketdata`
- **Subscription Channels**:
  - Live Ticker Feeds: `/topic/ticks`
  - Index Ticker Bar updates: `/topic/indices`
  - Portfolio updates: `/user/queue/portfolio`
