package com.rohan.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.rohan.demo.model.OperationType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for wallet operations (deposit/withdrawal)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletOperationRequest {

    @NotNull(message = "Wallet ID is required")
    @JsonProperty("valletId")
    private UUID valletId;

    public void setWalletId(UUID walletId) {
        this.valletId = walletId;
    }

    public UUID getWalletId() {
        return this.valletId;
    }

    @NotNull(message = "Operation type is required")
    @JsonProperty("operationType")
    private OperationType operationType;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @JsonProperty("amount")
    private BigDecimal amount;
}
