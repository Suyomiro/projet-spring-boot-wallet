package com.exam.paymentservice.mapper;

import com.exam.paymentservice.dto.FactureResponse;
import com.exam.paymentservice.entity.Facture;
import org.springframework.stereotype.Component;

@Component
public class FactureMapper {

    public FactureResponse toResponse(Facture facture) {
        return new FactureResponse(
                facture.getId(),
                facture.getReference(),
                facture.getWalletCode(),
                facture.getServiceName(),
                facture.getAmount(),
                facture.getStatus(),
                facture.getDate()
        );
    }
}
