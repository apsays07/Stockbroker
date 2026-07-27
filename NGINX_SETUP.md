# RiseUp Ingress Gateway Setup & Architecture Guide (Phase 22)

This document provides setup instructions, architectural explanations, production hardening guidelines, and the long-term evolution path for the ingress layer of the RiseUp Stock Brokerage Platform.

---

## 1. Architecture Overview

In Phase 22, we transition the RiseUp Platform from direct host-port binding to an isolated multi-network structure fronted by a production-ready NGINX gateway.

```
                  ┌────────────────────────────────────────┐
                  │            Public Internet             │
                  └───────────────────┬────────────────────┘
                                      │
                                      ▼ [Ports 80 & 443]
                  ┌────────────────────────────────────────┐
                  │              NGINX Ingress             │  ◄── [monitoring-network]
                  │       (SSL Term, Gzip, rate-limit)       │      Scrapes stub_status
                  └───────────────────┬────────────────────┘
                                      │
                                      ▼ [frontend-network]
          ┌───────────────────────────┼───────────────────────────┐
          ▼                           ▼                           ▼
┌───────────────────┐       ┌───────────────────┐       ┌───────────────────┐
│     backend1      │       │     backend2      │       │     backend3      │
│ (Spring Boot:5027)│       │ (Spring Boot:5027)│       │ (Spring Boot:5027)│
└─────────┬─────────┘       └─────────┬─────────┘       └─────────┬─────────┘
          │                           │                           │
          └───────────────────────────┼───────────────────────────┘
                                      │ [backend-network]
          ┌───────────────────────────┴───────────────────────────┐
          ▼                           ▼                           ▼
┌───────────────────┐       ┌───────────────────┐       ┌───────────────────┐
│    PostgreSQL     │       │       Redis       │       │    Kafka Broker   │
│      (:5432)      │       │      (:6379)      │       │      (:9092)      │
└───────────────────┘       └───────────────────┘       └───────────────────┘
```

### Network Topology Boundaries
1. **`frontend-network`**: Restricts traffic between NGINX and backend instances. Backend ports are not published to the host machine.
2. **`backend-network`**: Connects backend instances securely to databases, cache clusters, and message brokers (`postgres`, `redis`, `kafka`).
3. **`monitoring-network`**: Links Prometheus, Grafana, Alertmanager, database/cache/broker exporters, and the `nginx-exporter` to query performance metrics without crossing operational boundaries.

---

## 2. Ingress & Load Balancing Configuration

### Default Load Balancer Algorithm
The gateway uses `least_conn` (Least Connections) as its default algorithm, which is highly suited for mixed REST and long-lived WebSocket traffic:
```nginx
upstream backend_upstream {
    least_conn;
    server backend1:5027 max_fails=3 fail_timeout=10s;
    server backend2:5027 max_fails=3 fail_timeout=10s;
    server backend3:5027 max_fails=3 fail_timeout=10s;
    keepalive 32;
}
```

### Alternative Configurations (Toggleable)
Inside `/etc/nginx/conf.d/default.conf`, alternate algorithms can be configured:
- **Round Robin (Default if unspecified)**: Distributes requests sequentially. Good for purely stateless, short-lived API requests.
- **IP Hash (`ip_hash;`)**: Routes clients to the same backend based on IP address. Not recommended for JWT/stateless setups.
- **Weighted Load Balancing**:
  ```nginx
  server backend1:5027 weight=2;
  server backend2:5027 weight=1;
  ```

---

## 3. Local Development Setup (Self-Signed Certificates)

Self-signed certificates are generated for local HTTPS termination at `localhost`.

### Generating Local Certificates
Helper scripts are located in `nginx/ssl/` to automate generation using `openssl`:
- **Windows (PowerShell)**:
  ```powershell
  powershell -ExecutionPolicy Bypass -File nginx/ssl/generate-certs.ps1
  ```
- **Linux/macOS (Bash)**:
  ```bash
  sh nginx/ssl/generate-certs.sh
  ```

*Note: The NGINX Dockerfile contains a build-time check to automatically generate fallback self-signed certificates if they are missing in the build context.*

---

## 4. Run & Scale the Stack

To deploy the new ingress gateway and avoid port conflicts, you must clean up any legacy standalone backend instances before launching:

