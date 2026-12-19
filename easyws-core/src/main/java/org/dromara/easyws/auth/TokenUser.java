package org.dromara.easyws.auth;

public record TokenUser(String subject) implements AuthUser {
}
