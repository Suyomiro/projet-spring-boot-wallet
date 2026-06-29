package com.exam.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PayCurrentRequest(
        @NotBlank String walletCode,
        @NotBlank String serviceName,
        @NotNull @Positive BigDecimal amount
) {
}
