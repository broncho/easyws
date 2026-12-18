package org.dromara.easyws.cluster.memory;

import org.dromara.easyws.cluster.SessionDirectory;
import org.dromara.easyws.session.SessionRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemorySessionDirectory implements SessionDirectory {

    private final Map<String, SessionRecord> sessions = new ConcurrentHashMap<>();

    @Override
    public void save(SessionRecord record) {
        sessions.put(record.sessionId(), record);
    }

    @Override
    public Optional<SessionRecord> find(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }

    @Override
    public void delete(String sessionId) {
        sessions.remove(sessionId);
    }

    @Override
    public List<SessionRecord> findBySubject(String subject) {
        List<SessionRecord> matches = new ArrayList<>();
        for (SessionRecord record : sessions.values()) {
            if (subject.equals(record.subject())) {
                matches.add(record);
            }
        }
        return matches;
    }

    @Override
    public List<SessionRecord> list() {
        return List.copyOf(sessions.values());
    }
}
