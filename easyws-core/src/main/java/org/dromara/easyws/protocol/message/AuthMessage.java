package org.dromara.easyws.protocol.message;

import org.dromara.easyws.protocol.Envelope;
import org.dromara.easyws.protocol.MessageKind;
import org.dromara.easyws.protocol.payload.AuthPayload;

public record AuthMessage(String id, AuthPayload payload) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.AUTH;
    }
}
