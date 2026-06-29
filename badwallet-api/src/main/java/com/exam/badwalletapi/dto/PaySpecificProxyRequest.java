package com.exam.badwalletapi.dto;

import java.util.List;

public record PaySpecificProxyRequest(
        String walletCode,
        List<String> references
) {
}
