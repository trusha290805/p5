package com.example.trading;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

enum Side { BUY, SELL }
enum OrderStatus { NEW, PARTIALLY_FILLED, FILLED, CANCELLED, REJECTED }
record PlaceOrder(String symbol, Side side, BigDecimal price, long quantity, String accountId) {}
record Order(String id, String symbol, Side side, BigDecimal price, long quantity, long remaining, String accountId, OrderStatus status, Instant createdAt) {
  static Order from(PlaceOrder p) { return new Order(UUID.randomUUID().toString(), p.symbol(), p.side(), p.price(), p.quantity(), p.quantity(), p.accountId(), OrderStatus.NEW, Instant.now()); }
  Order fill(long qty) { long left = remaining - qty; return new Order(id,symbol,side,price,quantity,left,accountId,left == 0 ? OrderStatus.FILLED : OrderStatus.PARTIALLY_FILLED,createdAt); }
}
record Trade(String id, String symbol, BigDecimal price, long quantity, String buyOrderId, String sellOrderId, Instant occurredAt) {}
record MarketTick(String symbol, BigDecimal price, long volume, Instant timestamp) {}
record Portfolio(String accountId, String symbol, long position, BigDecimal averageCost, BigDecimal realizedPnl) {}
@Document("domain_events") record DomainEvent(@Id String id, String type, String aggregateId, Instant occurredAt, Object payload) {}
