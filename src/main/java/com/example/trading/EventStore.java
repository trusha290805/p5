package com.example.trading;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import java.time.Instant;
import java.util.UUID;

interface DomainEventRepository extends ReactiveMongoRepository<DomainEvent, String> {}
@Component class EventStore {
  private final DomainEventRepository repo;
  EventStore(DomainEventRepository repo) { this.repo = repo; }
  Mono<DomainEvent> append(String type, String aggregateId, Object payload) {
    return repo.save(new DomainEvent(UUID.randomUUID().toString(), type, aggregateId, Instant.now(), payload));
  }
}
