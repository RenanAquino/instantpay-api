
package com.instantpay.app.payments.transfer.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.instantpay.app.payments.transfer.dtos.CreateTransferDTO;
import com.instantpay.app.payments.transfer.dtos.TransferResponseDTO;
import com.instantpay.app.payments.transfer.models.Transfer;
import com.instantpay.app.payments.transfer.repositories.TransferRepository;
import com.instantpay.app.payments.wallet.models.Wallet;

@ExtendWith(MockitoExtension.class)
class TransferServiceImplTest {

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private TransferExecutionService executionService;

    @Mock
    private TransferFailureService failureService;

    @InjectMocks
    private TransferServiceImpl transferService;

    @Test
    void shouldCreateTransfer() {
        CreateTransferDTO data = new CreateTransferDTO(
            UUID.randomUUID(),
            "receiver@gmail.com",
            new BigDecimal("100.00")
        );

        String senderEmail = "sender@gmail.com";

        TransferResponseDTO expected = new TransferResponseDTO(
            UUID.randomUUID(),
            data.idempotencyKey(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            data.amount(),
            null,
            null,
            null
        );

        when(executionService.execute(data, senderEmail))
            .thenReturn(expected);

        TransferResponseDTO result =
            transferService.createTransfer(data, senderEmail);

        assertEquals(expected, result);

        verify(failureService, never()).recordFailure(data, senderEmail);
    }

    @Test
    void shouldRecordFailedTransferWhenExecutionFails() {
        CreateTransferDTO data = new CreateTransferDTO(
            UUID.randomUUID(),
            "receiver@gmail.com",
            new BigDecimal("100.00")
        );

        String senderEmail = "sender@gmail.com";

        when(executionService.execute(data, senderEmail))
            .thenThrow(new RuntimeException("Insufficient balance"));

        assertThrows(
            RuntimeException.class,
            () -> transferService.createTransfer(data, senderEmail)
        );

        verify(failureService).recordFailure(data, senderEmail);
    }

    @Test
    void shouldPreserveOriginalExceptionWhenRecordingFailureFails() {
        CreateTransferDTO data = new CreateTransferDTO(
            UUID.randomUUID(),
            "receiver@gmail.com",
            new BigDecimal("100.00")
        );

        String senderEmail = "sender@gmail.com";

        RuntimeException exception = new RuntimeException("Insufficient balance");

        when(executionService.execute(data, senderEmail))
            .thenThrow(exception);

        doThrow(new RuntimeException("Database unavailable"))
            .when(failureService)
            .recordFailure(data, senderEmail);

        RuntimeException result = assertThrows(
            RuntimeException.class,
            () -> transferService.createTransfer(data, senderEmail)
        );

        assertSame(exception, result);
    }

    @Test
    void shouldFindTransferById() {
        UUID transferId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Wallet senderWallet = new Wallet();
        senderWallet.setId(UUID.randomUUID());

        Wallet receiverWallet = new Wallet();
        receiverWallet.setId(UUID.randomUUID());

        Transfer transfer = new Transfer(
            UUID.randomUUID(),
            senderWallet,
            receiverWallet,
            new BigDecimal("100.00")
        );

        when(transferRepository.findByIdAndUserId(transferId, userId))
            .thenReturn(Optional.of(transfer));

        TransferResponseDTO result =
            transferService.getTransferById(transferId, userId);

        assertEquals(senderWallet.getId(), result.senderWalletId());
        assertEquals(receiverWallet.getId(), result.receiverWalletId());
        assertEquals(new BigDecimal("100.00"), result.amount());
    }

    @Test
    void shouldNotFindTransferWhenIdDoesNotExist() {
        UUID transferId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(transferRepository.findByIdAndUserId(transferId, userId))
            .thenReturn(Optional.empty());

        assertThrows(
            RuntimeException.class,
            () -> transferService.getTransferById(transferId, userId)
        );
    }

    @Test
    void shouldGetTransfersByUserId() {
        UUID userId = UUID.randomUUID();

        Wallet senderWallet = new Wallet();
        senderWallet.setId(UUID.randomUUID());

        Wallet receiverWallet = new Wallet();
        receiverWallet.setId(UUID.randomUUID());

        Transfer transfer = new Transfer(
            UUID.randomUUID(),
            senderWallet,
            receiverWallet,
            new BigDecimal("50.00")
        );

        when(transferRepository.findAllByUserId(userId))
            .thenReturn(List.of(transfer));

        List<TransferResponseDTO> result =
            transferService.getTransfersByUserId(userId);

        assertEquals(1, result.size());
        assertEquals(new BigDecimal("50.00"), result.get(0).amount());
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoTransfers() {
        UUID userId = UUID.randomUUID();

        when(transferRepository.findAllByUserId(userId))
            .thenReturn(List.of());

        List<TransferResponseDTO> result =
            transferService.getTransfersByUserId(userId);

        assertTrue(result.isEmpty());
    }
}
