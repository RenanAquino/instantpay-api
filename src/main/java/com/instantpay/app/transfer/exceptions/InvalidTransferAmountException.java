package com.instantpay.app.transfer.exceptions;

import com.instantpay.app.transfer.infra.ErrorMessages;

public class InvalidTransferAmountException extends RuntimeException {
    
    public InvalidTransferAmountException() {
        super(ErrorMessages.INVALID_TRANSFER_AMOUNT.getMessage());
    }

    public InvalidTransferAmountException(String message) {
        super(message);
    }
    
}
