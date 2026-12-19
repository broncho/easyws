package io.github.broncho.cluster;

public interface NodeDeliveryBus {

    void start(DeliveryListener listener);

    DeliveryResult deliver(String targetNodeId, DeliveryCommand command);

    void stop();

    interface DeliveryListener {
        boolean onCommand(DeliveryCommand command);
    }
}
