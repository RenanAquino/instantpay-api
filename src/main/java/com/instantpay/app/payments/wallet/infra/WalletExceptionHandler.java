
package com.instantpay.app.payments.wallet.infra;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.instantpay.app.shared.infra.RestErrorMessage;
import com.instantpay.app.payments.wallet.exceptions.WalletNotFoundException;

@ControllerAdvice
public class WalletExceptionHandler {

    private ResponseEntity<RestErrorMessage> buildResponse(
        HttpStatus status,
        String message
    ) {
        return ResponseEntity.status(status)
            .body(new RestErrorMessage(status, message));
    }

    @ExceptionHandler(WalletNotFoundException.class)
    private ResponseEntity<RestErrorMessage> walletNotFoundHandler(
        WalletNotFoundException exception
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage());
    }
}
