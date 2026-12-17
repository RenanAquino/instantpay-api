package com.instantpay.app.payments.transfer.exceptions;

import com.instantpay.app.payments.transfer.infra.ErrorMessages;

public class IdempotencyKeyAlreadyExistsException extends RuntimeException {
    
    public IdempotencyKeyAlreadyExistsException() {
        super(ErrorMessages.IDEMPOTENCY_KEY_ALREADY_EXISTS.getMessage());
    }

    public IdempotencyKeyAlreadyExistsException(String message) {
        super(message);
    }
    
}
