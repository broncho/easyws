package org.dromara.easyws.cluster.redis;

import io.lettuce.core.AbstractRedisClient;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.pubsub.StatefulRedisPubSubConnection;

final class LettuceConnections {

    private LettuceConnections() {
    }

    static RedisClient requireClient(AbstractRedisClient client) {
        if (client instanceof RedisClient redisClient) {
            return redisClient;
        }
        throw new IllegalArgumentException("easyws redis implementations require a standalone Lettuce RedisClient");
    }

    static StatefulRedisConnection<String, String> connect(AbstractRedisClient client) {
        return requireClient(client).connect();
    }

    static StatefulRedisPubSubConnection<String, String> connectPubSub(AbstractRedisClient client) {
        return requireClient(client).connectPubSub();
    }
}
