package io.github.broncho.protocol.codec;

public final class MissingIdException extends RuntimeException {

    public MissingIdException() {
        super("message id is required");
    }
}
