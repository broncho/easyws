package io.github.broncho.session;

public interface ClientConnection {

    String connectionId();

    void send(String text);

    void close();

    boolean isOpen();
}
