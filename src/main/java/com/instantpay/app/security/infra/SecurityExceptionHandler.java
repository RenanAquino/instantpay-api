package com.instantpay.app.security.infra;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.instantpay.app.security.exceptions.TokenGenerationException;
import com.instantpay.app.shared.infra.RestErrorMessage;

@ControllerAdvice
public class SecurityExceptionHandler {

    private ResponseEntity<RestErrorMessage> buildResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new RestErrorMessage(status, message));
    }

    @ExceptionHandler(TokenGenerationException.class)
    private ResponseEntity<RestErrorMessage> tokenGenerationHandler(
        TokenGenerationException exception
    ) {
        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            exception.getMessage()
        );
    }
}