package com.exam.paymentservice.controller;

import com.exam.paymentservice.dto.PayCurrentRequest;
import com.exam.paymentservice.dto.PaySpecificRequest;
import com.exam.paymentservice.dto.PaymentResponse;
import com.exam.paymentservice.service.FactureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final FactureService factureService;

    @PostMapping("/pay")
    public PaymentResponse pay(@Valid @RequestBody PayCurrentRequest request) {
        return factureService.payCurrentFacture(request);
    }

    @PostMapping("/pay-specific")
    public PaymentResponse paySpecific(@Valid @RequestBody PaySpecificRequest request) {
        return factureService.paySpecificFactures(request);
    }
}
