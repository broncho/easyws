package org.dromara.easyws.auth.token;

import org.dromara.easyws.auth.AuthUser;
import org.dromara.easyws.auth.BasicCredential;
import org.dromara.easyws.auth.TokenCredential;
import org.dromara.easyws.auth.TokenUser;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HmacJwtAuthenticatorTest {

    private static final String SECRET = "test-hmac-secret-test-hmac-secret";

    private final HmacJwtAuthenticator authenticator = new HmacJwtAuthenticator(SECRET);

    @Test
    void validTokenReturnsSubject() throws Exception {
        Optional<AuthUser> user = authenticator.authenticate(credential(jwt("demo", SECRET, null)));
        TokenUser token = assertInstanceOf(TokenUser.class, user.orElseThrow());
        assertEquals("demo", token.subject());
    }

    @Test
    void invalidTokenIsRejected() {
        assertTrue(authenticator.authenticate(credential("bad.token.value")).isEmpty());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        String token = jwt("demo", SECRET, Instant.now().getEpochSecond() - 10);
        assertTrue(authenticator.authenticate(credential(token)).isEmpty());
    }

    @Test
    void missingSecretRejectsEveryToken() throws Exception {
        HmacJwtAuthenticator rejecting = new HmacJwtAuthenticator(" ");
        assertTrue(rejecting.authenticate(credential(jwt("demo", SECRET, null))).isEmpty());
    }

    @Test
    void extrasAreIgnored() throws Exception {
        Optional<AuthUser> user = authenticator.authenticate(
                new TokenCredential(jwt("demo", SECRET, null), Map.of("tenantId", "t1"))
        );
        assertEquals(Optional.of("demo"), user.map(AuthUser::subject));
    }

    @Test
    void basicCredentialIsRejected() {
        assertTrue(authenticator.authenticate(new BasicCredential("demo", "demo", null)).isEmpty());
    }

    private static TokenCredential credential(String authorization) {
        return new TokenCredential(authorization, null);
    }

    private static String jwt(String subject, String secret, Long exp) throws Exception {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payloadJson = exp == null
                ? "{\"sub\":\"" + subject + "\"}"
                : "{\"sub\":\"" + subject + "\",\"exp\":" + exp + "}";
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String signature = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(mac.doFinal((header + "." + payload).getBytes(StandardCharsets.US_ASCII)));
        return header + "." + payload + "." + signature;
    }
}
