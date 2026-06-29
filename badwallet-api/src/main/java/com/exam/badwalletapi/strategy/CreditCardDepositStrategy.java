package com.exam.badwalletapi.strategy;

import com.exam.badwalletapi.entity.Transaction;
import com.exam.badwalletapi.entity.Wallet;
import com.exam.badwalletapi.enums.PaymentMethod;
import com.exam.badwalletapi.factory.TransactionFactory;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CreditCardDepositStrategy implements DepositStrategy {

    private final TransactionFactory transactionFactory;

    @Override
    public PaymentMethod paymentMethod() {
        return PaymentMethod.CREDIT_CARD;
    }

    @Override
    public Transaction deposit(Wallet wallet, BigDecimal amount) {
        wallet.setBalance(wallet.getBalance().add(amount));
        return transactionFactory.createDepositTransaction(wallet, amount, "Depot par carte bancaire");
    }
}
