package com.instantpay.app.security.exceptions;

public class TokenGenerationException extends RuntimeException {

    public TokenGenerationException() {
        super("Error generating JWT token");
    }

    public TokenGenerationException(String message) {
        super(message);
    }
}