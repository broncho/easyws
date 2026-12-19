package io.github.broncho.protocol.message;

import io.github.broncho.protocol.Envelope;
import io.github.broncho.protocol.MessageKind;

public record CloseMessage(String id) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.CLOSE;
    }
}
