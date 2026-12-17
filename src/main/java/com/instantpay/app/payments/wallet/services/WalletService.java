package com.instantpay.app.payments.wallet.services;

import java.util.UUID;

import com.instantpay.app.payments.wallet.dtos.WalletDTO;

public interface WalletService {
    void createWallet(UUID userId);
    WalletDTO getWalletByUserId(UUID userId);
}
