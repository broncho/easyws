package org.dromara.easyws.transport;

import java.util.List;

public final class HandshakePolicy {

    public HandshakeDecision decide(
            String mode,
            boolean secure,
            String remoteAddr,
            String forwardedProto,
            List<String> trustedProxies
    ) {
        if ("wss".equalsIgnoreCase(mode) && !secure) {
            return new HandshakeDecision(false, false);
        }
        if ("ws".equalsIgnoreCase(mode) && secure) {
            return new HandshakeDecision(false, false);
        }
        return new HandshakeDecision(true, secure || arrivedViaTrustedProxy(remoteAddr, forwardedProto, trustedProxies));
    }

    private static boolean arrivedViaTrustedProxy(String remoteAddr, String forwardedProto, List<String> trustedProxies) {
        if (trustedProxies == null || trustedProxies.isEmpty() || remoteAddr == null) {
            return false;
        }
        if (trustedProxies.stream().noneMatch(remoteAddr::equals)) {
            return false;
        }
        if (forwardedProto == null || forwardedProto.isBlank()) {
            return false;
        }
        String first = forwardedProto.split(",")[0].trim();
        return "https".equalsIgnoreCase(first) || "wss".equalsIgnoreCase(first);
    }
}
