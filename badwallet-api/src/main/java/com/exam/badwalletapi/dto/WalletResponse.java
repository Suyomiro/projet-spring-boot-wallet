package com.exam.badwalletapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletResponse(
        Long id,
        String phoneNumber,
        String email,
        BigDecimal balance,
        String currency,
        String code,
        LocalDateTime createdAt
) {
}
