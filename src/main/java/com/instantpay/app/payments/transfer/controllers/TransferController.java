package com.instantpay.app.payments.transfer.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.instantpay.app.payments.transfer.dtos.CreateTransferDTO;
import com.instantpay.app.payments.transfer.dtos.TransferResponseDTO;
import com.instantpay.app.payments.transfer.services.TransferService;
import com.instantpay.app.user.AuthenticatedUser;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
    
    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponseDTO> createTransfer(@RequestBody @Valid CreateTransferDTO data, @AuthenticationPrincipal AuthenticatedUser user) {
        TransferResponseDTO transfer = transferService.createTransfer(data, user.getEmail());
        return ResponseEntity.ok().body(transfer);
    }

    @GetMapping("/{transferId}")
    public ResponseEntity<TransferResponseDTO> getTransferById(@PathVariable UUID transferId, @AuthenticationPrincipal AuthenticatedUser user) {
        TransferResponseDTO transfer = transferService.getTransferById(transferId, user.getId());
        return ResponseEntity.ok().body(transfer);
    }

    @GetMapping
    public ResponseEntity<List<TransferResponseDTO>> getTransfersByUserId(@AuthenticationPrincipal AuthenticatedUser user) {
        List<TransferResponseDTO> transfers = transferService.getTransfersByUserId(user.getId());
        return ResponseEntity.ok().body(transfers);
    }
}
