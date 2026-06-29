package com.exam.badwalletapi.service;

import com.exam.badwalletapi.dto.DepositRequest;
import com.exam.badwalletapi.dto.WalletResponse;

public interface DepositService {

    WalletResponse deposit(Long walletId, DepositRequest request);
}
