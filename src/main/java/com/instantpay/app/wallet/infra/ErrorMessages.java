package com.instantpay.app.wallet.infra;

public enum ErrorMessages {
    WALLET_NOT_FOUND("Wallet not found");

    private final String message;

    ErrorMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
