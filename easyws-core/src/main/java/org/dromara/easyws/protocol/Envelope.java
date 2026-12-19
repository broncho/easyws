package org.dromara.easyws.protocol;

import org.dromara.easyws.protocol.message.ApplicationMessage;
import org.dromara.easyws.protocol.message.AuthMessage;
import org.dromara.easyws.protocol.message.AuthResultMessage;
import org.dromara.easyws.protocol.message.CloseMessage;
import org.dromara.easyws.protocol.message.ErrorMessage;
import org.dromara.easyws.protocol.message.HeartbeatAckMessage;
import org.dromara.easyws.protocol.message.HeartbeatMessage;
import org.dromara.easyws.protocol.message.ReconnectMessage;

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
