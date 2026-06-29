package com.exam.badwalletapi.strategy;

import com.exam.badwalletapi.entity.Transaction;
import com.exam.badwalletapi.entity.Wallet;
import com.exam.badwalletapi.enums.PaymentMethod;
import java.math.BigDecimal;

public interface DepositStrategy {

    PaymentMethod paymentMethod();

    Transaction deposit(Wallet wallet, BigDecimal amount);
}
