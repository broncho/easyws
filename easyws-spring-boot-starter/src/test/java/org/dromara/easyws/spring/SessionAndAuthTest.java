package org.dromara.easyws.spring;

import org.dromara.easyws.engine.EasyWsEngine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = TestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SessionAndAuthTest {

    @LocalServerPort
    int port;

    @Autowired
    EasyWsEngine engine;

    @Autowired
    TestApplication.RecordingHandler handler;

    @Test
    void twoClientsStayIndependentAndShareSubjectLookup() throws Exception {
        try (WsTestClient first = new WsTestClient();
             WsTestClient second = new WsTestClient()) {
            first.connect(uri());
            first.send(authPassword("demo", "demo"));
            JsonNode firstAuth = first.awaitKind("auth_result", Duration.ofSeconds(3));
            second.connect(uri());
            second.send(authPassword("demo", "demo"));
            JsonNode secondAuth = second.awaitKind("auth_result", Duration.ofSeconds(3));
            String sessionA = firstAuth.path("payload").path("sessionId").asString();
            String sessionB = secondAuth.path("payload").path("sessionId").asString();
            assertNotEquals(sessionA, sessionB);
            List<String> sessions = engine.onlineSessions("demo");
            assertTrue(sessions.contains(sessionA));
            assertTrue(sessions.contains(sessionB));
            assertTrue(engine.registry().findBySession(sessionA).isPresent());
            second.close();
            Thread.sleep(200);
            assertTrue(engine.registry().findBySession(sessionA).isPresent());
            assertEquals("demo", firstAuth.path("payload").path("subject").asString());
            assertEquals("basic", engine.findSession(sessionA).orElseThrow().authType());
        }
    }

    @Test
    void basicTokenAndInvalidAuthType() throws Exception {
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send(authPassword("demo", "demo"));
            JsonNode ok = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertTrue(ok.path("payload").path("ok").asBoolean());
            assertFalse(ok.path("payload").path("sessionId").asString().isBlank());
            assertFalse(ok.path("payload").path("reconnectToken").asString().isBlank());
            assertEquals("a1", ok.path("replyTo").asString());
            assertFalse(ok.path("id").asString().equals("a1"));
        }
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send(authPassword("demo", "wrong"));
            JsonNode failed = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertFalse(failed.path("payload").path("ok").asBoolean());
            assertTrue(failed.path("payload").path("sessionId").isMissingNode());
        }
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"auth\",\"id\":\"t1\",\"payload\":{\"authType\":\"token\",\"authorization\":\"" + jwt("demo") + "\"}}");
            JsonNode ok = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertTrue(ok.path("payload").path("ok").asBoolean());
            assertEquals("demo", ok.path("payload").path("subject").asString());
            assertEquals("token", engine.findSession(ok.path("payload").path("sessionId").asString()).orElseThrow().authType());
        }
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"auth\",\"id\":\"t2\",\"payload\":{\"authType\":\"token\",\"authorization\":\"bad.token.value\"}}");
            JsonNode failed = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertFalse(failed.path("payload").path("ok").asBoolean());
        }
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"auth\",\"id\":\"m1\",\"payload\":{\"username\":\"demo\",\"password\":\"demo\"}}");
            JsonNode failed = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertFalse(failed.path("payload").path("ok").asBoolean());
            assertEquals("invalid_auth", failed.path("payload").path("code").asString());
        }
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"auth\",\"id\":\"m2\",\"payload\":{\"authType\":\"external\",\"username\":\"demo\",\"password\":\"demo\"}}");
            JsonNode failed = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertFalse(failed.path("payload").path("ok").asBoolean());
            assertEquals("invalid_auth", failed.path("payload").path("code").asString());
        }
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"auth\",\"id\":\"e1\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\",\"extras\":{\"tenantId\":\"t1\"}}}");
            JsonNode ok = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertTrue(ok.path("payload").path("ok").asBoolean());
        }
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"auth\",\"id\":\"e2\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\",\"extras\":\"nope\"}}");
            JsonNode ok = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertTrue(ok.path("payload").path("ok").asBoolean());
        }
    }

    @Test
    void businessBeforeAuthIsRejectedAndHandlerIsNotCalled() throws Exception {
        handler.clear();
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"application\",\"id\":\"b1\",\"type\":\"echo\",\"payload\":{\"text\":\"nope\"}}");
            JsonNode error = client.awaitKind("error", Duration.ofSeconds(3));
            assertEquals("unauthenticated", error.path("payload").path("code").asString());
            assertTrue(handler.contexts().isEmpty());
        }
    }

    private JsonNode lastAuth;

    private WsTestClient authenticated(String username, String password) throws Exception {
        WsTestClient client = new WsTestClient();
        client.connect(uri());
        client.send(authPassword(username, password));
        lastAuth = client.awaitKind("auth_result", Duration.ofSeconds(3));
        assertTrue(lastAuth.path("payload").path("ok").asBoolean());
        return client;
    }

    private String sessionOf(WsTestClient client) {
        return lastAuth.path("payload").path("sessionId").asString();
    }

    private URI uri() {
        return URI.create("ws://localhost:" + port + "/easyws");
    }

    private static String authPassword(String username, String password) {
        return "{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\""
                + username + "\",\"password\":\"" + password + "\"}}";
    }

    static String jwt(String subject) throws Exception {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(("{\"sub\":\"" + subject + "\"}").getBytes(StandardCharsets.UTF_8));
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("test-hmac-secret-test-hmac-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String signature = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(mac.doFinal((header + "." + payload).getBytes(StandardCharsets.US_ASCII)));
        return header + "." + payload + "." + signature;
    }
}
