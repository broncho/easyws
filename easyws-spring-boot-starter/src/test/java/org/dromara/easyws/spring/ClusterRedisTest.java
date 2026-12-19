package org.dromara.easyws.spring;

import org.dromara.easyws.cluster.DeliveryResult;
import org.dromara.easyws.cluster.SessionDirectory;
import org.dromara.easyws.send.EasyWsMessenger;
import com.redis.testcontainers.RedisContainer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClusterRedisTest {

    private static final RedisContainer REDIS = new RedisContainer(DockerImageName.parse("redis:7-alpine"));

    private static ConfigurableApplicationContext nodeA;
    private static ConfigurableApplicationContext nodeB;

    @BeforeAll
    static void start() {
        REDIS.start();
        nodeA = startNode("node-a");
        nodeB = startNode("node-b");
    }

    @AfterAll
    static void stop() {
        if (nodeA != null) {
            nodeA.close();
        }
        if (nodeB != null) {
            nodeB.close();
        }
        REDIS.stop();
    }

    @Test
    void registersDeliversAndReconnectsAcrossNodes() throws Exception {
        int portA = port(nodeA);
        int portB = port(nodeB);
        WsTestClient client = new WsTestClient();
        client.connect(URI.create("ws://localhost:" + portA + "/easyws"));
        client.send("{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\"}}");
        JsonNode auth = client.awaitKind("auth_result", Duration.ofSeconds(5));
        assertTrue(auth.path("payload").path("ok").asBoolean());
        String sessionId = auth.path("payload").path("sessionId").asString();
        String token = auth.path("payload").path("reconnectToken").asString();

        SessionDirectory directory = nodeB.getBean(SessionDirectory.class);
        assertEquals("node-a", directory.find(sessionId).orElseThrow().nodeId());

        EasyWsMessenger messengerB = nodeB.getBean(EasyWsMessenger.class);
        DeliveryResult delivered = messengerB.sendToSession(sessionId, "notice", "{\"text\":\"from-b\"}");
        assertTrue(delivered.delivered());
        JsonNode inbound = client.awaitKind("application", Duration.ofSeconds(5));
        assertEquals("from-b", inbound.path("payload").path("text").asString());

        client.close();
        Thread.sleep(400);

        WsTestClient resumed = new WsTestClient();
        resumed.connect(URI.create("ws://localhost:" + portB + "/easyws"));
        resumed.send("{\"kind\":\"reconnect\",\"id\":\"r1\",\"payload\":{\"sessionId\":\"" + sessionId
                + "\",\"reconnectToken\":\"" + token + "\"}}");
        JsonNode restored = resumed.awaitKind("auth_result", Duration.ofSeconds(5));
        assertTrue(restored.path("payload").path("ok").asBoolean());
        assertEquals(sessionId, restored.path("payload").path("sessionId").asString());
        assertEquals("node-b", directory.find(sessionId).orElseThrow().nodeId());

        DeliveryResult again = nodeA.getBean(EasyWsMessenger.class)
                .sendToSession(sessionId, "notice", "{\"text\":\"from-a\"}");
        assertTrue(again.delivered());
        resumed.awaitKind("application", Duration.ofSeconds(5));
        resumed.close();
    }

    private static ConfigurableApplicationContext startNode(String nodeId) {
        return new SpringApplicationBuilder(TestApplication.class)
                .run(
                        "--server.port=0",
                        "--easyws.cluster.mode=redis",
                        "--easyws.cluster.node-id=" + nodeId,
                        "--easyws.cluster.redis-key-prefix=easyws-test",
                        "--easyws.auth.timeout=5s",
                        "--easyws.heartbeat.interval=30s",
                        "--easyws.reconnect.retain=5s",
                        "--easyws.auth.users[0].username=demo",
                        "--easyws.auth.users[0].password=demo",
                        "--easyws.auth.users[0].subject=demo",
                        "--spring.data.redis.host=" + REDIS.getHost(),
                        "--spring.data.redis.port=" + REDIS.getMappedPort(6379)
                );
    }

    private static int port(ConfigurableApplicationContext context) {
        return context.getEnvironment().getProperty("local.server.port", Integer.class);
    }
}
