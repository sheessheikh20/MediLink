package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.WalletResponse;
import com.medilink.dto.WalletTransactionResponse;
import com.medilink.model.User;
import com.medilink.model.UserWallet;
import com.medilink.model.WalletTransaction;
import com.medilink.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/wallet")
public class WalletController {

    @Autowired
    private WalletService walletService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping
    public ResponseEntity<ApiResponse<WalletResponse>> getWallet() {
        User user = getCurrentUser();
        UserWallet wallet = walletService.getOrCreateWallet(user);
        List<WalletTransaction> list = walletService.getTransactionHistory(wallet);
        List<WalletTransactionResponse> mappedTx = list.stream()
                .map(WalletTransactionResponse::new)
                .collect(Collectors.toList());
        ApiResponse<WalletResponse> response = new ApiResponse<>(
                200,
                "User wallet balance loaded successfully",
                new WalletResponse(wallet, mappedTx)
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/credit")
    public ResponseEntity<ApiResponse<WalletResponse>> addFunds(
            @RequestParam BigDecimal amount) {
        User user = getCurrentUser();
        UserWallet wallet = walletService.creditWallet(user, amount, "Loaded funds via mock banking portal");
        List<WalletTransaction> list = walletService.getTransactionHistory(wallet);
        List<WalletTransactionResponse> mappedTx = list.stream()
                .map(WalletTransactionResponse::new)
                .collect(Collectors.toList());
        ApiResponse<WalletResponse> response = new ApiResponse<>(
                200,
                "Funds loaded successfully to wallet balance",
                new WalletResponse(wallet, mappedTx)
        );
        return ResponseEntity.ok(response);
    }
}
