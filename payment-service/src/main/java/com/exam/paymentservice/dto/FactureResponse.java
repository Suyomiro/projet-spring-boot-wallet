package com.exam.paymentservice.dto;

import com.exam.paymentservice.enums.FactureStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record FactureResponse(
        Long id,
        String reference,
        String walletCode,
        String serviceName,
        BigDecimal amount,
        FactureStatus status,
        LocalDate date
) {
}
