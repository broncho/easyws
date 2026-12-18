package org.dromara.easyws.protocol;

public record CloseMessage(String id) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.CLOSE;
    }
}
