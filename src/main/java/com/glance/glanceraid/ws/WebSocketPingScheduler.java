package com.glance.glanceraid.ws;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketPingScheduler {

    private static final long PING_INTERVAL_MS = 30_000;

    private final GameWebSocketHandler gameWebSocketHandler;

    @Scheduled(fixedDelay = PING_INTERVAL_MS)
    public void ping() {
        gameWebSocketHandler.pingAll();
    }
}