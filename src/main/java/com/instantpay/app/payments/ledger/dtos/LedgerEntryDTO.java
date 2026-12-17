package com.instantpay.app.payments.ledger.dtos;

import java.math.BigDecimal;
import java.util.UUID;

import com.instantpay.app.payments.ledger.enums.EntryType;

public record LedgerEntryDTO(
    UUID walletId,
    BigDecimal amount,
    EntryType entryType
) {
    
}
