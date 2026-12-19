package org.dromara.easyws.protocol.payload;

public record AuthResultPayload(
        boolean ok,
        String sessionId,
        String subject,
        String reconnectToken,
        String code
) {

    public static AuthResultPayload success(String sessionId, String subject, String reconnectToken) {
        return new AuthResultPayload(true, sessionId, subject, reconnectToken, null);
    }

    public static AuthResultPayload failure(String code) {
        return new AuthResultPayload(false, null, null, null, code);
    }
}
