package org.dromara.easyws.spring;

import org.dromara.easyws.auth.Authenticator;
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
                public Optional<String> authenticate(JsonNode credential) {
                    if (credential == null || !credential.isObject()) {
                        return Optional.empty();
                    }
                    String username = credential.path("username").asString(null);
                    String password = credential.path("password").asString(null);
                    if ("custom".equals(username) && "custom".equals(password)) {
                        return Optional.of("custom-user");
                    }
                    return Optional.empty();
                }
            };
        }
    }
}
