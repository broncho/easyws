package org.dromara.easyws.protocol.message;

import org.dromara.easyws.protocol.Envelope;
import org.dromara.easyws.protocol.MessageKind;

public record ErrorMessage(String id, String replyTo, String code, String message) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.ERROR;
    }
}
