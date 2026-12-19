module io.github.broncho {
    requires tools.jackson.databind;
    requires org.slf4j;
    requires static lettuce.core;

    exports io.github.broncho.auth;
    exports io.github.broncho.auth.basic;
    exports io.github.broncho.auth.token;
    exports io.github.broncho.cluster;
    exports io.github.broncho.cluster.local;
    exports io.github.broncho.cluster.memory;
    exports io.github.broncho.cluster.redis;
    exports io.github.broncho.config;
    exports io.github.broncho.dispatch;
    exports io.github.broncho.engine;
    exports io.github.broncho.protocol;
    exports io.github.broncho.protocol.codec;
    exports io.github.broncho.protocol.message;
    exports io.github.broncho.protocol.payload;
    exports io.github.broncho.send;
    exports io.github.broncho.session;
    exports io.github.broncho.session.local;
    exports io.github.broncho.transport;
}
