package org.reynolds.uniaffordables.modules.cart.exception;

public class EmptyCart extends RuntimeException {
    public EmptyCart(String message) {
        super(message);
    }
}
