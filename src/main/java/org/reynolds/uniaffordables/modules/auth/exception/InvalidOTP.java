package org.reynolds.uniaffordables.modules.auth.exception;

public class InvalidOTP extends RuntimeException {
    public InvalidOTP(String message) {
        super(message);
    }
}
