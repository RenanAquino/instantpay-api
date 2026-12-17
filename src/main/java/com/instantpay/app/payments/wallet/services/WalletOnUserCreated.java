package com.instantpay.app.payments.wallet.services;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.instantpay.app.user.UserCreatedEvent;

/**
 * Every new user gets a wallet. Runs synchronously inside the sign-up
 * transaction, so a failure here rolls the new user back too.
 */
@Component
public class WalletOnUserCreated {

    private final WalletService walletService;

    public WalletOnUserCreated(WalletService walletService) {
        this.walletService = walletService;
    }

    @EventListener
    public void on(UserCreatedEvent event) {
        walletService.createWallet(event.userId());
    }
}
