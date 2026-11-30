package com.instantpay.app.wallet.exceptions;

import com.instantpay.app.wallet.infra.ErrorMessages;

public class WalletNotFoundException extends RuntimeException {
    
    public WalletNotFoundException(String message) {
        super(message);
    }

    public WalletNotFoundException() {
        super(ErrorMessages.WALLET_NOT_FOUND.getMessage());
    }
}
