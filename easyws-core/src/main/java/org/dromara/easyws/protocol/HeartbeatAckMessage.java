package org.dromara.easyws.protocol;

public record HeartbeatAckMessage(String id, boolean ok) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.HEARTBEAT_ACK;
    }
}
