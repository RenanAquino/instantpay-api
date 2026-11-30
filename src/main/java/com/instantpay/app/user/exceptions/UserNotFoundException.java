package com.instantpay.app.user.exceptions;

import com.instantpay.app.user.infra.ErrorMessages;

public class UserNotFoundException extends RuntimeException {
    
    public UserNotFoundException() {
        super(ErrorMessages.USER_NOT_FOUND.getMessage());
    }
    public UserNotFoundException(String message) {
        super(message);
    }
}
