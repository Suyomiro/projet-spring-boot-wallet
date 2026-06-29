package com.exam.badwalletapi.proxy;

import com.exam.badwalletapi.dto.CreateFacturesProxyRequest;
import com.exam.badwalletapi.dto.FactureResponse;
import com.exam.badwalletapi.dto.PaySpecificProxyRequest;
import com.exam.badwalletapi.dto.PaymentProxyRequest;
import com.exam.badwalletapi.dto.PaymentProxyResponse;
import java.time.LocalDate;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "payment-service", url = "${payment-service.url}")
public interface PaymentProxy {

    @PostMapping("/api/payment/pay")
    PaymentProxyResponse payCurrent(@RequestBody PaymentProxyRequest request);

    @PostMapping("/api/payment/pay-specific")
    PaymentProxyResponse paySpecific(@RequestBody PaySpecificProxyRequest request);

    @PostMapping("/api/factures/seed")
    List<FactureResponse> seedFactures(@RequestBody CreateFacturesProxyRequest request);

    @GetMapping("/api/factures/{walletCode}/current")
    List<FactureResponse> currentFactures(@PathVariable("walletCode") String walletCode, @RequestParam(value = "unite", required = false) String unite);

    @GetMapping("/api/factures/{walletCode}/periode")
    List<FactureResponse> facturesByPeriod(
            @PathVariable("walletCode") String walletCode,
            @RequestParam("debut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin
    );
}
