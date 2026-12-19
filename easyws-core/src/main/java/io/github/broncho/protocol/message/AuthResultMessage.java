package io.github.broncho.protocol.message;

import io.github.broncho.protocol.Envelope;
import io.github.broncho.protocol.MessageKind;
import io.github.broncho.protocol.payload.AuthResultPayload;

public record AuthResultMessage(String id, String replyTo, AuthResultPayload payload) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.AUTH_RESULT;
    }
}
