package org.dromara.easyws.spring;

import org.dromara.easyws.auth.AuthCredential;
import org.dromara.easyws.auth.AuthUser;
import org.dromara.easyws.auth.Authenticator;
import org.dromara.easyws.auth.BasicCredential;
import org.dromara.easyws.auth.BasicUser;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        classes = {TestApplication.class, CustomAuthReplacementTest.CustomAuthConfig.class},
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class CustomAuthReplacementTest {

    @LocalServerPort
    int port;

    @Test
    void customBasicAuthenticatorReplacesDefault() throws Exception {
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"auth\",\"id\":\"a1\",\"payload\":{\"authType\":\"basic\",\"username\":\"demo\",\"password\":\"demo\"}}");
            JsonNode rejected = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertFalse(rejected.path("payload").path("ok").asBoolean());
        }
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"auth\",\"id\":\"a2\",\"payload\":{\"authType\":\"basic\",\"username\":\"custom\",\"password\":\"custom\"}}");
            JsonNode ok = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertTrue(ok.path("payload").path("ok").asBoolean());
            assertEquals("custom-user", ok.path("payload").path("subject").asString());
        }
    }

    @Test
    void customAuthenticatorReceivesExtras() throws Exception {
        try (WsTestClient client = new WsTestClient()) {
            client.connect(uri());
            client.send("{\"kind\":\"auth\",\"id\":\"a3\",\"payload\":{\"authType\":\"basic\",\"username\":\"custom\",\"password\":\"custom\",\"extras\":{\"tenantId\":\"t1\"}}}");
            JsonNode ok = client.awaitKind("auth_result", Duration.ofSeconds(3));
            assertTrue(ok.path("payload").path("ok").asBoolean());
            assertEquals("tenant-t1", ok.path("payload").path("subject").asString());
        }
    }

    private URI uri() {
        return URI.create("ws://localhost:" + port + "/easyws");
    }

    @TestConfiguration
    static class CustomAuthConfig {

        @Bean
        @Order(Ordered.HIGHEST_PRECEDENCE)
        Authenticator customBasicAuthenticator() {
            return new Authenticator() {
                @Override
                public boolean supports(String authType) {
                    return "basic".equals(authType);
                }

                @Override
                public Optional<AuthUser> authenticate(AuthCredential credential) {
                    if (!(credential instanceof BasicCredential basic)) {
                        return Optional.empty();
                    }
                    if (!"custom".equals(basic.username()) || !"custom".equals(basic.password())) {
                        return Optional.empty();
                    }
                    Map<String, Object> extras = basic.extras();
                    if (extras != null && extras.get("tenantId") != null) {
                        return Optional.of(new BasicUser(basic.username(), "tenant-" + extras.get("tenantId")));
                    }
                    return Optional.of(new BasicUser(basic.username(), "custom-user"));
                }
            };
        }
    }
}
