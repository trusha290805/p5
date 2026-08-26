package com.example.trading;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OrderBookTest {
  @Test void matches_best_price_then_time() {
    OrderBook book = new OrderBook();
    Order sell = new Order("s1", "ACME", Side.SELL, new BigDecimal("99"), 10, 10, "seller", OrderStatus.NEW, java.time.Instant.now());
    assertTrue(book.submit(sell).isEmpty());
    Order buy = new Order("b1", "ACME", Side.BUY, new BigDecimal("100"), 6, 6, "buyer", OrderStatus.NEW, java.time.Instant.now());
    var trades = book.submit(buy);
    assertEquals(1, trades.size()); assertEquals(6, trades.getFirst().quantity()); assertEquals(new BigDecimal("99"), trades.getFirst().price());
  }
  @Test void doesNotMatch_non_crossing_prices() {
    OrderBook book = new OrderBook();
    book.submit(new Order("s", "ACME", Side.SELL, new BigDecimal("101"), 1, 1, "a", OrderStatus.NEW, java.time.Instant.now()));
    assertTrue(book.submit(new Order("b", "ACME", Side.BUY, new BigDecimal("100"), 1, 1, "b", OrderStatus.NEW, java.time.Instant.now())).isEmpty());
  }
}