```bash
# 1. Build the React SPA
cd stockproj
npm install
npm run build
cd ..

# 2. Stop legacy deployment and remove riseup-backend container
docker compose down
docker rm -f riseup-backend || true

# 3. Start the infrastructure, backends, and ingress
docker compose up --build -d

# 4. Start the monitoring stack
docker compose -f docker-compose.yml -f docker-compose.monitoring.yml up -d
```

---

## 5. Verification Guide

To check the running services, run:
```bash
# Check the container state and healthcheck status
docker compose ps

# Check logs to verify correct execution
docker logs backend1
docker logs backend2
docker logs backend3
docker logs riseup-nginx
```

---

## 6. Production Hardening Checklist & Roadmaps

### A. Health Checks Strategy
- **Passive Health Checks**: Standard NGINX uses `max_fails=3 fail_timeout=10s` to mark unresponsive nodes and route requests dynamically.
- **Active Health Probes**: Active probing (`health_check` directive) is an NGINX Plus commercial feature. In production, orchestrators or Docker Compose healthchecks should be used to terminate and restart unhealthy containers.

### B. WebSocket Sticky Sessions (Session Affinity)
Since the application uses stateless JWTs, Redis caches, and Kafka topics, sticky sessions are disabled by default. If session affinity becomes necessary:
- **OSS Option**: Enable `ip_hash` in the upstream block.
- **Commercial Option**: Use cookie-based sticky routing (NGINX Plus `sticky cookie`).
- **Distributed Option**: Utilize a Redis Pub/Sub backplane to share WebSocket connections dynamically across instances.

### C. SSL & Encryption Migration Path
1. **Public Deployments (Self-Hosted)**: Set up **Let's Encrypt** with Certbot for automated cert issuance and renew cronjobs.
2. **Cloud Deployments (AWS/GCP)**: Terminate SSL at the Application Load Balancer (ALB) level using **AWS Certificate Manager (ACM)**, forwarding plain HTTP/1.1 traffic internally.
3. **OCSP Stapling**: Enable OCSP stapling in production to speed up SSL handshake verification:
   ```nginx
   ssl_stapling on;
   ssl_stapling_verify on;
   ssl_trusted_certificate /etc/nginx/ssl/chain.pem;
   resolver 8.8.8.8 8.8.4.4 valid=300s;
   resolver_timeout 5s;
   ```

### D. Log Rotation & Storage Protection
NGINX logs can grow indefinitely in high-traffic settings. Protect host disks by:
- Using standard Linux **`logrotate`** configurations.
- Using Docker logging drivers (e.g., `json-file` with `max-size="10m"` and `max-file="3"`).
- Forwarding access and error logs to cloud aggregators (AWS CloudWatch, ElasticSearch, Datadog) using standard syslog streams.

### E. HTTP/3 & QUIC Support
For future production stages, compile/enable HTTP/3 support:
```nginx
listen 443 quic reuseport;
add_header Alt-Svc 'h3=":443"; ma=86400';
```

---

## 7. Long-Term Evolution Path (Phases 22–30)

### Cloud-Native Ingress & API Gateway Transition (Phase 23)
While explicit upstreams (`backend1`, `backend2`, `backend3`) are used in local Docker Compose for load balancing, this can be transitioned in cloud production settings by:
- Utilizing a cloud-managed **Application Load Balancer (ALB)** to automatically discover and distribute traffic across auto-scaled instances.
- Integrating an **API Gateway (e.g. Kong, Spring Cloud Gateway)** fronted by Consul/Eureka for dynamic service discovery.

```
Phase 22 [NGINX Ingress Gateway - Docker Compose]
   │
   ▼
Phase 23 [Cloud Load Balancers & Auto-Scaling Groups]
   │
   ▼
Phase 24 [API Gateway & Consul Service Discovery]
   │
   ▼
Phases 25-27 [Microservices Architecture, Saga, and Outbox Patterns]
   │
   ▼
Phase 28 [Distributed Tracing via OpenTelemetry & Jaeger]
   │
   ▼
Phase 29 [Vault Secrets Management Integration]
   │
   ▼
Phase 30 [AWS Multi-AZ Cloud Deployment & Auto-Scaling]
```
