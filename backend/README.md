# RiseUp Stock Brokerage - Spring Boot Backend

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
