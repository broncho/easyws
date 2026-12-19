package io.github.broncho.transport;

public record HandshakeDecision(boolean accepted, boolean arrivedViaWss) {
}
