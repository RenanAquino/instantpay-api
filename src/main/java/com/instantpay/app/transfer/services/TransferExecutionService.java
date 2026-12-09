
package com.instantpay.app.transfer.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.instantpay.app.ledger.services.LedgerEntryService;
import com.instantpay.app.transfer.dtos.CreateTransferDTO;
import com.instantpay.app.transfer.dtos.TransferResponseDTO;
import com.instantpay.app.transfer.exceptions.IdempotencyKeyAlreadyExistsException;
import com.instantpay.app.transfer.exceptions.InsufficientBalanceException;
import com.instantpay.app.transfer.exceptions.InvalidTransferAmountException;
import com.instantpay.app.transfer.exceptions.SameWalletTransferException;
import com.instantpay.app.transfer.models.Transfer;
import com.instantpay.app.transfer.repositories.TransferRepository;
import com.instantpay.app.wallet.exceptions.WalletNotFoundException;
import com.instantpay.app.wallet.models.Wallet;
import com.instantpay.app.wallet.repositories.WalletRepository;

@Service
public class TransferExecutionService {

    private final TransferRepository transferRepository;
    private final WalletRepository walletRepository;
    private final LedgerEntryService ledgerEntryService;

    public TransferExecutionService(
        TransferRepository transferRepository,
        WalletRepository walletRepository,
        LedgerEntryService ledgerEntryService
    ) {
        this.transferRepository = transferRepository;
        this.walletRepository = walletRepository;
        this.ledgerEntryService = ledgerEntryService;
    }

    @Transactional
    public TransferResponseDTO execute(
        CreateTransferDTO data,
        String senderWalletEmail
    ) {

        if (data.amount() == null ||
            data.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransferAmountException();
        }

        if (transferRepository.existsByIdempotencyKey(
            data.idempotencyKey()
        )) {
            throw new IdempotencyKeyAlreadyExistsException();
        }

        Wallet sender = walletRepository
            .findByUserEmail(senderWalletEmail)
            .orElseThrow(() ->
                new WalletNotFoundException("Sender wallet not found")
            );

        Wallet receiver = walletRepository
            .findByUserEmail(data.receiverEmail())
            .orElseThrow(() ->
                new WalletNotFoundException("Receiver wallet not found")
            );

        if (sender.getId().equals(receiver.getId())) {
            throw new SameWalletTransferException();
        }

        List<UUID> walletIds = new ArrayList<>(
            List.of(sender.getId(), receiver.getId())
        );

        walletIds.sort(Comparator.naturalOrder());

        Wallet firstWallet = walletRepository
            .findByIdForUpdate(walletIds.get(0))
            .orElseThrow(() ->
                new WalletNotFoundException("Wallet not found")
            );

        Wallet secondWallet = walletRepository
            .findByIdForUpdate(walletIds.get(1))
            .orElseThrow(() ->
                new WalletNotFoundException("Wallet not found")
            );

        Wallet senderWallet = firstWallet.getId().equals(sender.getId())
            ? firstWallet
            : secondWallet;

        Wallet receiverWallet = firstWallet.getId().equals(receiver.getId())
            ? firstWallet
            : secondWallet;

        if (senderWallet.getBalance().compareTo(data.amount()) < 0) {
            throw new InsufficientBalanceException();
        }

        senderWallet.subtractBalance(data.amount());
        receiverWallet.addBalance(data.amount());

        Transfer transfer = new Transfer(
            data.idempotencyKey(),
            senderWallet,
            receiverWallet,
            data.amount()
        );

        transfer.complete();

        transferRepository.save(transfer);

        ledgerEntryService.createLedgerEntry(transfer);

        return mapToDTO(transfer);
    }

    private TransferResponseDTO mapToDTO(Transfer transfer) {
        return new TransferResponseDTO(
            transfer.getId(),
            transfer.getIdempotencyKey(),
            transfer.getSenderWallet().getId(),
            transfer.getReceiverWallet().getId(),
            transfer.getAmount(),
            transfer.getStatus(),
            transfer.getStartedAt(),
            transfer.getCompletedAt()
        );
    }
}
