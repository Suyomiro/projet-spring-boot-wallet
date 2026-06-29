package com.exam.badwalletapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateWalletRequest(
        @NotBlank String phoneNumber,
        @Email @NotBlank String email,
        @NotNull @PositiveOrZero BigDecimal initialBalance,
        @NotBlank String code,
        @NotBlank String currency
) {
}
