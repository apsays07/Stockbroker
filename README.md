# RiseUp Stock Brokerage Platform

Welcome to the RiseUp Stock Brokerage Platform workspace. This repository contains the complete orchestration and service stack for the platform:
- **`backend`**: Enterprise-grade Spring Boot REST & WebSocket application.
- **`stockproj`**: Modern React SPA trading terminal.
- **`nginx`**: Production Ingress Gateway (Reverse Proxy, Gzip, Rate Limiter, Load Balancer).
- **`monitoring`**: Prometheus & Grafana configurations.

---

## Architectural Decision: Docker Compose Overrides over Kubernetes

Kubernetes support was intentionally removed from this repository to keep the project focused on local development, distributed backend concepts, Docker networking, NGINX load balancing, Kafka messaging, Redis caching, monitoring, and CI. 

Docker Compose overrides provide a simpler, local developer experience while still demonstrating horizontal scaling. The folder structure maps clean override layers:

```text
docker-compose.yml (Core datastores & gateway base configuration)
│
├── docker-compose.override.yml
│       Development Mode overlay (1 backend instance)
│
├── docker-compose.scale.yml
│       Horizontal Scaling overlay (3 load-balanced backend instances)
│
├── docker-compose.monitoring.yml
│       Telemetry & Prometheus/Grafana stack
│
└── docker-compose.scale.monitoring.yml
        Prometheus targets overrides for scaled mode
```

---

## Ingress Gateway & Load Balancing Architecture

The entry point of the platform is hosted on standard HTTP (80) and HTTPS (443) ports using NGINX. We support two primary orchestration patterns using native Docker Compose overlays.

### Service Topology

```mermaid
graph TD
    Client[Internet Client] -->|Port 80/443 SSL| Nginx[NGINX Gateway]
    Nginx -->|Proxy| SCG[Spring Cloud Gateway:8080]
    
    subgraph ScaleMode ["Load-Balanced Mode (scale)"]
        SCG -->|LoadBalancer| Backend1[riseup-backend-1:5027]
        SCG -->|LoadBalancer| Backend2[riseup-backend-2:5027]
        SCG -->|LoadBalancer| Backend3[riseup-backend-3:5027]
    end

    subgraph DevMode ["Development Mode (dev)"]
        SCG -->|LoadBalancer| Backend[riseup-backend:5027]
    end

    subgraph Datastores ["Core Infrastructure"]
        Backend1 & Backend2 & Backend3 & Backend -->|5432| Postgres[(PostgreSQL)]
        Backend1 & Backend2 & Backend3 & Backend -->|6379| Redis[(Redis)]
        Backend1 & Backend2 & Backend3 & Backend -->|9092| Kafka[(Kafka Broker)]
        SCG -->|Rate Limiting| Redis
    end

    subgraph Monitoring ["Monitoring Stack"]
        Prometheus[Prometheus Server] -->|Scrapes| Backend1 & Backend2 & Backend3 & Backend & SCG
        Prometheus -->|Scrapes| Nginx
        Grafana[Grafana Dashboard] -->|Queries| Prometheus
        Alertmanager[Alertmanager] <--|Alerts| Prometheus
    end

    classDef core fill:#1f3c4d,stroke:#10b981,stroke-width:2px,color:#fff;
    classDef monitor fill:#2d3748,stroke:#ed8936,stroke-width:2px,color:#a0aec0;
    class Nginx,SCG,Backend,Backend1,Backend2,Backend3,Postgres,Redis,Kafka core;
    class Prometheus,Grafana,Alertmanager monitor;
```

### Simple Architecture Overview

#### Development Mode
```text
Internet
    │
 NGINX
    │
Gateway (lb://backend)
    │
 Backend
    │
 ├── PostgreSQL
 ├── Redis
 └── Kafka
```

#### Scale Mode
```text
Internet
    │
 NGINX
    │
Gateway (lb://backend)
    │
 ├── Backend1
 ├── Backend2
 └── Backend3
        │
 ├── PostgreSQL
 ├── Redis
 └── Kafka
```

### Why Docker Compose Overrides?

Docker Compose overrides keep the base infrastructure configuration (databases, messaging, and gateway) separate from environment-specific application deployments. Development Mode starts a single backend for easier debugging, while Scale Mode replaces it with three backend instances behind NGINX without duplicating the base configuration. This approach keeps the deployment simple, modular, and easy to maintain.

---

## Setup & Running Guide

> [!NOTE]
> **Startup Time Notice:** Spring Boot performs several initialization tasks during startup (including Flyway database migrations, Kafka Admin initialization, Redis connection, SMTP verification, scheduler initialization, and market data cache warm-up). Consequently, the backend containers may require approximately 60–90 seconds before they report as healthy. NGINX is configured to start only after the backend services have successfully reported a healthy state.

Before running either stack, ensure the React SPA has been built:
```bash
# Compile and build the frontend assets
cd stockproj
npm install
npm run build
cd ..
```

### 1. Development Mode (Default)
Optimized for local development (runs a single backend, PostgreSQL, Redis, Kafka, and NGINX). Recommended for laptops with 8 GB RAM.
```bash
# Start Development Mode
docker compose up -d

# Verify all services are healthy
docker compose ps
```

### 2. Load-Balanced Mode
Runs three backend instances (`backend1`, `backend2`, `backend3`) behind NGINX using round-robin load balancing to demonstrate horizontal scaling.
```bash
# Start Load-Balanced Mode
docker compose -f docker-compose.yml -f docker-compose.scale.yml up -d

# Verify three backends are running
docker compose ps
```

