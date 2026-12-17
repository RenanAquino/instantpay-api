package com.instantpay.app.payments.transfer.exceptions;

import com.instantpay.app.payments.transfer.infra.ErrorMessages;

public class InvalidTransferAmountException extends RuntimeException {
    
    public InvalidTransferAmountException() {
        super(ErrorMessages.INVALID_TRANSFER_AMOUNT.getMessage());
    }

    public InvalidTransferAmountException(String message) {
        super(message);
    }
    
}
