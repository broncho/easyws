package org.dromara.easyws.cluster;

public record DeliveryResult(String sessionId, boolean delivered) {

    public static DeliveryResult delivered(String sessionId) {
        return new DeliveryResult(sessionId, true);
    }

    public static DeliveryResult undelivered(String sessionId) {
        return new DeliveryResult(sessionId, false);
    }
}
