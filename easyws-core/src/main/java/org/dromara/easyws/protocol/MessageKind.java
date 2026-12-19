package org.dromara.easyws.protocol;

import java.util.Arrays;
import java.util.Optional;

public enum MessageKind {
    AUTH("auth"),
    AUTH_RESULT("auth_result"),
    HEARTBEAT("heartbeat"),
    HEARTBEAT_ACK("heartbeat_ack"),
    RECONNECT("reconnect"),
    CLOSE("close"),
    ERROR("error"),
    APPLICATION("application");

    private final String wireName;

    MessageKind(String wireName) {
        this.wireName = wireName;
    }

    public String wireName() {
        return wireName;
    }

    public boolean frameworkMessage() {
        return this != APPLICATION;
    }

    public static Optional<MessageKind> fromWire(String value) {
        if (value == null) {
            return Optional.empty();
        }
        return Arrays.stream(values()).filter(kind -> kind.wireName.equals(value)).findFirst();
    }
}
