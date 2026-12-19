package io.github.broncho.protocol.message;

import io.github.broncho.protocol.Envelope;
import io.github.broncho.protocol.MessageKind;
import io.github.broncho.protocol.payload.AuthPayload;

public record AuthMessage(String id, AuthPayload payload) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.AUTH;
    }
}
