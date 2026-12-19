package org.dromara.easyws.protocol.message;

import org.dromara.easyws.protocol.Envelope;
import org.dromara.easyws.protocol.MessageKind;

public record ReconnectMessage(String id, String sessionId, String reconnectToken) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.RECONNECT;
    }
}
