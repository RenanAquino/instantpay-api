package com.instantpay.app.transfer.services;

import java.util.List;
import java.util.UUID;

import com.instantpay.app.transfer.dtos.CreateTransferDTO;
import com.instantpay.app.transfer.dtos.TransferResponseDTO;

public interface TransferService {
    TransferResponseDTO createTransfer(CreateTransferDTO data, String senderWalletEmail);
    TransferResponseDTO getTransferById(UUID transferId, UUID userId);
    List<TransferResponseDTO> getTransfersByUserId(UUID userId);
}
