package com.rohan.demo.controller;

import com.rohan.demo.dto.WalletBalanceResponse;
import com.rohan.demo.dto.WalletOperationRequest;
import com.rohan.demo.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for wallet operations
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class WalletController {

    private final WalletService walletService;

    /**
     * Process wallet operation (deposit or withdrawal)
     * 
     * POST /api/v1/wallet
     * {
     *   "walletId": "UUID",
     *   "operationType": "DEPOSIT" or "WITHDRAW",
     *   "amount": 1000
     * }
     *
     * @param request wallet operation request
     * @return wallet balance response
     */
    @PostMapping("/wallet")
    public ResponseEntity<WalletBalanceResponse> processWalletOperation(
            @Valid @RequestBody WalletOperationRequest request) {
        
        log.info("Received wallet operation request: {}", request);
        
        WalletBalanceResponse response = walletService.processOperation(request);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get wallet balance
     * 
     * GET /api/v1/wallets/{walletId}
     *
     * @param walletId wallet UUID
     * @return wallet balance response
     */
    @GetMapping("/wallets/{walletId}")
    public ResponseEntity<WalletBalanceResponse> getWalletBalance(
            @PathVariable UUID walletId) {
        
        log.info("Received get balance request for wallet: {}", walletId);
        
        WalletBalanceResponse response = walletService.getBalance(walletId);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint for Docker Compose
     * 
     * GET /api/v1/health
     *
     * @return OK status
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("OK");
    }

    /**
     * Create a new wallet (helper endpoint for testing)
     * 
     * POST /api/v1/wallets
     * {
     *   "walletId": "UUID"
     * }
     *
     * @param walletId wallet UUID
     * @return created status
     */
    @PostMapping("/wallets")
    public ResponseEntity<WalletBalanceResponse> createWallet(
            @RequestBody CreateWalletRequest request) {
        
        log.info("Creating wallet with id: {}", request.getValletId());
        
        var wallet = walletService.createWallet(request.getValletId());
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new WalletBalanceResponse(wallet.getId(), wallet.getBalance()));
    }

    /**
     * Simple DTO for wallet creation
     */
    @lombok.Data
    public static class CreateWalletRequest {
        @jakarta.validation.constraints.NotNull
        @com.fasterxml.jackson.annotation.JsonProperty("valletId")
        private UUID valletId;
    }
}
