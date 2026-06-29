package com.exam.badwalletapi.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FactureResponse(
        Long id,
        String reference,
        String walletCode,
        String serviceName,
        BigDecimal amount,
        String status,
        LocalDate date
) {
}
