package com.exam.badwalletapi.mapper;

import com.exam.badwalletapi.dto.WalletResponse;
import com.exam.badwalletapi.entity.Wallet;
import org.springframework.stereotype.Component;

@Component
public class WalletMapper {

    public WalletResponse toResponse(Wallet wallet) {
        return new WalletResponse(
                wallet.getId(),
                wallet.getPhoneNumber(),
                wallet.getEmail(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getCode(),
                wallet.getCreatedAt()
        );
    }
}
