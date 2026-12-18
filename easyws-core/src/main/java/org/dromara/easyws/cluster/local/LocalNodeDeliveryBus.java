package org.dromara.easyws.cluster.local;

import org.dromara.easyws.cluster.DeliveryCommand;
import org.dromara.easyws.cluster.DeliveryResult;
import org.dromara.easyws.cluster.NodeDeliveryBus;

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
