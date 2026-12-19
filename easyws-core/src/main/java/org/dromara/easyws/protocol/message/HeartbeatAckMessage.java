package org.dromara.easyws.protocol.message;

import org.dromara.easyws.protocol.Envelope;
import org.dromara.easyws.protocol.MessageKind;

public record HeartbeatAckMessage(String id, String replyTo, boolean ok) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.HEARTBEAT_ACK;
    }
}
