package com.rohan.demo.service;

import com.rohan.demo.dto.WalletBalanceResponse;
import com.rohan.demo.dto.WalletOperationRequest;
import com.rohan.demo.exception.InsufficientFundsException;
import com.rohan.demo.exception.WalletNotFoundException;
import com.rohan.demo.model.OperationType;
import com.rohan.demo.model.Wallet;
import com.rohan.demo.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WalletService
 */
@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private WalletService walletService;

    private UUID walletId;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        walletId = UUID.randomUUID();
        wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("100.00"));
    }

    @Test
    void testProcessDeposit_Success() {
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.DEPOSIT, new BigDecimal("50.00"));

        when(walletRepository.findByIdWithLock(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenReturn(wallet);

        WalletBalanceResponse response = walletService.processOperation(request);

        assertNotNull(response);
        assertEquals(walletId, response.getWalletId());
        assertEquals(new BigDecimal("150.00"), response.getBalance());
        verify(walletRepository, times(1)).save(any(Wallet.class));
    }

    @Test
    void testProcessWithdraw_Success() {
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.WITHDRAW, new BigDecimal("50.00"));

        when(walletRepository.findByIdWithLock(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenReturn(wallet);

        WalletBalanceResponse response = walletService.processOperation(request);

        assertNotNull(response);
        assertEquals(walletId, response.getWalletId());
        assertEquals(new BigDecimal("50.00"), response.getBalance());
        verify(walletRepository, times(1)).save(any(Wallet.class));
    }

    @Test
    void testProcessOperation_WalletNotFound() {
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.DEPOSIT, new BigDecimal("50.00"));

        when(walletRepository.findByIdWithLock(walletId)).thenReturn(Optional.empty());

        assertThrows(WalletNotFoundException.class, () -> {
            walletService.processOperation(request);
        });

        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    void testProcessWithdraw_InsufficientFunds() {
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.WITHDRAW, new BigDecimal("200.00"));

        when(walletRepository.findByIdWithLock(walletId)).thenReturn(Optional.of(wallet));

        assertThrows(InsufficientFundsException.class, () -> {
            walletService.processOperation(request);
        });

        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    void testGetBalance_Success() {
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

        WalletBalanceResponse response = walletService.getBalance(walletId);

        assertNotNull(response);
        assertEquals(walletId, response.getWalletId());
        assertEquals(new BigDecimal("100.00"), response.getBalance());
    }

    @Test
    void testGetBalance_WalletNotFound() {
        when(walletRepository.findById(walletId)).thenReturn(Optional.empty());

        assertThrows(WalletNotFoundException.class, () -> {
            walletService.getBalance(walletId);
        });
    }

    @Test
    void testCreateWallet_Success() {
        when(walletRepository.existsById(walletId)).thenReturn(false);
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Wallet createdWallet = walletService.createWallet(walletId);

        assertNotNull(createdWallet);
        assertEquals(walletId, createdWallet.getId());
        assertEquals(BigDecimal.ZERO, createdWallet.getBalance());
        verify(walletRepository, times(1)).save(any(Wallet.class));
    }

    @Test
    void testCreateWallet_AlreadyExists() {
        when(walletRepository.existsById(walletId)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> {
            walletService.createWallet(walletId);
        });

        verify(walletRepository, never()).save(any(Wallet.class));
    }
}
