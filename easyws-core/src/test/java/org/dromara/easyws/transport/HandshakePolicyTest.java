package org.dromara.easyws.transport;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HandshakePolicyTest {

    private final HandshakePolicy policy = new HandshakePolicy();

    @Test
    void plaintextModeIgnoresUntrustedForwardedHeader() {
        HandshakeDecision decision = policy.decide("ws", false, "10.0.0.8", "https", List.of());
        assertTrue(decision.accepted());
        assertFalse(decision.arrivedViaWss());
    }

    @Test
    void trustedProxyMarksConnectionAsWss() {
        HandshakeDecision decision = policy.decide("ws", false, "127.0.0.1", "https", List.of("127.0.0.1"));
        assertTrue(decision.accepted());
        assertTrue(decision.arrivedViaWss());
    }

    @Test
    void wssModeRejectsPlainHandshake() {
        HandshakeDecision decision = policy.decide("wss", false, "127.0.0.1", null, List.of());
        assertFalse(decision.accepted());
    }

    @Test
    void wsModeRejectsSecureHandshake() {
        HandshakeDecision decision = policy.decide("ws", true, "127.0.0.1", null, List.of());
        assertFalse(decision.accepted());
    }

    @Test
    void secureHandshakeIsRecordedAsWss() {
        HandshakeDecision decision = policy.decide("wss", true, "127.0.0.1", null, List.of());
        assertTrue(decision.accepted());
        assertTrue(decision.arrivedViaWss());
    }
}
