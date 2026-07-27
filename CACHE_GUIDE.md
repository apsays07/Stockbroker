# RiseUp Platform Caching & Performance Optimization Guide

This document explains the caching topology, database separation, key designs, eviction strategies, and architectural policies implemented in the RiseUp Platform.

## Redis Database Separation

To ease monitoring and scaling, the Redis connection is split logically into three dedicated databases on the same host:

| Database | Responsibility | Key Prefix | Client Configuration |
| :--- | :--- | :--- | :--- |
| **DB 0** | Spring Cache (`@Cacheable`) | `cache:<cache-name>::<key>` | `cacheConnectionFactory` |
| **DB 1** | Rate Limiting (API request limits) | `ratelimit:<action>:<id>` | `rateLimitConnectionFactory` |
| **DB 2** | Distributed Lock (Cache stampede prevention) | `lock:<resource>` | `lockConnectionFactory` |

---

## Spring Cache Configurations (DB 0)

### Cache Regions & TTL Policies

TTLs are configured granularly based on data volatility:

| Cache Region | Target Queries | TTL | Eviction Triggers |
| :--- | :--- | :--- | :--- |
| `market-data` | Top Gainers, Top Losers, Indices | 5 seconds | Legitimate evicts via background scheduler execution. |
| `market-overview` | Aggregated market numbers | 15 seconds | Scheduler execution clears overview cache. |
| `stock-details` | Single stock metadata | 5 seconds | Evicted by scheduler updates. |
| `stock-search` | Search query paginated results | 5 seconds | Evicted by scheduler updates. |
| `portfolio-summary` | User portfolio summary totals | 30 seconds | Evicted on Buy/Sell order completion and trade adjustments. |
| `portfolio-holdings` | User portfolio holdings list | 30 seconds | Evicted on Buy/Sell order completion. |
| `watchlist` | User watchlist list | 300 seconds (5 min) | Evicted on adding/removing stock from watchlist. |
| `watchlist-summary` | Watchlist count/summaries | 300 seconds (5 min) | Evicted on adding/removing stock. |
| `wallet` | Wallet balance & summaries | 30 seconds | Evicted on deposit/withdrawal or trade settlement. |
| `dashboard` | User dashboard snapshots | 30 seconds | Evicted when trades are made or notifications are read. |
| `notifications` | Notification counts & summaries | 30 seconds | Evicted on marking notifications read or deleted. |
| `admin-dashboard` | Admin analytics summary | 30 seconds | Evicted on major events. |

---

## Key Prefix Schemes

- **Rate Limiting**: `ratelimit:<endpoint>:<identifier>` (e.g. `ratelimit:login:email@domain.com` or `ratelimit:register:ip:127.0.0.1`).
- **Locks**: `lock:<resource-name>` (e.g. `lock:market:overview`).
- **Caches**: `cache:<cache-name>::<custom-key>` (e.g. `cache:stock-details::AAPL`).

---

## Distributed Lock Design

To prevent **Cache Stampede** (where multiple concurrent requests try to compute and populate an expired cache key concurrently), a lightweight distributed locking pattern is utilized:
1. When a cache miss occurs, the application attempts to acquire a Redis lock for the target resource in **DB 2** (`SET lock:resource random_val NX PX 5000`).
2. Only the single request acquiring the lock computes the value and updates the cache.
3. Other competing requests wait or fall back gracefully to direct PostgreSQL read, releasing the lock once completed.

---

## What Should NEVER Be Cached

1. **Passwords & Security Tokens**: Raw password hashes or current JWT signing parameters.
2. **Audit Trails & Security Logs**: Write-only actions must always write directly to the database.
3. **Pending Verification Secrets**: OTP codes (stored hashed in the database with strict rate limit and attempts check).
4. **Intermediate Trade Execution States**: Orders currently matching in the trade execution pipeline.
