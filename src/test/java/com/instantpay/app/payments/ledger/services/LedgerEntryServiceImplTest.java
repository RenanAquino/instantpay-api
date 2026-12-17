
package com.instantpay.app.payments.ledger.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.instantpay.app.payments.ledger.dtos.LedgerEntryDTO;
import com.instantpay.app.payments.ledger.enums.EntryType;
import com.instantpay.app.payments.ledger.models.LedgerEntry;
import com.instantpay.app.payments.ledger.repositories.LedgerEntryRepository;
import com.instantpay.app.payments.transfer.models.Transfer;
import com.instantpay.app.payments.wallet.exceptions.WalletNotFoundException;
import com.instantpay.app.payments.wallet.models.Wallet;
import com.instantpay.app.payments.wallet.repositories.WalletRepository;

@ExtendWith(MockitoExtension.class)
class LedgerEntryServiceImplTest {

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private LedgerEntryServiceImpl ledgerEntryService;

    @Test
    void shouldCreateLedgerEntries() {
        Wallet senderWallet = new Wallet();
        senderWallet.setId(UUID.randomUUID());

        Wallet receiverWallet = new Wallet();
        receiverWallet.setId(UUID.randomUUID());

        BigDecimal amount = new BigDecimal("100.00");

        Transfer transfer = new Transfer(
            UUID.randomUUID(),
            senderWallet,
            receiverWallet,
            amount
        );

        ledgerEntryService.createLedgerEntry(transfer);

        verify(ledgerEntryRepository).saveAll(anyList());
    }

    @Test
    void shouldListLedgerEntries() {
        UUID userId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(UUID.randomUUID());

        LedgerEntry debit = new LedgerEntry();
        debit.setWallet(wallet);
        debit.setAmount(new BigDecimal("100.00"));
        debit.setEntryType(EntryType.DEBIT);

        LedgerEntry credit = new LedgerEntry();
        credit.setWallet(wallet);
        credit.setAmount(new BigDecimal("50.00"));
        credit.setEntryType(EntryType.CREDIT);

        when(walletRepository.findByUserId(userId))
            .thenReturn(Optional.of(wallet));

        when(ledgerEntryRepository.findAllByWallet(wallet))
            .thenReturn(List.of(debit, credit));

        List<LedgerEntryDTO> result =
            ledgerEntryService.listLedgerEntries(userId);

        assertEquals(2, result.size());

        assertEquals(wallet.getId(), result.get(0).walletId());
        assertEquals(new BigDecimal("100.00"), result.get(0).amount());
        assertEquals(EntryType.DEBIT, result.get(0).entryType());

        assertEquals(wallet.getId(), result.get(1).walletId());
        assertEquals(new BigDecimal("50.00"), result.get(1).amount());
        assertEquals(EntryType.CREDIT, result.get(1).entryType());
    }

    @Test
    void shouldNotListLedgerEntriesWhenWalletDoesNotExist() {
        UUID userId = UUID.randomUUID();

        when(walletRepository.findByUserId(userId))
            .thenReturn(Optional.empty());

        assertThrows(
            WalletNotFoundException.class,
            () -> ledgerEntryService.listLedgerEntries(userId)
        );

        verifyNoInteractions(ledgerEntryRepository);
    }

    @Test
    void shouldReturnEmptyListWhenWalletHasNoLedgerEntries() {
        UUID userId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(UUID.randomUUID());

        when(walletRepository.findByUserId(userId))
            .thenReturn(Optional.of(wallet));

        when(ledgerEntryRepository.findAllByWallet(wallet))
            .thenReturn(List.of());

        List<LedgerEntryDTO> result =
            ledgerEntryService.listLedgerEntries(userId);

        assertTrue(result.isEmpty());
    }
}
