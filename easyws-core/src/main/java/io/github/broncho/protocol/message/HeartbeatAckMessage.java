package io.github.broncho.protocol.message;

import io.github.broncho.protocol.Envelope;
import io.github.broncho.protocol.MessageKind;

public record HeartbeatAckMessage(String id, String replyTo, boolean ok) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.HEARTBEAT_ACK;
    }
}
