package com.instantpay.app.user.exceptions;

import com.instantpay.app.user.infra.ErrorMessages;

public class EmailAlreadyExistsException extends RuntimeException {
    
    public EmailAlreadyExistsException(String message) {
        super();
    }

    public EmailAlreadyExistsException() {
        super(ErrorMessages.EMAIL_ALREADY_EXISTS.getMessage());
    }
}
