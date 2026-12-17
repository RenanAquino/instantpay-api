package com.instantpay.app.payments.ledger.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.instantpay.app.payments.ledger.dtos.LedgerEntryDTO;
import com.instantpay.app.payments.ledger.enums.EntryType;
import com.instantpay.app.payments.ledger.models.LedgerEntry;
import com.instantpay.app.payments.ledger.repositories.LedgerEntryRepository;
import com.instantpay.app.payments.transfer.models.Transfer;
import com.instantpay.app.payments.wallet.exceptions.WalletNotFoundException;
import com.instantpay.app.payments.wallet.models.Wallet;
import com.instantpay.app.payments.wallet.repositories.WalletRepository;

@Service
public class LedgerEntryServiceImpl implements LedgerEntryService {

    private final LedgerEntryRepository ledgerEntryRepository;
    private final WalletRepository walletRepository;

    public LedgerEntryServiceImpl(LedgerEntryRepository ledgerEntryRepository, WalletRepository walletRepository) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.walletRepository = walletRepository;
    }

    @Override
    @Transactional
    public void createLedgerEntry(Transfer transfer) {

        LedgerEntry debit = new LedgerEntry();
        debit.setWallet(transfer.getSenderWallet());
        debit.setAmount(transfer.getAmount());
        debit.setTransfer(transfer);
        debit.setEntryType(EntryType.DEBIT);

        LedgerEntry credit = new LedgerEntry();
        credit.setWallet(transfer.getReceiverWallet());
        credit.setAmount(transfer.getAmount());
        credit.setTransfer(transfer);
        credit.setEntryType(EntryType.CREDIT);

        ledgerEntryRepository.saveAll(List.of(debit, credit));

    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerEntryDTO> listLedgerEntries(UUID userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
            .orElseThrow(() -> new WalletNotFoundException());

        List<LedgerEntry> ledgerEntries = ledgerEntryRepository.findAllByWallet(wallet);

        return ledgerEntries.stream()
            .map(this::mapToDTO)
            .toList();
    }

    private LedgerEntryDTO mapToDTO(LedgerEntry ledgerEntry) {
        return new LedgerEntryDTO(
            ledgerEntry.getWallet().getId(),
            ledgerEntry.getAmount(),
            ledgerEntry.getEntryType()
        );
    }
    
}
