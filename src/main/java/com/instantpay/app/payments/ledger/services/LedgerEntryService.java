package com.instantpay.app.payments.ledger.services;

import java.util.List;
import java.util.UUID;

import com.instantpay.app.payments.ledger.dtos.LedgerEntryDTO;
import com.instantpay.app.payments.transfer.models.Transfer;

public interface LedgerEntryService {
    void createLedgerEntry(Transfer transfer);
    List<LedgerEntryDTO> listLedgerEntries(UUID userId);
}
