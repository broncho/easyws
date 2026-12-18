package org.dromara.easyws.cluster;

import org.dromara.easyws.session.SessionRecord;

import java.util.List;
import java.util.Optional;

public interface SessionDirectory {

    void save(SessionRecord record);

    Optional<SessionRecord> find(String sessionId);

    void delete(String sessionId);

    List<SessionRecord> findBySubject(String subject);

    List<SessionRecord> list();
}
