package org.dromara.easyws.cluster;

public record DeliveryCommand(
        String deliveryId,
        String replyNodeId,
        String sessionId,
        String envelopeJson,
        String action
) {
    public static final String DELIVER = "deliver";
    public static final String TAKEOVER = "takeover";
}
