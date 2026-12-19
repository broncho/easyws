package io.github.broncho.auth;

public record BasicUser(String username, String subject) implements AuthUser {
}
