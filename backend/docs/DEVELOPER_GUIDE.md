# RiseUp Enterprise Stock Brokerage API - Developer Guide

Welcome to the RiseUp Developer Guide. This document provides instructions for authentication, real-time WebSocket messaging, API versioning, and the future development roadmap.

---

## 🚀 Platform Information

- **Name**: RiseUp Enterprise Stock Brokerage Platform
- **Version**: v1.0
- **License**: Apache 2.0
- **Contact**: RiseUp Engineering Team

---

## 🔑 Authentication Instructions & JWT Usage Guide

RiseUp uses state-of-the-art JWT (JSON Web Token) bearer authentication to protect APIs. 

### Step 1: Login to Obtain Tokens
Send a POST request to `/api/auth/login` containing your email and password.
- **Request Endpoint**: `POST /api/auth/login`
- **Request Payload**:
  ```json
  {
    "email": "john.doe@example.com",
    "password": "SecurePass123!"
  }
  ```
- **Response**: The server sets an HTTP-only, secure `access_token` and `refresh_token` in cookies, and returns user details.

### Step 2: Accessing Protected Endpoints
Although the web application relies on cookies, clients can also use HTTP headers for authentication:
- **Header**: `Authorization`
- **Format**: `Bearer <JWT_ACCESS_TOKEN>`

In the **Swagger UI**, click on the **Authorize** button on the top right, and paste your JWT token into the text area.

---

## 🏷️ API Versioning

- **REST Endpoints**: Public REST APIs are hosted under `/api`. Standard versioning prefixes (e.g. `/api/v1/...`) are applied to endpoints subject to structural modifications (like IPO services).
- **Streaming Endpoints**: Real-time event streams are served over WebSockets under `/ws` and `/ws-connect`.

---

## 🔌 WebSocket & STOMP Messaging Guide

The RiseUp platform broadcasts real-time updates over WebSockets. We support both raw WebSockets and STOMP message-brokering protocols.

### 1. Raw WebSocket Endpoint (Market Indices)
Establishes a connection to stream real-time index data (NIFTY, SENSEX, etc.).
- **Endpoint**: `/ws/indices`
- **Connection URL**: `ws://localhost:5027/ws/indices`
- **Flow**: Server periodically pushes JSON map of live indexes.

### 2. STOMP WebSocket Connection (Client Subscriptions & Publications)
For user portfolios, order status notifications, and custom price alert updates, establish a STOMP connection.
- **Connection Endpoint**: `/ws-connect`
- **Connection URL**: `ws://localhost:5027/ws-connect` (supports SockJS fallback)

#### Subscriptions (Client Listens):
- **`/ws/stocks`**: Market stock price updates.
- **`/ws/top-movers`**: Top gainers/losers updates.
- **`/ws/market-overview`**: General market snapshots and session status.
- **`/user/queue/notifications`**: Real-time alerts and user-specific notifications.

#### Publishing (Client Sends):
- **`/app/orders`**: Clients can publish commands directly to trigger trading desk activities.

---

## 📅 Future API Roadmap

- **v1.1 OMS Enhancement**: Margin trading support, OCO (One-Cancels-the-Other) orders, and GTT (Good-Till-Triggered) order placement.
- **v2.0 Analytics Suite**: AI-driven portfolio health scoring, asset correlation analyses, and predictive trend metrics.
- **Webhooks**: Outbound webhooks supporting secure merchant notifications upon order execution.
