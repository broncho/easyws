package org.dromara.easyws.protocol;

import org.dromara.easyws.auth.BasicCredential;
import org.dromara.easyws.auth.TokenCredential;
import org.dromara.easyws.protocol.codec.EnvelopeCodec;
import org.dromara.easyws.protocol.codec.MissingIdException;
import org.dromara.easyws.protocol.codec.UnknownKindException;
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
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnvelopeCodecTest {

    private final EnvelopeCodec codec = new EnvelopeCodec();
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void roundTripsEightKinds() {
        assertRoundTrip(
                new AuthMessage("a1", new AuthPayload("basic", new BasicCredential("demo", "demo", null))),
                AuthMessage.class
        );
        assertRoundTrip(new AuthResultMessage("s1", "a1", AuthResultPayload.success("s1", "demo", "token")), AuthResultMessage.class);
        assertRoundTrip(new HeartbeatMessage("h1"), HeartbeatMessage.class);
        assertRoundTrip(new HeartbeatAckMessage("s2", "h1", true), HeartbeatAckMessage.class);
        assertRoundTrip(new ReconnectMessage("r1", "s1", "token"), ReconnectMessage.class);
        assertRoundTrip(new CloseMessage("c1"), CloseMessage.class);
        assertRoundTrip(new ErrorMessage("s3", "e1", "unhandled", "no handler accepted this message"), ErrorMessage.class);

        ObjectNode payload = mapper.createObjectNode();
        payload.put("text", "hello");
        ApplicationMessage application = new ApplicationMessage("b1", "echo", payload);
        Envelope parsed = codec.parse(codec.write(application));
        ApplicationMessage restored = assertInstanceOf(ApplicationMessage.class, parsed);
        assertEquals("b1", restored.id());
        assertEquals("echo", restored.type());
        assertEquals("hello", restored.payload().path("text").asString());
        assertNull(restored.replyTo());
        JsonNode written = mapper.readTree(codec.write(application));
        assertEquals("application", written.path("kind").asString());
        assertTrue(written.path("replyTo").isMissingNode());
        assertTrue(written.path("payload").isObject());
    }

    @Test
    void writesEmptyPayloadForHeartbeatAndClose() {
        JsonNode heartbeat = mapper.readTree(codec.write(new HeartbeatMessage("h1")));
        JsonNode close = mapper.readTree(codec.write(new CloseMessage("c1")));
        assertEquals("heartbeat", heartbeat.path("kind").asString());
        assertTrue(heartbeat.path("payload").isObject());
        assertEquals("close", close.path("kind").asString());
        assertTrue(close.path("payload").isObject());
    }

    @Test
    void writesReplyToOnResponseMessages() {
        JsonNode ack = mapper.readTree(codec.write(new HeartbeatAckMessage("s9", "h1", true)));
        assertEquals("s9", ack.path("id").asString());
        assertEquals("h1", ack.path("replyTo").asString());
        JsonNode error = mapper.readTree(codec.write(new ErrorMessage("s12", null, "missing_id", "message id is required")));
        assertEquals("s12", error.path("id").asString());
        assertTrue(error.path("replyTo").isMissingNode());
    }

    @Test
    void parsesAuthCredentialJson() {
        Envelope parsed = codec.parse("""
                {"kind":"auth","id":"a1","payload":{"authType":"token","authorization":"abc"}}
                """);
        AuthMessage message = assertInstanceOf(AuthMessage.class, parsed);
        assertEquals("token", message.payload().authType());
        TokenCredential credential = assertInstanceOf(TokenCredential.class, message.payload().credential());
        assertEquals("abc", credential.authorization());
        assertNull(credential.extras());
    }

    @Test
    void parsesObjectExtras() {
        Envelope parsed = codec.parse("""
                {"kind":"auth","id":"a1","payload":{"authType":"basic","username":"demo","password":"demo","extras":{"tenantId":"t1","nested":{"ok":true}}}}
                """);
        AuthMessage message = assertInstanceOf(AuthMessage.class, parsed);
        BasicCredential credential = assertInstanceOf(BasicCredential.class, message.payload().credential());
        assertEquals("t1", credential.extras().get("tenantId"));
        assertInstanceOf(Map.class, credential.extras().get("nested"));
        assertEquals(true, ((Map<?, ?>) credential.extras().get("nested")).get("ok"));
    }

    @Test
    void ignoresNonObjectExtras() {
        Envelope parsed = codec.parse("""
                {"kind":"auth","id":"a1","payload":{"authType":"basic","username":"demo","password":"demo","extras":"nope"}}
                """);
        AuthMessage message = assertInstanceOf(AuthMessage.class, parsed);
        BasicCredential credential = assertInstanceOf(BasicCredential.class, message.payload().credential());
        assertEquals("demo", credential.username());
        assertNull(credential.extras());
    }

    @Test
    void unknownKindKeepsMessageId() {
        UnknownKindException error = assertThrows(
                UnknownKindException.class,
                () -> codec.parse("{\"kind\":\"nope\",\"id\":\"x1\",\"payload\":{}}")
        );
        assertEquals("x1", error.messageId());
    }

    @Test
    void missingIdIsRejected() {
        assertThrows(MissingIdException.class, () -> codec.parse("{\"kind\":\"auth\",\"payload\":{}}"));
        assertThrows(MissingIdException.class, () -> codec.parse("{\"kind\":\"auth\",\"id\":\"  \",\"payload\":{}}"));
    }

    @Test
    void invalidEnvelopeIsRejected() {
        assertThrows(RuntimeException.class, () -> codec.parse("[]"));
        AuthMessage missing = assertInstanceOf(
                AuthMessage.class,
                codec.parse("{\"kind\":\"auth\",\"id\":\"a1\"}")
        );
        assertNull(missing.payload());
    }

    private void assertRoundTrip(Envelope original, Class<? extends Envelope> type) {
        Envelope parsed = codec.parse(codec.write(original));
        assertInstanceOf(type, parsed);
        assertEquals(original.kind(), parsed.kind());
        assertEquals(original.id(), parsed.id());
        assertEquals(original.replyTo(), parsed.replyTo());
        if (original instanceof AuthMessage auth) {
            AuthMessage restored = (AuthMessage) parsed;
            assertEquals(auth.payload().authType(), restored.payload().authType());
            BasicCredential expected = (BasicCredential) auth.payload().credential();
            BasicCredential actual = (BasicCredential) restored.payload().credential();
            assertEquals(expected.username(), actual.username());
            assertEquals(expected.password(), actual.password());
        }
        if (original instanceof AuthResultMessage result) {
            assertEquals(result.payload(), ((AuthResultMessage) parsed).payload());
        }
        if (original instanceof HeartbeatAckMessage ack) {
            assertEquals(ack.ok(), ((HeartbeatAckMessage) parsed).ok());
        }
        if (original instanceof ReconnectMessage reconnect) {
            assertEquals(reconnect.sessionId(), ((ReconnectMessage) parsed).sessionId());
            assertEquals(reconnect.reconnectToken(), ((ReconnectMessage) parsed).reconnectToken());
        }
        if (original instanceof ErrorMessage error) {
            assertEquals(error.code(), ((ErrorMessage) parsed).code());
            assertEquals(error.message(), ((ErrorMessage) parsed).message());
        }
    }
}
