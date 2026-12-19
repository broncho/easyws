package org.dromara.easyws.auth;

public record BasicUser(String username, String subject) implements AuthUser {
}
