package io.github.broncho.cluster.local;

import io.github.broncho.cluster.DeliveryCommand;
import io.github.broncho.cluster.DeliveryResult;
import io.github.broncho.cluster.NodeDeliveryBus;

public final class LocalNodeDeliveryBus implements NodeDeliveryBus {

    private final String nodeId;
    private volatile DeliveryListener listener;

    public LocalNodeDeliveryBus(String nodeId) {
        this.nodeId = nodeId;
    }

    @Override
    public void start(DeliveryListener listener) {
        this.listener = listener;
    }

    @Override
    public DeliveryResult deliver(String targetNodeId, DeliveryCommand command) {
        if (!nodeId.equals(targetNodeId) || listener == null) {
            return DeliveryResult.undelivered(command.sessionId());
        }
        boolean ok = listener.onCommand(command);
        return ok ? DeliveryResult.delivered(command.sessionId()) : DeliveryResult.undelivered(command.sessionId());
    }

    @Override
    public void stop() {
        listener = null;
    }
}
