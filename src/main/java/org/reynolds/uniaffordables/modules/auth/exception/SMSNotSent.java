package org.reynolds.uniaffordables.modules.auth.exception;

public class SMSNotSent extends RuntimeException {
    public SMSNotSent(String message) {
        super(message);
    }
}
