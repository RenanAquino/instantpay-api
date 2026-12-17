package com.instantpay.app.payments.transfer.dtos;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.instantpay.app.payments.transfer.enums.TransferStatus;

public record TransferResponseDTO(
    UUID id,
    UUID idempotencyKey,
    UUID senderWalletId,
    UUID receiverWalletId,
    BigDecimal amount,
    TransferStatus status,
    Instant startedAt,
    Instant completedAt
) {
    
}
