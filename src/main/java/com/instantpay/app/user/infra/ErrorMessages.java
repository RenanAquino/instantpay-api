package com.instantpay.app.user.infra;

public enum ErrorMessages {
    CLOSED_ACCOUNT("Account is closed"),
    USER_NOT_FOUND("User not found"),
    EMAIL_ALREADY_EXISTS("Email already exists");

    private final String message;

    ErrorMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
