package com.bankingsystem.util;

import java.math.BigDecimal;

/** Shared rules for monetary amounts. */
public final class Money {
    private static final int MAX_INTEGER_DIGITS = 15;
    private static final int MAX_DECIMAL_PLACES = 2;

    private Money() { }

    /** Rejects amounts that are missing, not positive, too large, or finer than one sen. */
    public static void requireValidAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        BigDecimal value = amount.stripTrailingZeros();
        if (value.scale() > MAX_DECIMAL_PLACES) {
            throw new IllegalArgumentException("Amount can have at most 2 decimal places");
        }
        if (value.precision() - value.scale() > MAX_INTEGER_DIGITS) {
            throw new IllegalArgumentException("Amount is too large");
        }
    }

    public static BigDecimal orZero(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }
}
