package com.exam.badwalletapi.dto;

import com.exam.badwalletapi.enums.TransactionStatus;
import com.exam.badwalletapi.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        TransactionType type,
        BigDecimal amount,
        String description,
        LocalDateTime date,
        TransactionStatus status,
        String walletPhoneNumber
) {
}
