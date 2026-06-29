package com.exam.paymentservice.service.impl;

import com.exam.paymentservice.dto.CreateFacturesRequest;
import com.exam.paymentservice.dto.FactureResponse;
import com.exam.paymentservice.dto.PayCurrentRequest;
import com.exam.paymentservice.dto.PaySpecificRequest;
import com.exam.paymentservice.dto.PaymentResponse;
import com.exam.paymentservice.entity.Facture;
import com.exam.paymentservice.enums.FactureStatus;
import com.exam.paymentservice.exception.AlreadyPaidException;
import com.exam.paymentservice.exception.FactureNotFoundException;
import com.exam.paymentservice.mapper.FactureMapper;
import com.exam.paymentservice.repository.FactureRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FactureServiceImpl implements com.exam.paymentservice.service.FactureService {

    private static final List<String> PROVIDERS = List.of("ISM", "WOYAFAL");

    private final FactureRepository factureRepository;
    private final FactureMapper factureMapper;

    @Override
    @Transactional(readOnly = true)
    public List<FactureResponse> getCurrentUnpaidFactures(String walletCode, String unite) {
        YearMonth currentMonth = YearMonth.now();
        LocalDate start = currentMonth.atDay(1);
        LocalDate end = currentMonth.atEndOfMonth();
        List<Facture> factures = unite == null || unite.isBlank()
                ? factureRepository.findByWalletCodeAndStatusAndDateBetween(walletCode, FactureStatus.UNPAID, start, end)
                : factureRepository.findByWalletCodeAndServiceNameIgnoreCaseAndStatusAndDateBetween(walletCode, unite, FactureStatus.UNPAID, start, end);
        return factures.stream().map(factureMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FactureResponse> getUnpaidFacturesByPeriod(String walletCode, LocalDate debut, LocalDate fin) {
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin doit etre apres la date de debut");
        }
        return factureRepository.findByWalletCodeAndStatusAndDateBetween(walletCode, FactureStatus.UNPAID, debut, fin)
                .stream()
                .map(factureMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public PaymentResponse payCurrentFacture(PayCurrentRequest request) {
        YearMonth currentMonth = YearMonth.now();
        Facture facture = factureRepository
                .findFirstByWalletCodeAndServiceNameIgnoreCaseAndStatusAndDateBetweenOrderByDateAsc(
                        request.walletCode(),
                        request.serviceName(),
                        FactureStatus.UNPAID,
                        currentMonth.atDay(1),
                        currentMonth.atEndOfMonth()
                )
                .orElseThrow(() -> new FactureNotFoundException("Aucune facture impayee du mois courant pour ce service"));

        if (facture.getStatus() == FactureStatus.PAID) {
            throw new AlreadyPaidException("Cette facture est deja payee");
        }
        if (request.amount().compareTo(facture.getAmount()) != 0) {
            throw new IllegalArgumentException("Le montant ne correspond pas a la facture courante");
        }

        facture.setStatus(FactureStatus.PAID);
        factureRepository.save(facture);
        return new PaymentResponse(true, "Paiement effectue", facture.getAmount(), List.of(facture.getReference()));
    }

    @Override
    @Transactional
    public PaymentResponse paySpecificFactures(PaySpecificRequest request) {
        List<Facture> factures = factureRepository.findByWalletCodeAndReferenceIn(request.walletCode(), request.references());
        Map<String, Facture> byReference = factures.stream()
                .collect(Collectors.toMap(Facture::getReference, Function.identity()));

        for (String reference : request.references()) {
            Facture facture = byReference.get(reference);
            if (facture == null) {
                throw new FactureNotFoundException("Facture introuvable: " + reference);
            }
            if (facture.getStatus() == FactureStatus.PAID) {
                throw new AlreadyPaidException("Facture deja payee: " + reference);
            }
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Facture facture : factures) {
            facture.setStatus(FactureStatus.PAID);
            total = total.add(facture.getAmount());
        }
        factureRepository.saveAll(factures);
        return new PaymentResponse(true, "Factures payees", total, request.references());
    }

    @Override
    @Transactional
    public List<FactureResponse> createFacturesForWallet(CreateFacturesRequest request) {
        int months = request.months() == null ? 3 : request.months();
        List<Facture> factures = new ArrayList<>();
        YearMonth current = YearMonth.now();

        for (int i = 0; i < months; i++) {
            YearMonth targetMonth = current.minusMonths(i);
            for (String provider : PROVIDERS) {
                String reference = "FAC-" + provider + "-" + request.walletCode().replace("WLT-", "") + "-" + (i + 1);
                if (!factureRepository.existsByReference(reference)) {
                    factures.add(Facture.builder()
                            .reference(reference)
                            .walletCode(request.walletCode())
                            .serviceName(provider)
                            .amount(BigDecimal.valueOf(provider.equals("ISM") ? 5000 : 12000))
                            .status(FactureStatus.UNPAID)
                            .date(targetMonth.atDay(Math.min(5, targetMonth.lengthOfMonth())))
                            .build());
                }
            }
        }

        return factureRepository.saveAll(factures)
                .stream()
                .map(factureMapper::toResponse)
                .toList();
    }
}
