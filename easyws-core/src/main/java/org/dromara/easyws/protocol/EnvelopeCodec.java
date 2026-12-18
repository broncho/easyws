package org.dromara.easyws.protocol;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.Optional;

public final class EnvelopeCodec {

    private final JsonMapper mapper;

    public EnvelopeCodec() {
        this(JsonMapper.builder().build());
    }

    public EnvelopeCodec(JsonMapper mapper) {
        this.mapper = mapper;
    }

    public JsonMapper mapper() {
        return mapper;
    }

    public Envelope parse(String text) {
        JsonNode root = mapper.readTree(text);
        if (root == null || !root.isObject()) {
            throw new IllegalArgumentException("envelope must be a JSON object");
        }
        String kindName = textOrNull(root.get("kind"));
        String id = textOrNull(root.get("id"));
        Optional<MessageKind> kind = MessageKind.fromWire(kindName);
        if (kind.isEmpty()) {
            throw new UnknownKindException(id);
        }
        JsonNode payload = root.get("payload");
        return switch (kind.get()) {
            case AUTH -> parseAuth(id, payload);
            case AUTH_RESULT -> parseAuthResult(id, payload);
            case HEARTBEAT -> new HeartbeatMessage(id);
            case HEARTBEAT_ACK -> new HeartbeatAckMessage(id, payload != null && payload.path("ok").asBoolean());
            case RECONNECT -> parseReconnect(id, payload);
            case CLOSE -> new CloseMessage(id);
            case ERROR -> parseError(id, payload);
            case BUSINESS -> new BusinessMessage(id, textOrNull(root.get("type")), payload);
        };
    }

    public String write(Envelope envelope) {
        ObjectNode root = mapper.createObjectNode();
        root.put("kind", envelope.kind().wireName());
        if (envelope.id() != null) {
            root.put("id", envelope.id());
        }
        if (envelope instanceof AuthMessage message) {
            root.set("payload", writeAuth(message));
        } else if (envelope instanceof AuthResultMessage message) {
            root.set("payload", writeAuthResult(message.payload()));
        } else if (envelope instanceof HeartbeatMessage) {
            root.set("payload", mapper.createObjectNode());
        } else if (envelope instanceof HeartbeatAckMessage message) {
            ObjectNode payload = mapper.createObjectNode();
            payload.put("ok", message.ok());
            root.set("payload", payload);
        } else if (envelope instanceof ReconnectMessage message) {
            root.set("payload", writeReconnect(message));
        } else if (envelope instanceof CloseMessage) {
            root.set("payload", mapper.createObjectNode());
        } else if (envelope instanceof ErrorMessage message) {
            root.set("payload", writeError(message));
        } else if (envelope instanceof BusinessMessage message) {
            if (message.type() != null) {
                root.put("type", message.type());
            }
            if (message.payload() != null) {
                root.set("payload", message.payload());
            }
        }
        return mapper.writeValueAsString(root);
    }

    public ObjectNode object() {
        return mapper.createObjectNode();
    }

    public int payloadBytes(JsonNode payload) {
        if (payload == null || payload.isNull() || payload.isMissingNode()) {
            return 0;
        }
        return mapper.writeValueAsString(payload).getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
    }

    private AuthMessage parseAuth(String id, JsonNode payload) {
        if (payload == null || payload.isNull() || payload.isMissingNode() || !payload.isObject()) {
            return new AuthMessage(id, null);
        }
        return new AuthMessage(id, new AuthPayload(textOrNull(payload.get("authType")), payload));
    }

    private AuthResultMessage parseAuthResult(String id, JsonNode payload) {
        if (payload == null || !payload.isObject()) {
            return new AuthResultMessage(id, new AuthResultPayload(false, null, null, null, null));
        }
        return new AuthResultMessage(id, new AuthResultPayload(
                payload.path("ok").asBoolean(),
                textOrNull(payload.get("sessionId")),
                textOrNull(payload.get("subject")),
                textOrNull(payload.get("reconnectToken")),
                textOrNull(payload.get("code"))
        ));
    }

    private ReconnectMessage parseReconnect(String id, JsonNode payload) {
        if (payload == null || !payload.isObject()) {
            return new ReconnectMessage(id, null, null);
        }
        return new ReconnectMessage(
                id,
                textOrNull(payload.get("sessionId")),
                textOrNull(payload.get("reconnectToken"))
        );
    }

    private ErrorMessage parseError(String id, JsonNode payload) {
        if (payload == null || !payload.isObject()) {
            return new ErrorMessage(id, null, null);
        }
        return new ErrorMessage(id, textOrNull(payload.get("code")), textOrNull(payload.get("message")));
    }

    private JsonNode writeAuth(AuthMessage message) {
        AuthPayload typed = message.payload();
        if (typed != null && typed.credential() != null && typed.credential().isObject()) {
            return typed.credential();
        }
        ObjectNode payload = mapper.createObjectNode();
        if (typed != null) {
            putText(payload, "authType", typed.authType());
        }
        return payload;
    }

    private ObjectNode writeAuthResult(AuthResultPayload payload) {
        ObjectNode node = mapper.createObjectNode();
        if (payload == null) {
            node.put("ok", false);
            return node;
        }
        node.put("ok", payload.ok());
        putText(node, "sessionId", payload.sessionId());
        putText(node, "subject", payload.subject());
        putText(node, "reconnectToken", payload.reconnectToken());
        putText(node, "code", payload.code());
        return node;
    }

    private ObjectNode writeReconnect(ReconnectMessage message) {
        ObjectNode payload = mapper.createObjectNode();
        putText(payload, "sessionId", message.sessionId());
        putText(payload, "reconnectToken", message.reconnectToken());
        return payload;
    }

    private ObjectNode writeError(ErrorMessage message) {
        ObjectNode payload = mapper.createObjectNode();
        putText(payload, "code", message.code());
        putText(payload, "message", message.message());
        return payload;
    }

    private static void putText(ObjectNode node, String field, String value) {
        if (value != null) {
            node.put(field, value);
        }
    }

    private static JsonNode objectOrNull(JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode()) {
            return null;
        }
        return node;
    }

    private static String textOrNull(JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode()) {
            return null;
        }
        String value = node.asString();
        return value == null || value.isBlank() ? null : value;
    }
}
