package com.medilink.service;

import com.medilink.exception.BadRequestException;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.User;
import com.medilink.model.UserWallet;
import com.medilink.model.WalletTransaction;
import com.medilink.repository.UserWalletRepository;
import com.medilink.repository.WalletTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {

    @Autowired
    private UserWalletRepository walletRepository;

    @Autowired
    private WalletTransactionRepository transactionRepository;

    @Transactional
    public UserWallet getOrCreateWallet(User user) {
        return walletRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserWallet wallet = new UserWallet(user, BigDecimal.ZERO);
                    return walletRepository.save(wallet);
                });
    }

    @Transactional
    public UserWallet creditWallet(User user, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Credit amount must be positive");
        }

        UserWallet wallet = getOrCreateWallet(user);
        wallet.setBalance(wallet.getBalance().add(amount));
        UserWallet saved = walletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction(saved, amount, "CREDIT", description);
        transactionRepository.save(tx);

        return saved;
    }

    @Transactional
    public UserWallet debitWallet(User user, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Debit amount must be positive");
        }

        UserWallet wallet = getOrCreateWallet(user);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient wallet balance for payment");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        UserWallet saved = walletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction(saved, amount, "DEBIT", description);
        transactionRepository.save(tx);

        return saved;
    }

    public List<WalletTransaction> getTransactionHistory(UserWallet wallet) {
        return transactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId());
    }
}
