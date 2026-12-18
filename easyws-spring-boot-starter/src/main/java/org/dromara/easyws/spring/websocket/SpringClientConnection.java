package org.dromara.easyws.spring.websocket;

import org.dromara.easyws.session.ClientConnection;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;

public final class SpringClientConnection implements ClientConnection {

    private final WebSocketSession session;

    public SpringClientConnection(WebSocketSession session) {
        this.session = session;
    }

    @Override
    public String connectionId() {
        return session.getId();
    }

    @Override
    public void send(String text) {
        synchronized (session) {
            if (!session.isOpen()) {
                throw new IllegalStateException("connection closed");
            }
            try {
                session.sendMessage(new TextMessage(text));
            } catch (IOException ex) {
                throw new IllegalStateException("failed to send websocket message", ex);
            }
        }
    }

    @Override
    public void close() {
        synchronized (session) {
            if (session.isOpen()) {
                try {
                    session.close();
                } catch (IOException ex) {
                    throw new IllegalStateException("failed to close websocket", ex);
                }
            }
        }
    }

    @Override
    public boolean isOpen() {
        return session.isOpen();
    }
}
