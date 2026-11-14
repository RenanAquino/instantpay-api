package com.instantpay.app.wallet.services;

import java.util.UUID;

import com.instantpay.app.user.models.User;
import com.instantpay.app.wallet.dtos.WalletDTO;

public interface WalletService {
    void createWallet(User user);
    WalletDTO getWalletByUserId(UUID userId);
}
