package org.dromara.easyws.cluster;

public class DirectoryWriteException extends RuntimeException {

    public DirectoryWriteException(String message, Throwable cause) {
        super(message, cause);
    }

    public DirectoryWriteException(String message) {
        super(message);
    }
}
