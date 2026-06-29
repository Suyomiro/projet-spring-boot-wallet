package com.exam.badwalletapi.dto;

import java.math.BigDecimal;

public record PaymentProxyRequest(
        String walletCode,
        String serviceName,
        BigDecimal amount
) {
}
