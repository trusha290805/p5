package com.example.trading;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

@Service
class TradingService {
  private final Map<String, OrderBook> books = new ConcurrentHashMap<>();
  private final Map<String, Order> orders = new ConcurrentHashMap<>();
  private final Map<String, Portfolio> portfolios = new ConcurrentHashMap<>();
  private final Sinks.Many<MarketTick> ticks = Sinks.many().multicast().onBackpressureBuffer(10_000, false);
  private final EventStore events;
  TradingService(EventStore events) { this.events = events; startDemoFeed(); }

  Mono<Map<String,Object>> place(PlaceOrder request) {
    validate(request); Order submitted = Order.from(request); orders.put(submitted.id(), submitted);
    List<Trade> trades = books.computeIfAbsent(submitted.symbol(), s -> new OrderBook()).submit(submitted);
    // Project every affected order, including the pre-existing resting order.
    trades.forEach(t -> {
      orders.computeIfPresent(t.buyOrderId(), (id, o) -> o.fill(t.quantity()));
      orders.computeIfPresent(t.sellOrderId(), (id, o) -> o.fill(t.quantity()));
      applyTrade(t);
    });
    Order finalOrder = orders.get(submitted.id()); emit(new MarketTick(submitted.symbol(), submitted.price(), submitted.quantity(), Instant.now()));
    return events.append("OrderPlaced", submitted.id(), submitted).onErrorResume(e -> Mono.empty())
      .thenMany(Flux.fromIterable(trades).flatMap(t -> events.append("TradeExecuted", t.id(), t).onErrorResume(e -> Mono.empty())))
      .then(Mono.just(Map.of("order", finalOrder, "trades", trades)));
  }
  Mono<Order> order(String id) { return Mono.justOrEmpty(orders.get(id)); }
  Flux<Portfolio> portfolio(String account) { return Flux.fromIterable(portfolios.values()).filter(p -> p.accountId().equals(account)); }
  Flux<MarketTick> ticks(String symbol) { return ticks.asFlux().filter(t -> symbol == null || t.symbol().equalsIgnoreCase(symbol)); }
  void emit(MarketTick tick) { ticks.tryEmitNext(tick); }
  private void applyTrade(Trade t) {
    Order buy = orders.get(t.buyOrderId()), sell = orders.get(t.sellOrderId());
    updatePosition(buy.accountId(), t.symbol(), t.quantity(), t.price()); updatePosition(sell.accountId(), t.symbol(), -t.quantity(), t.price());
  }
  private void updatePosition(String account, String symbol, long delta, BigDecimal price) {
    String key = account + ":" + symbol;
    portfolios.compute(key, (k, old) -> {
      long prior = old == null ? 0 : old.position(), now = prior + delta;
      BigDecimal avg = old == null || prior == 0 || (prior > 0) != (delta > 0) ? price : old.averageCost();
      return new Portfolio(account, symbol, now, avg, old == null ? BigDecimal.ZERO : old.realizedPnl());
    });
  }
  private void startDemoFeed() {
    Map<String, BigDecimal> prices = new ConcurrentHashMap<>(Map.of("ACME", new BigDecimal("100.00"), "MEGA", new BigDecimal("250.00")));
    Flux.interval(Duration.ofSeconds(1)).subscribe(n -> prices.replaceAll((symbol, price) -> {
      BigDecimal next = price.add(BigDecimal.valueOf((n % 5 - 2) * 0.05)); emit(new MarketTick(symbol, next, 100 + n % 50, Instant.now())); return next;
    }));
  }
  private static void validate(PlaceOrder r) {
    if (r.symbol() == null || r.symbol().isBlank() || r.accountId() == null || r.accountId().isBlank() || r.side() == null || r.quantity() <= 0 || r.price() == null || r.price().signum() <= 0)
      throw new IllegalArgumentException("symbol, accountId, side, positive price and quantity are required");
  }
}
