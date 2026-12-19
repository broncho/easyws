package org.dromara.easyws.spring;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        classes = TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "easyws.heartbeat.interval=300ms",
                "easyws.heartbeat.allowed-misses=2",
                "easyws.auth.timeout=3s"
        }
)
class HeartbeatTest {

    @LocalServerPort
    int port;

    @Test
    void heartbeatKeepsConnectionAndMissedHeartbeatsCloseIt() throws Exception {
        try (WsTestClient client = authenticated()) {
            client.send("{\"kind\":\"heartbeat\",\"id\":\"h1\",\"payload\":{}}");
            JsonNode ack = client.awaitKind("heartbeat_ack", Duration.ofSeconds(2));
            assertTrue(ack.path("payload").path("ok").asBoolean());
            assertEquals("h1", ack.path("replyTo").asString());
            assertFalse(client.isClosed());
        }
        WsTestClient silent = authenticated();
        assertTrue(silent.awaitClosed(Duration.ofSeconds(3)));
        silent.close();
    }

    private WsTestClient authenticated() throws Exception {
        WsTestClient client = new WsTestClient();
        client.connect(URI.create("ws://localhost:" + port + "/easyws"));
        client.send("{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\"}}");
        client.awaitKind("auth_result", Duration.ofSeconds(3));
        return client;
    }
}
