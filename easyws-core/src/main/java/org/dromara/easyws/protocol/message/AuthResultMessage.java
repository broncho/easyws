package org.dromara.easyws.protocol.message;

import org.dromara.easyws.protocol.Envelope;
import org.dromara.easyws.protocol.MessageKind;
import org.dromara.easyws.protocol.payload.AuthResultPayload;

public record AuthResultMessage(String id, String replyTo, AuthResultPayload payload) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.AUTH_RESULT;
    }
}
