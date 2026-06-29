package com.exam.badwalletapi.dto;

public record CreateFacturesProxyRequest(
        String walletCode,
        Integer months
) {
}
