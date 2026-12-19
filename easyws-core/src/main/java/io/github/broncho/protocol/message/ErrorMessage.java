package io.github.broncho.protocol.message;

import io.github.broncho.protocol.Envelope;
import io.github.broncho.protocol.MessageKind;

public record ErrorMessage(String id, String replyTo, String code, String message) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.ERROR;
    }
}
