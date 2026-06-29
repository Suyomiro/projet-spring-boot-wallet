package com.exam.badwalletapi.service;

import com.exam.badwalletapi.dto.PaymentRequest;
import com.exam.badwalletapi.dto.PayFacturesRequest;
import com.exam.badwalletapi.dto.WalletResponse;

public interface PaymentService {

    WalletResponse pay(PaymentRequest request);

    WalletResponse payFactures(PayFacturesRequest request);
}
