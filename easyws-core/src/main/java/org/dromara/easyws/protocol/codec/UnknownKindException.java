package org.dromara.easyws.protocol.codec;

public final class UnknownKindException extends RuntimeException {

    private final String messageId;

    public UnknownKindException(String messageId) {
        super("unknown message kind");
        this.messageId = messageId;
    }

    public String messageId() {
        return messageId;
    }
}
