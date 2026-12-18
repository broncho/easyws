package org.dromara.easyws.session.local;

import org.dromara.easyws.session.ClientConnection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class LocalConnectionRegistry {

    private final Map<String, ClientConnection> connections = new ConcurrentHashMap<>();
    private final Map<String, String> sessionToConnection = new ConcurrentHashMap<>();
    private final Map<String, String> connectionToSession = new ConcurrentHashMap<>();
    private final Map<String, String> sessionToSubject = new ConcurrentHashMap<>();

    public void registerOpen(ClientConnection connection) {
        connections.put(connection.connectionId(), connection);
    }

    public void bind(String sessionId, String subject, ClientConnection connection) {
        String previousConnectionId = sessionToConnection.put(sessionId, connection.connectionId());
        if (previousConnectionId != null && !previousConnectionId.equals(connection.connectionId())) {
            connectionToSession.remove(previousConnectionId);
        }
        connectionToSession.put(connection.connectionId(), sessionId);
        sessionToSubject.put(sessionId, subject);
        connections.put(connection.connectionId(), connection);
    }

    public Optional<ClientConnection> findBySession(String sessionId) {
        String connectionId = sessionToConnection.get(sessionId);
        if (connectionId == null) {
            return Optional.empty();
        }
        ClientConnection connection = connections.get(connectionId);
        if (connection == null || !connection.isOpen()) {
            return Optional.empty();
        }
        return Optional.of(connection);
    }

    public Optional<String> sessionOf(String connectionId) {
        return Optional.ofNullable(connectionToSession.get(connectionId));
    }

    public List<String> sessionsOfSubject(String subject) {
        List<String> sessionIds = new ArrayList<>();
        sessionToSubject.forEach((sessionId, boundSubject) -> {
            if (subject.equals(boundSubject) && findBySession(sessionId).isPresent()) {
                sessionIds.add(sessionId);
            }
        });
        return sessionIds;
    }

    public Optional<ClientConnection> findConnection(String connectionId) {
        return Optional.ofNullable(connections.get(connectionId));
    }

    public void unbindConnection(String connectionId) {
        String sessionId = connectionToSession.remove(connectionId);
        if (sessionId != null) {
            sessionToConnection.remove(sessionId, connectionId);
            sessionToSubject.remove(sessionId);
        }
        connections.remove(connectionId);
    }

    public void removeSession(String sessionId) {
        String connectionId = sessionToConnection.remove(sessionId);
        sessionToSubject.remove(sessionId);
        if (connectionId != null) {
            connectionToSession.remove(connectionId);
        }
    }

    public int openCount() {
        return connections.size();
    }

    public List<ClientConnection> openConnections() {
        return List.copyOf(connections.values());
    }
}
