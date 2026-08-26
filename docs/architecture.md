# Architecture

This is a deliberately deployable **modular monolith**: it has the bounded contexts and external contracts of a trading platform without pretending a learning project needs six separately operated services.

```text
REST / WebSocket / SSE → WebFlux API → command handler → price-time order book
                                            │                 │
                                      Mongo event store     CQRS read projections
                                            │
                                      Kafka event topic (optional)
Market demo / exchange adapter → reactive tick sink → WebSocket + SSE clients
```

`OrderBook` owns one lock per symbol, so unrelated symbols match concurrently while a single symbol remains deterministic. Books are memory-resident for latency; production recovery must rebuild them from an event snapshot plus ordered events.

## Production boundaries

- Mongo stores the event log. The sample uses a best-effort fallback if Mongo is unavailable to make local learning possible; remove that fallback and use an outbox/CDC relay before money is at risk.
- Kafka relay is feature-flagged (`KAFKA_EVENTS_ENABLED=true`). Use schema-registry-backed Avro/Protobuf, idempotent consumers, partitions keyed by symbol, and an outbox transaction in production.
- Redis is provisioned for quote/cache projections. Add TTL/versioned cache-aside at a read model boundary; do not cache an order-book write path.
- Spring Config and Eureka clients are optional, allowing Config Server/service discovery when this monolith is split. Gateway is intentionally an edge deployment concern: put Spring Cloud Gateway in front when services are separated, rather than route this application to itself.
- The included Resilience4j dependency/config is for external market-feed adapters; demo ticks never call a network exchange.
