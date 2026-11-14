package com.instantpay.app.ledger.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.instantpay.app.ledger.dtos.LedgerEntryDTO;
import com.instantpay.app.ledger.services.LedgerEntryService;
import com.instantpay.app.user.models.User;

@RestController
@RequestMapping("/api/ledger-entries")
public class LedgerEntryController {
    
    private final LedgerEntryService ledgerEntryService;

    public LedgerEntryController(LedgerEntryService ledgerEntryService) {
        this.ledgerEntryService = ledgerEntryService;
    }

    @GetMapping
    public ResponseEntity<List<LedgerEntryDTO>> listLedgerEntries(@AuthenticationPrincipal User user) {
        List<LedgerEntryDTO> ledgerEntries = ledgerEntryService.listLedgerEntries(user.getId());
        return ResponseEntity.ok(ledgerEntries);
    }
}
