package com.example.trading;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.HandlerMapping;
import org.springframework.web.reactive.config.EnableWebFlux;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.server.support.WebSocketHandlerAdapter;
import java.util.Map;

@Configuration @EnableWebFlux
class WebSocketConfig {
  @Bean HandlerMapping webSocketMapping(WebSocketHandler marketSocket) { var mapping = new SimpleUrlHandlerMapping(); mapping.setUrlMap(Map.of("/ws/market-data", marketSocket)); mapping.setOrder(-1); return mapping; }
  @Bean WebSocketHandler marketSocket(TradingService trading) { return session -> session.send(trading.ticks(null).map(t -> session.textMessage("{\"type\":\"tick\",\"symbol\":\"" + t.symbol() + "\",\"price\":\"" + t.price() + "\",\"volume\":" + t.volume() + "}"))); }
  @Bean WebSocketHandlerAdapter handlerAdapter() { return new WebSocketHandlerAdapter(); }
}
