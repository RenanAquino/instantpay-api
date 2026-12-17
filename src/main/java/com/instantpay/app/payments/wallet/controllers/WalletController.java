package com.instantpay.app.payments.wallet.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.instantpay.app.user.AuthenticatedUser;
import com.instantpay.app.payments.wallet.dtos.WalletDTO;
import com.instantpay.app.payments.wallet.services.WalletService;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }
    
    @GetMapping
    public ResponseEntity<WalletDTO> getWalletByUserId(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok().body(walletService.getWalletByUserId(user.getId()));
    }
}
