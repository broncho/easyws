package io.github.broncho.auth;

public record TokenUser(String subject) implements AuthUser {
}
