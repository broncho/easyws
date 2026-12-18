package org.dromara.easyws.dispatch;

import tools.jackson.databind.JsonNode;

public record BusinessMessageContext(
        String sessionId,
        String subject,
        String type,
        JsonNode payload,
        String messageId
) {
}
