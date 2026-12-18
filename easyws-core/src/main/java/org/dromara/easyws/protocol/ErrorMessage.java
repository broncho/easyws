package org.dromara.easyws.protocol;

public record ErrorMessage(String id, String code, String message) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.ERROR;
    }
}
