package io.github.broncho.protocol.message;

import io.github.broncho.protocol.Envelope;
import io.github.broncho.protocol.MessageKind;
import tools.jackson.databind.JsonNode;

public record ApplicationMessage(String id, String type, JsonNode payload) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.APPLICATION;
    }
}
