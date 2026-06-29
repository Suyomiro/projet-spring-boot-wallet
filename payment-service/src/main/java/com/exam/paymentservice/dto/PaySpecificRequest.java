package com.exam.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record PaySpecificRequest(
        @NotBlank String walletCode,
        @NotEmpty List<String> references
) {
}
