module org.dromara.easyws {
    requires tools.jackson.databind;
    requires org.slf4j;
    requires static lettuce.core;

    exports org.dromara.easyws.auth;
    exports org.dromara.easyws.auth.basic;
    exports org.dromara.easyws.auth.token;
    exports org.dromara.easyws.cluster;
    exports org.dromara.easyws.cluster.local;
    exports org.dromara.easyws.cluster.memory;
    exports org.dromara.easyws.cluster.redis;
    exports org.dromara.easyws.config;
    exports org.dromara.easyws.dispatch;
    exports org.dromara.easyws.engine;
    exports org.dromara.easyws.protocol;
    exports org.dromara.easyws.protocol.codec;
    exports org.dromara.easyws.protocol.message;
    exports org.dromara.easyws.protocol.payload;
    exports org.dromara.easyws.send;
    exports org.dromara.easyws.session;
    exports org.dromara.easyws.session.local;
    exports org.dromara.easyws.transport;
}
