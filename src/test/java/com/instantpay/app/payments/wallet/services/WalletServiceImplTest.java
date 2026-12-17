package com.instantpay.app.payments.wallet.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.instantpay.app.payments.wallet.dtos.WalletDTO;
import com.instantpay.app.payments.wallet.models.Wallet;
import com.instantpay.app.payments.wallet.repositories.WalletRepository;

@ExtendWith(MockitoExtension.class)
public class WalletServiceImplTest {

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private WalletServiceImpl walletService;

    @Test
    void testCreateWallet() {

        UUID userId = new UUID(0L, 1L);

        walletService.createWallet(userId);

        verify(walletRepository).save(argThat(wallet -> userId.equals(wallet.getUserId())));

    }

    @Test
    void testGetWalletByUserId() {
        UUID userId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setUserId(userId);

        when(walletRepository.findByUserId(userId))
            .thenReturn(Optional.of(wallet));

        WalletDTO result = walletService.getWalletByUserId(userId);

        assertEquals(userId, result.userId());
    }
}
