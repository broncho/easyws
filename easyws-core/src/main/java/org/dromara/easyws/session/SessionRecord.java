package org.dromara.easyws.session;

import java.time.Instant;

public record SessionRecord(
        String sessionId,
        String subject,
        String authType,
        String nodeId,
        String reconnectTokenHash,
        Instant retainUntil,
        boolean connected
) {
    public SessionRecord withNode(String newNodeId, boolean nowConnected, Instant newRetainUntil) {
        return new SessionRecord(sessionId, subject, authType, newNodeId, reconnectTokenHash, newRetainUntil, nowConnected);
    }

    public SessionRecord withReconnectHash(String hash) {
        return new SessionRecord(sessionId, subject, authType, nodeId, hash, retainUntil, connected);
    }

    public boolean retainExpired(Instant now) {
        return !connected && retainUntil != null && !now.isBefore(retainUntil);
    }
}
