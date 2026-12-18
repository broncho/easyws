package org.dromara.easyws.spring;

import com.redis.testcontainers.RedisContainer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClusterDirectoryFailureTest {

    @Test
    void directoryWriteFailureRejectsAuthentication() throws Exception {
        RedisContainer redis = new RedisContainer(DockerImageName.parse("redis:7-alpine"));
        redis.start();
        ConfigurableApplicationContext node = new SpringApplicationBuilder(TestApplication.class)
                .run(
                        "--server.port=0",
                        "--easyws.cluster.mode=redis",
                        "--easyws.cluster.node-id=node-fail",
                        "--easyws.auth.users[0].username=demo",
                        "--easyws.auth.users[0].password=demo",
                        "--easyws.auth.users[0].subject=demo",
                        "--spring.data.redis.host=" + redis.getHost(),
                        "--spring.data.redis.port=" + redis.getMappedPort(6379),
                        "--spring.data.redis.timeout=1s",
                        "--spring.data.redis.connect-timeout=1s"
                );
        try {
            redis.stop();
            int port = node.getEnvironment().getProperty("local.server.port", Integer.class);
            WsTestClient client = new WsTestClient();
            client.connect(URI.create("ws://localhost:" + port + "/easyws"));
            client.send("{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\"}}");
            JsonNode auth = client.awaitKind("auth_result", Duration.ofSeconds(6));
            assertFalse(auth.path("payload").path("ok").asBoolean());
            assertTrue(auth.path("payload").path("sessionId").isMissingNode());
            client.close();
        } finally {
            node.close();
        }
    }
}
