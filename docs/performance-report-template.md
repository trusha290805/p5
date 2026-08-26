# Performance report — template

> Do not state these as achieved results until a run has been captured.

| Field | Value |
|---|---|
| Commit / image | |
| Environment (CPU, RAM, JVM) | |
| Infrastructure versions | |
| Test data / symbols | |
| k6 scenario and duration | |
| Request rate | |
| p50 / p95 / p99 latency | |
| Error rate | |
| JVM heap / GC pause | |
| Mongo, Kafka, Redis metrics | |
| Matching correctness checks | |

Attach the k6 JSON summary, Prometheus graphs, and profiler flame graph. Benchmark the matching engine separately with JMH before claiming matching throughput.
