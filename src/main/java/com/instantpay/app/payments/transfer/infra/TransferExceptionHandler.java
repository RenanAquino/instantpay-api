
package com.instantpay.app.payments.transfer.infra;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.instantpay.app.shared.infra.RestErrorMessage;
import com.instantpay.app.payments.transfer.exceptions.IdempotencyKeyAlreadyExistsException;
import com.instantpay.app.payments.transfer.exceptions.InsufficientBalanceException;
import com.instantpay.app.payments.transfer.exceptions.InvalidTransferAmountException;
import com.instantpay.app.payments.transfer.exceptions.SameWalletTransferException;
import com.instantpay.app.payments.transfer.exceptions.TransferNotFoundException;

@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TransferExceptionHandler {

    private ResponseEntity<RestErrorMessage> buildResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new RestErrorMessage(status, message));
    }

    @ExceptionHandler(IdempotencyKeyAlreadyExistsException.class)
    private ResponseEntity<RestErrorMessage> idempotencyKeyAlreadyExistsHandler(
        IdempotencyKeyAlreadyExistsException exception
    ) {
        return buildResponse(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    private ResponseEntity<RestErrorMessage> insufficientBalanceHandler(
        InsufficientBalanceException exception
    ) {
        return buildResponse(HttpStatus.valueOf(422), exception.getMessage());
    }

    @ExceptionHandler(InvalidTransferAmountException.class)
    private ResponseEntity<RestErrorMessage> invalidTransferAmountHandler(
        InvalidTransferAmountException exception
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(SameWalletTransferException.class)
    private ResponseEntity<RestErrorMessage> sameWalletTransferHandler(
        SameWalletTransferException exception
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(TransferNotFoundException.class)
    private ResponseEntity<RestErrorMessage> transferNotFoundHandler(
        TransferNotFoundException exception
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage());
    }
}
