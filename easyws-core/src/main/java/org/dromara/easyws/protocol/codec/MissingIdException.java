package org.dromara.easyws.protocol.codec;

public final class MissingIdException extends RuntimeException {

    public MissingIdException() {
        super("message id is required");
    }
}
