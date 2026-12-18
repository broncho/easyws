package org.dromara.easyws.protocol;

public sealed interface Envelope permits
        AuthMessage,
        AuthResultMessage,
        HeartbeatMessage,
        HeartbeatAckMessage,
        ReconnectMessage,
        CloseMessage,
        ErrorMessage,
        BusinessMessage {

    MessageKind kind();

    String id();
}
