package com.instantpay.app.payments.wallet.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletDTO(
    UUID id,
    UUID userId,
    BigDecimal balance
) {
}