package com.exam.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateFacturesRequest(
        @NotBlank String walletCode,
        @NotNull @Positive Integer months
) {
}
