package org.dromara.easyws.protocol;

public record AuthMessage(String id, AuthPayload payload) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.AUTH;
    }
}
