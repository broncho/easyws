package org.dromara.easyws.protocol.message;

import org.dromara.easyws.protocol.Envelope;
import org.dromara.easyws.protocol.MessageKind;
import tools.jackson.databind.JsonNode;

public record ApplicationMessage(String id, String type, JsonNode payload) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.APPLICATION;
    }
}
