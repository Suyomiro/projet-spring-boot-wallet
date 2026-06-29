package com.exam.paymentservice.dto;

import java.math.BigDecimal;
import java.util.List;

public record PaymentResponse(
        boolean success,
        String message,
        BigDecimal totalAmount,
        List<String> paidReferences
) {
}
