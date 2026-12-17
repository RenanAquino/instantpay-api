package com.instantpay.app.payments.transfer.exceptions;

import com.instantpay.app.payments.transfer.infra.ErrorMessages;

public class TransferNotFoundException extends RuntimeException {
    
    public TransferNotFoundException() {
        super(ErrorMessages.TRANSFER_NOT_FOUND.getMessage());
    }

    public TransferNotFoundException(String message) {
        super(message);
    }
}
