package com.exam.badwalletapi.service.impl;

import com.exam.badwalletapi.dto.PaySpecificProxyRequest;
import com.exam.badwalletapi.dto.PaymentProxyRequest;
import com.exam.badwalletapi.dto.PaymentProxyResponse;
import com.exam.badwalletapi.dto.PaymentRequest;
import com.exam.badwalletapi.dto.PayFacturesRequest;
import com.exam.badwalletapi.dto.WalletResponse;
import com.exam.badwalletapi.entity.Transaction;
import com.exam.badwalletapi.entity.Wallet;
import com.exam.badwalletapi.exception.InsufficientBalanceException;
import com.exam.badwalletapi.factory.TransactionFactory;
import com.exam.badwalletapi.mapper.WalletMapper;
import com.exam.badwalletapi.proxy.PaymentProxy;
import com.exam.badwalletapi.repository.TransactionRepository;
import com.exam.badwalletapi.repository.WalletRepository;
import com.exam.badwalletapi.service.PaymentService;
import com.exam.badwalletapi.util.MoneyUtils;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final WalletMapper walletMapper;
    private final TransactionFactory transactionFactory;
    private final PaymentProxy paymentProxy;

    @Override
    public WalletResponse pay(PaymentRequest request) {
        Wallet wallet = walletRepository.findByPhoneNumber(request.phoneNumber())
                .orElseThrow(() -> new com.exam.badwalletapi.exception.WalletNotFoundException("Wallet introuvable: " + request.phoneNumber()));
        return payWithWallet(wallet, request);
    }

    @Override
    public WalletResponse payFactures(PayFacturesRequest request) {
        Wallet wallet = walletRepository.findByPhoneNumber(request.phoneNumber())
                .orElseThrow(() -> new com.exam.badwalletapi.exception.WalletNotFoundException("Wallet introuvable: " + request.phoneNumber()));
        return payFacturesWithWallet(wallet, request);
    }

    public WalletResponse payWithWallet(Wallet wallet, PaymentRequest request) {
        BigDecimal amount = MoneyUtils.normalize(request.amount());
        ensureSufficientBalance(wallet, amount);
        PaymentProxyResponse response = paymentProxy.payCurrent(new PaymentProxyRequest(wallet.getCode(), request.serviceName(), amount));
        BigDecimal debitAmount = response.totalAmount() == null ? amount : MoneyUtils.normalize(response.totalAmount());
        ensureSufficientBalance(wallet, debitAmount);

        wallet.setBalance(wallet.getBalance().subtract(debitAmount));
        Transaction transaction = transactionFactory.createPaymentTransaction(
                wallet,
                debitAmount,
                "Paiement " + request.serviceName() + " references " + response.paidReferences()
        );
        walletRepository.save(wallet);
        transactionRepository.save(transaction);
        return walletMapper.toResponse(wallet);
    }

    public WalletResponse payFacturesWithWallet(Wallet wallet, PayFacturesRequest request) {
        PaymentProxyResponse response = paymentProxy.paySpecific(new PaySpecificProxyRequest(wallet.getCode(), request.factureReferences()));
        BigDecimal debitAmount = MoneyUtils.normalize(response.totalAmount());
        ensureSufficientBalance(wallet, debitAmount);

        wallet.setBalance(wallet.getBalance().subtract(debitAmount));
        Transaction transaction = transactionFactory.createPaymentTransaction(
                wallet,
                debitAmount,
                "Paiement factures " + request.serviceName() + " " + request.factureReferences()
        );
        walletRepository.save(wallet);
        transactionRepository.save(transaction);
        return walletMapper.toResponse(wallet);
    }

    private void ensureSufficientBalance(Wallet wallet, BigDecimal amount) {
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Solde insuffisant");
        }
    }
}
