package org.dromara.easyws.protocol;

public record HeartbeatMessage(String id) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.HEARTBEAT;
    }
}
