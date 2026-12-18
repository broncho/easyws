package org.dromara.easyws.auth.basic;

import org.dromara.easyws.auth.Authenticator;
import org.dromara.easyws.auth.ConfiguredUser;
import tools.jackson.databind.JsonNode;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Optional;

public final class ConfigBasicAuthenticator implements Authenticator {

    private final List<ConfiguredUser> users;

    public ConfigBasicAuthenticator(List<ConfiguredUser> users) {
        this.users = users == null ? List.of() : List.copyOf(users);
    }

    @Override
    public boolean supports(String authType) {
        return "basic".equals(authType);
    }

    @Override
    public Optional<String> authenticate(JsonNode credential) {
        if (credential == null || !credential.isObject()) {
            return Optional.empty();
        }
        String username = text(credential, "username");
        String password = text(credential, "password");
        if (username == null || password == null) {
            return Optional.empty();
        }
        for (ConfiguredUser user : users) {
            if (user == null || user.username() == null || user.password() == null) {
                continue;
            }
            if (constantTimeEquals(user.username(), username) && constantTimeEquals(user.password(), password)) {
                String subject = user.subject() == null || user.subject().isBlank()
                        ? user.username()
                        : user.subject();
                return Optional.of(subject);
            }
        }
        return Optional.empty();
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull() || value.isMissingNode()) {
            return null;
        }
        String text = value.asString();
        return text == null || text.isBlank() ? null : text;
    }

    private static boolean constantTimeEquals(String left, String right) {
        if (left == null || right == null) {
            return false;
        }
        return MessageDigest.isEqual(left.getBytes(StandardCharsets.UTF_8), right.getBytes(StandardCharsets.UTF_8));
    }
}
