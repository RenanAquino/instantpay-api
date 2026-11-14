package com.instantpay.app.ledger.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.instantpay.app.ledger.models.LedgerEntry;
import com.instantpay.app.wallet.models.Wallet;

public interface LedgerEntryRepository  extends JpaRepository<LedgerEntry, UUID>{
    
    List<LedgerEntry> findAllByWallet(Wallet wallet);
}
