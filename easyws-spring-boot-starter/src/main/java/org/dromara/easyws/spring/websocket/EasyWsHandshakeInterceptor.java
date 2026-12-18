package org.dromara.easyws.spring.websocket;

import jakarta.servlet.http.HttpServletRequest;
import org.dromara.easyws.spring.EasyWsProperties;
import org.dromara.easyws.transport.HandshakeDecision;
import org.dromara.easyws.transport.HandshakePolicy;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

public final class EasyWsHandshakeInterceptor implements HandshakeInterceptor {

    public static final String ARRIVED_VIA_WSS = "easyws.arrivedViaWss";

    private final EasyWsProperties properties;
    private final HandshakePolicy handshakePolicy;

    public EasyWsHandshakeInterceptor(EasyWsProperties properties, HandshakePolicy handshakePolicy) {
        this.properties = properties;
        this.handshakePolicy = handshakePolicy;
    }

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes
    ) {
        if (!(request instanceof ServletServerHttpRequest servletRequest)) {
            response.setStatusCode(HttpStatus.BAD_REQUEST);
            return false;
        }
        HttpServletRequest http = servletRequest.getServletRequest();
        HandshakeDecision decision = handshakePolicy.decide(
                properties.getTransport().getMode(),
                http.isSecure(),
                http.getRemoteAddr(),
                http.getHeader("X-Forwarded-Proto"),
                properties.getTransport().getTrustedProxies()
        );
        if (!decision.accepted()) {
            response.setStatusCode(HttpStatus.FORBIDDEN);
            return false;
        }
        attributes.put(ARRIVED_VIA_WSS, decision.arrivedViaWss());
        return true;
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception
    ) {
        // no-op
    }
}
