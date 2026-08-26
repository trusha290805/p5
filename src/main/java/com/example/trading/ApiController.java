package com.example.trading;

import java.time.Duration;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1")
class ApiController {
  private final TradingService trading;
  ApiController(TradingService trading) { this.trading = trading; }
  @PostMapping("/orders") Mono<Map<String,Object>> place(@RequestBody PlaceOrder request) { return trading.place(request); }
  @GetMapping("/orders/{id}") Mono<Order> order(@PathVariable String id) { return trading.order(id).switchIfEmpty(Mono.error(new NotFound("order not found"))); }
  @GetMapping("/portfolios/{accountId}") Flux<Portfolio> portfolio(@PathVariable String accountId) { return trading.portfolio(accountId); }
  @GetMapping(value="/market-data/stream", produces=MediaType.TEXT_EVENT_STREAM_VALUE)
  Flux<ServerSentEvent<MarketTick>> sse(@RequestParam(required=false) String symbol) { return trading.ticks(symbol).map(t -> ServerSentEvent.builder(t).event("tick").build()); }
}
@RestControllerAdvice class Errors {
  @ExceptionHandler({IllegalArgumentException.class}) @ResponseStatus(org.springframework.http.HttpStatus.BAD_REQUEST) Map<String,String> bad(Exception e) { return Map.of("code", "VALIDATION_ERROR", "message", e.getMessage()); }
  @ExceptionHandler(NotFound.class) @ResponseStatus(org.springframework.http.HttpStatus.NOT_FOUND) Map<String,String> missing(Exception e) { return Map.of("code", "NOT_FOUND", "message", e.getMessage()); }
}
class NotFound extends RuntimeException { NotFound(String message) { super(message); } }
