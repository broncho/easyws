package org.dromara.easyws.spring;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        classes = TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "easyws.auth.timeout=400ms"
)
class AuthTimeoutTest {

    @LocalServerPort
    int port;

    @Test
    void unauthenticatedConnectionClosesAfterTimeout() throws Exception {
        try (WsTestClient client = new WsTestClient()) {
            client.connect(URI.create("ws://localhost:" + port + "/easyws"));
            assertTrue(client.awaitClosed(Duration.ofSeconds(3)));
        }
    }
}
