package com.medilink.dto;

import com.medilink.model.WalletTransaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WalletTransactionResponse {
    private Long id;
    private BigDecimal amount;
    private String type;
    private String description;
    private LocalDateTime createdAt;

    public WalletTransactionResponse() {}

    public WalletTransactionResponse(WalletTransaction tx) {
        this.id = tx.getId();
        this.amount = tx.getAmount();
        this.type = tx.getType();
        this.description = tx.getDescription();
        this.createdAt = tx.getCreatedAt();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
