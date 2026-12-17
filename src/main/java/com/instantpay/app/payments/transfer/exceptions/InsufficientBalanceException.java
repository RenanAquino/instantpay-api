package com.instantpay.app.payments.transfer.exceptions;

import com.instantpay.app.payments.transfer.infra.ErrorMessages;

public class InsufficientBalanceException extends RuntimeException {
    
    public InsufficientBalanceException() {
        super(ErrorMessages.INSUFFICIENT_BALANCE.getMessage());
    }

    public InsufficientBalanceException(String message) {
        super(message);
    }
}
