package com.exam.paymentservice.controller;

import com.exam.paymentservice.dto.CreateFacturesRequest;
import com.exam.paymentservice.dto.FactureResponse;
import com.exam.paymentservice.service.FactureService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/factures")
@RequiredArgsConstructor
public class FactureController {

    private final FactureService factureService;

    @GetMapping("/{walletCode}/current")
    public List<FactureResponse> current(@PathVariable String walletCode, @RequestParam(value = "unite", required = false) String unite) {
        return factureService.getCurrentUnpaidFactures(walletCode, unite);
    }

    @GetMapping("/{walletCode}/periode")
    public List<FactureResponse> periode(
            @PathVariable String walletCode,
            @RequestParam("debut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin
    ) {
        return factureService.getUnpaidFacturesByPeriod(walletCode, debut, fin);
    }

    @PostMapping("/seed")
    public List<FactureResponse> seed(@Valid @RequestBody CreateFacturesRequest request) {
        return factureService.createFacturesForWallet(request);
    }
}
