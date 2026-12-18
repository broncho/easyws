package org.dromara.easyws.auth.token;

import org.dromara.easyws.auth.Authenticator;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

public final class HmacJwtAuthenticator implements Authenticator {

    private final byte[] secret;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public HmacJwtAuthenticator(String hmacSecret) {
        this.secret = hmacSecret == null || hmacSecret.isBlank()
                ? null
                : hmacSecret.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean supports(String authType) {
        return "token".equals(authType);
    }

    @Override
    public Optional<String> authenticate(JsonNode credential) {
        if (secret == null || credential == null || !credential.isObject()) {
            return Optional.empty();
        }
        return verify(text(credential, "authorization"));
    }

    private Optional<String> verify(String token) {
        if (token == null) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }
        try {
            byte[] expected = sign(parts[0] + "." + parts[1]);
            byte[] actual = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(expected, actual)) {
                return Optional.empty();
            }
            JsonNode header = mapper.readTree(Base64.getUrlDecoder().decode(parts[0]));
            if (!"HS256".equals(header.path("alg").asString())) {
                return Optional.empty();
            }
            JsonNode payload = mapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            if (payload.has("exp") && Instant.now().getEpochSecond() >= payload.get("exp").asLong()) {
                return Optional.empty();
            }
            String subject = payload.path("sub").asString(null);
            if (subject == null || subject.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(subject);
        } catch (RuntimeException ex) {
            return Optional.empty();
        }
    }

    private byte[] sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(content.getBytes(StandardCharsets.US_ASCII));
        } catch (Exception ex) {
            throw new IllegalStateException("HMAC unavailable", ex);
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull() || value.isMissingNode()) {
            return null;
        }
        String text = value.asString();
        return text == null || text.isBlank() ? null : text;
    }
}
