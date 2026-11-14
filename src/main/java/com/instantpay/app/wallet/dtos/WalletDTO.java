package com.instantpay.app.wallet.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletDTO(
    UUID id,
    UUID userId,
    BigDecimal balance
) {
}