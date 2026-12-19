package org.dromara.easyws.protocol.message;

import org.dromara.easyws.protocol.Envelope;
import org.dromara.easyws.protocol.MessageKind;

public record CloseMessage(String id) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.CLOSE;
    }
}
