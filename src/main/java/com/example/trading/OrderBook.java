package com.example.trading;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/** Price-time priority book. A per-symbol lock keeps matching deterministic and low contention. */
final class OrderBook {
  private final NavigableMap<java.math.BigDecimal, Deque<Order>> bids = new TreeMap<>(Comparator.reverseOrder());
  private final NavigableMap<java.math.BigDecimal, Deque<Order>> asks = new TreeMap<>();
  private final ReentrantLock lock = new ReentrantLock();

  List<Trade> submit(Order incoming) {
    lock.lock();
    try {
      List<Trade> trades = new ArrayList<>(); Order working = incoming;
      NavigableMap<java.math.BigDecimal, Deque<Order>> opposite = working.side() == Side.BUY ? asks : bids;
      while (working.remaining() > 0 && !opposite.isEmpty() && crosses(working, opposite.firstKey())) {
        Deque<Order> queue = opposite.firstEntry().getValue(); Order resting = queue.removeFirst();
        long qty = Math.min(working.remaining(), resting.remaining());
        Order restingFilled = resting.fill(qty); working = working.fill(qty);
        trades.add(new Trade(UUID.randomUUID().toString(), working.symbol(), resting.price(), qty,
          working.side() == Side.BUY ? working.id() : resting.id(), working.side() == Side.SELL ? working.id() : resting.id(), java.time.Instant.now()));
        if (restingFilled.remaining() > 0) queue.addFirst(restingFilled);
        if (queue.isEmpty()) opposite.pollFirstEntry();
      }
      if (working.remaining() > 0) book(working);
      return trades;
    } finally { lock.unlock(); }
  }
  private boolean crosses(Order order, java.math.BigDecimal best) { return order.side() == Side.BUY ? order.price().compareTo(best) >= 0 : order.price().compareTo(best) <= 0; }
  private void book(Order order) { (order.side() == Side.BUY ? bids : asks).computeIfAbsent(order.price(), x -> new ArrayDeque<>()).addLast(order); }
}
