package com.rohan.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rohan.demo.dto.WalletBalanceResponse;
import com.rohan.demo.dto.WalletOperationRequest;
import com.rohan.demo.exception.InsufficientFundsException;
import com.rohan.demo.exception.WalletNotFoundException;
import com.rohan.demo.model.OperationType;
import com.rohan.demo.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for WalletController
 */
@WebMvcTest(WalletController.class)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private WalletService walletService;

    @Test
    void testProcessDepositOperation_Success() throws Exception {
        UUID walletId = UUID.randomUUID();
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.DEPOSIT, new BigDecimal("100.00"));
        
        WalletBalanceResponse expectedResponse = new WalletBalanceResponse(
                walletId, new BigDecimal("100.00"));

        when(walletService.processOperation(any())).thenReturn(expectedResponse);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valletId").value(walletId.toString()))
                .andExpect(jsonPath("$.balance").value(100.00));
    }

    @Test
    void testProcessWithdrawOperation_Success() throws Exception {
        UUID walletId = UUID.randomUUID();
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.WITHDRAW, new BigDecimal("50.00"));
        
        WalletBalanceResponse expectedResponse = new WalletBalanceResponse(
                walletId, new BigDecimal("50.00"));

        when(walletService.processOperation(any())).thenReturn(expectedResponse);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valletId").value(walletId.toString()))
                .andExpect(jsonPath("$.balance").value(50.00));
    }

    @Test
    void testProcessOperation_WalletNotFound() throws Exception {
        UUID walletId = UUID.randomUUID();
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.DEPOSIT, new BigDecimal("100.00"));

        when(walletService.processOperation(any()))
                .thenThrow(new WalletNotFoundException(walletId));

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void testProcessOperation_InsufficientFunds() throws Exception {
        UUID walletId = UUID.randomUUID();
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.WITHDRAW, new BigDecimal("1000.00"));

        when(walletService.processOperation(any()))
                .thenThrow(new InsufficientFundsException("Insufficient funds"));

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void testProcessOperation_InvalidJson() throws Exception {
        String invalidJson = "{\"walletId\": \"invalid-uuid\"}";

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testProcessOperation_MissingRequiredFields() throws Exception {
        String incompleteJson = "{\"walletId\": \"" + UUID.randomUUID() + "\"}";

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(incompleteJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testProcessOperation_NegativeAmount() throws Exception {
        UUID walletId = UUID.randomUUID();
        WalletOperationRequest request = new WalletOperationRequest(
                walletId, OperationType.DEPOSIT, new BigDecimal("-100.00"));

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetWalletBalance_Success() throws Exception {
        UUID walletId = UUID.randomUUID();
        WalletBalanceResponse expectedResponse = new WalletBalanceResponse(
                walletId, new BigDecimal("100.00"));

        when(walletService.getBalance(walletId)).thenReturn(expectedResponse);

        mockMvc.perform(get("/api/v1/wallets/" + walletId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valletId").value(walletId.toString()))
                .andExpect(jsonPath("$.balance").value(100.00));
    }

    @Test
    void testGetWalletBalance_WalletNotFound() throws Exception {
        UUID walletId = UUID.randomUUID();

        when(walletService.getBalance(walletId))
                .thenThrow(new WalletNotFoundException(walletId));

        mockMvc.perform(get("/api/v1/wallets/" + walletId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void testGetWalletBalance_InvalidUUID() throws Exception {
        mockMvc.perform(get("/api/v1/wallets/invalid-uuid"))
                .andExpect(status().isBadRequest());
    }
}
