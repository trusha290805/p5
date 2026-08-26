# High-Performance Stock Trading Platform

A runnable Month 5 learning project built as a Java 21/Spring Boot WebFlux modular monolith. It demonstrates reactive APIs, real-time market streams, an in-process price-time matching engine, CQRS-style read projections, event storage, optional Kafka publication, Redis/Mongo infrastructure, monitoring, delivery assets, and a safe simulated market feed.

It is **not** a brokerage or production matching system. There is no authentication, money reservation, regulatory handling, durable book recovery, exchange connectivity, or audit-grade outbox yet.

## Quick start

Prerequisites: Java 21, Maven 3.9+, and optionally Docker Desktop.

```powershell
mvn test
mvn spring-boot:run
```

The app still accepts orders if Mongo/Kafka/Redis are absent; the generated demo feed is built in. For event storage and message infrastructure:

```powershell
mvn package
docker compose up --build
```

Open `http://localhost:8080/actuator/health` and Prometheus metrics at `http://localhost:8080/actuator/prometheus`.

## API examples

Place a resting sell, then a crossing buy (the buy executes at the resting sell price):

```powershell
curl.exe -X POST http://localhost:8080/api/v1/orders -H "Content-Type: application/json" -d '{"symbol":"ACME","side":"SELL","price":99.50,"quantity":100,"accountId":"maker-1"}'
curl.exe -X POST http://localhost:8080/api/v1/orders -H "Content-Type: application/json" -d '{"symbol":"ACME","side":"BUY","price":100.00,"quantity":40,"accountId":"taker-1"}'
curl.exe http://localhost:8080/api/v1/portfolios/taker-1
```

Order body:

```json
{"symbol":"ACME","side":"BUY","price":100.00,"quantity":10,"accountId":"demo-account"}
```

`GET /api/v1/orders/{id}` returns a command-side order view. `GET /api/v1/portfolios/{accountId}` returns a simple portfolio projection.

### Streaming protocol

SSE: `curl.exe -N "http://localhost:8080/api/v1/market-data/stream?symbol=ACME"`

WebSocket endpoint: `ws://localhost:8080/ws/market-data`. Each server message is text JSON:

```json
{"type":"tick","symbol":"ACME","price":"100.05","volume":108}
```

The MVP broadcasts all symbols on WebSocket; client subscriptions and authentication belong in the production backlog.

## Repository map

```text
src/main/java/.../OrderBook.java      price-time matching core
src/main/java/.../TradingService.java command/query coordination and demo feed
src/main/java/.../ApiController.java  reactive REST and SSE
src/main/java/.../WebSocketConfig.java WebSocket endpoint
src/main/java/.../EventStore.java     Mongo event persistence
compose.yaml                          local Mongo, Redis, Kafka, app
deploy/k8s/app.yaml                   example Kubernetes workload
load-tests/k6-orders.js               k6 ramp test
docs/                                 architecture and reporting guidance
```

## Build, test, benchmark

```powershell
mvn verify
k6 run load-tests/k6-orders.js
docker build -t trading-platform:local .
kubectl apply -f deploy/k8s/app.yaml
```

The k6 test needs a running app. Its thresholds are intentionally omitted: capture a baseline in your own environment and fill in [`docs/performance-report-template.md`](docs/performance-report-template.md). No sample metric in this repository is presented as an achieved result.

## Cloud-native integration notes

- `CONFIG_SERVER_URL` optionally enables Spring Cloud Config (defaults to `http://localhost:8888`).
- `EUREKA_ENABLED=true` and `EUREKA_URL=...` enable discovery when the deployment is split.
- `KAFKA_EVENTS_ENABLED=true` enables the sample Kafka relay on topic `trading.events`.
- Resilience4j is configured for an eventual external market-feed adapter. The demo feed intentionally needs no third party.
- Put Spring Cloud Gateway at the platform edge after extracting independently deployable services; this MVP avoids a self-routing gateway.

## Screenshots to capture

1. Start Compose and capture `/actuator/health` returning `UP`.
2. Open the SSE URL in a terminal and capture moving `ACME` ticks.
3. Submit the two example orders and capture the second response containing a trade.
4. Capture `/actuator/prometheus` and your k6 terminal summary; paste run details into the performance report template.

## Production TODOs

- Validate users/accounts, authorization, balances, limits, and idempotency keys before accepting orders.
- Persist order books and use event snapshots, ordered replays, a transactional outbox, schema registry, and consumer de-duplication.
- Use fixed-point/integer price representation, market/stop order policy, cancellation/amendment flows, and self-trade prevention.
- Replace demo ticks with licensed exchange adapters protected by timeouts, circuit breakers, retries, backpressure, and data-quality checks.
- Add distributed tracing, dashboards/alerts, secrets management, ingress/TLS, HPA, backups, RBAC, and exchange/regulatory controls.
