package org.dromara.easyws.cluster.redis;

import io.lettuce.core.AbstractRedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;
import io.lettuce.core.pubsub.RedisPubSubAdapter;
import io.lettuce.core.pubsub.StatefulRedisPubSubConnection;
import org.dromara.easyws.cluster.DeliveryCommand;
import org.dromara.easyws.cluster.DeliveryResult;
import org.dromara.easyws.cluster.NodeDeliveryBus;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public final class RedisNodeDeliveryBus implements NodeDeliveryBus {

    private final AbstractRedisClient client;
    private final String nodeId;
    private final String prefix;
    private final Duration timeout;
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final Map<String, CompletableFuture<Boolean>> pending = new ConcurrentHashMap<>();
    private volatile DeliveryListener listener;
    private StatefulRedisConnection<String, String> commandConnection;
    private RedisCommands<String, String> commands;
    private StatefulRedisPubSubConnection<String, String> pubSubConnection;

    public RedisNodeDeliveryBus(
            AbstractRedisClient client,
            String nodeId,
            String prefix,
            Duration timeout
    ) {
        this.client = client;
        this.nodeId = nodeId;
        this.prefix = prefix;
        this.timeout = timeout;
    }

    @Override
    public synchronized void start(DeliveryListener listener) {
        this.listener = listener;
        this.commandConnection = LettuceConnections.connect(client);
        this.commands = commandConnection.sync();
        this.pubSubConnection = LettuceConnections.connectPubSub(client);
        this.pubSubConnection.addListener(new RedisPubSubAdapter<>() {
            @Override
            public void message(String channel, String body) {
                onMessage(channel, body);
            }
        });
        this.pubSubConnection.sync().subscribe(nodeChannel(nodeId), ackChannel(nodeId));
    }

    @Override
    public DeliveryResult deliver(String targetNodeId, DeliveryCommand command) {
        if (nodeId.equals(targetNodeId)) {
            boolean ok = listener != null && listener.onCommand(command);
            return ok ? DeliveryResult.delivered(command.sessionId()) : DeliveryResult.undelivered(command.sessionId());
        }
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        pending.put(command.deliveryId(), future);
        try {
            commands.publish(nodeChannel(targetNodeId), writeCommand(command));
            Boolean ok = future.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
            return Boolean.TRUE.equals(ok)
                    ? DeliveryResult.delivered(command.sessionId())
                    : DeliveryResult.undelivered(command.sessionId());
        } catch (Exception ex) {
            return DeliveryResult.undelivered(command.sessionId());
        } finally {
            pending.remove(command.deliveryId());
        }
    }

    @Override
    public synchronized void stop() {
        if (pubSubConnection != null) {
            pubSubConnection.close();
            pubSubConnection = null;
        }
        if (commandConnection != null) {
            commandConnection.close();
            commandConnection = null;
        }
        commands = null;
        pending.values().forEach(future -> future.complete(false));
        pending.clear();
        listener = null;
    }

    private void onMessage(String channel, String body) {
        if (channel.equals(ackChannel(nodeId))) {
            JsonNode ack = mapper.readTree(body);
            CompletableFuture<Boolean> future = pending.get(ack.path("deliveryId").asString());
            if (future != null) {
                future.complete(ack.path("ok").asBoolean(false));
            }
            return;
        }
        DeliveryCommand command = readCommand(body);
        boolean ok = listener != null && listener.onCommand(command);
        ObjectNode ack = mapper.createObjectNode();
        ack.put("deliveryId", command.deliveryId());
        ack.put("ok", ok);
        commands.publish(ackChannel(command.replyNodeId()), mapper.writeValueAsString(ack));
    }

    private String writeCommand(DeliveryCommand command) {
        ObjectNode node = mapper.createObjectNode();
        node.put("deliveryId", command.deliveryId());
        node.put("replyNodeId", command.replyNodeId());
        node.put("sessionId", command.sessionId());
        node.put("action", command.action());
        if (command.envelopeJson() != null) {
            node.put("envelopeJson", command.envelopeJson());
        }
        return mapper.writeValueAsString(node);
    }

    private DeliveryCommand readCommand(String body) {
        JsonNode node = mapper.readTree(body);
        String envelope = node.has("envelopeJson") ? node.get("envelopeJson").asString() : null;
        return new DeliveryCommand(
                node.path("deliveryId").asString(),
                node.path("replyNodeId").asString(),
                node.path("sessionId").asString(),
                envelope,
                node.path("action").asString()
        );
    }

    private String nodeChannel(String id) {
        return prefix + ":node:" + id;
    }

    private String ackChannel(String id) {
        return prefix + ":ack:" + id;
    }
}
