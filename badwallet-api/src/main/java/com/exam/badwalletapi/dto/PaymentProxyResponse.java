package com.exam.badwalletapi.dto;

import java.math.BigDecimal;
import java.util.List;

public record PaymentProxyResponse(
        boolean success,
        String message,
        BigDecimal totalAmount,
        List<String> paidReferences
) {
}
