package com.instantpay.app.transfer.exceptions;

import com.instantpay.app.transfer.infra.ErrorMessages;

public class SameWalletTransferException extends RuntimeException {
    
    public SameWalletTransferException() {
        super(ErrorMessages.SAME_WALLET_TRANSFER.getMessage());
    }

    public SameWalletTransferException(String message) {
        super(message);
    }

}
