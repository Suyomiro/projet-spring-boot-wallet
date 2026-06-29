package com.exam.badwalletapi.factory;

import com.exam.badwalletapi.entity.DepositTransaction;
import com.exam.badwalletapi.entity.PaymentTransaction;
import com.exam.badwalletapi.entity.Transaction;
import com.exam.badwalletapi.entity.TransferTransaction;
import com.exam.badwalletapi.entity.Wallet;
import com.exam.badwalletapi.entity.WithdrawTransaction;
import com.exam.badwalletapi.enums.TransactionStatus;
import com.exam.badwalletapi.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class TransactionFactory {

    public Transaction createDepositTransaction(Wallet wallet, BigDecimal amount, String description) {
        DepositTransaction transaction = new DepositTransaction();
        fill(transaction, wallet, TransactionType.DEPOSIT, amount, description);
        return transaction;
    }

    public Transaction createWithdrawTransaction(Wallet wallet, BigDecimal amount, String description) {
        WithdrawTransaction transaction = new WithdrawTransaction();
        fill(transaction, wallet, TransactionType.WITHDRAW, amount, description);
        return transaction;
    }

    public Transaction createTransferTransaction(Wallet wallet, BigDecimal amount, String description) {
        TransferTransaction transaction = new TransferTransaction();
        fill(transaction, wallet, TransactionType.TRANSFER, amount, description);
        return transaction;
    }

    public Transaction createPaymentTransaction(Wallet wallet, BigDecimal amount, String description) {
        PaymentTransaction transaction = new PaymentTransaction();
        fill(transaction, wallet, TransactionType.PAYMENT, amount, description);
        return transaction;
    }

    private void fill(Transaction transaction, Wallet wallet, TransactionType type, BigDecimal amount, String description) {
        transaction.setWallet(wallet);
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setDate(LocalDateTime.now());
        transaction.setStatus(TransactionStatus.SUCCESS);
    }
}
