package com.example.baikiemtradaugioss16.dto;

import java.math.BigDecimal;

public record TransactionHistoryResponse(Long id, BigDecimal amount, Long walletId) {
}
