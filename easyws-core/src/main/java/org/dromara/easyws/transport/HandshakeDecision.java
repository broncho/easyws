package org.dromara.easyws.transport;

public record HandshakeDecision(boolean accepted, boolean arrivedViaWss) {
}
