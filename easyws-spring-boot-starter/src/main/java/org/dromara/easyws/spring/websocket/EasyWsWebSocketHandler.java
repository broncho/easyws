package org.dromara.easyws.spring.websocket;

import org.dromara.easyws.engine.EasyWsEngine;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class EasyWsWebSocketHandler extends TextWebSocketHandler {

    private final EasyWsEngine engine;
    private final Map<String, SpringClientConnection> connections = new ConcurrentHashMap<>();

    public EasyWsWebSocketHandler(EasyWsEngine engine) {
        this.engine = engine;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        SpringClientConnection connection = new SpringClientConnection(session);
        connections.put(session.getId(), connection);
        boolean arrivedViaWss = Boolean.TRUE.equals(session.getAttributes().get(EasyWsHandshakeInterceptor.ARRIVED_VIA_WSS));
        engine.onOpen(connection, arrivedViaWss);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        SpringClientConnection connection = connections.get(session.getId());
        if (connection != null) {
            engine.onText(connection, message.getPayload());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        SpringClientConnection connection = connections.remove(session.getId());
        if (connection != null) {
            engine.onClose(connection);
        }
    }
}
