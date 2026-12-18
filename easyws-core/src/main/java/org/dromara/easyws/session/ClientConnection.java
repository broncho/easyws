package org.dromara.easyws.session;

public interface ClientConnection {

    String connectionId();

    void send(String text);

    void close();

    boolean isOpen();
}
