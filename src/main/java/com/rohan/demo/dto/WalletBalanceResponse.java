package com.rohan.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Response DTO for wallet balance
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletBalanceResponse {

    @JsonProperty("valletId")
    private UUID valletId;

    public UUID getWalletId() {
        return valletId;
    }

    public void setWalletId(UUID walletId) {
        this.valletId = walletId;
    }

    @JsonProperty("balance")
    private BigDecimal balance;
}
