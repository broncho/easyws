package org.dromara.easyws.spring;

import org.dromara.easyws.engine.EasyWsEngine;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransportTest {

    @SpringBootTest(classes = TestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
    @Nested
    class PlainMode {
        @LocalServerPort
        int port;

        @Autowired
        EasyWsEngine engine;

        @Test
        void plaintextHandshakeSucceedsAndForgedForwardedHeaderIsIgnored() throws Exception {
            try (WsTestClient client = new WsTestClient()) {
                client.connect(
                        URI.create("ws://localhost:" + port + "/easyws"),
                        Map.of("X-Forwarded-Proto", "https"),
                        false
                );
                client.send("{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\"}}");
                client.awaitKind("auth_result", Duration.ofSeconds(3));
                String connectionId = engine.registry().openConnections().get(0).connectionId();
                assertFalse(engine.arrivedViaWss(connectionId));
            }
        }
    }

    @SpringBootTest(
            classes = TestApplication.class,
            webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
            properties = "easyws.transport.trusted-proxies[0]=127.0.0.1"
    )
    @Nested
    class TrustedProxy {
        @LocalServerPort
        int port;

        @Autowired
        EasyWsEngine engine;

        @Test
        void trustedProxyMarksConnectionAsWss() throws Exception {
            try (WsTestClient client = new WsTestClient()) {
                client.connect(
                        URI.create("ws://127.0.0.1:" + port + "/easyws"),
                        Map.of("X-Forwarded-Proto", "https"),
                        false
                );
                client.send("{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\"}}");
                client.awaitKind("auth_result", Duration.ofSeconds(3));
                String connectionId = engine.registry().openConnections().get(0).connectionId();
                assertTrue(engine.arrivedViaWss(connectionId));
            }
        }
    }

    @SpringBootTest(
            classes = TestApplication.class,
            webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
            properties = {
                    "easyws.transport.mode=wss",
                    "server.ssl.enabled=true",
                    "server.ssl.key-store=file:${java.io.tmpdir}/easyws-test.p12",
                    "server.ssl.key-store-password=changeit",
                    "server.ssl.key-store-type=PKCS12"
            }
    )
    @Nested
    class SecureMode {
        static {
            Keystores.ensure();
        }

        @LocalServerPort
        int port;

        @Test
        void wssHandshakeAuthenticatesAndPlaintextIsRejected() throws Exception {
            try (WsTestClient client = new WsTestClient()) {
                client.connect(URI.create("wss://localhost:" + port + "/easyws"), Map.of(), true);
                client.send("{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\"}}");
                assertTrue(client.awaitKind("auth_result", Duration.ofSeconds(3)).path("payload").path("ok").asBoolean());
            }
            assertThrows(Exception.class, () -> {
                WsTestClient plain = new WsTestClient();
                plain.connect(URI.create("ws://localhost:" + port + "/easyws"));
            });
        }
    }

    @SpringBootTest(
            classes = TestApplication.class,
            webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
            properties = {
                    "easyws.transport.mode=ws",
                    "server.ssl.enabled=true",
                    "server.ssl.key-store=file:${java.io.tmpdir}/easyws-test.p12",
                    "server.ssl.key-store-password=changeit",
                    "server.ssl.key-store-type=PKCS12"
            }
    )
    @Nested
    class PlainModeRejectsTls {
        static {
            Keystores.ensure();
        }

        @LocalServerPort
        int port;

        @Test
        void tlsWebsocketHandshakeIsRejectedWhenModeIsWs() {
            assertThrows(Exception.class, () -> {
                WsTestClient client = new WsTestClient();
                client.connect(URI.create("wss://localhost:" + port + "/easyws"), Map.of(), true);
            });
        }
    }
}
