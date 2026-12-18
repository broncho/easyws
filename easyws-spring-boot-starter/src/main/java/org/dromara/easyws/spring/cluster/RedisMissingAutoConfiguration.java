package org.dromara.easyws.spring.cluster;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnProperty(prefix = "easyws.cluster", name = "mode", havingValue = "redis")
@ConditionalOnMissingClass("org.springframework.data.redis.core.StringRedisTemplate")
public class RedisMissingAutoConfiguration {

    @Bean
    Object easyWsRedisRequired() {
        throw new IllegalStateException("easyws.cluster.mode=redis requires spring-boot-starter-data-redis");
    }
}
