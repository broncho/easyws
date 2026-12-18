package org.dromara.easyws.config;

import java.time.Duration;
import java.util.List;

public record EasyWsSettings(
        String nodeId,
        Duration authTimeout,
        Duration heartbeatInterval,
        int heartbeatAllowedMisses,
        Duration reconnectRetain,
        int maxPayloadBytes,
        int maxConnections,
        Duration deliveryTimeout,
        boolean clusterEnabled
) {
    public static EasyWsSettings defaults(String nodeId) {
        return new EasyWsSettings(
                nodeId,
                Duration.ofSeconds(10),
                Duration.ofSeconds(15),
                2,
                Duration.ofSeconds(60),
                64 * 1024,
                10_000,
                Duration.ofSeconds(2),
                false
        );
    }

    public EasyWsSettings {
        if (nodeId == null || nodeId.isBlank()) {
            throw new IllegalArgumentException("nodeId is required");
        }
        if (heartbeatAllowedMisses < 1) {
            throw new IllegalArgumentException("heartbeatAllowedMisses must be at least 1");
        }
        if (maxPayloadBytes < 1) {
            throw new IllegalArgumentException("maxPayloadBytes must be positive");
        }
    }

    public List<String> validate() {
        return List.of();
    }
}
