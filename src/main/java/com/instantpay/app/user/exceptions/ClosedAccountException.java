package com.instantpay.app.user.exceptions;

import com.instantpay.app.user.infra.ErrorMessages;

public class ClosedAccountException  extends RuntimeException {
    
    public ClosedAccountException() {
        super(ErrorMessages.CLOSED_ACCOUNT.getMessage());
    }
    
    public ClosedAccountException(String message) {
        super(message);
    }
    
}
