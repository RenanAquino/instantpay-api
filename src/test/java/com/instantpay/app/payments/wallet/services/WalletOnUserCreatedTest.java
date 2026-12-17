package com.instantpay.app.payments.wallet.services;

import static org.mockito.Mockito.verify;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.instantpay.app.user.UserCreatedEvent;

@ExtendWith(MockitoExtension.class)
class WalletOnUserCreatedTest {

    @Mock
    private WalletService walletService;

    @InjectMocks
    private WalletOnUserCreated listener;

    @Test
    void createsWalletForNewUser() {
        UUID userId = UUID.randomUUID();

        listener.on(new UserCreatedEvent(userId));

        verify(walletService).createWallet(userId);
    }
}
