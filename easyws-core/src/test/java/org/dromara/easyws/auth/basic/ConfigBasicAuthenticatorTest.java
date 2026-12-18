package org.dromara.easyws.auth.basic;

import org.dromara.easyws.auth.ConfiguredUser;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigBasicAuthenticatorTest {

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final ConfigBasicAuthenticator authenticator = new ConfigBasicAuthenticator(List.of(
            new ConfiguredUser("demo", "demo", "demo-subject"),
            new ConfiguredUser("other", "other", null)
    ));

    @Test
    void matchingUserReturnsConfiguredSubject() {
        Optional<String> subject = authenticator.authenticate(credential("demo", "demo"));
        assertEquals(Optional.of("demo-subject"), subject);
    }

    @Test
    void missingSubjectFallsBackToUsername() {
        Optional<String> subject = authenticator.authenticate(credential("other", "other"));
        assertEquals(Optional.of("other"), subject);
    }

    @Test
    void mismatchedPasswordIsRejected() {
        assertTrue(authenticator.authenticate(credential("demo", "wrong")).isEmpty());
    }

    @Test
    void supportsOnlyBasic() {
        assertTrue(authenticator.supports("basic"));
        assertFalse(authenticator.supports("token"));
    }

    private ObjectNode credential(String username, String password) {
        ObjectNode node = mapper.createObjectNode();
        node.put("authType", "basic");
        node.put("username", username);
        node.put("password", password);
        return node;
    }
}
