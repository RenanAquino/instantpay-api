
package com.instantpay.app.payments.transfer.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.instantpay.app.payments.transfer.dtos.CreateTransferDTO;
import com.instantpay.app.payments.transfer.dtos.TransferResponseDTO;
import com.instantpay.app.payments.transfer.models.Transfer;
import com.instantpay.app.payments.transfer.repositories.TransferRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TransferServiceImpl implements TransferService {

    private final TransferRepository transferRepository;
    private final TransferExecutionService executionService;
    private final TransferFailureService failureService;

    public TransferServiceImpl(
        TransferRepository transferRepository,
        TransferExecutionService executionService,
        TransferFailureService failureService
    ) {
        this.transferRepository = transferRepository;
        this.executionService = executionService;
        this.failureService = failureService;
    }

    @Override
    public TransferResponseDTO createTransfer(
        CreateTransferDTO data,
        String senderWalletEmail
    ) {

        try {
            return executionService.execute(data, senderWalletEmail);

        } catch (RuntimeException exception) {

            try {
                failureService.recordFailure(
                    data,
                    senderWalletEmail
                );

            } catch (RuntimeException recordingException) {
                log.error(
                    "Could not record failed transfer. Idempotency key: {}",
                    data.idempotencyKey(),
                    recordingException.getMessage()
                );
            }

            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public TransferResponseDTO getTransferById(
        UUID transferId,
        UUID userId
    ) {
        Transfer transfer = transferRepository
            .findByIdAndUserId(transferId, userId)
            .orElseThrow(() ->
                new RuntimeException("Transfer not found")
            );

        return mapToDTO(transfer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransferResponseDTO> getTransfersByUserId(UUID userId) {

        List<Transfer> transfers =
            transferRepository.findAllByUserId(userId);

        return transfers.stream()
            .map(this::mapToDTO)
            .toList();
    }

    private TransferResponseDTO mapToDTO(Transfer transfer) {
        return new TransferResponseDTO(
            transfer.getId(),
            transfer.getIdempotencyKey(),
            transfer.getSenderWallet().getId(),
            transfer.getReceiverWallet().getId(),
            transfer.getAmount(),
            transfer.getStatus(),
            transfer.getStartedAt(),
            transfer.getCompletedAt()
        );
    }
}
