
package com.instantpay.app.payments.transfer.services;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.instantpay.app.payments.transfer.dtos.CreateTransferDTO;
import com.instantpay.app.payments.transfer.models.Transfer;
import com.instantpay.app.payments.transfer.repositories.TransferRepository;
import com.instantpay.app.payments.wallet.models.Wallet;
import com.instantpay.app.payments.wallet.repositories.WalletRepository;
import com.instantpay.app.user.UserAccounts;

@Service
public class TransferFailureService {

    private final TransferRepository transferRepository;
    private final WalletRepository walletRepository;
    private final UserAccounts userAccounts;

    public TransferFailureService(
        TransferRepository transferRepository,
        WalletRepository walletRepository,
        UserAccounts userAccounts
    ) {
        this.transferRepository = transferRepository;
        this.walletRepository = walletRepository;
        this.userAccounts = userAccounts;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(
        CreateTransferDTO data,
        String senderWalletEmail
    ) {

        if (data.amount() == null ||
            data.amount().compareTo(BigDecimal.ZERO) <= 0 ||
            data.idempotencyKey() == null) {
            return;
        }

        if (transferRepository.existsByIdempotencyKey(
            data.idempotencyKey()
        )) {
            return;
        }

        Wallet sender = userAccounts.findIdByEmail(senderWalletEmail)
            .flatMap(walletRepository::findByUserId)
            .orElse(null);

        Wallet receiver = userAccounts.findIdByEmail(data.receiverEmail())
            .flatMap(walletRepository::findByUserId)
            .orElse(null);

        if (sender == null || receiver == null) {
            return;
        }

        if (sender.getId().equals(receiver.getId())) {
            return;
        }

        Transfer transfer = new Transfer(
            data.idempotencyKey(),
            sender,
            receiver,
            data.amount()
        );

        transfer.fail();

        transferRepository.save(transfer);
    }
}
