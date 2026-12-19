package org.dromara.easyws.send;

import org.dromara.easyws.cluster.DeliveryResult;
import org.dromara.easyws.engine.EasyWsEngine;
import org.dromara.easyws.protocol.codec.EnvelopeCodec;
import org.dromara.easyws.protocol.message.ApplicationMessage;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.UUID;

public final class EasyWsMessenger {

    private final EasyWsEngine engine;
    private final EnvelopeCodec codec;

    public EasyWsMessenger(EasyWsEngine engine, EnvelopeCodec codec) {
        this.engine = engine;
        this.codec = codec;
    }

    public DeliveryResult sendToSession(String sessionId, String type, JsonNode payload) {
        return engine.sendToSession(sessionId, new ApplicationMessage(newMessageId(), type, payload));
    }

    public DeliveryResult sendToSession(String sessionId, String type, String payloadJson) {
        JsonNode payload = payloadJson == null ? null : codec.mapper().readTree(payloadJson);
        return sendToSession(sessionId, type, payload);
    }

    public List<DeliveryResult> sendToSubject(String subject, String type, JsonNode payload) {
        return engine.sendToSubject(subject, new ApplicationMessage(newMessageId(), type, payload));
    }

    public List<DeliveryResult> sendToSubject(String subject, String type, String payloadJson) {
        JsonNode payload = payloadJson == null ? null : codec.mapper().readTree(payloadJson);
        return sendToSubject(subject, type, payload);
    }

    public List<String> onlineSessions(String subject) {
        return engine.onlineSessions(subject);
    }

    public void closeSession(String sessionId) {
        engine.closeSession(sessionId);
    }

    private static String newMessageId() {
        return UUID.randomUUID().toString();
    }
}
