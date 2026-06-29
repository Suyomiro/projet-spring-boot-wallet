package com.exam.badwalletapi.factory;

import com.exam.badwalletapi.enums.PaymentMethod;
import com.exam.badwalletapi.strategy.DepositStrategy;
import jakarta.annotation.PostConstruct;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DepositStrategyFactory {

    private final List<DepositStrategy> strategies;
    private final Map<PaymentMethod, DepositStrategy> strategyByMethod = new EnumMap<>(PaymentMethod.class);

    @PostConstruct
    void initialize() {
        strategies.forEach(strategy -> strategyByMethod.put(strategy.paymentMethod(), strategy));
    }

    public DepositStrategy getStrategy(PaymentMethod paymentMethod) {
        DepositStrategy strategy = strategyByMethod.get(paymentMethod);
        if (strategy == null) {
            throw new IllegalArgumentException("Methode de depot non supportee: " + paymentMethod);
        }
        return strategy;
    }
}
