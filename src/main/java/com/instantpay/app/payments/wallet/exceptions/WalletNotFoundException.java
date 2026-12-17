package com.instantpay.app.payments.wallet.exceptions;

import com.instantpay.app.payments.wallet.infra.ErrorMessages;

public class WalletNotFoundException extends RuntimeException {
    
    public WalletNotFoundException(String message) {
        super(message);
    }

    public WalletNotFoundException() {
        super(ErrorMessages.WALLET_NOT_FOUND.getMessage());
    }
}
