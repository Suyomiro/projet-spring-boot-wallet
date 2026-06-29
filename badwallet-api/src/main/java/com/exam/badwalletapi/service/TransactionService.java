package com.exam.badwalletapi.service;

import com.exam.badwalletapi.dto.TransactionResponse;
import java.util.List;

public interface TransactionService {

    List<TransactionResponse> history(String phoneNumber);
}
