package com.instantpay.app.payments.wallet.services;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.instantpay.app.payments.wallet.dtos.WalletDTO;
import com.instantpay.app.payments.wallet.exceptions.WalletNotFoundException;
import com.instantpay.app.payments.wallet.models.Wallet;
import com.instantpay.app.payments.wallet.repositories.WalletRepository;

@Service
public class WalletServiceImpl implements WalletService {
    
    private final WalletRepository walletRepository;

    public WalletServiceImpl(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Override
    @Transactional
    public void createWallet(UUID userId) {
        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        walletRepository.save(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public WalletDTO getWalletByUserId(UUID userId) {
        Wallet wallet = walletRepository.findByUserId(userId).orElseThrow(() -> new WalletNotFoundException());

        return mapToDTO(wallet);
    }

    private WalletDTO mapToDTO(Wallet wallet) {
        return new WalletDTO(
            wallet.getId(),
            wallet.getUserId(),
            wallet.getBalance()
        );
    }
}
