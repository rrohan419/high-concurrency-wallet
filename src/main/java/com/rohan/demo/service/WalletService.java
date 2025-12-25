package com.rohan.demo.service;

import com.rohan.demo.dto.WalletBalanceResponse;
import com.rohan.demo.dto.WalletOperationRequest;
import com.rohan.demo.exception.InsufficientFundsException;
import com.rohan.demo.exception.WalletNotFoundException;
import com.rohan.demo.model.OperationType;
import com.rohan.demo.model.Wallet;
import com.rohan.demo.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Service for wallet operations with concurrency handling
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WalletService {

    private static final int MAX_RETRY_ATTEMPTS = 5;
    private static final long RETRY_DELAY_MS = 50;

    private final WalletRepository walletRepository;

    /**
     * Process wallet operation (deposit or withdrawal) with retry logic for concurrency
     * Uses pessimistic locking to handle high concurrency (1000 RPS per wallet)
     *
     * @param request wallet operation request
     * @return updated wallet balance
     * @throws WalletNotFoundException if wallet doesn't exist
     * @throws InsufficientFundsException if withdrawal amount exceeds balance
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WalletBalanceResponse processOperation(WalletOperationRequest request) {
        log.info("Processing {} operation for wallet: {} with amount: {}", 
                request.getOperationType(), request.getWalletId(), request.getAmount());

        int attempts = 0;
        while (attempts < MAX_RETRY_ATTEMPTS) {
            try {
                return executeOperation(request);
            } catch (OptimisticLockingFailureException e) {
                attempts++;
                log.warn("Optimistic locking failure on attempt {} for wallet: {}", 
                        attempts, request.getWalletId());
                
                if (attempts >= MAX_RETRY_ATTEMPTS) {
                    log.error("Max retry attempts reached for wallet: {}", request.getWalletId());
                    throw new RuntimeException("Unable to process operation due to high contention. Please try again.");
                }
                
                try {
                    Thread.sleep(RETRY_DELAY_MS * attempts);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Operation interrupted");
                }
            }
        }
        
        throw new RuntimeException("Failed to process operation");
    }

    /**
     * Execute the wallet operation
     */
    private WalletBalanceResponse executeOperation(WalletOperationRequest request) {
        // Use pessimistic write lock to prevent concurrent modifications
        Wallet wallet = walletRepository.findByIdWithLock(request.getWalletId())
                .orElseThrow(() -> new WalletNotFoundException(request.getWalletId()));

        try {
            if (request.getOperationType() == OperationType.DEPOSIT) {
                wallet.deposit(request.getAmount());
                log.info("Deposited {} to wallet: {}", request.getAmount(), wallet.getId());
            } else if (request.getOperationType() == OperationType.WITHDRAW) {
                wallet.withdraw(request.getAmount());
                log.info("Withdrew {} from wallet: {}", request.getAmount(), wallet.getId());
            }
        } catch (IllegalArgumentException e) {
            log.error("Invalid operation: {}", e.getMessage());
            throw new InsufficientFundsException(e.getMessage());
        }

        wallet = walletRepository.save(wallet);
        
        return new WalletBalanceResponse(wallet.getId(), wallet.getBalance());
    }

    /**
     * Get wallet balance by ID
     *
     * @param walletId wallet UUID
     * @return wallet balance response
     * @throws WalletNotFoundException if wallet doesn't exist
     */
    @Transactional(readOnly = true)
    public WalletBalanceResponse getBalance(UUID walletId) {
        log.info("Fetching balance for wallet: {}", walletId);
        
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
        
        return new WalletBalanceResponse(wallet.getId(), wallet.getBalance());
    }

    /**
     * Create a new wallet with zero balance
     *
     * @param walletId wallet UUID
     * @return created wallet
     */
    @Transactional
    public Wallet createWallet(UUID walletId) {
        log.info("Creating new wallet with id: {}", walletId);
        
        if (walletRepository.existsById(walletId)) {
            throw new IllegalArgumentException("Wallet already exists with id: " + walletId);
        }
        
        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(BigDecimal.ZERO);
        
        return walletRepository.save(wallet);
    }
}
