package com.example.baikiemtradaugioss16.dto;

import java.math.BigDecimal;

public record TransferRequest(Long fromWalletId, Long toWalletId, BigDecimal amount) {
}
