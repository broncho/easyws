package org.dromara.easyws.auth.basic;

import org.dromara.easyws.auth.AuthCredential;
import org.dromara.easyws.auth.AuthUser;
import org.dromara.easyws.auth.Authenticator;
import org.dromara.easyws.auth.BasicCredential;
import org.dromara.easyws.auth.BasicUser;
import org.dromara.easyws.auth.ConfiguredUser;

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
    public Optional<AuthUser> authenticate(AuthCredential credential) {
        if (!(credential instanceof BasicCredential basic)) {
            return Optional.empty();
        }
        String username = blankToNull(basic.username());
        String password = blankToNull(basic.password());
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
                return Optional.of(new BasicUser(user.username(), subject));
            }
        }
        return Optional.empty();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static boolean constantTimeEquals(String left, String right) {
        if (left == null || right == null) {
            return false;
        }
        return MessageDigest.isEqual(left.getBytes(StandardCharsets.UTF_8), right.getBytes(StandardCharsets.UTF_8));
    }
}
