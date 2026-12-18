package org.dromara.easyws.auth.token;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HmacJwtAuthenticatorTest {

    private static final String SECRET = "test-hmac-secret-test-hmac-secret";

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final HmacJwtAuthenticator authenticator = new HmacJwtAuthenticator(SECRET);

    @Test
    void validTokenReturnsSubject() throws Exception {
        Optional<String> subject = authenticator.authenticate(credential(jwt("demo", SECRET, null)));
        assertEquals(Optional.of("demo"), subject);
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

    private ObjectNode credential(String authorization) {
        ObjectNode node = mapper.createObjectNode();
        node.put("authType", "token");
        node.put("authorization", authorization);
        return node;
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
