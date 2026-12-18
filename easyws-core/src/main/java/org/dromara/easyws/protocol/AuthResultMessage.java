package org.dromara.easyws.protocol;

public record AuthResultMessage(String id, AuthResultPayload payload) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.AUTH_RESULT;
    }
}
