package com.instantpay.app.wallet.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.instantpay.app.user.models.User;
import com.instantpay.app.wallet.dtos.WalletDTO;
import com.instantpay.app.wallet.models.Wallet;
import com.instantpay.app.wallet.repositories.WalletRepository;

@ExtendWith(MockitoExtension.class)
public class WalletServiceImplTest {

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private WalletServiceImpl walletService;

    @Test
    void testCreateWallet() {

        User user = new User(new UUID(0L, 1L), "John Doe", "john.doe@example.com", "password", null, null, null);

        walletService.createWallet(user);

        verify(walletRepository).save(any(Wallet.class));

    }

    @Test
    void testGetWalletByUserId() {
        UUID userId = UUID.randomUUID();

        User user = new User();
        user.setId(userId);

        Wallet wallet = new Wallet();
        wallet.setUser(user);

        when(walletRepository.findByUserId(userId))
            .thenReturn(Optional.of(wallet));

        WalletDTO result = walletService.getWalletByUserId(userId);

        assertEquals(userId, result.userId());
    }
}
