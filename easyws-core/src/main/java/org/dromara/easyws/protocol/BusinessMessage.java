package org.dromara.easyws.protocol;

import tools.jackson.databind.JsonNode;

public record BusinessMessage(String id, String type, JsonNode payload) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.BUSINESS;
    }
}
