package io.github.broncho.protocol.message;

import io.github.broncho.protocol.Envelope;
import io.github.broncho.protocol.MessageKind;

public record ReconnectMessage(String id, String sessionId, String reconnectToken) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.RECONNECT;
    }
}
