package org.helmo.exception;

public class ProtocolNotFoundException extends RuntimeException {
    public ProtocolNotFoundException(String message) {
        super(message);
    }
}
