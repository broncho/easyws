package io.github.broncho.protocol.payload;

import io.github.broncho.auth.AuthCredential;

public record AuthPayload(String authType, AuthCredential credential) {
}
