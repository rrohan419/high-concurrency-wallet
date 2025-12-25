package com.rohan.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rohan.demo.dto.WalletOperationRequest;
import com.rohan.demo.model.OperationType;
import com.rohan.demo.model.Wallet;
import com.rohan.demo.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the wallet service
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class WalletIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WalletRepository walletRepository;

    private UUID walletId;

    @BeforeEach
    void setUp() {
        walletRepository.deleteAll();
        walletId = UUID.randomUUID();
        
        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("100.00"));
        walletRepository.save(wallet);
    }

    @Test
    void testDepositIntegration() throws Exception {
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.DEPOSIT, new BigDecimal("50.00"));

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valletId").value(walletId.toString()))
                .andExpect(jsonPath("$.balance").value(150.0));
    }

    @Test
    void testWithdrawIntegration() throws Exception {
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.WITHDRAW, new BigDecimal("30.00"));

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valletId").value(walletId.toString()))
                .andExpect(jsonPath("$.balance").value(70.0));
    }

    @Test
    void testWithdrawInsufficientFunds() throws Exception {
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.WITHDRAW, new BigDecimal("200.00"));

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void testGetBalance() throws Exception {
        mockMvc.perform(get("/api/v1/wallets/" + walletId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valletId").value(walletId.toString()))
                .andExpect(jsonPath("$.balance").value(100.0));
    }

    @Test
    void testNonExistentWallet() throws Exception {
        UUID nonExistentId = UUID.randomUUID();
        
        mockMvc.perform(get("/api/v1/wallets/" + nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void testMultipleOperations() throws Exception {
        // Deposit
        WalletOperationRequest depositRequest = new WalletOperationRequest(
                walletId, OperationType.DEPOSIT, new BigDecimal("100.00"));
        
        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(depositRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(200.0));

        // Withdraw
        WalletOperationRequest withdrawRequest = new WalletOperationRequest(
                walletId, OperationType.WITHDRAW, new BigDecimal("50.00"));
        
        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(withdrawRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(150.0));

        // Check final balance
        mockMvc.perform(get("/api/v1/wallets/" + walletId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(150.0));
    }
}
