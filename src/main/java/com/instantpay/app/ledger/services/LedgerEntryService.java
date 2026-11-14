package com.instantpay.app.ledger.services;

import java.util.List;
import java.util.UUID;

import com.instantpay.app.ledger.dtos.LedgerEntryDTO;
import com.instantpay.app.transfer.models.Transfer;

public interface LedgerEntryService {
    void createLedgerEntry(Transfer transfer);
    List<LedgerEntryDTO> listLedgerEntries(UUID userId);
}
