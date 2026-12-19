package org.dromara.easyws.auth.basic;

import org.dromara.easyws.auth.AuthUser;
import org.dromara.easyws.auth.BasicCredential;
import org.dromara.easyws.auth.BasicUser;
import org.dromara.easyws.auth.ConfiguredUser;
import org.dromara.easyws.auth.TokenCredential;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigBasicAuthenticatorTest {

    private final ConfigBasicAuthenticator authenticator = new ConfigBasicAuthenticator(List.of(
            new ConfiguredUser("demo", "demo", "demo-subject"),
            new ConfiguredUser("other", "other", null)
    ));

    @Test
    void matchingUserReturnsConfiguredSubject() {
        Optional<AuthUser> user = authenticator.authenticate(credential("demo", "demo"));
        BasicUser basic = assertInstanceOf(BasicUser.class, user.orElseThrow());
        assertEquals("demo", basic.username());
        assertEquals("demo-subject", basic.subject());
    }

    @Test
    void missingSubjectFallsBackToUsername() {
        Optional<AuthUser> user = authenticator.authenticate(credential("other", "other"));
        assertEquals(Optional.of("other"), user.map(AuthUser::subject));
    }

    @Test
    void mismatchedPasswordIsRejected() {
        assertTrue(authenticator.authenticate(credential("demo", "wrong")).isEmpty());
    }

    @Test
    void extrasAreIgnored() {
        Optional<AuthUser> user = authenticator.authenticate(
                new BasicCredential("demo", "demo", Map.of("tenantId", "t1"))
        );
        assertEquals(Optional.of("demo-subject"), user.map(AuthUser::subject));
    }

    @Test
    void tokenCredentialIsRejected() {
        assertTrue(authenticator.authenticate(new TokenCredential("abc", null)).isEmpty());
    }

    @Test
    void supportsOnlyBasic() {
        assertTrue(authenticator.supports("basic"));
        assertFalse(authenticator.supports("token"));
    }

    private static BasicCredential credential(String username, String password) {
        return new BasicCredential(username, password, null);
    }
}
