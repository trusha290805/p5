package com.example.trading;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/** Optional outward event relay; use an outbox/CDC relay in production for atomicity. */
@Component @ConditionalOnProperty(name="app.kafka.enabled", havingValue="true")
class KafkaEventPublisher {
  private final KafkaTemplate<String,String> kafka;
  KafkaEventPublisher(KafkaTemplate<String,String> kafka) { this.kafka = kafka; }
  Mono<Void> publish(DomainEvent event) { return Mono.fromFuture(kafka.send("trading.events", event.aggregateId(), event.type() + ":" + event.payload()).toCompletableFuture()).then(); }
}
