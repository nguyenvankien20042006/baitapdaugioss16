package com.example.baikiemtradaugioss16.service;

import com.example.baikiemtradaugioss16.entity.TransactionHistory;
import com.example.baikiemtradaugioss16.entity.Wallet;
import com.example.baikiemtradaugioss16.repository.TransactionHistoryRepository;
import com.example.baikiemtradaugioss16.repository.WalletRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;
    private final SystemLogService systemLogService;

    public WalletService(WalletRepository walletRepository,
                         TransactionHistoryRepository transactionHistoryRepository,
                         SystemLogService systemLogService) {
        this.walletRepository = walletRepository;
        this.transactionHistoryRepository = transactionHistoryRepository;
        this.systemLogService = systemLogService;
    }

    @Transactional(readOnly = true)
    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    @Transactional
    public Wallet createWallet(BigDecimal balance) {
        Wallet wallet = new Wallet(balance);
        return walletRepository.save(wallet);
    }

    @Transactional
    public Wallet topUp(Long walletId, BigDecimal amount) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        wallet.setBalance(wallet.getBalance().add(amount));
        Wallet savedWallet = walletRepository.save(wallet);
        transactionHistoryRepository.save(new TransactionHistory(amount, savedWallet));
        return savedWallet;
    }

    @Transactional(readOnly = true)
    public Page<TransactionHistory> getTransactionsByWalletId(Long walletId, Pageable pageable) {
        return transactionHistoryRepository.findByWalletId(walletId, pageable);
    }

    @Transactional(readOnly = true)
    public List<TransactionHistory> getLargeTransactions(BigDecimal minAmount) {
        return transactionHistoryRepository.findTransactionsGreaterThan(minAmount);
    }

    @Transactional(rollbackFor = Exception.class)
    public void transferMoney(Long fromWalletId, Long toWalletId, BigDecimal amount) {
        Wallet fromWallet = walletRepository.findById(fromWalletId)
                .orElseThrow(() -> new RuntimeException("Source wallet not found"));
        Wallet toWallet = walletRepository.findById(toWalletId)
                .orElseThrow(() -> new RuntimeException("Target wallet not found"));

        validateTransfer(amount, fromWallet, toWallet);

        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        toWallet.setBalance(toWallet.getBalance().add(amount));

        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);
        transactionHistoryRepository.save(new TransactionHistory(amount.negate(), fromWallet));
        transactionHistoryRepository.save(new TransactionHistory(amount, toWallet));
    }

    @Transactional(rollbackFor = Exception.class)
    public void transferMoneyWithRollbackDemo(Long fromWalletId, Long toWalletId, BigDecimal amount) {
        Wallet fromWallet = walletRepository.findById(fromWalletId)
                .orElseThrow(() -> new RuntimeException("Source wallet not found"));
        Wallet toWallet = walletRepository.findById(toWalletId)
                .orElseThrow(() -> new RuntimeException("Target wallet not found"));

        validateTransfer(amount, fromWallet, toWallet);

        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        walletRepository.save(fromWallet);

        throw new RuntimeException("Simulated transfer failure");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveSystemLog(String message) {
        systemLogService.saveSystemLog(message);
    }

    public void transferMoneyAndLogFailure(Long fromWalletId, Long toWalletId, BigDecimal amount) {
        try {
            transferMoneyWithRollbackDemo(fromWalletId, toWalletId, amount);
        } catch (RuntimeException ex) {
            saveSystemLog("Transfer rollback for wallets %d -> %d: %s"
                    .formatted(fromWalletId, toWalletId, ex.getMessage()));
            throw ex;
        }
    }

    private void validateTransfer(BigDecimal amount, Wallet fromWallet, Wallet toWallet) {
        if (amount == null || amount.signum() <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }
        if (fromWallet.getId().equals(toWallet.getId())) {
            throw new RuntimeException("Source and target wallet must be different");
        }
        if (fromWallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
    }
}
