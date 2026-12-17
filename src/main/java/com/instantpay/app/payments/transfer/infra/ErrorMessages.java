package com.instantpay.app.payments.transfer.infra;

public enum ErrorMessages {
    IDEMPOTENCY_KEY_ALREADY_EXISTS("Idempotency key already exists"),
    INSUFFICIENT_BALANCE("Insufficient balance for the transfer"),
    INVALID_TRANSFER_AMOUNT("Invalid transfer amount"),
    SAME_WALLET_TRANSFER("Cannot transfer funds to the same wallet"),
    TRANSFER_NOT_FOUND("Transfer not found");

    private final String message;

    ErrorMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
