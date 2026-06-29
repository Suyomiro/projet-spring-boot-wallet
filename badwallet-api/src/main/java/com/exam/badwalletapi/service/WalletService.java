package com.exam.badwalletapi.service;

import com.exam.badwalletapi.dto.BalanceResponse;
import com.exam.badwalletapi.dto.CreateWalletRequest;
import com.exam.badwalletapi.dto.DepositRequest;
import com.exam.badwalletapi.dto.PaymentRequest;
import com.exam.badwalletapi.dto.PayFacturesRequest;
import com.exam.badwalletapi.dto.TransferRequest;
import com.exam.badwalletapi.dto.WalletResponse;
import com.exam.badwalletapi.dto.WithdrawRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WalletService {

    WalletResponse createWallet(CreateWalletRequest request);

    Page<WalletResponse> getWallets(Pageable pageable);

    WalletResponse getWalletByPhoneNumber(String phoneNumber);

    BalanceResponse getBalance(String phoneNumber);

    WalletResponse deposit(Long walletId, DepositRequest request);

    WalletResponse withdraw(WithdrawRequest request);

    void transfer(TransferRequest request);

    WalletResponse pay(PaymentRequest request);

    WalletResponse payFactures(PayFacturesRequest request);

    Page<WalletResponse> seed(int numWallets, int eventsPerWallet);
}
