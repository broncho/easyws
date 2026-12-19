package org.dromara.easyws.protocol.codec;

import org.dromara.easyws.auth.AuthCredential;
import org.dromara.easyws.auth.BasicCredential;
import org.dromara.easyws.auth.TokenCredential;
import org.dromara.easyws.protocol.Envelope;
import org.dromara.easyws.protocol.MessageKind;
import org.dromara.easyws.protocol.message.ApplicationMessage;
import org.dromara.easyws.protocol.message.AuthMessage;
import org.dromara.easyws.protocol.message.AuthResultMessage;
import org.dromara.easyws.protocol.message.CloseMessage;
import org.dromara.easyws.protocol.message.ErrorMessage;
import org.dromara.easyws.protocol.message.HeartbeatAckMessage;
import org.dromara.easyws.protocol.message.HeartbeatMessage;
import org.dromara.easyws.protocol.message.ReconnectMessage;
import org.dromara.easyws.protocol.payload.AuthPayload;
import org.dromara.easyws.protocol.payload.AuthResultPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class EnvelopeCodec {

    private static final Logger log = LoggerFactory.getLogger(EnvelopeCodec.class);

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
        if (id == null) {
            throw new MissingIdException();
        }
        Optional<MessageKind> kind = MessageKind.fromWire(kindName);
        if (kind.isEmpty()) {
            throw new UnknownKindException(id);
        }
        JsonNode payload = root.get("payload");
        String replyTo = textOrNull(root.get("replyTo"));
        return switch (kind.get()) {
            case AUTH -> parseAuth(id, payload);
            case AUTH_RESULT -> parseAuthResult(id, replyTo, payload);
            case HEARTBEAT -> new HeartbeatMessage(id);
            case HEARTBEAT_ACK -> new HeartbeatAckMessage(id, replyTo, payload != null && payload.path("ok").asBoolean());
            case RECONNECT -> parseReconnect(id, payload);
            case CLOSE -> new CloseMessage(id);
            case ERROR -> parseError(id, replyTo, payload);
            case APPLICATION -> new ApplicationMessage(id, textOrNull(root.get("type")), payload);
        };
    }

    public String write(Envelope envelope) {
        if (envelope.id() == null || envelope.id().isBlank()) {
            throw new IllegalArgumentException("outbound message id is required");
        }
        ObjectNode root = mapper.createObjectNode();
        root.put("kind", envelope.kind().wireName());
        root.put("id", envelope.id());
        if (envelope.replyTo() != null && !envelope.replyTo().isBlank()) {
            root.put("replyTo", envelope.replyTo());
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
        } else if (envelope instanceof ApplicationMessage message) {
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
        String authType = textOrNull(payload.get("authType"));
        Map<String, Object> extras = parseExtras(payload.get("extras"));
        AuthCredential credential = switch (authType == null ? "" : authType) {
            case "basic" -> new BasicCredential(
                    textOrNull(payload.get("username")),
                    textOrNull(payload.get("password")),
                    extras
            );
            case "token" -> new TokenCredential(textOrNull(payload.get("authorization")), extras);
            default -> null;
        };
        return new AuthMessage(id, new AuthPayload(authType, credential));
    }

    private Map<String, Object> parseExtras(JsonNode extras) {
        if (extras == null || extras.isNull() || extras.isMissingNode()) {
            return null;
        }
        if (!extras.isObject()) {
            log.info("auth extras parse failed");
            return null;
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> converted = (Map<String, Object>) toJava(extras);
        return converted;
    }

    private Object toJava(JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode()) {
            return null;
        }
        if (node.isObject()) {
            Map<String, Object> values = new LinkedHashMap<>();
            for (Map.Entry<String, JsonNode> entry : node.properties()) {
                values.put(entry.getKey(), toJava(entry.getValue()));
            }
            return values;
        }
        if (node.isArray()) {
            List<Object> values = new ArrayList<>();
            for (JsonNode child : node) {
                values.add(toJava(child));
            }
            return values;
        }
        if (node.isBoolean()) {
            return node.asBoolean();
        }
        if (node.isNumber()) {
            return node.numberValue();
        }
        return node.asString();
    }

    private AuthResultMessage parseAuthResult(String id, String replyTo, JsonNode payload) {
        if (payload == null || !payload.isObject()) {
            return new AuthResultMessage(id, replyTo, new AuthResultPayload(false, null, null, null, null));
        }
        return new AuthResultMessage(id, replyTo, new AuthResultPayload(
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

    private ErrorMessage parseError(String id, String replyTo, JsonNode payload) {
        if (payload == null || !payload.isObject()) {
            return new ErrorMessage(id, replyTo, null, null);
        }
        return new ErrorMessage(id, replyTo, textOrNull(payload.get("code")), textOrNull(payload.get("message")));
    }

    private JsonNode writeAuth(AuthMessage message) {
        AuthPayload typed = message.payload();
        ObjectNode payload = mapper.createObjectNode();
        if (typed == null) {
            return payload;
        }
        putText(payload, "authType", typed.authType());
        AuthCredential credential = typed.credential();
        if (credential instanceof BasicCredential basic) {
            putText(payload, "username", basic.username());
            putText(payload, "password", basic.password());
            writeExtras(payload, basic.extras());
        } else if (credential instanceof TokenCredential token) {
            putText(payload, "authorization", token.authorization());
            writeExtras(payload, token.extras());
        }
        return payload;
    }

    private void writeExtras(ObjectNode payload, Map<String, Object> extras) {
        if (extras != null) {
            payload.set("extras", mapper.valueToTree(extras));
        }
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

    private static String textOrNull(JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode()) {
            return null;
        }
        String value = node.asString();
        return value == null || value.isBlank() ? null : value;
    }
}
