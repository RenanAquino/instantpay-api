package com.instantpay.app.wallet.services;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.instantpay.app.user.models.User;
import com.instantpay.app.wallet.dtos.WalletDTO;
import com.instantpay.app.wallet.exceptions.WalletNotFoundException;
import com.instantpay.app.wallet.models.Wallet;
import com.instantpay.app.wallet.repositories.WalletRepository;

@Service
public class WalletServiceImpl implements WalletService {
    
    private final WalletRepository walletRepository;

    public WalletServiceImpl(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Override
    @Transactional
    public void createWallet(User user) {
        Wallet wallet = new Wallet();
        wallet.setUser(user);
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
            wallet.getUser().getId(),
            wallet.getBalance()
        );
    }
}
