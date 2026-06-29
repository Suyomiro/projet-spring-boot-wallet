package com.exam.badwalletapi.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtils {

    private MoneyUtils() {
    }

    public static BigDecimal normalize(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal feeOnePercentMaxFiveThousand(BigDecimal amount) {
        BigDecimal onePercent = amount.multiply(BigDecimal.valueOf(0.01));
        return onePercent.min(BigDecimal.valueOf(5000)).setScale(2, RoundingMode.HALF_UP);
    }
}
