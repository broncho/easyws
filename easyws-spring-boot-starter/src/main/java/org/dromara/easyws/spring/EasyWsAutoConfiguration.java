package org.dromara.easyws.spring;

import org.dromara.easyws.auth.Authenticator;
import org.dromara.easyws.auth.ConfiguredUser;
import org.dromara.easyws.auth.basic.ConfigBasicAuthenticator;
import org.dromara.easyws.auth.token.HmacJwtAuthenticator;
import org.dromara.easyws.cluster.NodeDeliveryBus;
import org.dromara.easyws.cluster.SessionDirectory;
import org.dromara.easyws.cluster.local.LocalNodeDeliveryBus;
import org.dromara.easyws.cluster.memory.InMemorySessionDirectory;
import org.dromara.easyws.config.EasyWsSettings;
import org.dromara.easyws.dispatch.ApplicationMessageHandler;
import org.dromara.easyws.engine.EasyWsEngine;
import org.dromara.easyws.protocol.codec.EnvelopeCodec;
import org.dromara.easyws.send.EasyWsMessenger;
import org.dromara.easyws.spring.websocket.EasyWsHandshakeInterceptor;
import org.dromara.easyws.spring.websocket.EasyWsWebSocketHandler;
import org.dromara.easyws.transport.HandshakePolicy;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@AutoConfiguration
@EnableWebSocket
@EnableConfigurationProperties(EasyWsProperties.class)
public class EasyWsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    EnvelopeCodec easyWsEnvelopeCodec() {
        return new EnvelopeCodec();
    }

    @Bean
    @ConditionalOnMissingBean
    HandshakePolicy easyWsHandshakePolicy() {
        return new HandshakePolicy();
    }

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    Authenticator easyWsBasicAuthenticator(EasyWsProperties properties) {
        List<ConfiguredUser> users = new ArrayList<>();
        for (EasyWsProperties.User user : properties.getAuth().getUsers()) {
            users.add(new ConfiguredUser(user.getUsername(), user.getPassword(), user.getSubject()));
        }
        return new ConfigBasicAuthenticator(users);
    }

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    Authenticator easyWsTokenAuthenticator(EasyWsProperties properties) {
        return new HmacJwtAuthenticator(properties.getAuth().getToken().getHmacSecret());
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "easyws.cluster", name = "mode", havingValue = "local", matchIfMissing = true)
    SessionDirectory easyWsLocalSessionDirectory() {
        return new InMemorySessionDirectory();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "easyws.cluster", name = "mode", havingValue = "local", matchIfMissing = true)
    NodeDeliveryBus easyWsLocalDeliveryBus(EasyWsProperties properties) {
        return new LocalNodeDeliveryBus(nodeId(properties));
    }

    @Bean
    @ConditionalOnMissingBean
    EasyWsEngine easyWsEngine(
            EasyWsProperties properties,
            SessionDirectory directory,
            NodeDeliveryBus deliveryBus,
            ObjectProvider<Authenticator> authenticators,
            ObjectProvider<ApplicationMessageHandler> handlers,
            EnvelopeCodec codec
    ) {
        EasyWsSettings settings = new EasyWsSettings(
                nodeId(properties),
                properties.getAuth().getTimeout(),
                properties.getHeartbeat().getInterval(),
                properties.getHeartbeat().getAllowedMisses(),
                properties.getReconnect().getRetain(),
                properties.getMessage().getMaxPayloadBytes(),
                properties.getMaxConnections(),
                properties.getCluster().getDeliveryTimeout(),
                "redis".equalsIgnoreCase(properties.getCluster().getMode())
        );
        List<Authenticator> authenticatorList = authenticators.orderedStream().toList();
        List<ApplicationMessageHandler> handlerList = handlers.orderedStream().toList();
        return new EasyWsEngine(
                settings,
                directory,
                deliveryBus,
                authenticatorList,
                handlerList,
                codec,
                Clock.systemUTC()
        );
    }

    @Bean
    EasyWsMessenger easyWsMessenger(EasyWsEngine engine, EnvelopeCodec codec) {
        return new EasyWsMessenger(engine, codec);
    }

    @Bean
    EasyWsWebSocketHandler easyWsWebSocketHandler(EasyWsEngine engine) {
        return new EasyWsWebSocketHandler(engine);
    }

    @Bean
    WebSocketConfigurer easyWsWebSocketConfigurer(
            EasyWsProperties properties,
            EasyWsWebSocketHandler handler,
            HandshakePolicy handshakePolicy
    ) {
        return registry -> registry.addHandler(handler, properties.getEndpoint())
                .addInterceptors(new EasyWsHandshakeInterceptor(properties, handshakePolicy))
                .setAllowedOrigins("*");
    }

    @Bean
    ServletServerContainerFactoryBean easyWsWebSocketContainer(EasyWsProperties properties) {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        int buffer = Math.max(64 * 1024, properties.getMessage().getMaxPayloadBytes() * 4);
        container.setMaxTextMessageBufferSize(buffer);
        container.setMaxBinaryMessageBufferSize(buffer);
        return container;
    }

    public static String nodeId(EasyWsProperties properties) {
        String configured = properties.getCluster().getNodeId();
        if (configured == null || configured.isBlank()) {
            String generated = UUID.randomUUID().toString();
            properties.getCluster().setNodeId(generated);
            return generated;
        }
        return configured;
    }
}
