package org.dromara.easyws.engine;

import org.dromara.easyws.auth.AuthUser;
import org.dromara.easyws.auth.Authenticator;
import org.dromara.easyws.cluster.DeliveryCommand;
import org.dromara.easyws.cluster.DeliveryResult;
import org.dromara.easyws.cluster.DirectoryWriteException;
import org.dromara.easyws.cluster.NodeDeliveryBus;
import org.dromara.easyws.cluster.SessionDirectory;
import org.dromara.easyws.config.EasyWsSettings;
import org.dromara.easyws.dispatch.ApplicationMessageContext;
import org.dromara.easyws.dispatch.ApplicationMessageHandler;
import org.dromara.easyws.protocol.Envelope;
import org.dromara.easyws.protocol.codec.EnvelopeCodec;
import org.dromara.easyws.protocol.codec.MissingIdException;
import org.dromara.easyws.protocol.codec.UnknownKindException;
import org.dromara.easyws.protocol.message.ApplicationMessage;
import org.dromara.easyws.protocol.message.AuthMessage;
import org.dromara.easyws.protocol.message.AuthResultMessage;
import org.dromara.easyws.protocol.message.CloseMessage;
import org.dromara.easyws.protocol.message.ErrorMessage;
import org.dromara.easyws.protocol.message.HeartbeatAckMessage;
import org.dromara.easyws.protocol.message.HeartbeatMessage;
import org.dromara.easyws.protocol.message.ReconnectMessage;
import org.dromara.easyws.protocol.payload.AuthPayload;
import org.dromara.easyws.protocol.payload.AuthResultPayload;
import org.dromara.easyws.session.ClientConnection;
import org.dromara.easyws.session.SessionRecord;
import org.dromara.easyws.session.local.LocalConnectionRegistry;
import org.dromara.easyws.session.local.ReconnectTokens;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class EasyWsEngine implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(EasyWsEngine.class);

    private final EasyWsSettings settings;
    private final SessionDirectory directory;
    private final NodeDeliveryBus deliveryBus;
    private final List<Authenticator> authenticators;
    private final List<ApplicationMessageHandler> handlers;
    private final EnvelopeCodec codec;
    private final LocalConnectionRegistry registry = new LocalConnectionRegistry();
    private final Map<String, ConnectionState> states = new ConcurrentHashMap<>();
    private final Clock clock;
    private final ScheduledExecutorService scheduler;

    public EasyWsEngine(
            EasyWsSettings settings,
            SessionDirectory directory,
            NodeDeliveryBus deliveryBus,
            List<Authenticator> authenticators,
            List<ApplicationMessageHandler> handlers,
            EnvelopeCodec codec,
            Clock clock
    ) {
        this.settings = settings;
        this.directory = directory;
        this.deliveryBus = deliveryBus;
        this.authenticators = List.copyOf(authenticators);
        this.handlers = List.copyOf(handlers);
        this.codec = codec;
        this.clock = clock;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "easyws-engine");
            thread.setDaemon(true);
            return thread;
        });
        this.deliveryBus.start(this::onDeliveryCommand);
        long tickMs = Math.max(200L, Math.min(settings.heartbeatInterval().toMillis(), settings.authTimeout().toMillis()) / 2);
        this.scheduler.scheduleAtFixedRate(this::tick, tickMs, tickMs, TimeUnit.MILLISECONDS);
    }

    public void onOpen(ClientConnection connection, boolean arrivedViaWss) {
        if (registry.openCount() >= settings.maxConnections()) {
            sendError(connection, null, "too_many_connections", "connection limit reached");
            connection.close();
            return;
        }
        registry.registerOpen(connection);
        states.put(connection.connectionId(), new ConnectionState(clock.instant(), arrivedViaWss));
        log.debug("connection opened id={}", connection.connectionId());
    }

    public void onText(ClientConnection connection, String text) {
        ConnectionState state = states.get(connection.connectionId());
        if (state == null) {
            return;
        }
        Envelope envelope;
        try {
            envelope = codec.parse(text);
        } catch (MissingIdException ex) {
            sendError(connection, null, "missing_id", "message id is required");
            return;
        } catch (UnknownKindException ex) {
            sendError(connection, ex.messageId(), "unknown_kind", "unknown message kind");
            return;
        } catch (RuntimeException ex) {
            sendError(connection, null, "invalid_envelope", "message is not a valid envelope");
            return;
        }
        if (envelope instanceof AuthMessage message) {
            handleAuth(connection, state, message);
        } else if (envelope instanceof ReconnectMessage message) {
            handleReconnect(connection, state, message);
        } else if (envelope instanceof HeartbeatMessage message) {
            handleHeartbeat(connection, state, message);
        } else if (envelope instanceof CloseMessage message) {
            handleClose(connection, state, message);
        } else if (envelope instanceof ApplicationMessage message) {
            handleApplication(connection, state, message);
        } else {
            sendError(connection, envelope.id(), "unexpected_kind", "kind is reserved for the server");
        }
    }

    public void onClose(ClientConnection connection) {
        ConnectionState state = states.remove(connection.connectionId());
        Optional<String> sessionId = registry.sessionOf(connection.connectionId());
        registry.unbindConnection(connection.connectionId());
        if (state == null || state.sessionId == null || state.closedByServer) {
            return;
        }
        if (sessionId.isEmpty() || !sessionId.get().equals(state.sessionId)) {
            return;
        }
        retainSession(state.sessionId);
    }

    public DeliveryResult sendToSession(String sessionId, Envelope message) {
        Optional<SessionRecord> found = directory.find(sessionId);
        if (found.isEmpty() || !found.get().connected()) {
            return DeliveryResult.undelivered(sessionId);
        }
        SessionRecord record = found.get();
        String json = codec.write(normalizeOutbound(message));
        if (settings.nodeId().equals(record.nodeId())) {
            return writeLocal(sessionId, json);
        }
        DeliveryCommand command = new DeliveryCommand(
                UUID.randomUUID().toString(),
                settings.nodeId(),
                sessionId,
                json,
                DeliveryCommand.DELIVER
        );
        return deliveryBus.deliver(record.nodeId(), command);
    }

    public List<DeliveryResult> sendToSubject(String subject, Envelope message) {
        Envelope outbound = normalizeOutbound(message);
        List<DeliveryResult> results = new ArrayList<>();
        for (SessionRecord record : directory.findBySubject(subject)) {
            if (record.connected() && !record.retainExpired(clock.instant())) {
                results.add(sendToSession(record.sessionId(), outbound));
            }
        }
        return results;
    }

    public List<String> onlineSessions(String subject) {
        List<String> sessionIds = new ArrayList<>();
        for (SessionRecord record : directory.findBySubject(subject)) {
            if (record.connected()) {
                sessionIds.add(record.sessionId());
            }
        }
        return sessionIds;
    }

    public Optional<SessionRecord> findSession(String sessionId) {
        return directory.find(sessionId);
    }

    public boolean arrivedViaWss(String connectionId) {
        ConnectionState state = states.get(connectionId);
        return state != null && state.arrivedViaWss;
    }

    public void closeSession(String sessionId) {
        endSession(sessionId, true);
    }

    public LocalConnectionRegistry registry() {
        return registry;
    }

    @Override
    public void close() {
        scheduler.shutdownNow();
        deliveryBus.stop();
    }

    private void handleAuth(ClientConnection connection, ConnectionState state, AuthMessage message) {
        if (state.authenticated) {
            sendError(connection, message.id(), "already_authenticated", "connection is already authenticated");
            return;
        }
        AuthPayload payload = message.payload();
        if (payload == null) {
            sendAuthFailure(connection, message.id(), "invalid_auth");
            return;
        }
        String authType = payload.authType();
        if (authType == null || (!"basic".equals(authType) && !"token".equals(authType))) {
            sendAuthFailure(connection, message.id(), "invalid_auth");
            return;
        }
        Authenticator authenticator = authenticators.stream()
                .filter(candidate -> candidate.supports(authType))
                .findFirst()
                .orElse(null);
        Optional<AuthUser> user = authenticator == null || payload.credential() == null
                ? Optional.empty()
                : authenticator.authenticate(payload.credential());
        String subject = user.map(AuthUser::subject).orElse(null);
        if (subject == null || subject.isBlank()) {
            log.info("authentication rejected connection={} authType={}", connection.connectionId(), authType);
            sendAuthFailure(connection, message.id(), "authentication_failed");
            return;
        }
        establishSession(connection, state, message.id(), subject, authType);
    }

    private void establishSession(
            ClientConnection connection,
            ConnectionState state,
            String requestId,
            String subject,
            String authType
    ) {
        String sessionId = ReconnectTokens.newSessionId();
        String reconnectToken = ReconnectTokens.newToken();
        SessionRecord record = new SessionRecord(
                sessionId,
                subject,
                authType,
                settings.nodeId(),
                ReconnectTokens.hash(reconnectToken),
                null,
                true
        );
        try {
            directory.save(record);
        } catch (RuntimeException ex) {
            log.warn("session directory write failed connection={}", connection.connectionId());
            sendAuthFailure(connection, requestId, "directory_unavailable");
            return;
        }
        bindAuthenticated(connection, state, sessionId, subject);
        sendAuthSuccess(connection, requestId, sessionId, subject, reconnectToken);
        log.info("session authenticated session={} subject={} authType={}", sessionId, subject, authType);
    }

    private void handleReconnect(ClientConnection connection, ConnectionState state, ReconnectMessage message) {
        if (state.authenticated) {
            sendError(connection, message.id(), "already_authenticated", "connection is already authenticated");
            return;
        }
        String sessionId = message.sessionId();
        String reconnectToken = message.reconnectToken();
        if (sessionId == null || reconnectToken == null) {
            sendAuthFailure(connection, message.id(), "reconnect_rejected");
            return;
        }
        Optional<SessionRecord> found = directory.find(sessionId);
        Instant now = clock.instant();
        if (found.isEmpty()
                || found.get().retainExpired(now)
                || !ReconnectTokens.matches(reconnectToken, found.get().reconnectTokenHash())) {
            sendAuthFailure(connection, message.id(), "reconnect_rejected");
            return;
        }
        SessionRecord current = found.get();
        if (!settings.nodeId().equals(current.nodeId()) && current.connected()) {
            deliveryBus.deliver(current.nodeId(), new DeliveryCommand(
                    UUID.randomUUID().toString(),
                    settings.nodeId(),
                    sessionId,
                    null,
                    DeliveryCommand.TAKEOVER
            ));
        }
        registry.findBySession(sessionId).ifPresent(old -> {
            ConnectionState oldState = states.get(old.connectionId());
            if (oldState != null) {
                oldState.closedByServer = true;
            }
            registry.unbindConnection(old.connectionId());
            states.remove(old.connectionId());
            old.close();
        });
        String nextToken = ReconnectTokens.newToken();
        SessionRecord updated = new SessionRecord(
                current.sessionId(),
                current.subject(),
                current.authType(),
                settings.nodeId(),
                ReconnectTokens.hash(nextToken),
                null,
                true
        );
        try {
            directory.save(updated);
        } catch (RuntimeException ex) {
            sendAuthFailure(connection, message.id(), "directory_unavailable");
            return;
        }
        bindAuthenticated(connection, state, sessionId, current.subject());
        sendAuthSuccess(connection, message.id(), sessionId, current.subject(), nextToken);
        log.info("session reconnected session={} subject={}", sessionId, current.subject());
    }

    private void handleHeartbeat(ClientConnection connection, ConnectionState state, HeartbeatMessage message) {
        if (!state.authenticated) {
            sendError(connection, message.id(), "unauthenticated", "authentication required");
            return;
        }
        state.lastHeartbeat = clock.instant();
        send(connection, new HeartbeatAckMessage(newMessageId(), message.id(), true));
    }

    private void handleClose(ClientConnection connection, ConnectionState state, CloseMessage message) {
        if (!state.authenticated || state.sessionId == null) {
            connection.close();
            return;
        }
        state.closedByServer = true;
        endSession(state.sessionId, true);
    }

    private void handleApplication(ClientConnection connection, ConnectionState state, ApplicationMessage message) {
        if (!state.authenticated || state.sessionId == null) {
            sendError(connection, message.id(), "unauthenticated", "authentication required");
            return;
        }
        if (codec.payloadBytes(message.payload()) > settings.maxPayloadBytes()) {
            sendError(connection, message.id(), "payload_too_large", "application payload exceeds the configured limit");
            return;
        }
        if (message.type() == null) {
            sendError(connection, message.id(), "missing_type", "application message type is required");
            return;
        }
        ApplicationMessageHandler handler = handlers.stream()
                .filter(candidate -> candidate.supports(message.type()))
                .findFirst()
                .orElse(null);
        if (handler == null) {
            sendError(connection, message.id(), "unhandled", "no handler accepted this message");
            return;
        }
        ApplicationMessageContext context = new ApplicationMessageContext(
                state.sessionId,
                state.subject,
                message.type(),
                message.payload(),
                message.id()
        );
        try {
            handler.handle(context);
        } catch (RuntimeException ex) {
            log.info("application handler failed session={} type={}", state.sessionId, message.type());
            sendError(connection, message.id(), "handler_failed", "application handler failed");
        }
    }

    private boolean onDeliveryCommand(DeliveryCommand command) {
        if (DeliveryCommand.TAKEOVER.equals(command.action())) {
            registry.findBySession(command.sessionId()).ifPresent(connection -> {
                ConnectionState state = states.get(connection.connectionId());
                if (state != null) {
                    state.closedByServer = true;
                }
                registry.unbindConnection(connection.connectionId());
                states.remove(connection.connectionId());
                connection.close();
            });
            return true;
        }
        return writeLocal(command.sessionId(), command.envelopeJson()).delivered();
    }

    private DeliveryResult writeLocal(String sessionId, String json) {
        Optional<ClientConnection> connection = registry.findBySession(sessionId);
        if (connection.isEmpty()) {
            return DeliveryResult.undelivered(sessionId);
        }
        try {
            connection.get().send(json);
            return DeliveryResult.delivered(sessionId);
        } catch (RuntimeException ex) {
            return DeliveryResult.undelivered(sessionId);
        }
    }

    private void bindAuthenticated(ClientConnection connection, ConnectionState state, String sessionId, String subject) {
        state.authenticated = true;
        state.sessionId = sessionId;
        state.subject = subject;
        state.lastHeartbeat = clock.instant();
        registry.bind(sessionId, subject, connection);
    }

    private void retainSession(String sessionId) {
        directory.find(sessionId).ifPresent(record -> {
            if (!settings.nodeId().equals(record.nodeId())) {
                return;
            }
            SessionRecord retained = record.withNode(
                    record.nodeId(),
                    false,
                    clock.instant().plus(settings.reconnectRetain())
            );
            try {
                directory.save(retained);
            } catch (DirectoryWriteException ex) {
                log.warn("failed to retain session={}", sessionId);
            }
        });
    }

    private void endSession(String sessionId, boolean closeConnection) {
        Optional<ClientConnection> connection = registry.findBySession(sessionId);
        registry.removeSession(sessionId);
        directory.delete(sessionId);
        connection.ifPresent(client -> {
            ConnectionState state = states.get(client.connectionId());
            if (state != null) {
                state.closedByServer = true;
                state.sessionId = null;
            }
            registry.unbindConnection(client.connectionId());
            states.remove(client.connectionId());
            if (closeConnection) {
                client.close();
            }
        });
    }

    private void tick() {
        Instant now = clock.instant();
        for (ClientConnection connection : registry.openConnections()) {
            ConnectionState state = states.get(connection.connectionId());
            if (state == null) {
                continue;
            }
            if (!state.authenticated && now.isAfter(state.openedAt.plus(settings.authTimeout()))) {
                state.closedByServer = true;
                registry.unbindConnection(connection.connectionId());
                states.remove(connection.connectionId());
                connection.close();
                continue;
            }
            if (state.authenticated) {
                long allowed = settings.heartbeatInterval().multipliedBy(settings.heartbeatAllowedMisses()).toMillis();
                if (now.toEpochMilli() - state.lastHeartbeat.toEpochMilli() > allowed) {
                    String sessionId = state.sessionId;
                    state.closedByServer = true;
                    registry.unbindConnection(connection.connectionId());
                    states.remove(connection.connectionId());
                    connection.close();
                    if (sessionId != null) {
                        retainSession(sessionId);
                    }
                }
            }
        }
        for (SessionRecord record : directory.list()) {
            if (record.retainExpired(now)) {
                directory.delete(record.sessionId());
            }
        }
    }

    private Envelope normalizeOutbound(Envelope message) {
        if (message instanceof ApplicationMessage application
                && (application.id() == null || application.id().isBlank())) {
            return new ApplicationMessage(newMessageId(), application.type(), application.payload());
        }
        return message;
    }

    private void sendAuthSuccess(
            ClientConnection connection,
            String requestId,
            String sessionId,
            String subject,
            String reconnectToken
    ) {
        send(connection, new AuthResultMessage(
                newMessageId(),
                requestId,
                AuthResultPayload.success(sessionId, subject, reconnectToken)
        ));
    }

    private void sendAuthFailure(ClientConnection connection, String requestId, String code) {
        send(connection, new AuthResultMessage(newMessageId(), requestId, AuthResultPayload.failure(code)));
    }

    private void sendError(ClientConnection connection, String requestId, String code, String message) {
        String replyTo = requestId == null || requestId.isBlank() ? null : requestId;
        send(connection, new ErrorMessage(newMessageId(), replyTo, code, message));
    }

    private void send(ClientConnection connection, Envelope envelope) {
        if (connection.isOpen()) {
            connection.send(codec.write(envelope));
        }
    }

    private static String newMessageId() {
        return UUID.randomUUID().toString();
    }

    private static final class ConnectionState {
        private final Instant openedAt;
        private final boolean arrivedViaWss;
        private volatile boolean authenticated;
        private volatile boolean closedByServer;
        private volatile String sessionId;
        private volatile String subject;
        private volatile Instant lastHeartbeat;

        private ConnectionState(Instant openedAt, boolean arrivedViaWss) {
            this.openedAt = openedAt;
            this.arrivedViaWss = arrivedViaWss;
            this.lastHeartbeat = openedAt;
        }
    }
}