### 3. Running with Monitoring (Prometheus & Grafana)
Add the monitoring stack dynamically to either mode.

- **For Development Mode + Monitoring**:
  ```bash
  docker compose -f docker-compose.yml -f docker-compose.override.yml -f docker-compose.monitoring.yml up -d
  ```
- **For Load-Balanced Mode + Monitoring**:
  ```bash
  docker compose -f docker-compose.yml -f docker-compose.scale.yml -f docker-compose.monitoring.yml -f docker-compose.scale.monitoring.yml up -d
  ```

---

## NGINX Upstream Strategy

The Nginx server configuration at [default.conf](file:///c:/Users/VICTUS/OneDrive/Documents/stockbrokerageproj2/nginx/conf.d/default.conf) includes the target block dynamically:
```nginx
include /etc/nginx/upstreams/backend.conf;
```
This allows the same NGINX configuration to be reused in both Development and Scale modes, with only the upstream definition swapped via Docker Compose volume overrides.
- [dev.conf](file:///c:/Users/VICTUS/OneDrive/Documents/stockbrokerageproj2/nginx/upstreams/dev.conf) is mounted in Dev Mode.
- [scale.conf](file:///c:/Users/VICTUS/OneDrive/Documents/stockbrokerageproj2/nginx/upstreams/scale.conf) is mounted in Scale Mode.

---

## CI Configuration Verification

The configurations are statically verified in CI (using `.github/workflows/compose-validation.yml`) and can be verified locally:
```bash
# Verify base and development overrides compile
docker compose config

# Verify load-balanced configuration merges successfully
docker compose -f docker-compose.yml -f docker-compose.scale.yml config
```
**Expected Output:**
- No YAML validation errors
- All services and references resolved successfully
- Compose merge completed

---

## Verification & Load Balancing Demonstration

### 1. Verify Load Balancing via /api/instance
The `/api/instance` endpoint is provided specifically for demonstration purposes so reviewers can visually verify NGINX round-robin routing across backend instances.

Invoke it repeatedly to witness NGINX distributing traffic.
```bash
curl -k https://localhost/api/instance
# Output example: {"instance":"backend1","hostname":"riseup-backend-1","pid":"12","timestamp":"2026-07-02T16:30:00.124Z","version":"1.0.0"}
```

**Expected Behavior:**
- Successive requests are distributed across `backend1`, `backend2`, and `backend3`.
- Over multiple requests, responses should originate from all three backend instances (exact sequences may vary depending on connection state, keep-alives, and timing).

### 2. Verify traffic reception in backend logs
Verify that each backend container is receiving traffic actively by inspecting their console logs:
```bash
# Verify instances receive requests via Compose service names
docker compose logs backend1
docker compose logs backend2
docker compose logs backend3
```

### 3. Inspect NGINX Logs for Trace IDs
All client requests route through NGINX and get assigned a correlation Trace ID (`request_id`). We log the upstream address handling each trace:
```bash
docker compose logs nginx
```
Example Log Output:
```text
172.18.0.1 - - [02/Jul/2026:16:30:00 +0000] "GET /api/instance HTTP/1.1" 200 120 "-" "curl/7.81.0" request_id="f5d2b8ca81bc" upstream_addr="172.18.0.5:5027" upstream_status="200"
172.18.0.1 - - [02/Jul/2026:16:30:01 +0000] "GET /api/instance HTTP/1.1" 200 120 "-" "curl/7.81.0" request_id="c8f12a3d0f5e" upstream_addr="172.18.0.6:5027" upstream_status="200"
172.18.0.1 - - [02/Jul/2026:16:30:02 +0000] "GET /api/instance HTTP/1.1" 200 120 "-" "curl/7.81.0" request_id="a7b45c9d123e" upstream_addr="172.18.0.7:5027" upstream_status="200"
```

### 4. Load-Testing (Concurrency Validation)
Verify the stability and round-robin load distribution under heavy concurrent load using `ab` (ApacheBench) or `wrk`:
```bash
# Perform 1000 requests with 20 concurrent connections
ab -n 1000 -c 20 -k https://localhost/api/instance
```
Observe in NGINX logs that requests are evenly divided across the three backend instances.

### 5. Performance Verification
While the load test runs, inspect the container system resources:
```bash
docker stats
```
**Expected Output:**
- All three backend containers (`backend1`, `backend2`, `backend3`) receive CPU usage and log traffic.
- Resource usage remains stable and evenly distributed during the load test.

### 6. Prometheus target validation
Open `http://localhost:9090/targets` to verify Prometheus target discovery:
- In Dev Mode, `spring-actuator` displays 1 target: `backend:5027`
- In Scale Mode, `spring-actuator` displays 3 targets: `backend1:5027`, `backend2:5027`, and `backend3:5027`

---

## Convenience Commands (Makefile)

Reviewers can leverage the provided `Makefile` targets to manage the orchestration stack:
- **`make dev`**: Launch Development Mode.
- **`make scale`**: Launch Load-Balanced Mode.
- **`make monitoring`**: Launch Dev Mode with monitoring.
- **`make scale-monitoring`**: Launch Load-Balanced Mode with monitoring.
- **`make down`**: Stop and remove all running containers.
- **`make logs`**: Tail container console logs.
- **`make status`**: Check health of active containers.
- **`make clean`**: Full cleanup including volume data.
