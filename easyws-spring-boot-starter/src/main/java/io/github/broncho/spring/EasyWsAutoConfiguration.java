package io.github.broncho.spring;

import io.github.broncho.auth.Authenticator;
import io.github.broncho.auth.ConfiguredUser;
import io.github.broncho.auth.basic.ConfigBasicAuthenticator;
import io.github.broncho.auth.token.HmacJwtAuthenticator;
import io.github.broncho.cluster.NodeDeliveryBus;
import io.github.broncho.cluster.SessionDirectory;
import io.github.broncho.cluster.local.LocalNodeDeliveryBus;
import io.github.broncho.cluster.memory.InMemorySessionDirectory;
import io.github.broncho.config.EasyWsSettings;
import io.github.broncho.dispatch.ApplicationMessageHandler;
import io.github.broncho.engine.EasyWsEngine;
import io.github.broncho.protocol.codec.EnvelopeCodec;
import io.github.broncho.send.EasyWsMessenger;
import io.github.broncho.spring.websocket.EasyWsHandshakeInterceptor;
import io.github.broncho.spring.websocket.EasyWsWebSocketHandler;
import io.github.broncho.transport.HandshakePolicy;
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
