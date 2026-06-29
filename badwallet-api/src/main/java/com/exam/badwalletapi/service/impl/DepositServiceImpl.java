package com.exam.badwalletapi.service.impl;

import com.exam.badwalletapi.dto.DepositRequest;
import com.exam.badwalletapi.dto.WalletResponse;
import com.exam.badwalletapi.service.DepositService;
import com.exam.badwalletapi.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DepositServiceImpl implements DepositService {

    private final WalletService walletService;

    @Override
    public WalletResponse deposit(Long walletId, DepositRequest request) {
        return walletService.deposit(walletId, request);
    }
}
