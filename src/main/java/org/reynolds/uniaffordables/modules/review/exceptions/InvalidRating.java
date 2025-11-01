package org.reynolds.uniaffordables.modules.review.exceptions;

public class InvalidRating extends RuntimeException {
    public InvalidRating(String message) {
        super(message);
    }
}
