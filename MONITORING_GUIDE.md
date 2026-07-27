# Monitoring, Observability & Performance Analytics Guide

This guide explains the setup, topology, alerting thresholds, metric catalogs, and troubleshooting steps for the enterprise monitoring stack of the RiseUp Stock Brokerage Platform.

---

## 1. Monitoring & Observability Architecture

```mermaid
graph TD
    subgraph Host ["Host Platform (Spring Boot Application)"]
        App["RiseUp Backend (:5027)"]
        Actuator["Actuator Endpoints (/actuator/prometheus)"]
        Micrometer["Micrometer Registry / Observation Registry"]
        App --> Actuator
        App --> Micrometer
    end

    subgraph Exporters ["Prometheus Exporters"]
        PgExp["PostgreSQL Exporter (:9187)"]
        RedExp["Redis Exporter (:9121)"]
        KafExp["Kafka Exporter (:9308)"]
        NodeExp["Node Exporter (:9100)"]
        cAdv["cAdvisor Container (:8081)"]
    end

    subgraph Prometheus_Stack ["Core Monitoring Infrastructure"]
        Prom["Prometheus Server (:9090)"]
        Alert["Alertmanager (:9093)"]
        Graf["Grafana Dashboard (:3000)"]
    end

    Prom -->|Scrapes Metrics| Actuator
    Prom -->|Scrapes Metrics| PgExp
    Prom -->|Scrapes Metrics| RedExp
    Prom -->|Scrapes Metrics| KafExp
    Prom -->|Scrapes Metrics| NodeExp
    Prom -->|Scrapes Metrics| cAdv

    Prom -->|Sends Alerts| Alert
    Alert -->|Dispatches Webhook| App
    Graf -->|Queries Metrics| Prom
```

---

## 2. Quick Start Configuration

### A. Start the Infrastructure Stack
Run the following docker-compose command in the root project folder to spin up Node Exporter, cAdvisor, PostgreSQL/Redis/Kafka exporters, Prometheus, and Grafana:

```bash
docker compose -f docker-compose.yml -f docker-compose.monitoring.yml up -d
```

### B. Access Dashboards & Consoles
- **Prometheus Scraper**: [http://localhost:9090](http://localhost:9090)
- **Alertmanager**: [http://localhost:9093](http://localhost:9093)
- **Grafana Visualization**: [http://localhost:3000](http://localhost:3000) (Default user: `admin`, password: `admin`)
- **cAdvisor Metrics**: [http://localhost:8081](http://localhost:8081)

---

## 3. Metrics Directory & PromQL Queries

The application exposes the following key metrics catalog:

| Metric Name | Type | Description | Sample PromQL Query |
| :--- | :--- | :--- | :--- |
| `jvm_memory_used_bytes` | Gauge | Memory usage | `jvm_memory_used_bytes{area="heap"}` |
| `process_cpu_usage` | Gauge | Application CPU load | `process_cpu_usage` |
| `http_server_requests_seconds_count` | Counter | Total processed HTTP calls | `rate(http_server_requests_seconds_count[1m])` |
| `riseup_auth_register_total` | Counter | Total registered users | `riseup_auth_register_total` |
| `riseup_trading_orders_placed_total` | Counter | Total orders created | `riseup_trading_orders_placed_total` |
| `riseup_revenue_today_total` | Gauge | Today's revenue | `riseup_revenue_today_total` |
| `riseup_sla_violations` | Counter | Latency target violations | `riseup_sla_violations{operation="login"}` |

---

## 4. Alert Thresholds & Routing Configuration

Active alert triggers defined in `prometheus.rules.yml`:

- **PostgreSQL Down** (`pg_up == 0`): Triggered instantly if connection fails. Severity: `CRITICAL`.
- **Redis Cache Down** (`redis_up == 0`): Triggered if Redis cache cannot be reached. Severity: `CRITICAL`.
- **Kafka Down** (`kafka_brokers == 0`): Triggered if active brokers count is 0. Severity: `CRITICAL`.
- **High CPU Load** (`process_cpu_usage > 0.90`): CPU stays above 90% for >1 minute. Severity: `WARNING`.
- **JVM Heap Exhaustion** (`jvm_memory_used_bytes / jvm_memory_max_bytes > 0.90`): Heap usage is above 90%. Severity: `WARNING`.
- **High HTTP 5xx Rate** (`rate(http_server_requests{status=~"5.*"}[1m]) > 0.1`): More than 0.1 error responses per second. Severity: `CRITICAL`.

### Alertmanager Receivers
All firing alerts are routed to:
- **Email**: configured to dispatch alerts directly to `admin@riseup.com` (using standard SMTP server host).
- **Application Webhook**: sends payload calls to `http://host.docker.internal:5027/api/admin/system/alerts/webhook`, logging Alertmanager alarms natively in the admin platform panel.

---

## 5. Actuator Endpoint Directory & Security

All actuator endpoints are configured in `application.properties`:
- `management.endpoints.web.exposure.include=health,info,prometheus,metrics`

### Public Paths
The following paths are accessible publicly without auth (to support container healthchecks and Prometheus scraping):
- `/actuator/health`
- `/actuator/health/liveness`
- `/actuator/health/readiness`
- `/actuator/info`
- `/actuator/prometheus`

### Protected Paths
- `/actuator/metrics` and all other actuator paths require user role authentication `ROLE_ADMIN`.
- Highly sensitive endpoints like `/actuator/env`, `/actuator/beans`, and `/actuator/heapdump` are completely **disabled/unexposed** for security.

---

## 6. Troubleshooting Observability Issues

### Exporters show "connection refused" in Prometheus targets
- Verify that the target containers are in the same docker bridge network as Prometheus.
- If scraping host resources, use `host.docker.internal` instead of `localhost` inside configurations.

### Prometheus metrics are empty
- Verify that `micrometer-registry-prometheus` is present in the classpath and that `management.prometheus.metrics.export.enabled=true` is set.

### High cardinality memory warnings
- Ensure that custom observations from `ObservationRegistry` only use low-cardinality keys like `operation`, `status`, `module`, `topic` or `cache`. Do not append User IDs or Session IDs as Prometheus metrics tags.

---

## 7. Platform Log Level Strategy

To maintain operational visibility while preventing logs from overwhelming disks and network layers, the RiseUp Platform enforces the following Log Level guidelines:

### `TRACE` (Local Debugging Only)
- **Use Case**: Deep internal method tracing, query executions details, socket frame dumps.
- **Rules**: Never enable in production or shared environments. Generates massive log volume.

### `DEBUG` (Development Inspection)
- **Use Case**: Detailed business logic paths, service interaction updates, serialization states.
- **Rules**: Default level for dev environments. Disabled in production. Useful for pinpointing logical flaws.

### `INFO` (Platform & Business Events)
- **Use Case**: Startup flags, initialization complete markers, service lifecycle boundaries, high-level business workflow completions (e.g. order placed successfully).
- **Rules**: Standard default production log level. Provides the operational baseline without details of payloads.

### `WARN` (Recoverable Errors & Retries)
- **Use Case**: Circuit breaker state changes (e.g. TRIP / HALF-OPEN), resilience retry triggers, API response fallback triggers, invalid inputs/validation exceptions (4xx).
- **Rules**: Always enabled in production. Useful for tracking system stress states that are handled automatically.

### `ERROR` (Actionable Platform Outages)
- **Use Case**: Dead letter events (outbox/Kafka failures after retries), database down, cluster network failures, unhandled runtime exceptions (5xx).
- **Rules**: Always enabled in production. Alerts are hooked directly to error log patterns to notify operations for instant human intervention.

