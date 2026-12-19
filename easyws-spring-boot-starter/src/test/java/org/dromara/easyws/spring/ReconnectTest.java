package org.dromara.easyws.spring;

import org.dromara.easyws.cluster.DeliveryResult;
import org.dromara.easyws.send.EasyWsMessenger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = TestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReconnectTest {

    @LocalServerPort
    int port;

    @Autowired
    EasyWsMessenger messenger;

    @Test
    void reconnectRestoresSessionAndRejectsBadOrExpiredCredentials() throws Exception {
        String sessionId;
        String reconnectToken;
        WsTestClient first = authenticated();
        JsonNode auth = lastAuth;
        sessionId = auth.path("payload").path("sessionId").asString();
        reconnectToken = auth.path("payload").path("reconnectToken").asString();
        first.close();
        Thread.sleep(300);

        try (WsTestClient bad = new WsTestClient()) {
            bad.connect(uri());
            bad.send(reconnect(sessionId, "wrong-token"));
            JsonNode rejected = bad.awaitKind("auth_result", Duration.ofSeconds(3));
            assertFalse(rejected.path("payload").path("ok").asBoolean());
        }

        try (WsTestClient resumed = new WsTestClient()) {
            resumed.connect(uri());
            resumed.send(reconnect(sessionId, reconnectToken));
            JsonNode restored = resumed.awaitKind("auth_result", Duration.ofSeconds(3));
            assertTrue(restored.path("payload").path("ok").asBoolean());
            assertEquals(sessionId, restored.path("payload").path("sessionId").asString());
            reconnectToken = restored.path("payload").path("reconnectToken").asString();
            DeliveryResult delivered = messenger.sendToSession(sessionId, "notice", "{\"text\":\"back\"}");
            assertTrue(delivered.delivered());
            resumed.awaitKind("application", Duration.ofSeconds(3));
        }

        Thread.sleep(2500);
        try (WsTestClient expired = new WsTestClient()) {
            expired.connect(uri());
            expired.send(reconnect(sessionId, reconnectToken));
            JsonNode rejected = expired.awaitKind("auth_result", Duration.ofSeconds(3));
            assertFalse(rejected.path("payload").path("ok").asBoolean());
        }
    }

    @Test
    void reconnectClosesResidualConnection() throws Exception {
        WsTestClient first = authenticated();
        String sessionId = lastAuth.path("payload").path("sessionId").asString();
        String token = lastAuth.path("payload").path("reconnectToken").asString();
        try (WsTestClient second = new WsTestClient()) {
            second.connect(uri());
            second.send(reconnect(sessionId, token));
            JsonNode restored = second.awaitKind("auth_result", Duration.ofSeconds(3));
            assertTrue(restored.path("payload").path("ok").asBoolean());
            assertTrue(first.awaitClosed(Duration.ofSeconds(3)));
            DeliveryResult delivered = messenger.sendToSession(sessionId, "notice", "{\"text\":\"new\"}");
            assertTrue(delivered.delivered());
            second.awaitKind("application", Duration.ofSeconds(3));
        }
        first.close();
    }

    @Test
    void explicitClosePreventsReconnect() throws Exception {
        WsTestClient client = authenticated();
        String sessionId = lastAuth.path("payload").path("sessionId").asString();
        String token = lastAuth.path("payload").path("reconnectToken").asString();
        client.send("{\"kind\":\"close\",\"id\":\"c1\",\"payload\":{}}");
        assertTrue(client.awaitClosed(Duration.ofSeconds(3)));
        try (WsTestClient again = new WsTestClient()) {
            again.connect(uri());
            again.send(reconnect(sessionId, token));
            JsonNode rejected = again.awaitKind("auth_result", Duration.ofSeconds(3));
            assertFalse(rejected.path("payload").path("ok").asBoolean());
        }
        client.close();
    }

    private JsonNode lastAuth;

    private WsTestClient authenticated() throws Exception {
        WsTestClient client = new WsTestClient();
        client.connect(uri());
        client.send("{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\"}}");
        lastAuth = client.awaitKind("auth_result", Duration.ofSeconds(3));
        return client;
    }

    private URI uri() {
        return URI.create("ws://localhost:" + port + "/easyws");
    }

    private static String reconnect(String sessionId, String token) {
        return "{\"kind\":\"reconnect\",\"id\":\"r1\",\"payload\":{\"sessionId\":\"" + sessionId
                + "\",\"reconnectToken\":\"" + token + "\"}}";
    }
}
