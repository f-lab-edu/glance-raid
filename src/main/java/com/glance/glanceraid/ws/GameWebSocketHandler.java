package com.glance.glanceraid.ws;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.PingMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Slf4j
@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    // 메시지 하나를 보내는 데 허용할 최대 시간(ms), 전송 대기 중 쌓아둘 수 있는 최대 크기(byte)
    private static final int SEND_TIME_LIMIT_MS = 10_000;
    private static final int BUFFER_SIZE_LIMIT_BYTES = 64 * 1024;

    // 세션 ID → 동시 전송이 보호된 세션
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        WebSocketSession safeSession = new ConcurrentWebSocketSessionDecorator(
                session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT_BYTES);
        sessions.put(session.getId(), safeSession);
        log.info("WS 연결: id={}, 현재 접속자={}", session.getId(), sessions.size());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        String payload = message.getPayload();
        log.info("WS 수신: {}", payload);

        WebSocketSession safeSession = sessions.get(session.getId());
        if (safeSession != null) {
            safeSession.sendMessage(new TextMessage("echo: " + payload));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        log.info("WS 끊김: id={}, 현재 접속자={}", session.getId(), sessions.size());
    }

    // 접속자 전원에게 메시지 보내기
    public void broadcast(String message) {
        TextMessage textMessage = new TextMessage(message);
        for (WebSocketSession session : sessions.values()) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(textMessage);
                }
            } catch (Exception e) {
                // 한 명의 전송 실패가 다른 사람에게 가는 알림을 막지 않도록 세션별로 처리
                log.warn("WS 전송 실패: id={}", session.getId(), e);
            }
        }
    }

    // 접속자 전원에게 ping 보내기 (유휴 연결 끊김 방지)
    public void pingAll() {
        for (WebSocketSession session : sessions.values()) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(new PingMessage());
                }
            } catch (Exception e) {
                log.warn("WS ping 실패: id={}", session.getId(), e);
            }
        }
    }
}