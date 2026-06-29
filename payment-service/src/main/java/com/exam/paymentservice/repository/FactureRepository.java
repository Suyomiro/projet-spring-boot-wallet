package com.exam.paymentservice.repository;

import com.exam.paymentservice.entity.Facture;
import com.exam.paymentservice.enums.FactureStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    List<Facture> findByWalletCodeAndStatusAndDateBetween(String walletCode, FactureStatus status, LocalDate start, LocalDate end);

    List<Facture> findByWalletCodeAndServiceNameIgnoreCaseAndStatusAndDateBetween(
            String walletCode,
            String serviceName,
            FactureStatus status,
            LocalDate start,
            LocalDate end
    );

    List<Facture> findByWalletCodeAndReferenceIn(String walletCode, Collection<String> references);

    Optional<Facture> findFirstByWalletCodeAndServiceNameIgnoreCaseAndStatusAndDateBetweenOrderByDateAsc(
            String walletCode,
            String serviceName,
            FactureStatus status,
            LocalDate start,
            LocalDate end
    );

    boolean existsByReference(String reference);
}
