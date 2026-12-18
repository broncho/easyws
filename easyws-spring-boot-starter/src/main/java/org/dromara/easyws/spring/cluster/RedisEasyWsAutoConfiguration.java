package org.dromara.easyws.spring.cluster;

import io.lettuce.core.AbstractRedisClient;
import org.dromara.easyws.cluster.NodeDeliveryBus;
import org.dromara.easyws.cluster.SessionDirectory;
import org.dromara.easyws.cluster.redis.RedisNodeDeliveryBus;
import org.dromara.easyws.cluster.redis.RedisSessionDirectory;
import org.dromara.easyws.spring.EasyWsAutoConfiguration;
import org.dromara.easyws.spring.EasyWsProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

@AutoConfiguration(after = EasyWsAutoConfiguration.class, afterName = "org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration")
@ConditionalOnClass(StringRedisTemplate.class)
@ConditionalOnProperty(prefix = "easyws.cluster", name = "mode", havingValue = "redis")
public class RedisEasyWsAutoConfiguration {

    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean(SessionDirectory.class)
    SessionDirectory easyWsRedisSessionDirectory(RedisConnectionFactory connectionFactory, EasyWsProperties properties) {
        return new RedisSessionDirectory(lettuceClient(connectionFactory), properties.getCluster().getRedisKeyPrefix());
    }

    @Bean(destroyMethod = "stop")
    @ConditionalOnMissingBean(NodeDeliveryBus.class)
    NodeDeliveryBus easyWsRedisDeliveryBus(RedisConnectionFactory connectionFactory, EasyWsProperties properties) {
        return new RedisNodeDeliveryBus(
                lettuceClient(connectionFactory),
                EasyWsAutoConfiguration.nodeId(properties),
                properties.getCluster().getRedisKeyPrefix(),
                properties.getCluster().getDeliveryTimeout()
        );
    }

    static AbstractRedisClient lettuceClient(RedisConnectionFactory connectionFactory) {
        if (!(connectionFactory instanceof LettuceConnectionFactory lettuce)) {
            throw new IllegalStateException("easyws.cluster.mode=redis requires a Lettuce Redis client");
        }
        return lettuce.getRequiredNativeClient();
    }
}
