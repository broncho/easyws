package io.github.broncho.protocol;

import io.github.broncho.protocol.message.ApplicationMessage;
import io.github.broncho.protocol.message.AuthMessage;
import io.github.broncho.protocol.message.AuthResultMessage;
import io.github.broncho.protocol.message.CloseMessage;
import io.github.broncho.protocol.message.ErrorMessage;
import io.github.broncho.protocol.message.HeartbeatAckMessage;
import io.github.broncho.protocol.message.HeartbeatMessage;
import io.github.broncho.protocol.message.ReconnectMessage;

public sealed interface Envelope permits
        AuthMessage,
        AuthResultMessage,
        HeartbeatMessage,
        HeartbeatAckMessage,
        ReconnectMessage,
        CloseMessage,
        ErrorMessage,
        ApplicationMessage {

    MessageKind kind();

    String id();

    default String replyTo() {
        return null;
    }
}
