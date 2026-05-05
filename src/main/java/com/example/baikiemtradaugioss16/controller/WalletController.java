package com.example.baikiemtradaugioss16.controller;

import com.example.baikiemtradaugioss16.dto.CreateWalletRequest;
import com.example.baikiemtradaugioss16.dto.TopUpRequest;
import com.example.baikiemtradaugioss16.dto.TransactionHistoryResponse;
import com.example.baikiemtradaugioss16.dto.TransferRequest;
import com.example.baikiemtradaugioss16.dto.WalletResponse;
import com.example.baikiemtradaugioss16.entity.TransactionHistory;
import com.example.baikiemtradaugioss16.entity.Wallet;
import com.example.baikiemtradaugioss16.service.WalletService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/wallets")
    public List<WalletResponse> getWallets() {
        return walletService.getAllWallets().stream()
                .map(this::toWalletResponse)
                .toList();
    }

    @PostMapping("/wallets")
    @ResponseStatus(HttpStatus.CREATED)
    public WalletResponse createWallet(@RequestBody CreateWalletRequest request) {
        Wallet wallet = walletService.createWallet(request.balance());
        return toWalletResponse(wallet);
    }

    @PostMapping("/wallets/{walletId}/top-up")
    public WalletResponse topUp(@PathVariable Long walletId, @RequestBody TopUpRequest request) {
        Wallet wallet = walletService.topUp(walletId, request.amount());
        return toWalletResponse(wallet);
    }

    @PostMapping("/wallets/transfer")
    public String transfer(@RequestBody TransferRequest request) {
        walletService.transferMoney(request.fromWalletId(), request.toWalletId(), request.amount());
        return "Transfer successful";
    }

    @PostMapping("/wallets/transfer-demo")
    public String transferDemo(@RequestBody TransferRequest request) {
        walletService.transferMoneyAndLogFailure(request.fromWalletId(), request.toWalletId(), request.amount());
        return "This line will not be reached";
    }

    @GetMapping("/wallets/{walletId}/transactions")
    public Page<TransactionHistoryResponse> getWalletTransactions(@PathVariable Long walletId,
                                                                  @RequestParam(defaultValue = "0") int page,
                                                                  @RequestParam(defaultValue = "10") int size) {
        return walletService.getTransactionsByWalletId(walletId, PageRequest.of(page, size))
                .map(this::toTransactionResponse);
    }

    @GetMapping("/transactions/large")
    public List<TransactionHistoryResponse> getLargeTransactions(@RequestParam BigDecimal minAmount) {
        return walletService.getLargeTransactions(minAmount).stream()
                .map(this::toTransactionResponse)
                .toList();
    }

    private WalletResponse toWalletResponse(Wallet wallet) {
        return new WalletResponse(wallet.getId(), wallet.getBalance());
    }

    private TransactionHistoryResponse toTransactionResponse(TransactionHistory transactionHistory) {
        return new TransactionHistoryResponse(
                transactionHistory.getId(),
                transactionHistory.getAmount(),
                transactionHistory.getWallet().getId()
        );
    }
}
