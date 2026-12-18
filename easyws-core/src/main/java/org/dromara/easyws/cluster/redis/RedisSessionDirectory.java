package org.dromara.easyws.cluster.redis;

import io.lettuce.core.AbstractRedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;
import org.dromara.easyws.cluster.DirectoryWriteException;
import org.dromara.easyws.cluster.SessionDirectory;
import org.dromara.easyws.session.SessionRecord;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class RedisSessionDirectory implements SessionDirectory, AutoCloseable {

    private final StatefulRedisConnection<String, String> connection;
    private final RedisCommands<String, String> commands;
    private final String prefix;

    public RedisSessionDirectory(AbstractRedisClient client, String prefix) {
        this.connection = LettuceConnections.connect(client);
        this.commands = connection.sync();
        this.prefix = prefix;
    }

    @Override
    public void save(SessionRecord record) {
        try {
            Optional<SessionRecord> previous = find(record.sessionId());
            previous.ifPresent(old -> {
                if (!old.subject().equals(record.subject())) {
                    commands.srem(subjectKey(old.subject()), record.sessionId());
                }
            });
            commands.hset(sessionKey(record.sessionId()), Map.of(
                    "sessionId", record.sessionId(),
                    "subject", record.subject(),
                    "authType", nullToEmpty(record.authType()),
                    "nodeId", record.nodeId(),
                    "reconnectTokenHash", record.reconnectTokenHash(),
                    "retainUntil", record.retainUntil() == null ? "" : record.retainUntil().toString(),
                    "connected", Boolean.toString(record.connected())
            ));
            commands.sadd(subjectKey(record.subject()), record.sessionId());
            commands.sadd(indexKey(), record.sessionId());
        } catch (RuntimeException ex) {
            throw new DirectoryWriteException("failed to write session directory", ex);
        }
    }

    @Override
    public Optional<SessionRecord> find(String sessionId) {
        Map<String, String> values = commands.hgetall(sessionKey(sessionId));
        if (values == null || values.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(read(values));
    }

    @Override
    public void delete(String sessionId) {
        find(sessionId).ifPresent(record -> commands.srem(subjectKey(record.subject()), sessionId));
        commands.del(sessionKey(sessionId));
        commands.srem(indexKey(), sessionId);
    }

    @Override
    public List<SessionRecord> findBySubject(String subject) {
        Set<String> ids = commands.smembers(subjectKey(subject));
        List<SessionRecord> records = new ArrayList<>();
        if (ids == null) {
            return records;
        }
        for (String id : ids) {
            find(id).ifPresent(records::add);
        }
        return records;
    }

    @Override
    public List<SessionRecord> list() {
        Set<String> ids = commands.smembers(indexKey());
        List<SessionRecord> records = new ArrayList<>();
        if (ids == null) {
            return records;
        }
        for (String id : ids) {
            find(id).ifPresent(records::add);
        }
        return records;
    }

    @Override
    public void close() {
        connection.close();
    }

    private SessionRecord read(Map<String, String> values) {
        String retain = values.get("retainUntil");
        return new SessionRecord(
                values.get("sessionId"),
                values.get("subject"),
                values.get("authType"),
                values.get("nodeId"),
                values.get("reconnectTokenHash"),
                retain == null || retain.isBlank() ? null : Instant.parse(retain),
                Boolean.parseBoolean(values.get("connected"))
        );
    }

    private String sessionKey(String sessionId) {
        return prefix + ":session:" + sessionId;
    }

    private String subjectKey(String subject) {
        return prefix + ":subject:" + subject;
    }

    private String indexKey() {
        return prefix + ":sessions";
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
