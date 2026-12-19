package org.dromara.easyws.spring;

import org.dromara.easyws.cluster.DeliveryResult;
import org.dromara.easyws.send.EasyWsMessenger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = TestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MessageDispatchTest {

    @LocalServerPort
    int port;

    @Autowired
    EasyWsMessenger messenger;

    @Autowired
    TestApplication.RecordingHandler handler;

    @BeforeEach
    void clear() {
        handler.clear();
    }

    @Test
    void dispatchesBusinessMessageAndHidesSecrets() throws Exception {
        try (WsTestClient client = authenticated("demo", "demo")) {
            String sessionId = sessionId(client);
            client.send("{\"kind\":\"application\",\"id\":\"b1\",\"type\":\"echo\",\"payload\":{\"n\":1}}");
            waitForHandler();
            assertEquals(1, handler.contexts().size());
            String context = handler.contexts().get(0);
            assertTrue(context.startsWith(sessionId + "|demo|echo|"));
            assertFalse(context.contains("password"));
            assertFalse(context.contains("reconnectToken"));
        }
    }

    @Test
    void unknownTypeAndHandlerFailureStayIsolated() throws Exception {
        try (WsTestClient first = authenticated("demo", "demo");
             WsTestClient second = authenticated("other", "other")) {
            first.send("{\"kind\":\"application\",\"id\":\"u1\",\"type\":\"missing\",\"payload\":{}}");
            JsonNode unhandled = first.awaitKind("error", Duration.ofSeconds(3));
            assertEquals("unhandled", unhandled.path("payload").path("code").asString());
            assertEquals("u1", unhandled.path("replyTo").asString());
            assertFalse(unhandled.path("id").asString().isBlank());
            assertFalse(unhandled.path("id").asString().equals("u1"));
            assertFalse(first.isClosed());

            first.send("{\"kind\":\"application\",\"id\":\"f1\",\"type\":\"fail\",\"payload\":{}}");
            JsonNode failed = first.awaitKind("error", Duration.ofSeconds(3));
            assertEquals("handler_failed", failed.path("payload").path("code").asString());
            assertEquals("f1", failed.path("replyTo").asString());

            second.send("{\"kind\":\"application\",\"id\":\"e1\",\"type\":\"echo\",\"payload\":{\"n\":2}}");
            waitForContext("|other|echo|");
            assertTrue(handler.contexts().stream().anyMatch(item -> item.contains("|other|echo|")));
        }
    }

    @Test
    void sendBySessionAndSubject() throws Exception {
        try (WsTestClient first = authenticated("demo", "demo");
             WsTestClient second = authenticated("demo", "demo")) {
            String sessionA = engineSession(first);
            String sessionB = engineSession(second);
            assertFalse(sessionA.equals(sessionB));
            DeliveryResult delivered = messenger.sendToSession(sessionA, "notice", "{\"text\":\"hi\"}");
            assertTrue(delivered.delivered());
            JsonNode inbound = first.awaitKind("application", Duration.ofSeconds(3));
            assertEquals("notice", inbound.path("type").asString());
            assertFalse(inbound.path("id").asString().isBlank());
            assertTrue(inbound.path("replyTo").isMissingNode());

            DeliveryResult missing = messenger.sendToSession("missing-session", "notice", "{\"text\":\"hi\"}");
            assertFalse(missing.delivered());

            List<DeliveryResult> fanout = messenger.sendToSubject("demo", "notice", "{\"text\":\"all\"}");
            assertEquals(2, fanout.size());
            assertTrue(fanout.stream().allMatch(DeliveryResult::delivered));
            JsonNode firstFanout = first.awaitKind("application", Duration.ofSeconds(3));
            JsonNode secondFanout = second.awaitKind("application", Duration.ofSeconds(3));
            assertEquals(firstFanout.path("id").asString(), secondFanout.path("id").asString());
            assertFalse(firstFanout.path("id").asString().isBlank());
        }
    }

    @Test
    void oversizedPayloadIsRejected() throws Exception {
        try (WsTestClient client = authenticated("demo", "demo")) {
            String big = "x".repeat(80);
            client.send("{\"kind\":\"application\",\"id\":\"big\",\"type\":\"echo\",\"payload\":{\"text\":\"" + big + "\"}}");
            JsonNode error = client.awaitKind("error", Duration.ofSeconds(3));
            assertEquals("payload_too_large", error.path("payload").path("code").asString());
            assertTrue(handler.contexts().isEmpty());
            assertFalse(client.isClosed());
        }
    }

    @Test
    void heartbeatDoesNotReachBusinessHandler() throws Exception {
        try (WsTestClient client = authenticated("demo", "demo")) {
            client.send("{\"kind\":\"heartbeat\",\"id\":\"h1\",\"payload\":{}}");
            JsonNode ack = client.awaitKind("heartbeat_ack", Duration.ofSeconds(3));
            assertEquals("h1", ack.path("replyTo").asString());
            assertFalse(ack.path("id").asString().equals("h1"));
            assertTrue(handler.contexts().isEmpty());
        }
    }

    @Test
    void missingIdIsRejectedAndConnectionStaysOpen() throws Exception {
        try (WsTestClient client = authenticated("demo", "demo")) {
            client.send("{\"kind\":\"application\",\"type\":\"echo\",\"payload\":{\"n\":1}}");
            JsonNode error = client.awaitKind("error", Duration.ofSeconds(3));
            assertEquals("missing_id", error.path("payload").path("code").asString());
            assertFalse(error.path("id").asString().isBlank());
            assertTrue(error.path("replyTo").isMissingNode());
            assertTrue(handler.contexts().isEmpty());
            assertFalse(client.isClosed());
        }
    }

    @Test
    void clientCloseInvalidatesSession() throws Exception {
        WsTestClient client = authenticated("demo", "demo");
        String sessionId = sessionId(client);
        client.send("{\"kind\":\"close\",\"id\":\"c1\",\"payload\":{}}");
        assertTrue(client.awaitClosed(Duration.ofSeconds(3)));
        DeliveryResult result = messenger.sendToSession(sessionId, "notice", "{\"text\":\"late\"}");
        assertFalse(result.delivered());
        client.close();
    }

    private WsTestClient authenticated(String username, String password) throws Exception {
        WsTestClient client = new WsTestClient();
        client.connect(URI.create("ws://localhost:" + port + "/easyws"));
        client.send("{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\""
                + username + "\",\"password\":\"" + password + "\"}}");
        JsonNode auth = client.awaitKind("auth_result", Duration.ofSeconds(3));
        sessions.put(client, auth.path("payload").path("sessionId").asString());
        return client;
    }

    private final java.util.Map<WsTestClient, String> sessions = new java.util.IdentityHashMap<>();

    private String sessionId(WsTestClient client) {
        return sessions.get(client);
    }

    private String engineSession(WsTestClient client) {
        return sessionId(client);
    }

    private void waitForHandler() throws InterruptedException {
        waitForContext("|echo|");
    }

    private void waitForContext(String fragment) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 3000;
        while (handler.contexts().stream().noneMatch(item -> item.contains(fragment))
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(50);
        }
    }
}
