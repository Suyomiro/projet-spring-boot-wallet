package com.exam.badwalletapi.mapper;

import com.exam.badwalletapi.dto.TransactionResponse;
import com.exam.badwalletapi.entity.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getDate(),
                transaction.getStatus(),
                transaction.getWallet().getPhoneNumber()
        );
    }
}
