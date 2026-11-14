package com.instantpay.app.ledger.dtos;

import java.math.BigDecimal;
import java.util.UUID;

import com.instantpay.app.ledger.enums.EntryType;

public record LedgerEntryDTO(
    UUID walletId,
    BigDecimal amount,
    EntryType entryType
) {
    
}
