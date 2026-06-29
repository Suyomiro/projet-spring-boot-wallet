package com.exam.badwalletapi.service.impl;

import com.exam.badwalletapi.dto.TransactionResponse;
import com.exam.badwalletapi.exception.WalletNotFoundException;
import com.exam.badwalletapi.mapper.TransactionMapper;
import com.exam.badwalletapi.repository.TransactionRepository;
import com.exam.badwalletapi.repository.WalletRepository;
import com.exam.badwalletapi.service.TransactionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> history(String phoneNumber) {
        if (!walletRepository.existsByPhoneNumber(phoneNumber)) {
            throw new WalletNotFoundException("Wallet introuvable: " + phoneNumber);
        }
        return transactionRepository.findByWalletPhoneNumberOrderByDateDesc(phoneNumber)
                .stream()
                .map(transactionMapper::toResponse)
                .toList();
    }
}
