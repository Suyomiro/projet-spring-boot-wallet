package com.exam.paymentservice.service;

import com.exam.paymentservice.dto.CreateFacturesRequest;
import com.exam.paymentservice.dto.FactureResponse;
import com.exam.paymentservice.dto.PayCurrentRequest;
import com.exam.paymentservice.dto.PaySpecificRequest;
import com.exam.paymentservice.dto.PaymentResponse;
import java.time.LocalDate;
import java.util.List;

public interface FactureService {

    List<FactureResponse> getCurrentUnpaidFactures(String walletCode, String unite);

    List<FactureResponse> getUnpaidFacturesByPeriod(String walletCode, LocalDate debut, LocalDate fin);

    PaymentResponse payCurrentFacture(PayCurrentRequest request);

    PaymentResponse paySpecificFactures(PaySpecificRequest request);

    List<FactureResponse> createFacturesForWallet(CreateFacturesRequest request);
}
