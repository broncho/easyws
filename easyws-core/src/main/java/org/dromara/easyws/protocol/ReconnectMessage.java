package org.dromara.easyws.protocol;

public record ReconnectMessage(String id, String sessionId, String reconnectToken) implements Envelope {

    @Override
    public MessageKind kind() {
        return MessageKind.RECONNECT;
    }
}
