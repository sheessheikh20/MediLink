package com.medilink.dto;

import com.medilink.model.UserWallet;
import java.math.BigDecimal;
import java.util.List;

public class WalletResponse {
    private Long id;
    private BigDecimal balance;
    private List<WalletTransactionResponse> transactions;

    public WalletResponse() {}

    public WalletResponse(UserWallet wallet, List<WalletTransactionResponse> transactions) {
        this.id = wallet.getId();
        this.balance = wallet.getBalance();
        this.transactions = transactions;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public List<WalletTransactionResponse> getTransactions() { return transactions; }
    public void setTransactions(List<WalletTransactionResponse> transactions) { this.transactions = transactions; }
}
